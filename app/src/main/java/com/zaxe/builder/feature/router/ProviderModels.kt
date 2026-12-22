package com.zaxe.builder.feature.router

import kotlinx.serialization.Serializable

@Serializable
data class ProviderConfig(
    val id: String,
    val name: String,
    val defaultBaseUrl: String,
    val supportsStreaming: Boolean = true,
    val isKeylessFree: Boolean = false
)

@Serializable
data class ApiKeyEntry(
    val id: String,
    val providerId: String,
    val maskedKey: String,
    val rawKey: String,
    val cooldownUntilMs: Long = 0L,
    val requestsCount: Int = 0,
    val tokensUsed: Long = 0L,
    val isHealthy: Boolean = true
)

@Serializable
data class CustomGatewayConfig(
    val name: String,
    val baseUrl: String,
    val apiKey: String,
    val authScheme: String = "BEARER", // BEARER or X_API_KEY
    val modelsUrl: String = "",
    val fetchedModels: List<String> = emptyList(),
    val isHealthy: Boolean = false,
    val lastLatencyMs: Long = 0L
)

@Serializable
data class TokenTelemetry(
    val elapsedMs: Long = 0L,
    val tokensPerSec: Float = 0f,
    val contextUsed: Int = 0,
    val contextMax: Int = 200000,
    val sessionTokensSpent: Long = 0L,
    val monthlyFreePoolTotal: Long = 555000000L,
    val estimatedSavingsUsd: Double = 0.00,
    val quotaResetWindow: String = "5h"
)

object DefaultProviders {
    val catalog = listOf(
        ProviderConfig("google", "Google AI Studio", "https://generativelanguage.googleapis.com/v1beta/"),
        ProviderConfig("groq", "Groq Cloud", "https://api.groq.com/openai/v1/"),
        ProviderConfig("openrouter", "OpenRouter Free", "https://openrouter.ai/api/v1/"),
        ProviderConfig("nvidia", "NVIDIA NIM", "https://integrate.api.nvidia.com/v1/"),
        ProviderConfig("mistral", "Mistral AI", "https://api.mistral.ai/v1/"),
        ProviderConfig("cohere", "Cohere Platform", "https://api.cohere.ai/v1/"),
        ProviderConfig("sambanova", "SambaNova Systems", "https://api.sambanova.ai/v1/"),
        ProviderConfig("keyless", "Keyless Free Public Pool", "https://free.llm.zaxe.com/v1/", isKeylessFree = true)
    )
}
