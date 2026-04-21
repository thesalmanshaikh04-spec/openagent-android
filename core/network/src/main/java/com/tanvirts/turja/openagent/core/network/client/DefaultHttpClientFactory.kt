package com.tanvirts.turja.openagent.core.network.client

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import javax.inject.Inject

class DefaultHttpClientFactory @Inject constructor() : HttpClientFactory {

    override fun create(config: HttpClientConfig): OkHttpClient {
        return OkHttpClient.Builder().apply {
            connectTimeout(config.connectTimeout, config.connectTimeoutUnit)
            readTimeout(config.readTimeout, config.readTimeoutUnit)
            writeTimeout(config.writeTimeout, config.writeTimeoutUnit)
            retryOnConnectionFailure(config.retryOnConnectionFailure)

            if (config.enableLogging) {
                addInterceptor(
                    HttpLoggingInterceptor().apply {
                        level = HttpLoggingInterceptor.Level.BODY
                        redactHeader("Authorization")
                        redactHeader("Cookie")
                        redactHeader("Set-Cookie")
                        redactHeader("X-Api-Key")
                    }
                )
            }

            config.interceptors.forEach { addInterceptor(it) }
            config.networkInterceptors.forEach { addNetworkInterceptor(it) }

            config.certificatePinner?.let { certificatePinner(it) }
        }.build()
    }
}
