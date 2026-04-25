package com.example.thesissense

import android.net.Uri
import android.os.Bundle
import android.os.Environment
import android.provider.OpenableColumns
import android.view.View
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.thesissense.adapter.SavedDocumentsAdapter
import com.example.thesissense.model.SavedDocument
import com.example.thesissense.util.DocumentHelper
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch
import java.io.File

class SavedDocumentsActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var emptyView: TextView
    private lateinit var progressBar: ProgressBar
    private lateinit var adapter: SavedDocumentsAdapter
    private lateinit var fabUpload: FloatingActionButton

    private lateinit var btnTabPersonal: TextView
    private lateinit var btnTabGroup: TextView
    private var isGroupTabSelected = false
    private var currentUserGroupId: String? = null

    private val firestore = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    // File picker launcher for DOC/DOCX/PDF upload
    private val filePickerLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let { handleFileSelected(it) }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_saved_documents)

        // Setup toolbar
        val toolbar = findViewById<Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.setDisplayShowHomeEnabled(true)

        recyclerView = findViewById(R.id.rvSavedDocs)
        emptyView = findViewById(R.id.tvEmptySaved)
        progressBar = findViewById(R.id.progressSaved)
        btnTabPersonal = findViewById(R.id.btnTabPersonal)
        btnTabGroup = findViewById(R.id.btnTabGroup)
        fabUpload = findViewById(R.id.fabUploadDoc)

        recyclerView.layoutManager = LinearLayoutManager(this)
        adapter = SavedDocumentsAdapter(this, mutableListOf(), isGroupView = false)
        recyclerView.adapter = adapter

        setupTabs()
        fetchUserGroup()

        // FAB click → open file picker for PDF/DOC/DOCX
        fabUpload.setOnClickListener {
            filePickerLauncher.launch("*/*")
        }
    }

    private fun handleFileSelected(uri: Uri) {
        val displayName = getFileName(uri) ?: "Uploaded_Document"
        val mimeType = contentResolver.getType(uri) ?: ""

        // Validate file type
        val isValid = mimeType.contains("pdf") ||
                mimeType.contains("msword") ||
                mimeType.contains("wordprocessingml") ||
                displayName.endsWith(".pdf", true) ||
                displayName.endsWith(".doc", true) ||
                displayName.endsWith(".docx", true)

        if (!isValid) {
            Toast.makeText(this, "Please select a PDF or DOC/DOCX file", Toast.LENGTH_SHORT).show()
            return
        }

        val fileType = when {
            mimeType.contains("pdf") || displayName.endsWith(".pdf", true) -> "pdf"
            else -> "doc"
        }

        // Show uploading state
        fabUpload.isEnabled = false
        Toast.makeText(this, "Uploading $displayName...", Toast.LENGTH_SHORT).show()

        lifecycleScope.launch {
            val downloadUrl = DocumentHelper.uploadFromUri(
                context = this@SavedDocumentsActivity,
                uri = uri,
                displayName = displayName,
                fileType = fileType
            )

            fabUpload.isEnabled = true

            if (downloadUrl != null) {
                // Reload documents to show the new upload
                loadDocuments()
            }
        }
    }

    private fun getFileName(uri: Uri): String? {
        var name: String? = null
        val cursor = contentResolver.query(uri, null, null, null, null)
        cursor?.use {
            if (it.moveToFirst()) {
                val idx = it.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (idx >= 0) name = it.getString(idx)
            }
        }
        return name
    }

    private fun fetchUserGroup() {
        val user = auth.currentUser ?: return
        firestore.collection("users").document(user.uid).get()
            .addOnSuccessListener { snapshot ->
                currentUserGroupId = snapshot.getString("currentGroupId")
                if (currentUserGroupId.isNullOrEmpty()) {
                    currentUserGroupId = null
                }
            }
    }

    private fun setupTabs() {
        btnTabPersonal.setOnClickListener {
            if (isGroupTabSelected) {
                isGroupTabSelected = false
                updateTabUI()
                adapter.setGroupView(false)
                loadDocuments()
            }
        }

        btnTabGroup.setOnClickListener {
            if (!isGroupTabSelected) {
                isGroupTabSelected = true
                updateTabUI()
                adapter.setGroupView(true)
                loadDocuments()
            }
        }
    }

    private fun updateTabUI() {
        if (isGroupTabSelected) {
            btnTabGroup.background = ContextCompat.getDrawable(this, R.drawable.button_rounded)
            btnTabGroup.backgroundTintList = ContextCompat.getColorStateList(this, R.color.blue_primary)
            btnTabGroup.setTextColor(ContextCompat.getColor(this, android.R.color.white))

            btnTabPersonal.background = null
            btnTabPersonal.backgroundTintList = null
            btnTabPersonal.setTextColor(ContextCompat.getColor(this, R.color.text_secondary))
        } else {
            btnTabPersonal.background = ContextCompat.getDrawable(this, R.drawable.button_rounded)
            btnTabPersonal.backgroundTintList = ContextCompat.getColorStateList(this, R.color.blue_primary)
            btnTabPersonal.setTextColor(ContextCompat.getColor(this, android.R.color.white))

            btnTabGroup.background = null
            btnTabGroup.backgroundTintList = null
            btnTabGroup.setTextColor(ContextCompat.getColor(this, R.color.text_secondary))
        }
    }

    override fun onStart() {
        super.onStart()
        loadDocuments()
    }

    private fun loadDocuments() {
        val user = auth.currentUser
        if (user == null) {
            showEmptyState("Please login to see your saved documents.")
            return
        }

        progressBar.visibility = View.VISIBLE
        emptyView.visibility = View.GONE
        recyclerView.visibility = View.GONE

        if (isGroupTabSelected) {
            if (currentUserGroupId == null) {
                showEmptyState("You are not part of any group. Join or create a group to share documents.")
                progressBar.visibility = View.GONE
                return
            }
            loadGroupDocuments(currentUserGroupId!!)
        } else {
            loadPersonalDocuments(user.uid)
        }
    }

    private fun loadPersonalDocuments(userId: String) {
        firestore.collection("users")
            .document(userId)
            .collection("documents")
            .get()
            .addOnSuccessListener { snapshot ->
                processAndShowDocuments(snapshot.documents, emptyList())
            }
            .addOnFailureListener { e ->
                handleLoadFailure(e, emptyList())
            }
    }

    private fun loadGroupDocuments(groupId: String) {
        firestore.collection("groups")
            .document(groupId)
            .collection("documents")
            .get()
            .addOnSuccessListener { snapshot ->
                processAndShowDocuments(snapshot.documents, emptyList())
            }
            .addOnFailureListener { e ->
                handleLoadFailure(e, emptyList())
            }
    }

    private fun processAndShowDocuments(
        docs: List<com.google.firebase.firestore.DocumentSnapshot>,
        localDocs: List<SavedDocument>
    ) {
        val firestoreDocs = docs.map { doc ->
            val timestamp = try {
                doc.getTimestamp("timestamp")?.toDate()?.time ?: 0L
            } catch (e: Exception) {
                try {
                    doc.getLong("timestamp") ?: 0L
                } catch (e2: Exception) {
                    0L
                }
            }

            SavedDocument(
                id = doc.getString("id") ?: doc.id,
                title = doc.getString("title") ?: "Untitled Document",
                content = doc.getString("content") ?: "",
                type = doc.getString("type") ?: "text",
                filePath = doc.getString("filePath"),
                downloadUrl = doc.getString("downloadUrl"),
                timestamp = timestamp,
                status = doc.getString("status") ?: "incomplete"
            )
        }

        val combined = (localDocs + firestoreDocs)
            .distinctBy {
                when {
                    it.type == "pdf" && !it.filePath.isNullOrBlank() -> it.filePath
                    !it.downloadUrl.isNullOrBlank() -> it.downloadUrl
                    else -> it.id
                }
            }
            .sortedByDescending { it.timestamp }

        adapter.updateData(combined)
        
        progressBar.visibility = View.GONE
        if (combined.isEmpty()) {
            showEmptyState(if (isGroupTabSelected) "No shared documents in this group yet." else "No saved documents yet.")
        } else {
            recyclerView.visibility = View.VISIBLE
            emptyView.visibility = View.GONE
        }
    }

    private fun handleLoadFailure(e: Exception, localDocs: List<SavedDocument>) {
        progressBar.visibility = View.GONE
        if (localDocs.isNotEmpty()) {
            adapter.updateData(localDocs)
            recyclerView.visibility = View.VISIBLE
            emptyView.visibility = View.GONE
        } else {
            showEmptyState("Failed to load documents: ${e.message}")
        }
    }

    private fun showEmptyState(message: String) {
        emptyView.text = message
        emptyView.visibility = View.VISIBLE
        recyclerView.visibility = View.GONE
    }

    private fun loadLocalDocuments(): List<SavedDocument> {
        val baseDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
        val pdfDir = File(baseDir, "ThesisSense")
        if (!pdfDir.exists() || !pdfDir.isDirectory) return emptyList()

        val files = pdfDir.listFiles { file -> file.isFile && file.name.endsWith(".pdf", true) }
            ?: return emptyList()

        return files.map { file ->
            val cleanTitle = file.nameWithoutExtension
                .replace(Regex("_\\d+$"), "")
                .replace("_", " ")
                .trim()
                .let { if (it.isNotEmpty()) it else file.nameWithoutExtension }

            SavedDocument(
                id = file.name,
                title = cleanTitle,
                content = "",
                type = "pdf",
                filePath = file.absolutePath,
                timestamp = file.lastModified(),
                status = "incomplete"
            )
        }.sortedByDescending { it.timestamp }
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}
