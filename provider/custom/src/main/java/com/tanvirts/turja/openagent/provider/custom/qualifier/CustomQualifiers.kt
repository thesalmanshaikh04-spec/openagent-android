package com.tanvirts.turja.openagent.provider.custom.qualifier

import javax.inject.Qualifier

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class CustomBaseUrl

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class CustomApiKey

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class CustomJson

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class CustomClient

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class CustomRetrofit

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class CustomStreamClient
