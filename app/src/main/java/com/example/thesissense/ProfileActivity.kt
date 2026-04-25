package com.example.thesissense

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.core.content.ContextCompat
import androidx.core.content.ContextCompat.getColor
import com.bumptech.glide.Glide
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.EventListener
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

class ProfileActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var dbRef: DatabaseReference
    private lateinit var firestore: FirebaseFirestore
    private lateinit var storage: FirebaseStorage

    private lateinit var imgProfile: ImageView
    private lateinit var txtName: TextView
    private lateinit var txtEmail: TextView
    private lateinit var btnEdit: Button
    private lateinit var btnLogout: Button
    private lateinit var btnChangeAvatar: Button
    private lateinit var btnChangePassword: Button
    private lateinit var tvSavedCount: TextView
    private lateinit var tvLastSync: TextView
    
    private var currentProfileImageUrl: String? = null
    private var profileImageListener: ListenerRegistration? = null
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profile)

        // Setup toolbar
        val toolbar = findViewById<Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.setDisplayShowHomeEnabled(true)

        auth = FirebaseAuth.getInstance()
        dbRef = FirebaseDatabase.getInstance().reference
        firestore = FirebaseFirestore.getInstance()
        storage = FirebaseStorage.getInstance()

        imgProfile = findViewById(R.id.profile_image)
        txtName = findViewById(R.id.profile_name)
        txtEmail = findViewById(R.id.profile_email)
        btnEdit = findViewById(R.id.btn_edit_profile)
        btnLogout = findViewById(R.id.btn_logout)
        btnChangeAvatar = findViewById(R.id.btn_change_avatar)
        btnChangePassword = findViewById(R.id.btn_change_password)
        tvSavedCount = findViewById(R.id.tvProfileSavedCount)
        tvLastSync = findViewById(R.id.tvProfileLastSync)

        loadUserData()
        loadDocumentStats()
        
        // Listen for profile image changes
        listenForProfileImageChanges()
        
        // Click on profile image to change avatar
        imgProfile.setOnClickListener {
            showAvatarSelectionDialog()
        }

        // Click on edit icon overlay to change avatar
        findViewById<ImageView?>(R.id.btn_edit_avatar_icon)?.setOnClickListener {
            showAvatarSelectionDialog()
        }

        // Long click to remove profile photo
        imgProfile.setOnLongClickListener {
            showRemovePhotoDialog()
            true
        }

        btnChangeAvatar.setOnClickListener {
            showAvatarSelectionDialog()
        }

        // Change Password button
        btnChangePassword.setOnClickListener {
            showReauthenticationDialog()
        }

        // Edit Profile Details button → shows name edit dialog
        btnEdit.setOnClickListener {
            showEditNameDialog()
        }

        btnLogout.setOnClickListener {
            signOut()
        }
    }
    
    private fun showEditNameDialog() {
        val user = auth.currentUser ?: return
        
        val inputLayout = com.google.android.material.textfield.TextInputLayout(this).apply {
            setPadding(48, 16, 48, 0)
            hint = "Display Name"
            boxBackgroundMode = com.google.android.material.textfield.TextInputLayout.BOX_BACKGROUND_OUTLINE
            setBoxCornerRadii(12f, 12f, 12f, 12f)
        }
        
        val input = com.google.android.material.textfield.TextInputEditText(this).apply {
            setText(txtName.text)
            setSelection(text?.length ?: 0)
        }
        inputLayout.addView(input)
        
        AlertDialog.Builder(this)
            .setTitle("Edit Profile")
            .setMessage("Update your display name below:")
            .setView(inputLayout)
            .setPositiveButton("Save") { _, _ ->
                val newName = input.text?.toString()?.trim()
                if (!newName.isNullOrEmpty()) {
                    // Save to Firestore
                    firestore.collection("users").document(user.uid)
                        .set(mapOf("name" to newName), com.google.firebase.firestore.SetOptions.merge())
                        .addOnSuccessListener {
                            txtName.text = newName
                            Toast.makeText(this, "Name updated!", Toast.LENGTH_SHORT).show()
                        }
                        .addOnFailureListener {
                            Toast.makeText(this, "Failed to update name", Toast.LENGTH_SHORT).show()
                        }
                } else {
                    Toast.makeText(this, "Name cannot be empty", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
    
    override fun onDestroy() {
        super.onDestroy()
        // Remove the profile image listener to prevent memory leaks
        profileImageListener?.remove()
    }
    
    private fun listenForProfileImageChanges() {
        val user = auth.currentUser ?: return
        val uid = user.uid
        
        profileImageListener = firestore.collection("users").document(uid)
            .addSnapshotListener(object : EventListener<DocumentSnapshot> {
                override fun onEvent(snapshot: DocumentSnapshot?, error: FirebaseFirestoreException?) {
                    if (error != null) {
                        return
                    }
                    
                    if (snapshot != null && snapshot.exists()) {
                        val profileImageUrl = snapshot.getString("profileImage")
                        
                        if (profileImageUrl != currentProfileImageUrl) {
                            currentProfileImageUrl = profileImageUrl
                            
                            if (!profileImageUrl.isNullOrEmpty()) {
                                if (profileImageUrl.startsWith("avatar")) {
                                    // Avatar-based image
                                    loadAvatar(profileImageUrl, imgProfile)
                                } else if (profileImageUrl.startsWith("http")) {
                                    // URL-based image
                                    Glide.with(this@ProfileActivity)
                                        .load(profileImageUrl)
                                        .placeholder(R.drawable.ic_person)
                                        .error(R.drawable.ic_person)
                                        .circleCrop()
                                        .into(imgProfile)
                                } else {
                                    // Unknown format - show default
                                    imgProfile.setImageResource(R.drawable.ic_person)
                                }
                            } else {
                                // No profile image - show default
                                imgProfile.setImageResource(R.drawable.ic_person)
                            }
                        }
                    }
                }
            })
    }
    
    private fun loadUserData() {
        val user = auth.currentUser
        if (user == null) {
            Toast.makeText(this, "Not logged in", Toast.LENGTH_SHORT).show()
            return
        }

        val uid = user.uid

        // Load EMAIL directly from FirebaseAuth
        txtEmail.text = user.email
        
        // Try to get display name from Gmail first
        val gmailDisplayName = user.displayName
        val gmailPhotoUrl = user.photoUrl?.toString()

        // Load NAME + PROFILE PIC from Firestore
        firestore.collection("users").document(uid).get()
            .addOnSuccessListener { snapshot ->
                if (snapshot.exists()) {
                    val name = snapshot.getString("name")
                    val profileUrl = snapshot.getString("profileImage")

                    // Use database name or fall back to Gmail display name
                    txtName.text = name ?: gmailDisplayName ?: "User"

                    // Load profile image (prioritize database, then Gmail)
                    val finalProfileUrl = profileUrl?.takeIf { it.isNotEmpty() } ?: gmailPhotoUrl
                    currentProfileImageUrl = finalProfileUrl
                    if (!finalProfileUrl.isNullOrEmpty()) {
                        if (finalProfileUrl.startsWith("avatar")) {
                            // Avatar-based image
                            loadAvatar(finalProfileUrl, imgProfile)
                        } else if (finalProfileUrl.startsWith("http")) {
                            // URL-based image (Gmail or old storage)
                            Glide.with(this@ProfileActivity)
                                .load(finalProfileUrl)
                                .placeholder(R.drawable.ic_person)
                                .error(R.drawable.ic_person)
                                .circleCrop()
                                .into(imgProfile)
                        } else {
                            // Unknown format - show default
                            imgProfile.setImageResource(R.drawable.ic_person)
                        }
                    } else {
                        imgProfile.setImageResource(R.drawable.ic_person)
                    }
                } else {
                    // No database entry, use Gmail info
                    txtName.text = gmailDisplayName ?: "User"
                    currentProfileImageUrl = gmailPhotoUrl
                    if (!gmailPhotoUrl.isNullOrEmpty()) {
                        if (gmailPhotoUrl.startsWith("avatar")) {
                            // Avatar-based image
                            loadAvatar(gmailPhotoUrl, imgProfile)
                        } else if (gmailPhotoUrl.startsWith("http")) {
                            // URL-based image (Gmail or old storage)
                            Glide.with(this@ProfileActivity)
                                .load(gmailPhotoUrl)
                                .placeholder(R.drawable.ic_person)
                                .error(R.drawable.ic_person)
                                .circleCrop()
                                .into(imgProfile)
                        } else {
                            // Unknown format - show default
                            imgProfile.setImageResource(R.drawable.ic_person)
                        }
                    } else {
                        imgProfile.setImageResource(R.drawable.ic_person)
                    }
                }
            }
            .addOnFailureListener {
                Toast.makeText(
                    this@ProfileActivity,
                    "Failed to load profile",
                    Toast.LENGTH_SHORT
                ).show()
            }
    }

    private fun loadDocumentStats() {
        val user = auth.currentUser ?: return
        firestore.collection("users")
            .document(user.uid)
            .collection("documents")
            .get()
            .addOnSuccessListener { snapshot ->
                val count = snapshot.size()
                tvSavedCount.text = count.toString()

                // Handle both Timestamp and Long types for timestamp field
                val lastTimestamp = snapshot.documents
                    .mapNotNull { doc ->
                        try {
                            doc.getTimestamp("timestamp")?.toDate()
                        } catch (e: Exception) {
                            // If it's not a Timestamp, try getting it as Long
                            try {
                                val timestamp = doc.getLong("timestamp")
                                timestamp?.let { Date(it) }
                            } catch (e2: Exception) {
                                null
                            }
                        }
                    }
                    .maxByOrNull { it.time }

                if (lastTimestamp != null) {
                    val formatter = SimpleDateFormat("MMM dd, yyyy • hh:mm a", Locale.getDefault())
                    tvLastSync.text = formatter.format(lastTimestamp)
                } else {
                    tvLastSync.text = "Awaiting first sync"
                }
            }
            .addOnFailureListener {
                tvLastSync.text = "Sync unavailable"
            }
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
    
    private fun showImagePickerDialog() {
        showAvatarSelectionDialog()
    }
    
    private fun removeProfilePhoto() {
        val user = auth.currentUser ?: return
        
        // Update database to empty string
        firestore.collection("users").document(user.uid)
            .set(mapOf("profileImage" to ""), com.google.firebase.firestore.SetOptions.merge())
            .addOnSuccessListener {
                Toast.makeText(this, "Profile photo removed", Toast.LENGTH_SHORT).show()
                imgProfile.setImageResource(R.drawable.ic_person)
                currentProfileImageUrl = null
            }
            .addOnFailureListener {
                Toast.makeText(this, "Failed to remove photo", Toast.LENGTH_SHORT).show()
            }
    }
    
    private fun showRemovePhotoDialog() {
        AlertDialog.Builder(this)
            .setTitle("Remove Profile Photo")
            .setMessage("Do you want to remove your profile photo?")
            .setPositiveButton("Remove") { _, _ ->
                removeProfilePhoto()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
    
    private fun showAvatarSelectionDialog() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_choose_avatar, null)
        val dialog = AlertDialog.Builder(this)
            .setView(dialogView)
            .create()
        
        val avatarData = listOf(
            Pair(dialogView.findViewById<ImageView>(R.id.avatar1), "avatar1"),
            Pair(dialogView.findViewById<ImageView>(R.id.avatar2), "avatar2"),
            Pair(dialogView.findViewById<ImageView>(R.id.avatar3), "avatar3"),
            Pair(dialogView.findViewById<ImageView>(R.id.avatar4), "avatar4"),
            Pair(dialogView.findViewById<ImageView>(R.id.avatar5), "avatar5"),
            Pair(dialogView.findViewById<ImageView>(R.id.avatar6), "avatar6"),
            Pair(dialogView.findViewById<ImageView>(R.id.avatar7), "avatar7"),
            Pair(dialogView.findViewById<ImageView>(R.id.avatar8), "avatar8"),
            Pair(dialogView.findViewById<ImageView>(R.id.avatar9), "avatar9"),
            Pair(dialogView.findViewById<ImageView>(R.id.avatar10), "avatar10"),
            Pair(dialogView.findViewById<ImageView>(R.id.avatar11), "avatar11"),
            Pair(dialogView.findViewById<ImageView>(R.id.avatar12), "avatar12")
        )
        
        avatarData.forEach { (imageView, avatarId) ->
            imageView.setOnClickListener {
                imageView.alpha = 0.5f
                saveAvatar(avatarId)
                imageView.postDelayed({ dialog.dismiss() }, 150)
            }
        }
        
        dialogView.findViewById<Button>(R.id.btnCancelAvatar).setOnClickListener {
            dialog.dismiss()
        }
        
        dialog.show()
    }
    
    private fun saveAvatar(avatarId: String) {
        val user = auth.currentUser ?: return
        
        firestore.collection("users").document(user.uid)
            .set(mapOf("profileImage" to avatarId), com.google.firebase.firestore.SetOptions.merge())
            .addOnSuccessListener {
                Toast.makeText(this, "Avatar updated!", Toast.LENGTH_SHORT).show()
                loadAvatar(avatarId, imgProfile)
                currentProfileImageUrl = avatarId
            }
            .addOnFailureListener {
                Toast.makeText(this, "Failed to update avatar: ${it.message}", Toast.LENGTH_SHORT).show()
            }
    }

    private fun showReauthenticationDialog() {
        val user = auth.currentUser ?: return
        val email = user.email ?: return

        val container = android.widget.LinearLayout(this).apply {
            orientation = android.widget.LinearLayout.VERTICAL
            setPadding(48, 32, 48, 0)
        }

        val inputLayout = com.google.android.material.textfield.TextInputLayout(this).apply {
            hint = "Current Password"
            endIconMode = com.google.android.material.textfield.TextInputLayout.END_ICON_PASSWORD_TOGGLE
            boxBackgroundMode = com.google.android.material.textfield.TextInputLayout.BOX_BACKGROUND_OUTLINE
            setBoxCornerRadii(12f, 12f, 12f, 12f)
        }
        
        val input = com.google.android.material.textfield.TextInputEditText(this).apply {
            inputType = android.text.InputType.TYPE_CLASS_TEXT or android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD
        }
        inputLayout.addView(input)
        container.addView(inputLayout)
        
        AlertDialog.Builder(this)
            .setTitle("Verify Identity")
            .setMessage("Please enter your current password to continue:")
            .setView(container)
            .setPositiveButton("Next") { dialog, _ ->
                val password = input.text?.toString()
                if (!password.isNullOrEmpty()) {
                    val credential = com.google.firebase.auth.EmailAuthProvider.getCredential(email, password)
                    user.reauthenticate(credential)
                        .addOnSuccessListener {
                            showNewPasswordDialog()
                        }
                        .addOnFailureListener {
                            Toast.makeText(this, "Incorrect password. Try again.", Toast.LENGTH_SHORT).show()
                        }
                } else {
                    Toast.makeText(this, "Password cannot be empty", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showNewPasswordDialog() {
        val user = auth.currentUser ?: return

        val container = android.widget.LinearLayout(this).apply {
            orientation = android.widget.LinearLayout.VERTICAL
            setPadding(48, 32, 48, 0)
        }

        val passInputLayout = com.google.android.material.textfield.TextInputLayout(this).apply {
            hint = "New Password"
            layoutParams = android.widget.LinearLayout.LayoutParams(
                android.widget.LinearLayout.LayoutParams.MATCH_PARENT,
                android.widget.LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = 32 }
            endIconMode = com.google.android.material.textfield.TextInputLayout.END_ICON_PASSWORD_TOGGLE
            boxBackgroundMode = com.google.android.material.textfield.TextInputLayout.BOX_BACKGROUND_OUTLINE
            setBoxCornerRadii(12f, 12f, 12f, 12f)
        }
        val passInput = com.google.android.material.textfield.TextInputEditText(this).apply {
            inputType = android.text.InputType.TYPE_CLASS_TEXT or android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD
        }
        passInputLayout.addView(passInput)

        val confirmInputLayout = com.google.android.material.textfield.TextInputLayout(this).apply {
            hint = "Confirm New Password"
            layoutParams = android.widget.LinearLayout.LayoutParams(
                android.widget.LinearLayout.LayoutParams.MATCH_PARENT,
                android.widget.LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = 24 }
            endIconMode = com.google.android.material.textfield.TextInputLayout.END_ICON_PASSWORD_TOGGLE
            boxBackgroundMode = com.google.android.material.textfield.TextInputLayout.BOX_BACKGROUND_OUTLINE
            setBoxCornerRadii(12f, 12f, 12f, 12f)
        }
        val confirmInput = com.google.android.material.textfield.TextInputEditText(this).apply {
            inputType = android.text.InputType.TYPE_CLASS_TEXT or android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD
        }
        confirmInputLayout.addView(confirmInput)

        container.addView(passInputLayout)
        container.addView(confirmInputLayout)

        AlertDialog.Builder(this)
            .setTitle("Change Password")
            .setMessage("Enter your new password below:")
            .setView(container)
            .setPositiveButton("Update") { _, _ ->
                val newPass = passInput.text?.toString()
                val confirmPass = confirmInput.text?.toString()

                if (newPass.isNullOrEmpty() || newPass.length < 6) {
                    Toast.makeText(this, "Password must be at least 6 characters", Toast.LENGTH_SHORT).show()
                } else if (newPass != confirmPass) {
                    Toast.makeText(this, "Passwords do not match", Toast.LENGTH_SHORT).show()
                } else {
                    user.updatePassword(newPass)
                        .addOnSuccessListener {
                            Toast.makeText(this, "Password updated successfully!", Toast.LENGTH_SHORT).show()
                        }
                        .addOnFailureListener {
                            Toast.makeText(this, "Failed to update password: ${it.message}", Toast.LENGTH_SHORT).show()
                        }
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun loadAvatar(avatarId: String, imageView: ImageView) {
        imageView.clearColorFilter()
        
        val avatarDrawable = when (avatarId) {
            "avatar1" -> R.drawable.avatar_1
            "avatar2" -> R.drawable.avatar_2
            "avatar3" -> R.drawable.avatar_3
            "avatar4" -> R.drawable.avatar_4
            "avatar5" -> R.drawable.avatar_5
            "avatar6" -> R.drawable.avatar_6
            "avatar7" -> R.drawable.avatar_7
            "avatar8" -> R.drawable.avatar_8
            "avatar9" -> R.drawable.avatar_9
            "avatar10" -> R.drawable.avatar_10
            "avatar11" -> R.drawable.avatar_11
            "avatar12" -> R.drawable.avatar_12
            else -> R.drawable.ic_person
        }
        
        imageView.setImageResource(avatarDrawable)
    }
    
    private fun signOut() {
        AlertDialog.Builder(this)
            .setTitle("Log Out")
            .setMessage("Are you sure you want to log out?")
            .setPositiveButton("Log Out") { _, _ ->
                auth.signOut()
                val intent = Intent(this, LoginActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
                finish()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
}