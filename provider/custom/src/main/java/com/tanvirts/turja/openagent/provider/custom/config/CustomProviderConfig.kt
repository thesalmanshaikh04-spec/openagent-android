package com.tanvirts.turja.openagent.provider.custom.config

import kotlinx.serialization.Serializable

@Serializable
data class CustomProviderConfig(
    val baseUrl: String = "",
    val chatEndpoint: String = "/v1/chat/completions",
    val completionsEndpoint: String = "/v1/completions",
    val modelsEndpoint: String = "/v1/models",
    val embeddingsEndpoint: String = "/v1/embeddings",
    val authHeaderName: String = "Authorization",
    val authValuePrefix: String = "Bearer ",
    val apiKey: String = "",
    val connectTimeoutSeconds: Long = 30L,
    val readTimeoutSeconds: Long = 300L,
    val writeTimeoutSeconds: Long = 60L
)
