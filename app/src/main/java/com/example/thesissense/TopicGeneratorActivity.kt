package com.example.thesissense

import android.content.Intent
import android.os.Bundle
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import android.view.MenuItem
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.lifecycle.lifecycleScope
import com.example.thesissense.ai.AIHelper
import com.google.android.material.card.MaterialCardView
import kotlinx.coroutines.launch
import java.util.*
import com.example.thesissense.util.DocumentHelper

class TopicGeneratorActivity : AppCompatActivity() {
    
    private lateinit var inputTopic: EditText
    private lateinit var btnGenerate: Button
    private lateinit var outputTopics: TextView
    private lateinit var researchTypeGroup: RadioGroup
    private lateinit var rbQualitative: RadioButton
    private lateinit var rbQuantitative: RadioButton
    private lateinit var resultCard: MaterialCardView
    private lateinit var progressBar: ProgressBar
    private lateinit var btnVoiceInput: ImageButton
    private lateinit var btnSpeakResult: ImageButton
    private var textToSpeech: TextToSpeech? = null
    
    companion object {
        private const val REQUEST_CODE_SPEECH_INPUT = 1000
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_topic_generator)

        // Setup toolbar
        val toolbar = findViewById<Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Topic Generator"

        // Initialize views
        inputTopic = findViewById(R.id.inputTopic)
        btnGenerate = findViewById(R.id.btnGenerate)
        outputTopics = findViewById(R.id.outputTopics)
        researchTypeGroup = findViewById(R.id.researchTypeGroup)
        rbQualitative = findViewById(R.id.rbQualitative)
        rbQuantitative = findViewById(R.id.rbQuantitative)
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
            val textToSpeak = outputTopics.text.toString()
            if (textToSpeak.isNotEmpty()) {
                textToSpeech?.speak(textToSpeak, TextToSpeech.QUEUE_FLUSH, null, "")
            }
        }

        btnGenerate.setOnClickListener {
            val keywords = inputTopic.text.toString().trim()

            if (keywords.isEmpty()) {
                Toast.makeText(this, "Please enter keywords or category", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (!AIHelper.isApiKeyConfigured()) {
                showResult("❌ API Key not configured. Please add GEMINI_API_KEY in gradle.properties")
                return@setOnClickListener
            }

            val researchType = if (rbQualitative.isChecked) "Qualitative" else "Quantitative"
            generateTopics(keywords, researchType)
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
                    inputTopic.setText(it[0])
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

    private fun generateTopics(keywords: String, researchType: String) {
        showLoading()

        val prompt = """
            You are an academic thesis topic generator. Generate 5-7 relevant and researchable thesis topics based on the following keywords or category:
            
            Keywords/Category: $keywords
            Research Type: $researchType
            
            For each topic, provide:
            1. A clear, specific thesis title
            2. A brief 1-2 sentence description of what the research would cover
            
            Format the output as a numbered list. Make sure topics are:
            - Researchable and feasible
            - Relevant to current academic trends
            - Suitable for undergraduate or graduate level research
            - Clear and specific (not too broad)
            - Appropriate for $researchType research methodology
            
            For $researchType research, ensure the topics are specifically designed to utilize $researchType methods such as:
            
            If Qualitative: interviews, focus groups, ethnography, case studies, phenomenological studies, grounded theory, etc.
            If Quantitative: surveys, experiments, statistical analysis, correlational studies, quasi-experimental designs, etc.
        """.trimIndent()

        lifecycleScope.launch {
            val result = AIHelper.generateContent(prompt)
            showResult(result)
        }
    }
    
    private fun showLoading() {
        resultCard.visibility = android.view.View.VISIBLE
        progressBar.visibility = android.view.View.VISIBLE
        outputTopics.visibility = android.view.View.GONE
        btnSpeakResult.visibility = android.view.View.GONE
    }
    
    private fun showResult(result: String) {
        outputTopics.text = result
        progressBar.visibility = android.view.View.GONE
        outputTopics.visibility = android.view.View.VISIBLE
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
        val title = "Topics: " + inputTopic.text.toString().trim().take(20)
        DocumentHelper.saveTextDocument(this, title, content)
    }
}