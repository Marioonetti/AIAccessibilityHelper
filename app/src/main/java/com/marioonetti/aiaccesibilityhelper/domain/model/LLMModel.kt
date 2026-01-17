package com.marioonetti.aiaccesibilityhelper.domain.model

import com.google.mediapipe.tasks.genai.llminference.LlmInference

enum class LLMModel(
    val path: String,
    val url: String,
    val needsAuth: Boolean,
    val preferredBackend: LlmInference.Backend?,
    val temperature: Float = 0.7f,
    val topK: Int = 40,
    val topP: Float = 0.9f
) {
    // 🌟 Modelo ligero sin autenticación
    SMOLLM_135M_INSTRUCT(
        path = "/data/local/tmp/SmolLM-135M-Instruct_multi-prefill-seq_q8_ekv1280.task",
        url = "https://huggingface.co/litert-community/SmolLM-135M-Instruct/resolve/main/SmolLM-135M-Instruct_multi-prefill-seq_q8_ekv1280.task",
        needsAuth = false,
        preferredBackend = LlmInference.Backend.CPU
    ),

    // 🚀 Modelo más capaz (requiere autenticación)
    GEMMA_2_2B_IT_CPU(
        path = "/data/local/tmp/Gemma2-2B-IT_multi-prefill-seq_q8_ekv1280.task",
        url = "https://huggingface.co/litert-community/Gemma2-2B-IT/resolve/main/Gemma2-2B-IT_multi-prefill-seq_q8_ekv1280.task",
        needsAuth = true,
        preferredBackend = LlmInference.Backend.CPU,
        temperature = 0.6f,
        topK = 50
    )
}