package com.example.thesissense

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase

class LoginActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        auth = FirebaseAuth.getInstance()

        val inputEmail = findViewById<EditText>(R.id.inputEmail)
        val inputPassword = findViewById<EditText>(R.id.inputPassword)
        val btnLogin = findViewById<Button>(R.id.btnLogin)
        val goToSignUp = findViewById<TextView>(R.id.goToSignUp)
        
        // Auto-fill email if coming from signup
        val registeredEmail = intent.getStringExtra("registered_email")
        if (!registeredEmail.isNullOrEmpty()) {
            inputEmail.setText(registeredEmail)
            inputPassword.requestFocus()
        }

        btnLogin.setOnClickListener {
            val email = inputEmail.text.toString().trim()
            val password = inputPassword.text.toString().trim()

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Please enter all fields", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Show loading dialog
            val loadingDialog = com.example.thesissense.utils.LoadingDialog(this)
            loadingDialog.show("Signing in...")

            // 🔐 Firebase login
            auth.signInWithEmailAndPassword(email, password)
                .addOnSuccessListener {
                    val currentUser = auth.currentUser

                    if (currentUser != null) {
                        val userEmail = currentUser.email ?: email
                        val userUID = currentUser.uid
                        val displayName = currentUser.displayName
                        val photoUrl = currentUser.photoUrl?.toString()

                        // Save/Update user profile in Firebase Database
                        val userMap = hashMapOf<String, Any>(
                            "email" to userEmail
                        )
                        
                        // Add name if available from Gmail
                        if (!displayName.isNullOrEmpty()) {
                            userMap["name"] = displayName
                        }
                        
                        // Add profile image if available from Gmail
                        if (!photoUrl.isNullOrEmpty()) {
                            userMap["profileImage"] = photoUrl
                        }
                        
                        // Store user data in Firestore
                        val db = com.google.firebase.firestore.FirebaseFirestore.getInstance()
                        db.collection("users").document(userUID)
                            .set(userMap, com.google.firebase.firestore.SetOptions.merge())

                        // Update loading message
                        loadingDialog.dismiss()
                        val splashDialog = com.example.thesissense.utils.LoadingDialog(this)
                        splashDialog.show("Welcome back!")

                        // ⭐ PASS USER EMAIL + UID + NAME TO MAIN MENU
                        val intent = Intent(this, MainMenuActivity::class.java).apply {
                            putExtra("user_email", userEmail)
                            putExtra("user_uid", userUID)
                            putExtra("user_name", displayName ?: "User")
                        }

                        // Delay for splash effect
                        android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                            splashDialog.dismiss()
                            startActivity(intent)
                            finish()
                        }, 1200) // 1.2s splash
                    } else {
                        loadingDialog.dismiss()
                        Toast.makeText(this, "User data error.", Toast.LENGTH_SHORT).show()
                    }
                }
                .addOnFailureListener { e ->
                    loadingDialog.dismiss()
                    Toast.makeText(this, "Login failed: ${e.message}", Toast.LENGTH_LONG).show()
                }
        }

        goToSignUp.setOnClickListener {
            startActivity(Intent(this, SignUpActivity::class.java))
        }
    }
}
