package com.tanvirts.turja.openagent.search.serpapi.qualifier

import javax.inject.Qualifier

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class SerpApiBaseUrl

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class SerpApiApiKey

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class SerpApiJson

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class SerpApiClient

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class SerpApiRetrofit
