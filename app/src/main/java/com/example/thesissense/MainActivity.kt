package com.example.thesissense

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.thesissense.databinding.ActivityMainBinding
import com.google.firebase.auth.FirebaseAuth

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        auth = FirebaseAuth.getInstance()

        // ⭐ ENABLE DAILY NOTIFICATIONS ⭐
        NotificationScheduler.scheduleDailyNotifications(this)
    }

    override fun onStart() {
        super.onStart()

        val user = auth.currentUser

        if (user == null) {
            // No user logged in → Go to Login
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        } else {
            // User logged in → Go to Main Menu
            startActivity(Intent(this, MainMenuActivity::class.java))
            finish()
        }
    }
}
