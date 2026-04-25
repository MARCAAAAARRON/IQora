package com.example.thesissense.ai

import com.example.thesissense.BuildConfig
import com.google.ai.client.generativeai.GenerativeModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object AIChapterGenerator {

    private val model = GenerativeModel(
        modelName = "gemini-2.0-flash",
        apiKey = BuildConfig.GEMINI_API_KEY
    )

    suspend fun generateFullChapter(chapter: String, topic: String): String {
        return withContext(Dispatchers.IO) {

            val prompt = """
                You are an academic writing assistant. Generate a full chapter for a thesis.

                Chapter: $chapter
                Topic: $topic

                The chapter MUST include:
                - Formal academic writing
                - Complete paragraphs (not bullet points)
                - Local and foreign studies (with years)
                - Citations that look real but are AI-generated
                - Related literature
                - Gaps in literature
                - Theoretical framework
                - Conceptual framework
                - Summary of the chapter

                Minimum length: 800–1500 words.
                Academic tone: research-style writing.

                Output format:
                CHAPTER $chapter — <Chapter Title>

                <Full chapter here>
            """.trimIndent()

            val response = model.generateContent(prompt)
            response.text ?: "Error: Unable to generate chapter."
        }
    }
}
