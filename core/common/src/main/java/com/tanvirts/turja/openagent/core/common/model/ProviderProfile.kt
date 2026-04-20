package com.tanvirts.turja.openagent.core.common.model

import java.time.Instant
import java.util.UUID

enum class ProviderType {
    OPENAI,
    ANTHROPIC,
    GEMINI,
    OLLAMA,
    CUSTOM_REST
}

data class ProviderProfile(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val providerType: ProviderType,
    val baseUrl: String,
    val modelId: String? = null,
    val temperature: Float? = null,
    val topP: Float? = null,
    val maxTokens: Int? = null,
    val supportsVision: Boolean = false,
    val supportsTools: Boolean = false,
    val supportsStreaming: Boolean = true,
    val supportsJson: Boolean = false,
    val createdAt: Instant = Instant.now(),
    val updatedAt: Instant = Instant.now()
)
