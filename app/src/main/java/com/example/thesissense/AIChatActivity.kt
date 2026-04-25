package com.example.thesissense

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import android.view.MenuItem
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.thesissense.BuildConfig
import com.example.thesissense.adapter.ChatAdapter
import com.example.thesissense.databinding.ActivityAiChatBinding
import com.example.thesissense.model.ChatMessageModel
import com.google.ai.client.generativeai.GenerativeModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale

class AIChatActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAiChatBinding
    private lateinit var chatAdapter: ChatAdapter
    private val messages = ArrayList<ChatMessageModel>()
    private lateinit var model: GenerativeModel
    private var hasValidKey = false
    private var textToSpeech: TextToSpeech? = null

    private val speechLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == RESULT_OK && result.data != null) {
                val spokenText = result.data
                    ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                    ?.firstOrNull()
                if (!spokenText.isNullOrBlank()) {
                    binding.etMessage.setText(spokenText)
                    binding.etMessage.setSelection(spokenText.length)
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
        binding = ActivityAiChatBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Setup toolbar
        val toolbar = findViewById<Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "AI Chat with Inzagi"

        binding.tvAssistantName?.text = "Inzagi"

        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty()) {
            Toast.makeText(this, "⚠️ API Key not configured", Toast.LENGTH_LONG).show()
            binding.tvAssistantStatus?.text = "Offline • configure API key"
        } else {
            model = GenerativeModel(
                modelName = "gemini-2.5-flash-lite",
                apiKey = apiKey
            )
            hasValidKey = true
            binding.tvAssistantStatus?.text = "Online • Ready to brainstorm"
        }

        textToSpeech = TextToSpeech(this) { status ->
            if (status == TextToSpeech.SUCCESS) {
                textToSpeech?.language = Locale.getDefault()
            }
        }

        chatAdapter = ChatAdapter(messages)
        binding.rvChat.layoutManager = LinearLayoutManager(this)
        binding.rvChat.adapter = chatAdapter

        binding.btnSend.setOnClickListener {
            val text = binding.etMessage.text.toString().trim()

            if (text.isEmpty()) {
                Toast.makeText(this, "Enter message", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (!hasValidKey) {
                Toast.makeText(this, "⚠️ API Key not configured", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            addMessage(text, true)
            sendToAI(text)
            binding.etMessage.text.clear()
        }

        binding.btnVoice.setOnClickListener { handleSpeechInput() }
        binding.btnSpeak.setOnClickListener { speakLatestResponse() }
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            android.R.id.home -> {
                finish()
                return true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    private fun handleSpeechInput() {
        val permission = Manifest.permission.RECORD_AUDIO
        when {
            ContextCompat.checkSelfPermission(this, permission) == PackageManager.PERMISSION_GRANTED -> {
                startSpeechToText()
            }

            shouldShowRequestPermissionRationale(permission) -> {
                Toast.makeText(this, "Microphone access is required for speech input.", Toast.LENGTH_SHORT).show()
                micPermissionLauncher.launch(permission)
            }

            else -> micPermissionLauncher.launch(permission)
        }
    }

    private fun startSpeechToText() {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault())
            putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak your message")
        }
        speechLauncher.launch(intent)
    }

    private fun speakLatestResponse() {
        val text = messages.lastOrNull { !it.isUser }?.message
        if (text.isNullOrBlank()) {
            Toast.makeText(this, "No AI response to read.", Toast.LENGTH_SHORT).show()
            return
        }
        textToSpeech?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "ai-response")
    }

    private fun addMessage(message: String, isUser: Boolean) {
        messages.add(ChatMessageModel(message, isUser))
        chatAdapter.notifyItemInserted(messages.size - 1)
        binding.rvChat.scrollToPosition(messages.size - 1)
    }

    private fun sendToAI(message: String) {
        addMessage("⏳ Thinking...", false)
        val loadingIndex = messages.size - 1

        lifecycleScope.launch {
            try {
                val response = withContext(Dispatchers.IO) {
                    val conversationContext = buildConversationContext()
                    val systemPrompt = "You are Inzagi, a friendly yet precise academic thesis mentor. Provide structured, evidence-aware answers."
                    val fullPrompt = buildString {
                        append(systemPrompt)
                        append("\n\n")
                        if (conversationContext.isNotEmpty()) {
                            append(conversationContext)
                            append("\n\n")
                        }
                        append("User: $message\n\nInzagi:")
                    }
                    model.generateContent(fullPrompt)?.text ?: "❌ No response from AI."
                }

                messages.removeAt(loadingIndex)
                chatAdapter.notifyItemRemoved(loadingIndex)
                addMessage(response.trim(), false)
            } catch (e: Exception) {
                e.printStackTrace()
                messages.removeAt(loadingIndex)
                chatAdapter.notifyItemRemoved(loadingIndex)
                addMessage("❌ Error: ${e.message}", false)
            }
        }
    }

    private fun buildConversationContext(): String {
        val recentMessages = messages.takeLast(10)
        if (recentMessages.isEmpty()) return ""

        val context = StringBuilder()
        recentMessages.forEach { msg ->
            val role = if (msg.isUser) "User" else "Assistant"
            context.append("$role: ${msg.message}\n")
        }
        return context.toString()
    }

    override fun onDestroy() {
        textToSpeech?.stop()
        textToSpeech?.shutdown()
        super.onDestroy()
    }
}
