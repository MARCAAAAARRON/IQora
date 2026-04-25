package com.example.thesissense

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import androidx.appcompat.app.AppCompatActivity

class EditProfileActivity : AppCompatActivity() {

    private lateinit var editName: EditText
    private lateinit var editEmail: EditText
    private lateinit var profileImage: ImageView
    private lateinit var btnSave: Button

    private var userName: String = ""
    private var userEmail: String = ""
    private var userUID: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_edit_profile)

        // GET DATA FROM ProfileActivity
        userName = intent.getStringExtra("user_name") ?: ""
        userEmail = intent.getStringExtra("user_email") ?: ""
        userUID = intent.getStringExtra("user_uid") ?: ""

        editName = findViewById(R.id.editName)
        editEmail = findViewById(R.id.editEmail)
        profileImage = findViewById(R.id.edit_profile_image)
        btnSave = findViewById(R.id.btnSaveProfile)

        // SET CURRENT DATA TO FIELDS
        editName.setText(userName)
        editEmail.setText(userEmail)

        // DEFAULT PROFILE PHOTO
        profileImage.setImageResource(R.drawable.ic_profile)

        // SAVE BUTTON
        btnSave.setOnClickListener {
            val resultIntent = Intent()
            resultIntent.putExtra("updated_name", editName.text.toString())
            resultIntent.putExtra("updated_email", editEmail.text.toString())
            setResult(Activity.RESULT_OK, resultIntent)
            finish()
        }
    }
}
