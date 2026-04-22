package com.tanvirts.turja.openagent.speech.whisper.qualifier

import javax.inject.Qualifier

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class WhisperBaseUrl

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class WhisperApiKey

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class WhisperJson

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class WhisperClient
