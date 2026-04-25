package com.example.thesissense

import android.os.Bundle
import android.view.MenuItem
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.lifecycle.lifecycleScope
import com.example.thesissense.ai.AIHelper
import com.google.android.material.card.MaterialCardView
import kotlinx.coroutines.launch

// For clipboard functionality
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
class PlagiarismCheckActivity : AppCompatActivity() {

    private lateinit var etPlagiarismInput: EditText
    private lateinit var btnCheckPlagiarism: Button
    private lateinit var tvPlagiarismResult: TextView
    private lateinit var tvCheckedText: TextView
    private lateinit var resultCard: MaterialCardView
    private lateinit var progressBar: ProgressBar
    private lateinit var btnCopyText: Button
    private lateinit var btnCopyFeedback: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_plagiarism_check)

        // Setup toolbar
        val toolbar = findViewById<Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Plagiarism & Humanization Checker"

        // Initialize Views
        etPlagiarismInput = findViewById(R.id.et_plagiarism_input)
        btnCheckPlagiarism = findViewById(R.id.btn_check_plagiarism)
        tvPlagiarismResult = findViewById(R.id.tv_plagiarism_result)
        tvCheckedText = findViewById(R.id.tv_checked_text)
        resultCard = findViewById(R.id.result_card)
        progressBar = findViewById(R.id.progress_bar)
        btnCopyText = findViewById(R.id.btn_copy_text)
        btnCopyFeedback = findViewById(R.id.btn_copy_feedback)

        // Copy button actions
        btnCopyText.setOnClickListener {
            copyTextToClipboard()
        }

        btnCopyFeedback.setOnClickListener {
            copyFeedbackToClipboard()
        }

        // Button Action
        btnCheckPlagiarism.setOnClickListener {
            val text = etPlagiarismInput.text.toString().trim()

            if (text.isEmpty()) {
                Toast.makeText(this, "⚠️ Please paste text to check.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (!AIHelper.isApiKeyConfigured()) {
                showResult("❌ API Key not configured. Please add GEMINI_API_KEY in local.properties", "")
                return@setOnClickListener
            }

            checkPlagiarism(text)
        }
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            android.R.id.home -> {
                finish()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    private fun checkPlagiarism(text: String) {
        val words = text.split(" ").size
        showLoading()

        // Create a combined prompt for both plagiarism and humanization check
        val prompt = """
            You are an academic writing assistant. Analyze the following text for BOTH plagiarism issues AND human-like quality.
            
            Text to analyze:
            $text
            
            Provide:
            1. An estimated originality percentage (0-100%)
            2. Potential plagiarism issues found (phrases that may be too similar to common sources, lack of citations, etc.)
            3. Human-like quality score (0-100%) - how natural and conversational the text sounds
            4. Overall assessment (Low/Medium/High risk of plagiarism)
            5. Suggestions to make the text more human-like (if needed)
            6. Recommendations for improvement (how to make it more original, where citations might be needed)
            
            Format your response as:
            ORIGINALITY SCORE: [percentage]%
            
            HUMAN-LIKE QUALITY: [percentage]%
            
            RISK LEVEL: [Low/Medium/High]
            
            PLAGIARISM ISSUES FOUND:
            [list of issues]
            
            HUMANIZATION SUGGESTIONS:
            [ways to make text more natural and conversational]
            
            RECOMMENDATIONS:
            [suggestions for improvement]
        """.trimIndent()

        lifecycleScope.launch {
            val result = AIHelper.generateContent(prompt)
            showResult(result, text)
        }
    }
    
    private fun showResult(result: String, originalText: String) {
        tvPlagiarismResult.text = result
        tvCheckedText.text = originalText
        resultCard.visibility = View.VISIBLE
        progressBar.visibility = View.GONE
        btnCopyText.visibility = View.VISIBLE
        btnCopyFeedback.visibility = View.VISIBLE
        findViewById<Button>(R.id.btn_save_document).visibility = View.VISIBLE
        
        // Setup save functionality
        findViewById<Button>(R.id.btn_save_document).setOnClickListener {
            saveDocument(result)
        }
        
        // Scroll to results
        resultCard.post {
            resultCard.parent.requestChildFocus(resultCard, resultCard)
        }
    }
    
    private fun saveDocument(content: String) {
        val title = "Plagiarism Check: " + etPlagiarismInput.text.toString().trim().take(20)
        com.example.thesissense.util.DocumentHelper.saveTextDocument(this, title, content)
    }
    
    private fun showLoading() {
        resultCard.visibility = View.VISIBLE
        progressBar.visibility = View.VISIBLE
        btnCopyText.visibility = View.GONE
        btnCopyFeedback.visibility = View.GONE
        findViewById<Button>(R.id.btn_save_document).visibility = View.GONE
        tvPlagiarismResult.text = ""
        tvCheckedText.text = ""
    }
    
    private fun copyTextToClipboard() {
        val text = tvCheckedText.text.toString()
        if (text.isNotEmpty()) {
            val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            val clip = ClipData.newPlainText("Checked Text", text)
            clipboard.setPrimaryClip(clip)
            Toast.makeText(this, "Checked text copied to clipboard", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(this, "No text to copy", Toast.LENGTH_SHORT).show()
        }
    }
    
    private fun copyFeedbackToClipboard() {
        val feedback = tvPlagiarismResult.text.toString()
        if (feedback.isNotEmpty()) {
            val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            val clip = ClipData.newPlainText("AI Feedback", feedback)
            clipboard.setPrimaryClip(clip)
            Toast.makeText(this, "AI feedback copied to clipboard", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(this, "No feedback to copy", Toast.LENGTH_SHORT).show()
        }
    }
}
