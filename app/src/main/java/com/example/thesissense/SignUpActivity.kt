package com.example.thesissense

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.text.InputType
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth


class SignUpActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth

    private var showPass = false
    private var showConfirmPass = false

    @SuppressLint("MissingInflatedId")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_signup)

        auth = FirebaseAuth.getInstance()

        val etName = findViewById<EditText>(R.id.etName)
        val etEmail = findViewById<EditText>(R.id.etEmail)
        val etPassword = findViewById<EditText>(R.id.etPassword)
        val etConfirmPassword = findViewById<EditText>(R.id.etConfirmPassword)
        val eyePassword = findViewById<ImageView>(R.id.eyePassword)
        val eyeConfirmPassword = findViewById<ImageView>(R.id.eyeConfirmPassword)
        val btnRegister = findViewById<Button>(R.id.btnRegister)
        val btnGoToLogin = findViewById<Button>(R.id.btnGoToLogin)



        // SHOW / HIDE PASSWORD
        eyePassword.setOnClickListener {
            showPass = !showPass

            if (showPass) {
                etPassword.inputType = InputType.TYPE_CLASS_TEXT
                eyePassword.setImageResource(R.drawable.ic_eye_open)
            } else {
                etPassword.inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
                eyePassword.setImageResource(R.drawable.ic_eye_closed)
            }
            etPassword.setSelection(etPassword.text.length)
        }

        eyeConfirmPassword.setOnClickListener {
            showConfirmPass = !showConfirmPass

            if (showConfirmPass) {
                etConfirmPassword.inputType = InputType.TYPE_CLASS_TEXT
                eyeConfirmPassword.setImageResource(R.drawable.ic_eye_open)
            } else {
                etConfirmPassword.inputType =
                    InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
                eyeConfirmPassword.setImageResource(R.drawable.ic_eye_closed)
            }
            etConfirmPassword.setSelection(etConfirmPassword.text.length)
        }

        // REGISTER BUTTON
        btnRegister.setOnClickListener {
            val name = etName.text.toString().trim()
            val email = etEmail.text.toString().trim()
            val password = etPassword.text.toString().trim()
            val confirmPassword = etConfirmPassword.text.toString().trim()

            if (name.isEmpty() || email.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
                Toast.makeText(this, "Please complete all fields", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (password != confirmPassword) {
                Toast.makeText(this, "Passwords do not match!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Show loading
            val loadingDialog = com.example.thesissense.utils.LoadingDialog(this)
            loadingDialog.show("Creating account...")

            // CREATE ACCOUNT
            auth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        val uid = auth.currentUser!!.uid

                        val userMap = mapOf(
                            "name" to name,
                            "email" to email,
                            "profileImage" to ""
                        )

                        val db = com.google.firebase.firestore.FirebaseFirestore.getInstance()
                        db.collection("users").document(uid)
                            .set(userMap, com.google.firebase.firestore.SetOptions.merge())
                            .addOnSuccessListener {
                                loadingDialog.dismiss()
                                Toast.makeText(this@SignUpActivity, "Account Created Successfully! Please login.", Toast.LENGTH_LONG).show()
                                navigateToLogin(email)
                            }
                            .addOnFailureListener { e ->
                                loadingDialog.dismiss()
                                android.util.Log.e("SignUpActivity", "Failed to save user data", e)
                                Toast.makeText(this, "Failed to save user data. Please try logging in.", Toast.LENGTH_LONG).show()
                                navigateToLogin(email)
                            }
                    } else {
                        loadingDialog.dismiss()
                        // Better error messages
                        val errorMessage = when {
                            task.exception?.message?.contains("email address is already in use", ignoreCase = true) == true ->
                                "This email is already registered. Please login or use a different email."
                            task.exception?.message?.contains("password", ignoreCase = true) == true ->
                                "Password should be at least 6 characters."
                            task.exception?.message?.contains("email", ignoreCase = true) == true ->
                                "Please enter a valid email address."
                            task.exception?.message?.contains("network", ignoreCase = true) == true ->
                                "Network error. Please check your internet connection."
                            else -> "Registration failed: ${task.exception?.message}"
                        }
                        Toast.makeText(this, errorMessage, Toast.LENGTH_LONG).show()
                    }
                }
        }

        btnGoToLogin.setOnClickListener {
            startActivity(Intent(this, LoginActivity::class.java))
        }
    }

    private fun navigateToLogin(email: String) {
        val intent = Intent(this, LoginActivity::class.java).apply {
            putExtra("registered_email", email)
            // Clear back stack
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        startActivity(intent)
        finish()
    }
}
