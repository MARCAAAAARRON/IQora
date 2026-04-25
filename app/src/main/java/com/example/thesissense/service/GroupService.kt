package com.example.thesissense.service

import com.example.thesissense.model.Group
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import java.util.UUID

class GroupService {
    private val firestore = FirebaseFirestore.getInstance()
    private val rtdb = FirebaseDatabase.getInstance().reference

    // Generate a 6-character random alphanumeric code
    private fun generateJoinCode(): String {
        val allowedChars = ('A'..'Z') + ('0'..'9')
        return (1..6)
            .map { allowedChars.random() }
            .joinToString("")
    }

    // Creates a new group and returns its ID, updating the creator's profile
    suspend fun createGroup(name: String, creatorUid: String): String {
        val groupId = UUID.randomUUID().toString()
        var joinCode = generateJoinCode()

        // Ensure join code uniqueness (simple check, could loop to guarantee)
        val existingCodes = firestore.collection("groups")
            .whereEqualTo("joinCode", joinCode)
            .get().await()

        if (!existingCodes.isEmpty) {
             joinCode = generateJoinCode() // Try again once
        }

        val newGroup = Group(
            id = groupId,
            name = name,
            joinCode = joinCode,
            createdBy = creatorUid,
            memberUids = listOf(creatorUid),
            createdAt = System.currentTimeMillis()
        )

        // Save group to Firestore
        firestore.collection("groups").document(groupId).set(newGroup).await()

        // Update User Profile in RTDB and Firestore
        updateUserGroup(creatorUid, groupId)

        return groupId
    }

    // Joins a group via a join code
    suspend fun joinGroup(joinCode: String, userUid: String): String? {
        val querySnapshot = firestore.collection("groups")
            .whereEqualTo("joinCode", joinCode.uppercase())
            .get().await()

        if (querySnapshot.isEmpty) {
            return null // Group not found
        }

        val groupDoc = querySnapshot.documents.first()
        val groupId = groupDoc.id

        // Add user to member list if not already there
        val members = groupDoc.get("memberUids") as? List<String> ?: emptyList()
        if (!members.contains(userUid)) {
            val updatedMembers = members + userUid
            firestore.collection("groups").document(groupId)
                .update("memberUids", updatedMembers).await()
        }

        // Update User Profile
        updateUserGroup(userUid, groupId)

        return groupId
    }

    // Removes a user from a group
    suspend fun leaveGroup(groupId: String, userUid: String) {
        val groupRef = firestore.collection("groups").document(groupId)
        val groupDoc = groupRef.get().await()

        if (groupDoc.exists()) {
            val members = groupDoc.get("memberUids") as? List<String> ?: emptyList()
            if (members.contains(userUid)) {
                val updatedMembers = members - userUid
                groupRef.update("memberUids", updatedMembers).await()
            }
        }

        // Clear user's group in profiles
        updateUserGroup(userUid, "")
    }

    // Fetches group data
    suspend fun getGroupDetails(groupId: String): Group? {
        if (groupId.isEmpty()) return null
        
        val doc = firestore.collection("groups").document(groupId).get().await()
        return doc.toObject(Group::class.java)
    }

    // Updates Firestore user profile with their current group ID
    private suspend fun updateUserGroup(userUid: String, groupId: String) {
        val userMap = hashMapOf<String, Any>("currentGroupId" to groupId)
        firestore.collection("users").document(userUid)
            .set(userMap, com.google.firebase.firestore.SetOptions.merge()).await()
    }
}
