package com.tanvirts.turja.openagent.provider.ollama.qualifier

import javax.inject.Qualifier

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class OllamaBaseUrl

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class OllamaApiKey

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class OllamaJson

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class OllamaClient

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class OllamaRetrofit

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class OllamaStreamClient
