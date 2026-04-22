package com.tanvirts.turja.openagent.provider.gemini.di

import com.tanvirts.turja.openagent.core.network.client.HttpClientConfig
import com.tanvirts.turja.openagent.core.network.client.HttpClientFactory
import com.tanvirts.turja.openagent.core.network.interceptor.AuthInterceptor
import com.tanvirts.turja.openagent.core.network.retrofit.RetrofitFactory
import com.tanvirts.turja.openagent.provider.gemini.GeminiLlmProvider
import com.tanvirts.turja.openagent.provider.gemini.api.GeminiApiService
import com.tanvirts.turja.openagent.provider.gemini.qualifier.GeminiApiKey
import com.tanvirts.turja.openagent.provider.gemini.qualifier.GeminiBaseUrl
import com.tanvirts.turja.openagent.provider.gemini.qualifier.GeminiClient
import com.tanvirts.turja.openagent.provider.gemini.qualifier.GeminiJson
import com.tanvirts.turja.openagent.provider.gemini.qualifier.GeminiRetrofit
import com.tanvirts.turja.openagent.provider.gemini.qualifier.GeminiStreamClient
import com.tanvirts.turja.openagent.provider.gemini.streaming.GeminiSseParser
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
object GeminiModule {

    @Provides
    @Singleton
    @GeminiBaseUrl
    fun provideBaseUrl(): String = "https://generativelanguage.googleapis.com"

    @Provides
    @Singleton
    @GeminiApiKey
    fun provideApiKey(): String = ""

    @Provides
    @Singleton
    @GeminiJson
    fun provideJson(): Json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        encodeDefaults = true
    }

    @Provides
    @Singleton
    @GeminiClient
    fun provideGeminiClient(
        httpClientFactory: HttpClientFactory,
        @GeminiApiKey apiKey: String
    ): OkHttpClient {
        val interceptors = mutableListOf<AuthInterceptor>()

        if (apiKey.isNotEmpty()) {
            interceptors.add(
                AuthInterceptor(
                    headerName = "x-goog-api-key",
                    valuePrefix = "",
                    credentialProvider = { apiKey }
                )
            )
        }

        val config = HttpClientConfig(
            connectTimeout = 30L,
            readTimeout = 120L,
            writeTimeout = 60L,
            connectTimeoutUnit = TimeUnit.SECONDS,
            readTimeoutUnit = TimeUnit.SECONDS,
            writeTimeoutUnit = TimeUnit.SECONDS,
            interceptors = interceptors,
            retryOnConnectionFailure = true,
            enableLogging = true
        )

        return httpClientFactory.create(config)
    }

    @Provides
    @Singleton
    @GeminiStreamClient
    fun provideStreamClient(
        httpClientFactory: HttpClientFactory,
        @GeminiApiKey apiKey: String
    ): OkHttpClient {
        val interceptors = mutableListOf<AuthInterceptor>()

        if (apiKey.isNotEmpty()) {
            interceptors.add(
                AuthInterceptor(
                    headerName = "x-goog-api-key",
                    valuePrefix = "",
                    credentialProvider = { apiKey }
                )
            )
        }

        val config = HttpClientConfig(
            connectTimeout = 30L,
            readTimeout = 300L,
            writeTimeout = 60L,
            connectTimeoutUnit = TimeUnit.SECONDS,
            readTimeoutUnit = TimeUnit.SECONDS,
            writeTimeoutUnit = TimeUnit.SECONDS,
            interceptors = interceptors,
            retryOnConnectionFailure = true,
            enableLogging = true
        )

        return httpClientFactory.create(config)
    }

    @Provides
    @Singleton
    @GeminiRetrofit
    fun provideRetrofit(
        retrofitFactory: RetrofitFactory,
        @GeminiClient geminiClient: OkHttpClient,
        @GeminiBaseUrl baseUrl: String,
        @GeminiJson json: Json
    ): Retrofit {
        return retrofitFactory.create(baseUrl, geminiClient, json)
    }

    @Provides
    @Singleton
    fun provideApiService(@GeminiRetrofit retrofit: Retrofit): GeminiApiService {
        return retrofit.create(GeminiApiService::class.java)
    }

    @Provides
    @Singleton
    fun provideSseParser(
        @GeminiStreamClient streamClient: OkHttpClient
    ): GeminiSseParser {
        return GeminiSseParser(streamClient)
    }

    @Provides
    @Singleton
    fun provideGeminiLlmProvider(
        apiService: GeminiApiService,
        sseParser: GeminiSseParser,
        @GeminiJson json: Json,
        @GeminiBaseUrl baseUrl: String,
        @GeminiStreamClient streamClient: OkHttpClient
    ): GeminiLlmProvider {
        return GeminiLlmProvider(apiService, sseParser, json, baseUrl, streamClient)
    }
}
