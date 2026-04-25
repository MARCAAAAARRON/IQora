package com.example.thesissense

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Bundle
import android.view.MenuItem
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.lifecycle.lifecycleScope
import com.example.thesissense.ai.AIHelper
import com.google.android.material.card.MaterialCardView
import com.example.thesissense.util.DocumentHelper
import kotlinx.coroutines.launch

class RRLSummaryActivity : AppCompatActivity() {

    private lateinit var etRrlInput: EditText
    private lateinit var btnGenerateRrl: Button
    private lateinit var tvRrlResult: TextView
    private lateinit var resultCard: MaterialCardView
    private lateinit var progressBar: android.widget.ProgressBar
    private lateinit var btnCopyResult: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_rrl_summary)

        // Setup toolbar
        val toolbar = findViewById<Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "RRL Summarizer"

        // Initialize views
        etRrlInput = findViewById(R.id.et_rrl_input)
        btnGenerateRrl = findViewById(R.id.btn_generate_rrl)
        tvRrlResult = findViewById(R.id.tv_rrl_result)
        resultCard = findViewById<MaterialCardView>(R.id.result_card)
        progressBar = findViewById(R.id.progress_bar)
        btnCopyResult = findViewById(R.id.btn_copy_result)

        // Button action
        btnGenerateRrl.setOnClickListener {
            val input = etRrlInput.text.toString().trim()

            if (input.isEmpty()) {
                Toast.makeText(this, "⚠️ Please enter RRL text first.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (!AIHelper.isApiKeyConfigured()) {
                showResult("❌ API Key not configured. Please add GEMINI_API_KEY in local.properties")
                return@setOnClickListener
            }

            generateSummary(input)
        }

        // Copy button action
        btnCopyResult.setOnClickListener {
            copyResultToClipboard()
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

    private fun generateSummary(input: String) {
        showLoading()

        val prompt = """
            You are an academic research assistant. Summarize the following Related Literature Review (RRL) text.
            
            Provide a comprehensive summary that includes:
            1. Main themes and topics covered
            2. Key findings from the literature
            3. Research gaps identified
            4. Important methodologies mentioned
            5. Conclusions drawn from the literature
            
            RRL Text:
            $input
            
            Format the summary clearly with sections. Make it concise but comprehensive (approximately 300-500 words).
        """.trimIndent()

        lifecycleScope.launch {
            val result = AIHelper.generateContent(prompt)
            showResult("📘 RRL Summary:\n\n$result")
        }
    }
    
    private fun showLoading() {
        resultCard.visibility = android.view.View.VISIBLE
        progressBar.visibility = android.view.View.VISIBLE
        tvRrlResult.visibility = android.view.View.GONE
        btnCopyResult.visibility = android.view.View.GONE
    }
    
    private fun showResult(result: String) {
        tvRrlResult.text = result
        progressBar.visibility = android.view.View.GONE
        tvRrlResult.visibility = android.view.View.VISIBLE
        btnCopyResult.visibility = android.view.View.VISIBLE
        findViewById<Button>(R.id.btn_save_document).visibility = android.view.View.VISIBLE
        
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
        val title = "RRL Summary: " + etRrlInput.text.toString().trim().take(20)
        DocumentHelper.saveTextDocument(this, title, content)
    }

    
    private fun copyResultToClipboard() {
        val resultText = tvRrlResult.text.toString()
        if (resultText.isNotEmpty()) {
            val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            val clip = ClipData.newPlainText("RRL Summary", resultText)
            clipboard.setPrimaryClip(clip)
            Toast.makeText(this, "Summary copied to clipboard", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(this, "No summary to copy", Toast.LENGTH_SHORT).show()
        }
    }
}
