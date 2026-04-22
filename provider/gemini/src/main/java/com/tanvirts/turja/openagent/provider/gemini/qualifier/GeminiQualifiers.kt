package com.tanvirts.turja.openagent.provider.gemini.qualifier

import javax.inject.Qualifier

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class GeminiBaseUrl

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class GeminiApiKey

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class GeminiJson

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class GeminiClient

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class GeminiRetrofit

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class GeminiStreamClient
