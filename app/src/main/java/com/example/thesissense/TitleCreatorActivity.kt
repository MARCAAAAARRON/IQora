package com.example.thesissense

import android.content.Intent
import android.os.Bundle
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import android.view.MenuItem
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.lifecycle.lifecycleScope
import com.example.thesissense.ai.AIHelper
import com.google.android.material.card.MaterialCardView
import kotlinx.coroutines.launch
import java.util.*
import com.example.thesissense.util.DocumentHelper

class TitleCreatorActivity : AppCompatActivity() {

    private lateinit var etKeywords: EditText
    private lateinit var btnGenerate: Button
    private lateinit var tvResult: TextView
    private lateinit var resultCard: MaterialCardView
    private lateinit var progressBar: android.widget.ProgressBar
    private lateinit var btnVoiceInput: ImageButton
    private lateinit var btnSpeakResult: ImageButton
    private var textToSpeech: TextToSpeech? = null
    
    companion object {
        private const val REQUEST_CODE_SPEECH_INPUT = 1001
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_title_creator)

        // Setup toolbar
        val toolbar = findViewById<Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Title Creator"

        // Initialize views
        etKeywords = findViewById(R.id.et_keywords)
        btnGenerate = findViewById(R.id.btn_generate_title)
        tvResult = findViewById(R.id.tv_generated_title)
        resultCard = findViewById(R.id.result_card)
        progressBar = findViewById(R.id.progress_bar)
        btnVoiceInput = findViewById(R.id.btn_voice_input)
        btnSpeakResult = findViewById(R.id.btn_speak_result)

        // Initialize TextToSpeech
        textToSpeech = TextToSpeech(this) { status ->
            if (status == TextToSpeech.SUCCESS) {
                textToSpeech?.language = Locale.US
            }
        }

        btnVoiceInput.setOnClickListener {
            startSpeechToText()
        }

        btnSpeakResult.setOnClickListener {
            val textToSpeak = tvResult.text.toString()
            if (textToSpeak.isNotEmpty()) {
                textToSpeech?.speak(textToSpeak, TextToSpeech.QUEUE_FLUSH, null, "")
            }
        }

        btnGenerate.setOnClickListener {
            val keywords = etKeywords.text.toString().trim()

            if (keywords.isEmpty()) {
                Toast.makeText(this, "Please enter keywords or topic first.", Toast.LENGTH_SHORT).show()
                etKeywords.requestFocus()
                return@setOnClickListener
            }

            if (!AIHelper.isApiKeyConfigured()) {
                showResult("❌ API Key not configured.\n\nPlease add GEMINI_API_KEY in gradle.properties file and rebuild the project.")
                return@setOnClickListener
            }

            generateTitle(keywords)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        textToSpeech?.stop()
        textToSpeech?.shutdown()
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == REQUEST_CODE_SPEECH_INPUT && resultCode == RESULT_OK && data != null) {
            val result = data.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            result?.let {
                if (it.isNotEmpty()) {
                    etKeywords.setText(it[0])
                }
            }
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

    private fun startSpeechToText() {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault())
            putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak your research topic or keywords")
        }

        try {
            startActivityForResult(intent, REQUEST_CODE_SPEECH_INPUT)
        } catch (e: Exception) {
            Toast.makeText(this, "Speech recognition not available", Toast.LENGTH_SHORT).show()
        }
    }

    private fun generateTitle(keywords: String) {
        showLoading()

        val prompt = """
            You are an academic thesis title creator. Generate 5-7 professional, research-worthy thesis titles based on these keywords:
            
            Keywords: $keywords
            
            Requirements for each title:
            - Clear and specific (not vague or too broad)
            - Academic and professional tone
            - Suitable for undergraduate or graduate research
            - Include the main research focus
            - Follow academic title conventions
            
            Format as a numbered list. Each title should be on its own line with proper formatting.
            Make the titles diverse and cover different angles of the topic.
        """.trimIndent()

        lifecycleScope.launch {
            try {
                val result = AIHelper.generateContent(prompt)
                
                if (result.startsWith("❌")) {
                    showResult(result)
                } else {
                    showResult("✨ Generated Thesis Titles:\n\n$result")
                }
            } catch (e: Exception) {
                e.printStackTrace()
                showResult("❌ Error: ${e.message}\n\nPlease check your internet connection and try again.")
            }
        }
    }
    
    private fun showLoading() {
        resultCard.visibility = android.view.View.VISIBLE
        progressBar.visibility = android.view.View.VISIBLE
        tvResult.visibility = android.view.View.GONE
        btnGenerate.isEnabled = false
        btnGenerate.text = "Generating..."
        btnSpeakResult.visibility = android.view.View.GONE
    }
    
    private fun showResult(result: String) {
        tvResult.text = result
        progressBar.visibility = android.view.View.GONE
        tvResult.visibility = android.view.View.VISIBLE
        btnGenerate.isEnabled = true
        btnGenerate.text = "Generate Titles"
        btnSpeakResult.visibility = android.view.View.VISIBLE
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
        val title = "Titles: " + etKeywords.text.toString().trim().take(20)
        DocumentHelper.saveTextDocument(this, title, content)
    }

}