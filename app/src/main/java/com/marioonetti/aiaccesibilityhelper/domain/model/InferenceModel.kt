package com.marioonetti.aiaccesibilityhelper.domain.model

import android.content.Context
import android.net.Uri
import java.io.File
import androidx.core.net.toUri
import com.google.mediapipe.tasks.genai.llminference.LlmInference
import com.google.mediapipe.tasks.genai.llminference.LlmInferenceSession
import com.google.mediapipe.tasks.genai.llminference.ProgressListener

class InferenceModel private constructor(context: Context) {
    private lateinit var llmInference: LlmInference
    private lateinit var llmInferenceSession: LlmInferenceSession

    companion object {
        var model: LLMModel = LLMModel.SMOLLM_135M_INSTRUCT
        private var instance: InferenceModel? = null

        fun getInstance(context: Context): InferenceModel {
            return instance ?: InferenceModel(context).also { instance = it }
        }

        fun modelPath(context: Context): String {
            return File(context.filesDir, model.url.toUri().lastPathSegment ?: "").absolutePath
        }

        fun modelExists(context: Context): Boolean {
            return File(modelPath(context)).exists()
        }
    }

    init {
        createEngine(context)
        createSession()
    }

    private fun createEngine(context: Context) {
        val options = LlmInference.LlmInferenceOptions.builder()
            .setModelPath(modelPath(context))
            .setMaxTokens(1024)
            .apply { model.preferredBackend?.let { setPreferredBackend(it) } }
            .build()

        llmInference = LlmInference.createFromOptions(context, options)
    }

    private fun createSession() {
        val sessionOptions = LlmInferenceSession.LlmInferenceSessionOptions.builder()
            .setTemperature(model.temperature)
            .setTopK(model.topK)
            .setTopP(model.topP)
            .build()

        llmInferenceSession = LlmInferenceSession.createFromOptions(llmInference, sessionOptions)
    }

    fun generateResponseAsync(prompt: String, listener: ProgressListener<String>) =
        llmInferenceSession.generateResponseAsync(listener)

    fun close() {
        llmInferenceSession.close()
        llmInference.close()
    }
}