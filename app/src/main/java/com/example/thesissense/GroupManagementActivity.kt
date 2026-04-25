package com.example.thesissense

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.thesissense.adapter.SavedDocumentsAdapter
import com.example.thesissense.model.Group
import com.example.thesissense.model.SavedDocument
import com.example.thesissense.service.GroupService
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class GroupManagementActivity : AppCompatActivity() {

    private val auth = FirebaseAuth.getInstance()
    private val firestore = FirebaseFirestore.getInstance()
    private val groupService = GroupService()

    private lateinit var layoutNoGroup: View
    private lateinit var layoutInGroup: View
    private lateinit var progressBar: ProgressBar

    // No Group Views
    private lateinit var etJoinCode: EditText
    private lateinit var btnJoinGroup: Button
    private lateinit var etGroupName: EditText
    private lateinit var btnCreateGroup: Button

    // In Group Views
    private lateinit var tvGroupName: TextView
    private lateinit var tvJoinCode: TextView
    private lateinit var rvMembers: TextView
    private lateinit var btnOpenChat: Button
    private lateinit var btnLeaveGroup: Button

    // Shared Documents Views
    private lateinit var rvSharedDocs: RecyclerView
    private lateinit var tvEmptySharedDocs: TextView
    private lateinit var progressSharedDocs: ProgressBar
    private lateinit var sharedDocsAdapter: SavedDocumentsAdapter

    private var currentUserUid: String = ""
    private var currentGroupId: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_group_management)

        currentUserUid = auth.currentUser?.uid ?: return

        setupToolbar()
        initViews()
        setupListeners()
        loadMembershipStatus()
    }

    private fun setupToolbar() {
        val toolbar = findViewById<Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.setDisplayShowHomeEnabled(true)
    }

    private fun initViews() {
        layoutNoGroup = findViewById(R.id.layoutNoGroup)
        layoutInGroup = findViewById(R.id.layoutInGroup)
        progressBar = findViewById(R.id.progressBar)

        etJoinCode = findViewById(R.id.etJoinCode)
        btnJoinGroup = findViewById(R.id.btnJoinGroup)
        etGroupName = findViewById(R.id.etGroupName)
        btnCreateGroup = findViewById(R.id.btnCreateGroup)

        tvGroupName = findViewById(R.id.tvGroupName)
        tvJoinCode = findViewById(R.id.tvJoinCode)
        rvMembers = findViewById(R.id.rvMembers)
        btnOpenChat = findViewById(R.id.btnOpenChat)
        btnLeaveGroup = findViewById(R.id.btnLeaveGroup)

        // Shared Documents
        rvSharedDocs = findViewById(R.id.rvSharedDocs)
        tvEmptySharedDocs = findViewById(R.id.tvEmptySharedDocs)
        progressSharedDocs = findViewById(R.id.progressSharedDocs)

        sharedDocsAdapter = SavedDocumentsAdapter(this, mutableListOf(), isGroupView = true)
        rvSharedDocs.layoutManager = LinearLayoutManager(this)
        rvSharedDocs.adapter = sharedDocsAdapter
    }

    private fun setupListeners() {
        btnCreateGroup.setOnClickListener {
            val name = etGroupName.text.toString().trim()
            if (name.isNotEmpty()) {
                createGroup(name)
            } else {
                Toast.makeText(this, "Enter a group name", Toast.LENGTH_SHORT).show()
            }
        }

        btnJoinGroup.setOnClickListener {
            val code = etJoinCode.text.toString().trim()
            if (code.length == 6) {
                joinGroup(code)
            } else {
                Toast.makeText(this, "Enter a valid 6-digit code", Toast.LENGTH_SHORT).show()
            }
        }

        btnLeaveGroup.setOnClickListener {
            leaveGroup()
        }

        btnOpenChat.setOnClickListener {
            lifecycleScope.launch {
                try {
                    val snapshot = firestore.collection("users").document(currentUserUid).get().await()
                    val groupId = snapshot.getString("currentGroupId")
                    if (!groupId.isNullOrEmpty()) {
                        val intent = android.content.Intent(this@GroupManagementActivity, GroupChatActivity::class.java)
                        intent.putExtra("GROUP_ID", groupId)
                        startActivity(intent)
                    } else {
                        Toast.makeText(this@GroupManagementActivity, "Error: No group found.", Toast.LENGTH_SHORT).show()
                    }
                } catch (e: Exception) {
                    Toast.makeText(this@GroupManagementActivity, "Error opening chat: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }

        // Copy join code on click
        tvJoinCode.setOnClickListener {
            val code = tvJoinCode.text.toString()
            val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            val clip = ClipData.newPlainText("Join Code", code)
            clipboard.setPrimaryClip(clip)
            Toast.makeText(this, "Join code copied to clipboard!", Toast.LENGTH_SHORT).show()
        }
    }

    private fun loadMembershipStatus() {
        setLoading(true)
        firestore.collection("users").document(currentUserUid).get()
            .addOnSuccessListener { snapshot ->
                val groupId = snapshot.getString("currentGroupId")
                if (groupId.isNullOrEmpty()) {
                    showNoGroupState()
                } else {
                    currentGroupId = groupId
                    loadGroupDetails(groupId)
                }
            }
            .addOnFailureListener {
                showNoGroupState()
                Toast.makeText(this, "Failed to load membership", Toast.LENGTH_SHORT).show()
            }
    }

    private fun loadGroupDetails(groupId: String) {
        lifecycleScope.launch {
            try {
                val group = groupService.getGroupDetails(groupId)
                if (group != null) {
                    showInGroupState(group)
                    loadSharedDocuments(groupId)
                } else {
                    groupService.leaveGroup(groupId, currentUserUid)
                    showNoGroupState()
                }
            } catch (e: Exception) {
                setLoading(false)
                Toast.makeText(this@GroupManagementActivity, "Error loading group: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun loadSharedDocuments(groupId: String) {
        progressSharedDocs.visibility = View.VISIBLE
        tvEmptySharedDocs.visibility = View.GONE

        firestore.collection("groups")
            .document(groupId)
            .collection("documents")
            .get()
            .addOnSuccessListener { snapshot ->
                progressSharedDocs.visibility = View.GONE

                val docs = snapshot.documents.map { doc ->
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
                }.sortedByDescending { it.timestamp }

                if (docs.isEmpty()) {
                    tvEmptySharedDocs.visibility = View.VISIBLE
                    rvSharedDocs.visibility = View.GONE
                } else {
                    tvEmptySharedDocs.visibility = View.GONE
                    rvSharedDocs.visibility = View.VISIBLE
                    sharedDocsAdapter.updateData(docs)
                }
            }
            .addOnFailureListener { e ->
                progressSharedDocs.visibility = View.GONE
                tvEmptySharedDocs.text = "Failed to load shared documents."
                tvEmptySharedDocs.visibility = View.VISIBLE
            }
    }

    private fun showNoGroupState() {
        setLoading(false)
        layoutNoGroup.visibility = View.VISIBLE
        layoutInGroup.visibility = View.GONE
    }

    private fun showInGroupState(group: Group) {
        tvGroupName.text = group.name
        tvJoinCode.text = group.joinCode

        lifecycleScope.launch {
            val memberNames = mutableListOf<String>()
            for (uid in group.memberUids) {
                try {
                    val snapshot = firestore.collection("users").document(uid).get().await()
                    val name = snapshot.getString("name") ?: "Unknown Member"
                    val displayName = if (uid == currentUserUid) "$name (You)" else name
                    memberNames.add(displayName)
                } catch (e: Exception) {
                    memberNames.add("Unknown Member")
                }
            }
            
            rvMembers.text = memberNames.joinToString("\n• ", prefix = "• ")
            
            setLoading(false)
            layoutNoGroup.visibility = View.GONE
            layoutInGroup.visibility = View.VISIBLE
        }
    }

    private fun createGroup(name: String) {
        setLoading(true)
        lifecycleScope.launch {
            try {
                val groupId = groupService.createGroup(name, currentUserUid)
                etGroupName.text.clear()
                Toast.makeText(this@GroupManagementActivity, "Group created!", Toast.LENGTH_SHORT).show()
                currentGroupId = groupId
                loadGroupDetails(groupId)
            } catch (e: Exception) {
                setLoading(false)
                Toast.makeText(this@GroupManagementActivity, "Error creating group: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun joinGroup(code: String) {
        setLoading(true)
        lifecycleScope.launch {
            try {
                val groupId = groupService.joinGroup(code, currentUserUid)
                if (groupId != null) {
                    etJoinCode.text.clear()
                    Toast.makeText(this@GroupManagementActivity, "Successfully joined group!", Toast.LENGTH_SHORT).show()
                    currentGroupId = groupId
                    loadGroupDetails(groupId)
                } else {
                    setLoading(false)
                    Toast.makeText(this@GroupManagementActivity, "Invalid group code.", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                setLoading(false)
                Toast.makeText(this@GroupManagementActivity, "Error joining group: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun leaveGroup() {
        setLoading(true)
        lifecycleScope.launch {
            try {
                val snapshot = firestore.collection("users").document(currentUserUid).get().await()
                val groupId = snapshot.getString("currentGroupId")
                
                if (!groupId.isNullOrEmpty()) {
                    groupService.leaveGroup(groupId, currentUserUid)
                    Toast.makeText(this@GroupManagementActivity, "Left group.", Toast.LENGTH_SHORT).show()
                    currentGroupId = null
                    showNoGroupState()
                } else {
                    showNoGroupState()
                }
            } catch (e: Exception) {
                setLoading(false)
                Toast.makeText(this@GroupManagementActivity, "Error leaving group: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun setLoading(isLoading: Boolean) {
        if (isLoading) {
            progressBar.visibility = View.VISIBLE
            layoutNoGroup.visibility = View.GONE
            layoutInGroup.visibility = View.GONE
        } else {
            progressBar.visibility = View.GONE
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}
