package com.tanvirts.turja.openagent.search.duckduckgo.di

import com.tanvirts.turja.openagent.core.network.client.HttpClientConfig
import com.tanvirts.turja.openagent.core.network.client.HttpClientFactory
import com.tanvirts.turja.openagent.search.duckduckgo.DuckDuckGoSearchProvider
import com.tanvirts.turja.openagent.search.duckduckgo.api.DefaultDuckDuckGoApiService
import com.tanvirts.turja.openagent.search.duckduckgo.qualifier.DuckDuckGoClient
import com.tanvirts.turja.openagent.search.duckduckgo.qualifier.DuckDuckGoUserAgent
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal object DuckDuckGoModule {

    /**
     * Browser-like User-Agent. DuckDuckGo's HTML endpoint occasionally 4xx's
     * non-browser clients; a real Android Chrome UA avoids that.
     */
    @Provides
    @Singleton
    @DuckDuckGoUserAgent
    fun provideUserAgent(): String =
        "Mozilla/5.0 (Linux; Android 15; Pixel 9) AppleWebKit/537.36 " +
            "(KHTML, like Gecko) Chrome/130.0.0.0 Mobile Safari/537.36"

    /**
     * Dedicated OkHttp client for the DuckDuckGo HTML endpoint. Shorter
     * timeouts than the other providers because the HTML endpoint is fast and
     * we'd rather fail fast than hang the research pipeline.
     */
    @Provides
    @Singleton
    @DuckDuckGoClient
    fun provideSearchClient(
        httpClientFactory: HttpClientFactory,
        @DuckDuckGoUserAgent userAgent: String,
    ): OkHttpClient {
        val config = HttpClientConfig(
            connectTimeout = 10L,
            readTimeout = 20L,
            writeTimeout = 20L,
            connectTimeoutUnit = TimeUnit.SECONDS,
            readTimeoutUnit = TimeUnit.SECONDS,
            writeTimeoutUnit = TimeUnit.SECONDS,
            retryOnConnectionFailure = true,
            enableLogging = true,
            interceptors = listOf(
                Interceptor { chain ->
                    val req = chain.request().newBuilder()
                        .header("User-Agent", userAgent)
                        .build()
                    chain.proceed(req)
                }
            )
        )
        return httpClientFactory.create(config)
    }

    @Provides
    @Singleton
    fun provideApiService(
        @DuckDuckGoClient client: OkHttpClient,
        @DuckDuckGoUserAgent userAgent: String,
    ): DefaultDuckDuckGoApiService = DefaultDuckDuckGoApiService(client, userAgent)
    @Provides
    @Singleton
    fun provideSearchProvider(
        apiService: DefaultDuckDuckGoApiService,
        httpClientFactory: HttpClientFactory,
    ): DuckDuckGoSearchProvider {
        val fetchClient = httpClientFactory.create(
            HttpClientConfig(
                connectTimeout = 30L,
                readTimeout = 60L,
                writeTimeout = 30L,
                connectTimeoutUnit = TimeUnit.SECONDS,
                readTimeoutUnit = TimeUnit.SECONDS,
                writeTimeoutUnit = TimeUnit.SECONDS,
                retryOnConnectionFailure = true,
                enableLogging = true
            )
        )
        return DuckDuckGoSearchProvider(apiService, fetchClient)
    }
}
