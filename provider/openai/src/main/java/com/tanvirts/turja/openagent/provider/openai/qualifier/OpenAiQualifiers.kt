package com.tanvirts.turja.openagent.provider.openai.qualifier

import javax.inject.Qualifier

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class OpenAiBaseUrl

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class OpenAiApiKey

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class OpenAiClient

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class OpenAiRetrofit

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class OpenAiStreamClient
