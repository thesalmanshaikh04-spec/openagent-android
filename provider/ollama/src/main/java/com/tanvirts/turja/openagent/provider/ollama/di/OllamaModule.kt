package com.tanvirts.turja.openagent.provider.ollama.di

import com.tanvirts.turja.openagent.core.network.client.HttpClientConfig
import com.tanvirts.turja.openagent.core.network.client.HttpClientFactory
import com.tanvirts.turja.openagent.core.network.retrofit.RetrofitFactory
import com.tanvirts.turja.openagent.provider.ollama.OllamaLlmProvider
import com.tanvirts.turja.openagent.provider.ollama.api.OllamaApiService
import com.tanvirts.turja.openagent.provider.ollama.qualifier.OllamaApiKey
import com.tanvirts.turja.openagent.provider.ollama.qualifier.OllamaBaseUrl
import com.tanvirts.turja.openagent.provider.ollama.qualifier.OllamaClient
import com.tanvirts.turja.openagent.provider.ollama.qualifier.OllamaJson
import com.tanvirts.turja.openagent.provider.ollama.qualifier.OllamaRetrofit
import com.tanvirts.turja.openagent.provider.ollama.qualifier.OllamaStreamClient
import com.tanvirts.turja.openagent.provider.ollama.streaming.OllamaSseParser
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
object OllamaModule {

    @Provides
    @Singleton
    @OllamaBaseUrl
    fun provideBaseUrl(): String = "http://localhost:11434"

    @Provides
    @Singleton
    @OllamaApiKey
    fun provideApiKey(): String = "ollama"

    @Provides
    @Singleton
    @OllamaJson
    fun provideJson(): Json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        encodeDefaults = true
    }

    @Provides
    @Singleton
    @OllamaClient
    fun provideOllamaClient(
        httpClientFactory: HttpClientFactory
    ): OkHttpClient {
        val config = HttpClientConfig(
            connectTimeout = 30L,
            readTimeout = 300L,
            writeTimeout = 60L,
            connectTimeoutUnit = TimeUnit.SECONDS,
            readTimeoutUnit = TimeUnit.SECONDS,
            writeTimeoutUnit = TimeUnit.SECONDS,
            interceptors = emptyList(),
            retryOnConnectionFailure = true,
            enableLogging = true
        )
        return httpClientFactory.create(config)
    }

    @Provides
    @Singleton
    @OllamaStreamClient
    fun provideStreamClient(
        httpClientFactory: HttpClientFactory
    ): OkHttpClient {
        val config = HttpClientConfig(
            connectTimeout = 30L,
            readTimeout = 600L,
            writeTimeout = 60L,
            connectTimeoutUnit = TimeUnit.SECONDS,
            readTimeoutUnit = TimeUnit.SECONDS,
            writeTimeoutUnit = TimeUnit.SECONDS,
            interceptors = emptyList(),
            retryOnConnectionFailure = true,
            enableLogging = true
        )
        return httpClientFactory.create(config)
    }

    @Provides
    @Singleton
    @OllamaRetrofit
    fun provideRetrofit(
        retrofitFactory: RetrofitFactory,
        @OllamaClient ollamaClient: OkHttpClient,
        @OllamaBaseUrl baseUrl: String,
        @OllamaJson json: Json
    ): Retrofit {
        return retrofitFactory.create(baseUrl, ollamaClient, json)
    }

    @Provides
    @Singleton
    fun provideApiService(@OllamaRetrofit retrofit: Retrofit): OllamaApiService {
        return retrofit.create(OllamaApiService::class.java)
    }

    @Provides
    @Singleton
    fun provideSseParser(
        @OllamaStreamClient streamClient: OkHttpClient
    ): OllamaSseParser {
        return OllamaSseParser(streamClient)
    }

    @Provides
    @Singleton
    fun provideOllamaLlmProvider(
        apiService: OllamaApiService,
        sseParser: OllamaSseParser,
        @OllamaJson json: Json,
        @OllamaBaseUrl baseUrl: String,
        @OllamaStreamClient streamClient: OkHttpClient
    ): OllamaLlmProvider {
        return OllamaLlmProvider(apiService, sseParser, json, baseUrl, streamClient)
    }
}
