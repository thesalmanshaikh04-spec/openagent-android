package com.tanvirts.turja.openagent.core.network.client

import okhttp3.Interceptor
import okhttp3.CertificatePinner
import java.util.concurrent.TimeUnit

data class HttpClientConfig(
    val connectTimeout: Long = 30L,
    val readTimeout: Long = 60L,
    val writeTimeout: Long = 60L,
    val connectTimeoutUnit: TimeUnit = TimeUnit.SECONDS,
    val readTimeoutUnit: TimeUnit = TimeUnit.SECONDS,
    val writeTimeoutUnit: TimeUnit = TimeUnit.SECONDS,
    val interceptors: List<Interceptor> = emptyList(),
    val networkInterceptors: List<Interceptor> = emptyList(),
    val certificatePinner: CertificatePinner? = null,
    val retryOnConnectionFailure: Boolean = true,
    val enableLogging: Boolean = true
)
