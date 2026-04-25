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

class GrammarAPAActivity : AppCompatActivity() {

    private lateinit var etGrammarInput: EditText
    private lateinit var btnFixGrammar: Button
    private lateinit var tvGrammarOutput: TextView
    private lateinit var resultCard: MaterialCardView
    private lateinit var progressBar: ProgressBar
    private lateinit var btnCopyResult: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_grammar_apa)

        // Setup toolbar
        val toolbar = findViewById<Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Grammar & APA Checker"

        // Views
        etGrammarInput = findViewById(R.id.et_grammar_input)
        btnFixGrammar = findViewById(R.id.btn_fix_grammar)
        tvGrammarOutput = findViewById(R.id.tv_grammar_output)
        resultCard = findViewById(R.id.result_card)
        progressBar = findViewById(R.id.progress_bar)
        btnCopyResult = findViewById(R.id.btn_copy_result)

        // Copy button action
        btnCopyResult.setOnClickListener {
            copyResultToClipboard()
        }

        // Button action
        btnFixGrammar.setOnClickListener {
            val input = etGrammarInput.text.toString().trim()

            if (input.isEmpty()) {
                Toast.makeText(this, "⚠️ Please enter text to check.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (!AIHelper.isApiKeyConfigured()) {
                showResult("❌ API Key not configured. Please add GEMINI_API_KEY in local.properties")
                return@setOnClickListener
            }

            fixGrammarAndAPA(input)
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

    private fun fixGrammarAndAPA(input: String) {
        showLoading()

        val prompt = """
            You are an expert academic writing assistant specializing in grammar correction and APA (7th edition) formatting.
            
            Review and correct the following text for:
            1. Grammar errors (spelling, punctuation, sentence structure, subject-verb agreement)
            2. APA 7th edition formatting rules (in-text citations, references, headings, font, spacing, margins)
            3. Academic writing style improvements (formal tone, clarity, conciseness)
            4. Proper use of passive voice where appropriate
            5. Consistent tense usage
            6. Proper paragraph structure and transitions
            
            Original Text:
            $input
            
            Provide:
            1. The corrected text (with all grammar and APA fixes applied)
            2. A detailed, categorized list of corrections made with explanations:
               - Grammar corrections (with before/after examples)
               - APA formatting fixes (cite specific APA rules when possible)
               - Style improvements (explanation of why changes were made)
               - Clarity enhancements (how changes improve understanding)
            
            Format your response as:
            CORRECTED TEXT:
            [corrected text here]
            
            DETAILED CORRECTIONS MADE:
            
            GRAMMAR CORRECTIONS:
            [grammar fixes with before/after examples]
            
            APA FORMATTING FIXES:
            [APA fixes with rule references when applicable]
            
            STYLE IMPROVEMENTS:
            [style improvements with explanations]
            
            CLARITY ENHANCEMENTS:
            [clarity improvements with explanations]
            
            OVERALL ASSESSMENT:
            [brief overall assessment of writing quality and areas for improvement]
        """.trimIndent()

        lifecycleScope.launch {
            val result = AIHelper.generateContent(prompt)
            showResult("📘 Grammar & APA Correction Results:\n\n$result")
        }
    }
    
    private fun showResult(result: String) {
        tvGrammarOutput.text = result
        resultCard.visibility = View.VISIBLE
        progressBar.visibility = View.GONE
        btnCopyResult.visibility = View.VISIBLE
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
        val title = "Grammar & APA Check: " + etGrammarInput.text.toString().trim().take(20)
        com.example.thesissense.util.DocumentHelper.saveTextDocument(this, title, content)
    }
    
    private fun showLoading() {
        resultCard.visibility = View.VISIBLE
        progressBar.visibility = View.VISIBLE
        btnCopyResult.visibility = View.GONE
        findViewById<Button>(R.id.btn_save_document).visibility = View.GONE
        tvGrammarOutput.text = ""
    }
    
    private fun copyResultToClipboard() {
        val resultText = tvGrammarOutput.text.toString()
        if (resultText.isNotEmpty()) {
            val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            val clip = ClipData.newPlainText("Grammar & APA Check Result", resultText)
            clipboard.setPrimaryClip(clip)
            Toast.makeText(this, "Result copied to clipboard", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(this, "No result to copy", Toast.LENGTH_SHORT).show()
        }
    }
}
