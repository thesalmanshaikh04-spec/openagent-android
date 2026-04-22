package com.tanvirts.turja.openagent.provider.anthropic.qualifier

import javax.inject.Qualifier

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class AnthropicBaseUrl

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class AnthropicApiKey

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class AnthropicJson

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class AnthropicClient

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class AnthropicRetrofit

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class AnthropicStreamClient
