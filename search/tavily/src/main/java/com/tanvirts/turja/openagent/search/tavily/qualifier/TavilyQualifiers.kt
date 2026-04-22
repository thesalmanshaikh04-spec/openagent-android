package com.tanvirts.turja.openagent.search.tavily.qualifier

import javax.inject.Qualifier

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class TavilyBaseUrl

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class TavilyApiKey

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class TavilyJson

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class TavilyClient

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class TavilyRetrofit
