package com.tanvirts.turja.openagent.provider.custom.config

import kotlinx.serialization.Serializable

@Serializable
data class CustomProviderConfig(
    var baseUrl: String = "",
    var chatEndpoint: String = "",
    val completionsEndpoint: String = "/v1/completions",
    val modelsEndpoint: String = "/v1/models",
    val embeddingsEndpoint: String = "/v1/embeddings",
    val authHeaderName: String = "Authorization",
    val authValuePrefix: String = "Bearer ",
    var apiKey: String = "",
    val connectTimeoutSeconds: Long = 30L,
    val readTimeoutSeconds: Long = 300L,
    val writeTimeoutSeconds: Long = 60L
)
