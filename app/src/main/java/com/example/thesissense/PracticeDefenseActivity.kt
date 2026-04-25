package com.example.thesissense

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import android.view.MenuItem
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.thesissense.adapter.DefenseConversationAdapter
import com.example.thesissense.ai.AIHelper
import com.example.thesissense.model.DefenseMessage
import com.example.thesissense.model.MessageType
import com.example.thesissense.model.Rating
import com.google.android.material.card.MaterialCardView
import kotlinx.coroutines.launch
import org.json.JSONObject
import java.util.Locale

class PracticeDefenseActivity : AppCompatActivity() {

    // Topic input views
    private lateinit var layoutTopicInput: MaterialCardView
    private lateinit var etThesisTopic: EditText
    private lateinit var btnStartPractice: Button
    private lateinit var btnVoiceTopic: ImageButton

    // Conversation views
    private lateinit var layoutConversation: LinearLayout
    private lateinit var rvConversation: RecyclerView
    private lateinit var tvCurrentQuestion: TextView
    private lateinit var etAnswer: EditText
    private lateinit var btnVoiceAnswer: ImageButton
    private lateinit var btnSubmitAnswer: ImageButton
    private lateinit var btnSkipQuestion: Button
    private lateinit var btnEndSession: Button

    private var textToSpeech: TextToSpeech? = null
    private lateinit var adapter: DefenseConversationAdapter
    private val messages = mutableListOf<DefenseMessage>()
    
    private var currentThesisTopic = ""
    private var currentQuestion = ""
    private var questionNumber = 0
    private var totalScore = 0
    private var answeredQuestions = 0
    private val maxQuestions = 5
    private var isAnswerMode = false  // Track if we're receiving answer via speech
    private var pendingSpeechPrompt = ""  // Store prompt for after permission is granted

    private val speechLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == RESULT_OK && result.data != null) {
                val spokenText = result.data
                    ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                    ?.firstOrNull()
                if (!spokenText.isNullOrBlank()) {
                    if (isAnswerMode) {
                        // Speech for answer
                        etAnswer.setText(spokenText)
                        etAnswer.setSelection(spokenText.length)
                        isAnswerMode = false
                    } else {
                        // Speech for topic
                        etThesisTopic.setText(spokenText)
                        etThesisTopic.setSelection(spokenText.length)
                    }
                }
            } else if (isAnswerMode) {
                isAnswerMode = false
            }
        }

    private val micPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            if (granted) {
                startSpeechToText(pendingSpeechPrompt)
            } else {
                Toast.makeText(this, "Microphone permission denied", Toast.LENGTH_SHORT).show()
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_practice_defense)

        // Setup toolbar
        val toolbar = findViewById<Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Practice Defense"

        // Initialize topic input views
        layoutTopicInput = findViewById(R.id.layoutTopicInput)
        etThesisTopic = findViewById(R.id.et_thesis_topic)
        btnStartPractice = findViewById(R.id.btn_start_practice)
        btnVoiceTopic = findViewById(R.id.btn_voice_topic)

        // Initialize conversation views
        layoutConversation = findViewById(R.id.layoutConversation)
        rvConversation = findViewById(R.id.rvConversation)
        tvCurrentQuestion = findViewById(R.id.tvCurrentQuestion)
        etAnswer = findViewById(R.id.etAnswer)
        btnVoiceAnswer = findViewById(R.id.btnVoiceAnswer)
        btnSubmitAnswer = findViewById(R.id.btnSubmitAnswer)
        btnSkipQuestion = findViewById(R.id.btnSkipQuestion)
        btnEndSession = findViewById(R.id.btnEndSession)

        // Setup RecyclerView
        adapter = DefenseConversationAdapter(messages)
        rvConversation.layoutManager = LinearLayoutManager(this)
        rvConversation.adapter = adapter

        // Setup Text-to-Speech
        textToSpeech = TextToSpeech(this) { status ->
            if (status == TextToSpeech.SUCCESS) {
                textToSpeech?.language = Locale.getDefault()
            }
        }

        // Button listeners
        btnStartPractice.setOnClickListener {
            val topic = etThesisTopic.text.toString().trim()
            if (topic.isEmpty()) {
                Toast.makeText(this, "Please enter your thesis topic", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (!AIHelper.isApiKeyConfigured()) {
                Toast.makeText(this, "API Key not configured", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            startPracticeSession(topic)
        }

        btnVoiceTopic.setOnClickListener { 
            isAnswerMode = false
            handleSpeechInput("State your thesis topic") 
        }
        
        btnVoiceAnswer.setOnClickListener { 
            isAnswerMode = true
            handleSpeechInput("Speak your answer") 
        }
        
        btnSubmitAnswer.setOnClickListener { submitAnswer() }
        btnSkipQuestion.setOnClickListener { skipQuestion() }
        btnEndSession.setOnClickListener { endSession() }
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

    private fun startPracticeSession(topic: String) {
        currentThesisTopic = topic
        questionNumber = 0
        totalScore = 0
        answeredQuestions = 0
        messages.clear()
        adapter.notifyDataSetChanged()
        
        // Hide topic input, show conversation
        layoutTopicInput.visibility = View.GONE
        layoutConversation.visibility = View.VISIBLE
        
        Toast.makeText(this, "Starting practice session...", Toast.LENGTH_SHORT).show()
        generateNextQuestion()
    }
    
    private fun generateNextQuestion() {
        if (questionNumber >= maxQuestions) {
            showFinalResults()
            return
        }
        
        questionNumber++
        etAnswer.text.clear()
        tvCurrentQuestion.text = "⏳ Generating question $questionNumber/$maxQuestions..."
        
        val prompt = """
            You are a thesis defense panel member. Generate ONE challenging but fair question for this thesis:
            
            Topic: $currentThesisTopic
            Question number: $questionNumber of $maxQuestions
            
            Make the question specific, realistic, and appropriate for a thesis defense.
            Return ONLY the question text, nothing else.
        """.trimIndent()
        
        lifecycleScope.launch {
            val question = AIHelper.generateContent(prompt)
            currentQuestion = question
            
            // Add question to conversation
            val message = DefenseMessage(MessageType.QUESTION, question)
            adapter.addMessage(message)
            rvConversation.scrollToPosition(messages.size - 1)
            
            tvCurrentQuestion.text = "Question $questionNumber/$maxQuestions: $question"
            
            // Speak the question
            textToSpeech?.speak(question, TextToSpeech.QUEUE_FLUSH, null, "question-tts")
        }
    }

    private fun handleSpeechInput(prompt: String) {
        pendingSpeechPrompt = prompt  // Store for permission callback
        when {
            ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) ==
                    PackageManager.PERMISSION_GRANTED -> startSpeechToText(prompt)

            shouldShowRequestPermissionRationale(Manifest.permission.RECORD_AUDIO) -> {
                Toast.makeText(this, "Microphone access is needed for speech input.", Toast.LENGTH_SHORT).show()
                micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
            }

            else -> micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    private fun startSpeechToText(prompt: String) {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault())
            putExtra(RecognizerIntent.EXTRA_PROMPT, prompt)
        }
        speechLauncher.launch(intent)
    }

    private fun submitAnswer() {
        val answer = etAnswer.text.toString().trim()
        if (answer.isEmpty()) {
            Toast.makeText(this, "Please provide an answer", Toast.LENGTH_SHORT).show()
            return
        }
        
        // Add user answer to conversation
        val answerMessage = DefenseMessage(MessageType.USER_ANSWER, answer)
        adapter.addMessage(answerMessage)
        rvConversation.scrollToPosition(messages.size - 1)
        
        etAnswer.text.clear()
        tvCurrentQuestion.text = "⏳ Evaluating your answer..."
        
        // Get AI rating
        getRatingForAnswer(currentQuestion, answer)
    }
    
    private fun getRatingForAnswer(question: String, answer: String) {
        val prompt = """
            You are a thesis defense evaluator. Rate this student's answer on a scale of 1-10.
            
            Question: $question
            Student's Answer: $answer
            
            Provide your evaluation in this EXACT JSON format:
            {
              "score": [number 1-10],
              "feedback": "[brief overall assessment]",
              "strengths": "[what was good about the answer]",
              "improvements": "[what could be improved]"
            }
            
            Be fair but constructive. Consider clarity, accuracy, depth, and relevance.
        """.trimIndent()
        
        lifecycleScope.launch {
            try {
                val result = AIHelper.generateContent(prompt)
                val rating = parseRating(result)
                
                // Add feedback to conversation
                val feedbackMessage = DefenseMessage(MessageType.AI_FEEDBACK, "", rating)
                adapter.addMessage(feedbackMessage)
                rvConversation.scrollToPosition(messages.size - 1)
                
                // Update statistics
                totalScore += rating.score
                answeredQuestions++
                
                // Move to next question after a delay
                rvConversation.postDelayed({
                    generateNextQuestion()
                }, 2000)
            } catch (e: Exception) {
                Toast.makeText(this@PracticeDefenseActivity, "Error evaluating answer", Toast.LENGTH_SHORT).show()
                generateNextQuestion()
            }
        }
    }
    
    private fun parseRating(jsonString: String): Rating {
        return try {
            // Extract JSON from the response
            val jsonStart = jsonString.indexOf("{")
            val jsonEnd = jsonString.lastIndexOf("}") + 1
            val jsonPart = if (jsonStart >= 0 && jsonEnd > jsonStart) {
                jsonString.substring(jsonStart, jsonEnd)
            } else {
                jsonString
            }
            
            val json = JSONObject(jsonPart)
            Rating(
                score = json.getInt("score"),
                feedback = json.getString("feedback"),
                strengths = json.getString("strengths"),
                improvements = json.getString("improvements")
            )
        } catch (e: Exception) {
            // Fallback rating if parsing fails
            Rating(
                score = 7,
                feedback = "Good effort! Keep practicing.",
                strengths = "You provided a response",
                improvements = "Try to be more specific and detailed"
            )
        }
    }
    
    private fun skipQuestion() {
        AlertDialog.Builder(this)
            .setTitle("Skip Question?")
            .setMessage("Are you sure you want to skip this question?")
            .setPositiveButton("Yes") { _, _ ->
                generateNextQuestion()
            }
            .setNegativeButton("No", null)
            .show()
    }
    
    private fun endSession() {
        AlertDialog.Builder(this)
            .setTitle("End Session?")
            .setMessage("Do you want to end the practice session?")
            .setPositiveButton("Yes") { _, _ ->
                showFinalResults()
            }
            .setNegativeButton("No", null)
            .show()
    }
    
    private fun showFinalResults() {
        val avgScore = if (answeredQuestions > 0) totalScore / answeredQuestions else 0
        val percentage = (avgScore * 10)
        
        val performance = when {
            avgScore >= 9 -> "Excellent! 🎉"
            avgScore >= 7 -> "Very Good! 👍"
            avgScore >= 5 -> "Good effort! 💪"
            else -> "Keep practicing! 📚"
        }
        
        AlertDialog.Builder(this)
            .setTitle("🎓 Practice Session Complete")
            .setMessage(
                "Results:\n\n" +
                "Questions Answered: $answeredQuestions\n" +
                "Average Score: $avgScore/10\n" +
                "Performance: $percentage%\n\n" +
                "$performance\n\n" +
                "Keep practicing to improve your defense skills!"
            )
            .setPositiveButton("New Session") { _, _ ->
                resetSession()
            }
            .setNegativeButton("Exit") { _, _ ->
                finish()
            }
            .setCancelable(false)
            .show()
    }
    
    private fun resetSession() {
        messages.clear()
        adapter.notifyDataSetChanged()
        layoutConversation.visibility = View.GONE
        layoutTopicInput.visibility = View.VISIBLE
        etThesisTopic.text.clear()
        currentThesisTopic = ""
        currentQuestion = ""
        questionNumber = 0
        totalScore = 0
        answeredQuestions = 0
    }

    override fun onDestroy() {
        textToSpeech?.stop()
        textToSpeech?.shutdown()
        super.onDestroy()
    }
}
