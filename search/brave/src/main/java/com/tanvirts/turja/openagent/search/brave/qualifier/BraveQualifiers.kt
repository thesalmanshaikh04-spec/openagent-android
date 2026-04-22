package com.tanvirts.turja.openagent.search.brave.qualifier

import javax.inject.Qualifier

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class BraveBaseUrl

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class BraveApiKey

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class BraveJson

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class BraveClient

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class BraveRetrofit
