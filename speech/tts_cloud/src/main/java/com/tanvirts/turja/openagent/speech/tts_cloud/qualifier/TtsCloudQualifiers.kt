package com.tanvirts.turja.openagent.speech.tts_cloud.qualifier

import javax.inject.Qualifier

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class TtsCloudBaseUrl

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class TtsCloudApiKey

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class TtsCloudJson

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class TtsCloudClient
