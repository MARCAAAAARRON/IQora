package com.example.thesissense

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import com.example.thesissense.utils.LoadingDialog
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class ToolsActivity : AppCompatActivity() {

    private val firestore = FirebaseFirestore.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_tools)

        // SETUP TOOLBAR WITH BACK
        val toolbar = findViewById<Toolbar>(R.id.toolbarTools)
        setSupportActionBar(toolbar)
        toolbar.setNavigationOnClickListener { onBackPressedDispatcher.onBackPressed() }

        // Get user UID for tracking
        val userUID = FirebaseAuth.getInstance().currentUser?.uid ?: ""

        // FEATURE CARD ROUTING
        setCardClick(R.id.cardTopicGen, TopicGeneratorActivity::class.java, "Topic Generator", userUID)
        setCardClick(R.id.cardTitleCreator, TitleCreatorActivity::class.java, "Title Creator", userUID)
        setCardClick(R.id.cardChapterGen, ChapterGeneratorActivity::class.java, "Chapter Generator", userUID)
        setCardClick(R.id.cardRRLSummarizer, RRLSummaryActivity::class.java, "RRL Summarizer", userUID)
        setCardClick(R.id.cardPlagiarism, PlagiarismCheckActivity::class.java, "Plagiarism Check", userUID)
        setCardClick(R.id.cardGrammarAPA, GrammarAPAActivity::class.java, "Grammar APA", userUID)
        setCardClick(R.id.cardPDF, PDFExportActivity::class.java, "PDF Export", userUID)
        setCardClick(R.id.cardAIChat, AIChatActivity::class.java, "AI Chat", userUID)

        setCardClick(R.id.cardPracticeDefense, PracticeDefenseActivity::class.java, "Practice Defense", userUID)
        
        // Groups
        findViewById<View?>(R.id.cardMyGroup)?.setOnClickListener {
            startActivity(Intent(this, GroupManagementActivity::class.java))
        }
    }

    private fun openFeature(target: Class<*>, message: String = "Opening feature...") {
        val loadingDialog = LoadingDialog(this)
        loadingDialog.show(message)

        Handler(Looper.getMainLooper()).postDelayed({
            loadingDialog.dismiss()
            startActivity(Intent(this, target))
        }, 800)
    }

    private fun setCardClick(id: Int, target: Class<*>, activityName: String, userUID: String) {
        findViewById<View?>(id)?.setOnClickListener {
            trackAISession(userUID, activityName)
            openFeature(target)
        }
    }

    private fun trackAISession(userUID: String, activityName: String) {
        if (userUID.isEmpty()) return

        val sessionData = hashMapOf(
            "activity" to activityName,
            "timestamp" to com.google.firebase.firestore.FieldValue.serverTimestamp(),
            "userId" to userUID
        )

        firestore.collection("users")
            .document(userUID)
            .collection("ai_sessions")
            .add(sessionData)
    }
}
