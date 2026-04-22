package com.tanvirts.turja.openagent.search.searxng.qualifier

import javax.inject.Qualifier

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class SearXngBaseUrl

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class SearXngJson

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class SearXngClient

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class SearXngRetrofit
