package com.example.thesissense

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import android.view.MenuItem
import android.widget.*
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.google.ai.client.generativeai.GenerativeModel
import com.google.android.material.card.MaterialCardView
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale

class ChapterGeneratorActivity : AppCompatActivity() {

    private lateinit var tvOutput: TextView
    private lateinit var btnGenerate: Button
    private lateinit var etTopic: EditText
    private lateinit var spinner: Spinner
    private lateinit var btnVoiceTopic: ImageButton
    private lateinit var btnSpeakChapter: Button
    private lateinit var resultCard: MaterialCardView
    private lateinit var progressBar: ProgressBar
    private lateinit var tvChapterTitle: TextView
    private var textToSpeech: TextToSpeech? = null

    private val speechLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == RESULT_OK && result.data != null) {
                val spokenText = result.data
                    ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                    ?.firstOrNull()
                if (!spokenText.isNullOrBlank()) {
                    etTopic.setText(spokenText)
                    etTopic.setSelection(spokenText.length)
                }
            }
        }

    private val micPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            if (granted) {
                startSpeechToText()
            } else {
                Toast.makeText(this, "Microphone permission denied", Toast.LENGTH_SHORT).show()
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_chapter_generator)

        // Setup toolbar
        val toolbar = findViewById<Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Chapter Generator"

        tvOutput = findViewById(R.id.tv_chapter_output)
        etTopic = findViewById(R.id.et_chapter_topic)
        btnGenerate = findViewById(R.id.btn_generate_chapter)
        spinner = findViewById(R.id.spinner_chapter)
        btnVoiceTopic = findViewById(R.id.btn_voice_chapter)
        btnSpeakChapter = findViewById(R.id.btn_speak_chapter)
        resultCard = findViewById<MaterialCardView>(R.id.result_card)
        progressBar = findViewById(R.id.progress_bar)
        tvChapterTitle = findViewById(R.id.tv_chapter_title)

        textToSpeech = TextToSpeech(this) { status ->
            if (status == TextToSpeech.SUCCESS) {
                textToSpeech?.language = Locale.getDefault()
            }
        }

        // Dropdown list
        val chapterList = listOf("Chapter 1", "Chapter 2", "Chapter 3")
        spinner.adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            chapterList
        )

        btnGenerate.setOnClickListener {
            val topic = etTopic.text.toString().trim()
            val chapter = spinner.selectedItem.toString()

            if (topic.isEmpty()) {
                Toast.makeText(this, "Please enter topic", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            generateChapter(chapter, topic)
        }

        btnVoiceTopic.setOnClickListener { handleSpeechInput() }
        btnSpeakChapter.setOnClickListener { speakChapter() }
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

    private fun generateChapter(chapter: String, topic: String) {
        showLoading()

        val apiKey = com.example.thesissense.BuildConfig.GEMINI_API_KEY // ✅ Now correctly found

        if (apiKey.isEmpty()) {
            showResult("❌ Missing API KEY. Add it in local.properties")
            return
        }

        val model = GenerativeModel(
            modelName = "gemini-2.5-flash-lite",
            apiKey = apiKey
        )

        val prompt = when(chapter) {
            "Chapter 1" -> """
                You are an expert academic thesis writing assistant with deep knowledge in research methodology and academic writing.
                Generate a complete, detailed, and authoritative Chapter 1 (Introduction) for the thesis topic:

                Topic: $topic

                Note: Adapt the content to the specific field of study (e.g., technical, social sciences, humanities, business, etc.) and ensure all examples and terminology are appropriate for this field.

                Write a professional academic introduction chapter with these specific sections:
                - Background of the Study: Provide detailed historical context, current state, and evolution of research in this area with specific examples from recent literature (2020-2025)
                - Statement of the Problem: Clearly identify 3 specific, well-defined research problems with concrete explanations and evidence of their significance
                - Objective of the Study: List 1 primary and 2-3 secondary objectives with clear, measurable descriptions and expected outcomes
                - Significance of the Study: Explain how this research benefits 5 specific groups (researchers, practitioners, policymakers, academe, community) with concrete impacts
                - Scope and Limitations: Define specific boundaries of the study (geographical, temporal, conceptual) with clear justifications
                - Definition of Terms: Provide clear, precise definitions for 8-10 key technical terms relevant to the field
                - Summary: Brief, focused conclusion that ties all introduction elements together

                Requirements:
                - Write in proper academic language with formal tone and precise terminology
                - Include specific, credible examples and detailed explanations with quantifiable data where applicable
                - Minimum 8 detailed paragraphs with each section thoroughly developed
                - Each section should be comprehensive, well-researched, and evidence-based
                - Do not use placeholders, generic statements, or vague descriptions
                - Provide actual scholarly content, not suggestions or templates
                - Ensure all content is original and suitable for academic submission
                - Include current references and trends in the field (2020-2025)
            """.trimIndent()
            "Chapter 2" -> """
                You are an expert academic researcher with deep knowledge in literature review and theoretical frameworks.
                Generate a complete, detailed, and authoritative Chapter 2 (Review of Related Literature) for the thesis topic:

                Topic: $topic

                Note: Adapt the content to the specific field of study (e.g., technical, social sciences, humanities, business, etc.) and ensure all examples and terminology are appropriate for this field.

                Write a professional academic literature review chapter with these specific sections:
                - Synthesis of Relevant Studies: Critically analyze 10-15 recent peer-reviewed studies (2020-2025) related to the topic with detailed findings, methodologies, and limitations
                - Theoretical Framework: Explain the core theory supporting this research with detailed concepts, propositions, and theoretical models
                - Conceptual Framework: Describe the research model with detailed components, relationships, and visual representation description
                - Research Gap: Identify specific, evidence-based gaps in current literature with supporting data and citations
                - Summary: Brief, focused conclusion that connects literature to research questions

                Requirements:
                - Write in proper academic language with formal tone and precise terminology
                - Include specific citations from credible peer-reviewed sources (2020-2025)
                - Minimum 8 detailed paragraphs with comprehensive analysis
                - Each section should be thoroughly researched and critically evaluated
                - Do not use placeholders, generic statements, or vague descriptions
                - Provide actual scholarly content, not suggestions or templates
                - Ensure all content is original and suitable for academic submission
                - Include current research trends and emerging perspectives
            """.trimIndent()
            "Chapter 3" -> """
                You are an expert research methodologist with deep knowledge in quantitative and qualitative research design.
                Generate a complete, detailed, and authoritative Chapter 3 (Research Methodology) for the thesis topic:

                Topic: $topic

                Note: Adapt the content to the specific field of study (e.g., technical, social sciences, humanities, business, etc.) and ensure all examples and terminology are appropriate for this field.

                Write a professional academic methodology chapter with these specific sections:
                - Research Design: Explain the specific methodology (qualitative, quantitative, mixed) with detailed justification based on research questions and objectives
                - Participants/Respondents: Detail the sampling method (probability/non-probability), sample size calculation, inclusion/exclusion criteria, and participant characteristics
                - Research Instrument: Describe the specific tools (questionnaires, interview guides, observation checklists) with detailed questions/items and validity/reliability measures
                - Data Gathering Procedure: Provide step-by-step data collection process with timeline, ethical considerations, and quality control measures
                - Statistical Treatment: Explain specific statistical methods with formulas, software tools, and justification for each analytical technique
                - Summary: Brief, focused conclusion that connects methodology to research questions

                Requirements:
                - Write in proper academic language with formal tone and precise methodology terminology
                - Include specific methods with detailed procedures and justifications
                - Minimum 8 detailed paragraphs with comprehensive methodological descriptions
                - Each section should be actionable, replicable, and evidence-based
                - Do not use placeholders, generic statements, or vague descriptions
                - Provide actual scholarly content, not suggestions or templates
                - Ensure all content is original and suitable for academic submission
                - Include current best practices in research methodology
            """.trimIndent()
            else -> """
                You are an expert academic thesis writing assistant.
                Generate a complete, detailed, and authoritative $chapter for the thesis topic:

                Topic: $topic

                Note: Adapt the content to the specific field of study (e.g., technical, social sciences, humanities, business, etc.) and ensure all examples and terminology are appropriate for this field.

                Write a professional academic chapter with these specific sections:
                - Introduction: Provide detailed context, purpose, and rationale
                - Background of the Study: Detailed historical context with recent developments
                - Statement of the Problem: Clear, specific research problems with justification
                - Objective of the Study: Measurable objectives with expected outcomes
                - Significance of the Study: Benefits to 5 specific stakeholder groups
                - Scope and Limitations: Clear study boundaries with justification
                - Summary: Brief, focused conclusion

                Requirements:
                - Write in proper academic language with formal tone
                - Include specific examples and detailed, credible content
                - Minimum 8 detailed paragraphs
                - Provide actual scholarly content, not suggestions
                - Ensure all content is original and suitable for academic submission
            """.trimIndent()
        }

        lifecycleScope.launch {
            val result = withContext(Dispatchers.IO) {
                try {
                    model.generateContent(prompt)?.text ?: "❌ No response from AI."
                } catch (e: Exception) {
                    e.printStackTrace()
                    "❌ Error generating chapter: ${e.message}"
                }
            }

            showResult(result)
        }
    }
    
    private fun showLoading() {
        resultCard.visibility = android.view.View.VISIBLE
        progressBar.visibility = android.view.View.VISIBLE
        tvOutput.visibility = android.view.View.GONE
        btnSpeakChapter.visibility = android.view.View.GONE
    }
    
    private fun showResult(result: String) {
        val selectedChapter = spinner.selectedItem.toString()
        val topic = etTopic.text.toString().trim()
        
        tvChapterTitle.text = "$selectedChapter: $topic"
        tvOutput.text = result
        progressBar.visibility = android.view.View.GONE
        tvOutput.visibility = android.view.View.VISIBLE
        btnSpeakChapter.visibility = android.view.View.VISIBLE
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
        val selectedChapter = spinner.selectedItem.toString()
        val title = "$selectedChapter: " + etTopic.text.toString().trim().take(20)
        com.example.thesissense.util.DocumentHelper.saveTextDocument(this, title, content)
    }

    private fun handleSpeechInput() {
        when {
            ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) ==
                    PackageManager.PERMISSION_GRANTED -> startSpeechToText()

            shouldShowRequestPermissionRationale(Manifest.permission.RECORD_AUDIO) -> {
                Toast.makeText(this, "Microphone access is required for speech input.", Toast.LENGTH_SHORT).show()
                micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
            }

            else -> micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    private fun startSpeechToText() {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault())
            putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak the thesis topic")
        }
        speechLauncher.launch(intent)
    }

    private fun speakChapter() {
        val text = tvOutput.text.toString()
        if (text.isBlank() || text.startsWith("⏳")) {
            Toast.makeText(this, "Generate a chapter first.", Toast.LENGTH_SHORT).show()
            return
        }
        textToSpeech?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "chapter-tts")
    }

    override fun onDestroy() {
        textToSpeech?.stop()
        textToSpeech?.shutdown()
        super.onDestroy()
    }
}
