package com.example.thesissense.adapter

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Environment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.recyclerview.widget.RecyclerView
import com.example.thesissense.R
import com.example.thesissense.model.SavedDocument
import com.example.thesissense.util.DocumentHelper
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class SavedDocumentsAdapter(
    private val context: Context,
    private val items: MutableList<SavedDocument>,
    private var isGroupView: Boolean = false
) : RecyclerView.Adapter<SavedDocumentsAdapter.SavedDocViewHolder>() {

    private val dateFormat = SimpleDateFormat("MMM dd, yyyy • hh:mm a", Locale.getDefault())
    private val firestore = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    fun setGroupView(isGroup: Boolean) {
        this.isGroupView = isGroup
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SavedDocViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_saved_document, parent, false)
        return SavedDocViewHolder(view)
    }

    override fun onBindViewHolder(holder: SavedDocViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    fun updateData(newItems: List<SavedDocument>) {
        items.clear()
        items.addAll(newItems)
        notifyDataSetChanged()
    }

    inner class SavedDocViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvTitle: TextView = itemView.findViewById(R.id.tvSavedTitle)
        private val tvType: TextView = itemView.findViewById(R.id.tvSavedType)
        private val tvTimestamp: TextView = itemView.findViewById(R.id.tvSavedTimestamp)
        private val tvStatus: TextView = itemView.findViewById(R.id.tvStatus)
        private val btnToggleStatus: Button = itemView.findViewById(R.id.btnToggleStatus)
        private val btnExport: Button = itemView.findViewById(R.id.btnExport)
        private val btnDelete: Button = itemView.findViewById(R.id.btnDelete)
        private val ivCloudIndicator: ImageView? = itemView.findViewById(R.id.ivCloudIndicator)

        fun bind(doc: SavedDocument) {
            tvTitle.text = doc.title.ifBlank { "Untitled Document" }

            // Type label with cloud indicator
            val label = when (doc.type) {
                "pdf" -> "PDF"
                "doc" -> "DOC"
                else -> "Note"
            }
            tvType.text = label

            // Cloud indicator
            ivCloudIndicator?.let { iv ->
                if (!doc.downloadUrl.isNullOrBlank()) {
                    iv.visibility = View.VISIBLE
                    iv.setImageResource(R.drawable.ic_cloud)
                    iv.setColorFilter(ContextCompat.getColor(context, R.color.blue_primary))
                } else {
                    iv.visibility = View.GONE
                }
            }

            tvTimestamp.text = if (doc.timestamp > 0) {
                dateFormat.format(Date(doc.timestamp))
            } else {
                "Just now"
            }
            
            updateStatusUI(doc.status)
            
            btnToggleStatus.text = when (doc.status) {
                "incomplete" -> "Start Working"
                "in_progress" -> "Mark as Complete"
                "completed" -> "Mark as Incomplete"
                else -> "Mark as Complete"
            }
            btnToggleStatus.setOnClickListener {
                toggleDocumentStatus(doc)
            }
            
            btnExport.setOnClickListener {
                exportDocument(doc)
            }
            
            btnDelete.setOnClickListener {
                showDeleteConfirmation(doc)
            }

            itemView.setOnClickListener {
                openDocument(doc)
            }
        }
        
        private fun openDocument(doc: SavedDocument) {
            when {
                // Text documents → show dialog
                doc.type == "text" || (doc.type != "pdf" && doc.type != "doc") -> {
                    if (doc.downloadUrl.isNullOrBlank()) {
                        showTextDialog(doc)
                    } else {
                        // It's a cloud text doc, still show as text
                        showTextDialog(doc)
                    }
                }
                // PDF/DOC: try local first, then cloud download
                !doc.filePath.isNullOrBlank() -> {
                    val file = File(doc.filePath)
                    if (file.exists()) {
                        openFileWithIntent(file, doc.type)
                    } else if (!doc.downloadUrl.isNullOrBlank()) {
                        downloadAndOpen(doc)
                    } else {
                        Toast.makeText(context, "File not found", Toast.LENGTH_SHORT).show()
                    }
                }
                !doc.downloadUrl.isNullOrBlank() -> {
                    downloadAndOpen(doc)
                }
                else -> {
                    Toast.makeText(context, "File not available", Toast.LENGTH_SHORT).show()
                }
            }
        }

        private fun downloadAndOpen(doc: SavedDocument) {
            Toast.makeText(context, "Downloading from cloud...", Toast.LENGTH_SHORT).show()
            val extension = when (doc.type) {
                "pdf" -> ".pdf"
                "doc" -> if (doc.title.endsWith(".docx", true)) ".docx" else ".doc"
                else -> ""
            }
            val filename = "${doc.title.replace(" ", "_")}$extension"

            CoroutineScope(Dispatchers.Main).launch {
                val localFile = DocumentHelper.downloadToLocal(context, doc.downloadUrl!!, filename)
                if (localFile != null) {
                    openFileWithIntent(localFile, doc.type)
                }
            }
        }

        private fun openFileWithIntent(file: File, type: String) {
            try {
                val fileUri = FileProvider.getUriForFile(
                    context,
                    "${context.packageName}.provider",
                    file
                )
                val mimeType = when (type) {
                    "pdf" -> "application/pdf"
                    "doc" -> if (file.name.endsWith(".docx")) {
                        "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
                    } else {
                        "application/msword"
                    }
                    else -> "*/*"
                }
                val intent = Intent(Intent.ACTION_VIEW).apply {
                    setDataAndType(fileUri, mimeType)
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                context.startActivity(intent)
            } catch (e: Exception) {
                Toast.makeText(context, "No app available to open this file", Toast.LENGTH_SHORT).show()
            }
        }

        private fun updateStatusUI(status: String) {
            when (status) {
                "completed" -> {
                    tvStatus.text = "Completed"
                    tvStatus.backgroundTintList = ContextCompat.getColorStateList(context, R.color.green)
                }
                "in_progress" -> {
                    tvStatus.text = "In Progress"
                    tvStatus.backgroundTintList = ContextCompat.getColorStateList(context, R.color.accent_orange)
                }
                else -> {
                    tvStatus.text = "Incomplete"
                    tvStatus.backgroundTintList = ContextCompat.getColorStateList(context, R.color.red)
                }
            }
        }
        
        private fun toggleDocumentStatus(doc: SavedDocument) {
            val user = auth.currentUser
            if (user == null) {
                Toast.makeText(context, "User not logged in", Toast.LENGTH_SHORT).show()
                return
            }
            
            val newStatus = when (doc.status) {
                "incomplete" -> "in_progress"
                "in_progress" -> "completed"
                "completed" -> "incomplete"
                else -> "completed"
            }

            val successListener = {
                val position = adapterPosition
                if (position != RecyclerView.NO_POSITION) {
                    items[position] = doc.copy(status = newStatus)
                    notifyItemChanged(position)
                    Toast.makeText(context, "Document status updated", Toast.LENGTH_SHORT).show()
                }
            }
            
            val failureListener = { e: Exception ->
                Toast.makeText(context, "Failed to update status: ${e.message}", Toast.LENGTH_SHORT).show()
            }

            if (isGroupView) {
                firestore.collection("users").document(user.uid).get()
                    .addOnSuccessListener { snapshot ->
                        val groupId = snapshot.getString("currentGroupId")
                        if (!groupId.isNullOrEmpty()) {
                            firestore.collection("groups").document(groupId)
                                .collection("documents").document(doc.id)
                                .update("status", newStatus)
                                .addOnSuccessListener { successListener() }
                                .addOnFailureListener(failureListener)
                        } else {
                            Toast.makeText(context, "Group context lost. Cannot update.", Toast.LENGTH_SHORT).show()
                        }
                    }
                    .addOnFailureListener(failureListener)
            } else {
                firestore.collection("users").document(user.uid)
                    .collection("documents").document(doc.id)
                    .update("status", newStatus)
                    .addOnSuccessListener { successListener() }
                    .addOnFailureListener(failureListener)
            }
        }

        private fun showTextDialog(doc: SavedDocument) {
            AlertDialog.Builder(context)
                .setTitle(doc.title.ifBlank { "Untitled Document" })
                .setMessage(doc.content.ifBlank { "No content available" })
                .setPositiveButton(android.R.string.ok, null)
                .show()
        }
        
        private fun showDeleteConfirmation(doc: SavedDocument) {
            AlertDialog.Builder(context)
                .setTitle("Delete Document")
                .setMessage("Are you sure you want to delete this document?")
                .setPositiveButton("Delete") { _, _ ->
                    deleteDocument(doc)
                }
                .setNegativeButton("Cancel", null)
                .show()
        }
        
        private fun deleteDocument(doc: SavedDocument) {
            val user = auth.currentUser
            if (user == null) {
                Toast.makeText(context, "User not logged in", Toast.LENGTH_SHORT).show()
                return
            }
            
            // Delete local file if it exists
            if (!doc.filePath.isNullOrBlank()) {
                try {
                    val file = File(doc.filePath)
                    if (file.exists()) {
                        file.delete()
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
            
            val successListener = {
                val position = adapterPosition
                if (position != RecyclerView.NO_POSITION) {
                    items.removeAt(position)
                    notifyItemRemoved(position)
                    Toast.makeText(context, "Document deleted", Toast.LENGTH_SHORT).show()
                }
            }

            val failureListener = { e: Exception ->
                Toast.makeText(context, "Failed to delete document: ${e.message}", Toast.LENGTH_SHORT).show()
            }

            if (isGroupView) {
                firestore.collection("users").document(user.uid).get()
                    .addOnSuccessListener { snapshot ->
                        val groupId = snapshot.getString("currentGroupId")
                        if (!groupId.isNullOrEmpty()) {
                            firestore.collection("groups").document(groupId)
                                .collection("documents").document(doc.id)
                                .delete()
                                .addOnSuccessListener { successListener() }
                                .addOnFailureListener(failureListener)
                        } else {
                            Toast.makeText(context, "Group context lost.", Toast.LENGTH_SHORT).show()
                        }
                    }
                    .addOnFailureListener(failureListener)
            } else {
                firestore.collection("users").document(user.uid)
                    .collection("documents").document(doc.id)
                    .delete()
                    .addOnSuccessListener { successListener() }
                    .addOnFailureListener(failureListener)
            }
        }
        
        private fun exportDocument(doc: SavedDocument) {
            when {
                // If it has a cloud URL, offer to share the URL or download
                !doc.downloadUrl.isNullOrBlank() -> {
                    AlertDialog.Builder(context)
                        .setTitle("Export Options")
                        .setItems(arrayOf("Share Cloud Link", "Download & Open")) { _, which ->
                            when (which) {
                                0 -> shareCloudLink(doc)
                                1 -> downloadAndOpen(doc)
                            }
                        }
                        .show()
                }
                // Local PDF
                doc.type == "pdf" && !doc.filePath.isNullOrBlank() -> {
                    openFileWithIntent(File(doc.filePath), "pdf")
                }
                // Text note → export as txt
                else -> {
                    exportTextNote(doc)
                }
            }
        }

        private fun shareCloudLink(doc: SavedDocument) {
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_SUBJECT, doc.title)
                putExtra(Intent.EXTRA_TEXT, "📄 ${doc.title}\n\n${doc.downloadUrl}")
            }
            context.startActivity(Intent.createChooser(intent, "Share document link"))
        }

        private fun exportTextNote(doc: SavedDocument) {
            try {
                val fileName = "${doc.title.replace(" ", "_")}_${System.currentTimeMillis()}.txt"
                val file = File(context.getExternalFilesDir(null), fileName)
                file.writeText(doc.content)
                
                val fileUri = FileProvider.getUriForFile(
                    context,
                    "${context.packageName}.provider",
                    file
                )
                
                val intent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_STREAM, fileUri)
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                
                val chooser = Intent.createChooser(intent, "Export Note to")
                
                if (intent.resolveActivity(context.packageManager) != null) {
                    context.startActivity(chooser)
                } else {
                    try {
                        val downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
                        val exportFile = File(downloadsDir, fileName)
                        file.copyTo(exportFile, overwrite = true)
                        Toast.makeText(context, "Note exported to Downloads folder: $fileName", Toast.LENGTH_LONG).show()
                    } catch (e: Exception) {
                        Toast.makeText(context, "Unable to export note.", Toast.LENGTH_LONG).show()
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
                Toast.makeText(context, "Unable to export note: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }
}