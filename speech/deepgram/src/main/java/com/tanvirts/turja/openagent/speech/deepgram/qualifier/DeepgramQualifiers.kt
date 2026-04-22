package com.tanvirts.turja.openagent.speech.deepgram.qualifier

import javax.inject.Qualifier

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class DeepgramBaseUrl

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class DeepgramApiKey

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class DeepgramJson

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class DeepgramClient
