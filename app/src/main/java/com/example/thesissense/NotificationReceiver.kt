package com.example.thesissense

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class NotificationReceiver : BroadcastReceiver() {

    private val motivationalQuotes = listOf(
        "Believe in your ability — your thesis is your story.",
        "Small steps lead to big results.",
        "You are smarter than your doubts.",
        "Courage begins with showing up.",
        "Your future self will thank you for not giving up."
    )

    private val thesisTips = listOf(
        "Write 10 minutes a day — consistency beats perfection.",
        "Always back your claims with credible sources.",
        "Create an outline before writing any chapter.",
        "Avoid long paragraphs — clarity is key.",
        "Always save backup copies of your work."
    )

    private val defenseTips = listOf(
        "Practice your script 3–5 times.",
        "Know your research — that gives confidence.",
        "Speak slowly and clearly.",
        "Maintain eye contact with your panel.",
        "Take a breath before answering questions."
    )

    private fun getRandomMessage(): String {
        val allMessages = motivationalQuotes + thesisTips + defenseTips
        return allMessages.random()
    }

    override fun onReceive(context: Context, intent: Intent) {
        NotificationUtils.showNotification(
            context,
            "ThesisSense",
            getRandomMessage()
        )
    }
}
