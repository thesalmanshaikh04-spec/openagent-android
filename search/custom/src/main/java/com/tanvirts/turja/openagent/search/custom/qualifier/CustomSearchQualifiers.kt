package com.tanvirts.turja.openagent.search.custom.qualifier

import javax.inject.Qualifier

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class CustomSearchBaseUrl

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class CustomSearchApiKey

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class CustomSearchJson

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class CustomSearchClient

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class CustomSearchRetrofit
