package com.tanvirts.turja.openagent.search.custom.config

data class CustomSearchConfig(
    val baseUrl: String = "",
    val searchEndpoint: String = "/search",
    val fetchEndpoint: String = "",
    val authHeaderName: String = "Authorization",
    val authValuePrefix: String = "Bearer ",
    val apiKey: String = "",
    val usePost: Boolean = false,
    val queryParamName: String = "q",
    val countParamName: String = "count",
    val timeoutSeconds: Long = 60L
)
