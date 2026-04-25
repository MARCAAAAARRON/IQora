package com.example.thesissense

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.thesissense.notifications.NotificationHelper

class ThesisCompletionReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        // Show a reminder notification about incomplete thesis work
        NotificationHelper.showThesisCompletionReminder(context)
    }
}