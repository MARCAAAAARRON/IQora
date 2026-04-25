package com.example.thesissense

import android.content.Context
import android.os.Bundle
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import android.widget.ImageButton
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.thesissense.adapter.GroupChatAdapter
import com.example.thesissense.model.ChatMessage
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class GroupChatActivity : AppCompatActivity() {

    private lateinit var rvMessages: RecyclerView
    private lateinit var etMessage: EditText
    private lateinit var btnSend: ImageButton

    private lateinit var chatAdapter: GroupChatAdapter
    private val firestore = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    private var groupId: String? = null
    private var currentUserName: String = "User"
    private var currentUserProfileUrl: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_group_chat)

        groupId = intent.getStringExtra("GROUP_ID")

        if (groupId == null) {
            Toast.makeText(this, "Group Error", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        setupToolbar()
        initViews()
        loadCurrentUserDetails()
        setupRecyclerView()
        listenForMessages()
        setupListeners()
    }

    private fun setupToolbar() {
        val toolbar = findViewById<Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.setDisplayShowHomeEnabled(true)
    }

    private fun initViews() {
        rvMessages = findViewById(R.id.rvMessages)
        etMessage = findViewById(R.id.etMessage)
        btnSend = findViewById(R.id.btnSend)
    }

    private fun loadCurrentUserDetails() {
        val uid = auth.currentUser?.uid ?: return
        lifecycleScope.launch {
            try {
                val snapshot = firestore.collection("users").document(uid).get().await()
                currentUserName = snapshot.getString("name") ?: "User"
                currentUserProfileUrl = snapshot.getString("profileImage") ?: ""
            } catch (e: Exception) {
                // Ignore, will use default "User"
            }
        }
    }

    private fun setupRecyclerView() {
        chatAdapter = GroupChatAdapter(auth.currentUser?.uid ?: "")
        
        val layoutManager = LinearLayoutManager(this)
        layoutManager.stackFromEnd = true // Start from bottom like a real chat
        
        rvMessages.layoutManager = layoutManager
        rvMessages.adapter = chatAdapter
    }

    private fun setupListeners() {
        btnSend.setOnClickListener {
            val text = etMessage.text.toString().trim()
            if (text.isNotEmpty()) {
                sendMessage(text)
            }
        }
    }

    private fun sendMessage(text: String) {
        val uid = auth.currentUser?.uid ?: return
        val gId = groupId ?: return

        val newMessageRef = firestore.collection("groups").document(gId).collection("messages").document()
        val chatMessage = ChatMessage(
            id = newMessageRef.id,
            text = text,
            senderId = uid,
            senderName = currentUserName,
            senderProfileImage = currentUserProfileUrl,
            // Use server timestamp ideally, but local system time works for our simple model definition right now
            timestamp = System.currentTimeMillis()
        )

        newMessageRef.set(chatMessage)
            .addOnSuccessListener {
                etMessage.text.clear()
            }
            .addOnFailureListener {
                Toast.makeText(this, "Failed to send message", Toast.LENGTH_SHORT).show()
            }
    }

    private fun listenForMessages() {
        val gId = groupId ?: return

        firestore.collection("groups").document(gId).collection("messages")
            .orderBy("timestamp", Query.Direction.ASCENDING)
            .addSnapshotListener { snapshot, e ->
                if (e != null) {
                    Toast.makeText(this, "Listen failed: ${e.message}", Toast.LENGTH_SHORT).show()
                    return@addSnapshotListener
                }

                if (snapshot != null) {
                    val messagesList = mutableListOf<ChatMessage>()
                    for (doc in snapshot.documents) {
                        val msg = doc.toObject(ChatMessage::class.java)
                        if (msg != null) {
                            messagesList.add(msg)
                        }
                    }
                    
                    chatAdapter.submitList(messagesList)
                    
                    // Scroll to bottom when a new message arrives
                    if (messagesList.isNotEmpty()) {
                        rvMessages.scrollToPosition(messagesList.size - 1)
                    }
                }
            }
    }

    override fun onSupportNavigateUp(): Boolean {
        // Hide keyboard when going back
        val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        imm.hideSoftInputFromWindow(currentFocus?.windowToken, 0)
        
        finish()
        return true
    }
}
