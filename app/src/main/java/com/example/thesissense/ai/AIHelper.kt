package com.example.thesissense.ai

import com.google.ai.client.generativeai.GenerativeModel
import com.example.thesissense.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object AIHelper {
    
    private val model: GenerativeModel by lazy {
        GenerativeModel(
            modelName = "gemini-2.5-flash-lite",
            apiKey = BuildConfig.GEMINI_API_KEY
        )
    }

    suspend fun generateContent(prompt: String): String {
        return withContext(Dispatchers.IO) {
            try {
                model.generateContent(prompt)?.text ?: "❌ No response from AI."
            } catch (e: Exception) {
                e.printStackTrace()
                "❌ Error: ${e.message}"
            }
        }
    }

    fun isApiKeyConfigured(): Boolean {
        return BuildConfig.GEMINI_API_KEY.isNotEmpty()
    }
}



