package com.tanvirts.turja.openagent.search.searxng.di

import com.tanvirts.turja.openagent.core.network.client.HttpClientConfig
import com.tanvirts.turja.openagent.core.network.client.HttpClientFactory
import com.tanvirts.turja.openagent.core.network.retrofit.RetrofitFactory
import com.tanvirts.turja.openagent.search.searxng.SearXngSearchProvider
import com.tanvirts.turja.openagent.search.searxng.api.SearXngApiService
import com.tanvirts.turja.openagent.search.searxng.qualifier.SearXngBaseUrl
import com.tanvirts.turja.openagent.search.searxng.qualifier.SearXngClient
import com.tanvirts.turja.openagent.search.searxng.qualifier.SearXngJson
import com.tanvirts.turja.openagent.search.searxng.qualifier.SearXngRetrofit
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object SearXngModule {

    @Provides
    @Singleton
    @SearXngBaseUrl
    fun provideBaseUrl(): String = "http://localhost:8888"

    @Provides
    @Singleton
    @SearXngJson
    fun provideJson(): Json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        encodeDefaults = true
    }

    @Provides
    @Singleton
    @SearXngClient
    fun provideClient(httpClientFactory: HttpClientFactory): OkHttpClient {
        val config = HttpClientConfig(
            connectTimeout = 30L,
            readTimeout = 60L,
            writeTimeout = 30L,
            connectTimeoutUnit = TimeUnit.SECONDS,
            readTimeoutUnit = TimeUnit.SECONDS,
            writeTimeoutUnit = TimeUnit.SECONDS,
            retryOnConnectionFailure = true,
            enableLogging = true
        )
        return httpClientFactory.create(config)
    }

    @Provides
    @Singleton
    @SearXngRetrofit
    fun provideRetrofit(
        retrofitFactory: RetrofitFactory,
        @SearXngClient client: OkHttpClient,
        @SearXngBaseUrl baseUrl: String,
        @SearXngJson json: Json
    ): Retrofit = retrofitFactory.create(baseUrl, client, json)

    @Provides
    @Singleton
    fun provideApiService(@SearXngRetrofit retrofit: Retrofit): SearXngApiService =
        retrofit.create(SearXngApiService::class.java)

    @Provides
    @Singleton
    fun provideSearchProvider(
        apiService: SearXngApiService,
        httpClientFactory: HttpClientFactory
    ): SearXngSearchProvider {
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
        return SearXngSearchProvider(apiService, fetchClient)
    }
}
