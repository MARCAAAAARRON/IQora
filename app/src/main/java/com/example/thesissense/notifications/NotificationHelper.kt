package com.example.thesissense.notifications

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import com.example.thesissense.R
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

object NotificationHelper {

    private const val CHANNEL_ID = "daily_tips_channel"
    private const val CHANNEL_NAME = "Daily Tips & Motivation"
    private const val THESIS_REMINDER_CHANNEL_ID = "thesis_reminder_channel"
    private const val THESIS_REMINDER_CHANNEL_NAME = "Thesis Completion Reminders"

    private val tips = listOf(
        "Start your thesis early—small progress daily beats cramming!",
        "Write first, edit later. Don't aim for perfect on the first try.",
        "Stay consistent: 1 hour a day can finish your thesis faster than you think.",
        "Your defense panel wants you to pass, not fail. Be confident!",
        "Practice your defense answers out loud—it builds confidence.",
        "Back up your thesis files! Keep a copy online.",
        "Your research topic doesn't need to be perfect—it just needs to be doable.",
        "Confidence comes from preparation. Review your chapters every day.",
        "Great ideas come from reading—review more related studies.",
        "Don't be afraid to ask your adviser questions. It's their job to guide you!"
    )

    fun showRandomTip(context: Context) {
        createChannel(context)

        val randomTip = tips.random()

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification) // create any 24x24 icon
            .setContentTitle("ThesisSense Daily Tip")
            .setContentText(randomTip)
            .setStyle(NotificationCompat.BigTextStyle().bigText(randomTip))
            .setAutoCancel(true)
            .build()

        val manager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.notify((1..99999).random(), notification)
    }

    fun showThesisCompletionReminder(context: Context) {
        createThesisReminderChannel(context)
        
        val firestore = FirebaseFirestore.getInstance()
        val auth = FirebaseAuth.getInstance()
        val user = auth.currentUser
        
        if (user == null) return
        
        // Check for incomplete documents
        firestore.collection("users")
            .document(user.uid)
            .collection("documents")
            .whereEqualTo("status", "incomplete")
            .get()
            .addOnSuccessListener { snapshot ->
                if (snapshot.size() > 0) {
                    val documentCount = snapshot.size()
                    val message = if (documentCount == 1) {
                        "You have 1 incomplete thesis document. Don't forget to work on it!"
                    } else {
                        "You have $documentCount incomplete thesis documents. Time to make progress!"
                    }
                    
                    val notification = NotificationCompat.Builder(context, THESIS_REMINDER_CHANNEL_ID)
                        .setSmallIcon(R.drawable.ic_notification)
                        .setContentTitle("Thesis Completion Reminder")
                        .setContentText(message)
                        .setStyle(NotificationCompat.BigTextStyle().bigText(message))
                        .setAutoCancel(true)
                        .build()

                    val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                    manager.notify(1002, notification)
                }
            }
            .addOnFailureListener {
                // Fallback notification if we can't check documents
                val notification = NotificationCompat.Builder(context, THESIS_REMINDER_CHANNEL_ID)
                    .setSmallIcon(R.drawable.ic_notification)
                    .setContentTitle("Thesis Completion Reminder")
                    .setContentText("Don't forget to work on your thesis today!")
                    .setAutoCancel(true)
                    .build()

                val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                manager.notify(1002, notification)
            }
    }

    private fun createChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_DEFAULT
            )
            val manager =
                context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
        }
    }
    
    private fun createThesisReminderChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                THESIS_REMINDER_CHANNEL_ID,
                THESIS_REMINDER_CHANNEL_NAME,
                NotificationManager.IMPORTANCE_DEFAULT
            )
            val manager =
                context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
        }
    }
}