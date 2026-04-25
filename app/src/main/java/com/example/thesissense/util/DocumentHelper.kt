package com.example.thesissense.util

import android.content.Context
import android.net.Uri
import android.os.Environment
import android.widget.Toast
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import okhttp3.*
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.asRequestBody
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream
import kotlin.coroutines.resume

/**
 * Centralized helper for saving documents to Firestore and uploading
 * files to Cloudinary. Replaces the duplicated save blocks across
 * 6+ tool activities.
 */
object DocumentHelper {

    private const val CLOUD_NAME = "dsjla1jro"
    private const val UPLOAD_PRESET = "iqora_docs"
    private const val UPLOAD_URL = "https://api.cloudinary.com/v1_1/$CLOUD_NAME/raw/upload"

    private val firestore = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()
    private val client = OkHttpClient()

    // ========================================================================
    // 1) Save text document to Firestore (used by tool activities)
    // ========================================================================
    fun saveTextDocument(
        context: Context,
        title: String,
        content: String,
        type: String = "text",
        onSuccess: (() -> Unit)? = null
    ) {
        val user = auth.currentUser
        if (user == null) {
            Toast.makeText(context, "Please login to save documents", Toast.LENGTH_SHORT).show()
            return
        }

        val documentRef = firestore.collection("users")
            .document(user.uid)
            .collection("documents")
            .document()

        val data = hashMapOf<String, Any>(
            "id" to documentRef.id,
            "title" to title,
            "content" to content,
            "type" to type,
            "timestamp" to FieldValue.serverTimestamp(),
            "status" to "incomplete"
        )

        documentRef.set(data)
            .addOnSuccessListener {
                Toast.makeText(context, "Document saved", Toast.LENGTH_SHORT).show()
                onSuccess?.invoke()
                shareWithGroup(user.uid, data)
            }
            .addOnFailureListener {
                Toast.makeText(context, "Failed to save: ${it.message}", Toast.LENGTH_SHORT).show()
            }
    }

    // ========================================================================
    // 2) Upload a local file to Cloudinary, save metadata to Firestore
    // ========================================================================
    suspend fun uploadFileToCloud(
        context: Context,
        localFile: File,
        title: String,
        fileType: String = "pdf"
    ): String? = withContext(Dispatchers.IO) {
        val user = auth.currentUser ?: run {
            withContext(Dispatchers.Main) {
                Toast.makeText(context, "Please login to upload", Toast.LENGTH_SHORT).show()
            }
            return@withContext null
        }

        try {
            // Build multipart upload request to Cloudinary
            val requestBody = MultipartBody.Builder()
                .setType(MultipartBody.FORM)
                .addFormDataPart("file", localFile.name, localFile.asRequestBody("application/octet-stream".toMediaType()))
                .addFormDataPart("upload_preset", UPLOAD_PRESET)
                .addFormDataPart("folder", "iqora_documents/${user.uid}")
                .addFormDataPart("resource_type", "raw")
                .build()

            val request = Request.Builder()
                .url(UPLOAD_URL)
                .post(requestBody)
                .build()

            val response = client.newCall(request).execute()
            val responseBody = response.body?.string()

            if (response.isSuccessful && responseBody != null) {
                val json = JSONObject(responseBody)
                val downloadUrl = json.getString("secure_url")

                // Save metadata to Firestore
                val documentRef = firestore.collection("users")
                    .document(user.uid)
                    .collection("documents")
                    .document()

                val data = hashMapOf<String, Any>(
                    "id" to documentRef.id,
                    "title" to title,
                    "content" to "Uploaded $fileType: $title",
                    "type" to fileType,
                    "filePath" to localFile.absolutePath,
                    "downloadUrl" to downloadUrl,
                    "timestamp" to FieldValue.serverTimestamp(),
                    "status" to "incomplete"
                )

                // Use suspendCancellableCoroutine for the Firestore call
                suspendCancellableCoroutine { cont ->
                    documentRef.set(data)
                        .addOnSuccessListener {
                            shareWithGroup(user.uid, data)
                            cont.resume(Unit)
                        }
                        .addOnFailureListener {
                            cont.resume(Unit)
                        }
                }

                withContext(Dispatchers.Main) {
                    Toast.makeText(context, "Uploaded to cloud successfully", Toast.LENGTH_SHORT).show()
                }

                return@withContext downloadUrl

            } else {
                val errorMsg = responseBody ?: "Unknown error"
                withContext(Dispatchers.Main) {
                    Toast.makeText(context, "Upload failed: $errorMsg", Toast.LENGTH_LONG).show()
                }
                return@withContext null
            }
        } catch (e: Exception) {
            e.printStackTrace()
            withContext(Dispatchers.Main) {
                Toast.makeText(context, "Upload error: ${e.message}", Toast.LENGTH_LONG).show()
            }
            return@withContext null
        }
    }

    // ========================================================================
    // 3) Upload from a content Uri (for DOC/DOCX picked by user)
    // ========================================================================
    suspend fun uploadFromUri(
        context: Context,
        uri: Uri,
        displayName: String,
        fileType: String = "doc"
    ): String? = withContext(Dispatchers.IO) {
        try {
            // Copy the content Uri to a temp file
            val inputStream: InputStream = context.contentResolver.openInputStream(uri)
                ?: return@withContext null

            val tempFile = File(context.cacheDir, displayName)
            FileOutputStream(tempFile).use { output ->
                inputStream.copyTo(output)
            }
            inputStream.close()

            // Upload the temp file
            val result = uploadFileToCloud(context, tempFile, displayName, fileType)

            // Clean up temp
            tempFile.delete()

            return@withContext result
        } catch (e: Exception) {
            e.printStackTrace()
            withContext(Dispatchers.Main) {
                Toast.makeText(context, "Error reading file: ${e.message}", Toast.LENGTH_LONG).show()
            }
            return@withContext null
        }
    }

    // ========================================================================
    // 4) Download a cloud file to local cache for viewing
    // ========================================================================
    suspend fun downloadToLocal(
        context: Context,
        downloadUrl: String,
        filename: String
    ): File? = withContext(Dispatchers.IO) {
        try {
            val request = Request.Builder().url(downloadUrl).build()
            val response = client.newCall(request).execute()

            if (response.isSuccessful) {
                val cacheDir = File(context.cacheDir, "iqora_downloads")
                if (!cacheDir.exists()) cacheDir.mkdirs()

                val localFile = File(cacheDir, filename)
                FileOutputStream(localFile).use { output ->
                    response.body?.byteStream()?.copyTo(output)
                }
                return@withContext localFile
            } else {
                withContext(Dispatchers.Main) {
                    Toast.makeText(context, "Download failed", Toast.LENGTH_SHORT).show()
                }
                return@withContext null
            }
        } catch (e: Exception) {
            e.printStackTrace()
            withContext(Dispatchers.Main) {
                Toast.makeText(context, "Download error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
            return@withContext null
        }
    }

    // ========================================================================
    // Private: share document with user's group if they belong to one
    // ========================================================================
    private fun shareWithGroup(userId: String, data: HashMap<String, Any>) {
        firestore.collection("users").document(userId).get()
            .addOnSuccessListener { snapshot ->
                val groupId = snapshot.getString("currentGroupId")
                if (!groupId.isNullOrEmpty()) {
                    firestore.collection("groups").document(groupId)
                        .collection("documents").document(data["id"].toString())
                        .set(data)
                }
            }
    }
}
