package com.tanvirts.turja.openagent.provider.anthropic.di

import com.tanvirts.turja.openagent.core.network.client.HttpClientConfig
import com.tanvirts.turja.openagent.core.network.client.HttpClientFactory
import com.tanvirts.turja.openagent.core.network.interceptor.AuthInterceptor
import com.tanvirts.turja.openagent.core.network.retrofit.RetrofitFactory
import com.tanvirts.turja.openagent.provider.anthropic.AnthropicLlmProvider
import com.tanvirts.turja.openagent.provider.anthropic.api.AnthropicApiService
import com.tanvirts.turja.openagent.provider.anthropic.qualifier.AnthropicApiKey
import com.tanvirts.turja.openagent.provider.anthropic.qualifier.AnthropicBaseUrl
import com.tanvirts.turja.openagent.provider.anthropic.qualifier.AnthropicClient
import com.tanvirts.turja.openagent.provider.anthropic.qualifier.AnthropicJson
import com.tanvirts.turja.openagent.provider.anthropic.qualifier.AnthropicRetrofit
import com.tanvirts.turja.openagent.provider.anthropic.qualifier.AnthropicStreamClient
import com.tanvirts.turja.openagent.provider.anthropic.streaming.AnthropicSseParser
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
object AnthropicModule {

    @Provides
    @Singleton
    @AnthropicBaseUrl
    fun provideBaseUrl(): String = "https://api.anthropic.com"

    @Provides
    @Singleton
    @AnthropicApiKey
    fun provideApiKey(): String = ""

    @Provides
    @Singleton
    @AnthropicJson
    fun provideJson(): Json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        encodeDefaults = true
    }

    @Provides
    @Singleton
    @AnthropicClient
    fun provideAnthropicClient(
        httpClientFactory: HttpClientFactory,
        @AnthropicApiKey apiKey: String
    ): OkHttpClient {
        val interceptors = mutableListOf<AuthInterceptor>()

        interceptors.add(
            AuthInterceptor(
                headerName = "x-api-key",
                valuePrefix = "",
                credentialProvider = { apiKey }
            )
        )
        interceptors.add(
            AuthInterceptor(
                headerName = "anthropic-version",
                valuePrefix = "",
                credentialProvider = { "2023-06-01" }
            )
        )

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
    @AnthropicStreamClient
    fun provideStreamClient(
        httpClientFactory: HttpClientFactory,
        @AnthropicApiKey apiKey: String
    ): OkHttpClient {
        val interceptors = mutableListOf<AuthInterceptor>()

        interceptors.add(
            AuthInterceptor(
                headerName = "x-api-key",
                valuePrefix = "",
                credentialProvider = { apiKey }
            )
        )
        interceptors.add(
            AuthInterceptor(
                headerName = "anthropic-version",
                valuePrefix = "",
                credentialProvider = { "2023-06-01" }
            )
        )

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
    @AnthropicRetrofit
    fun provideRetrofit(
        retrofitFactory: RetrofitFactory,
        @AnthropicClient anthropicClient: OkHttpClient,
        @AnthropicBaseUrl baseUrl: String,
        @AnthropicJson json: Json
    ): Retrofit {
        return retrofitFactory.create(baseUrl, anthropicClient, json)
    }

    @Provides
    @Singleton
    fun provideApiService(@AnthropicRetrofit retrofit: Retrofit): AnthropicApiService {
        return retrofit.create(AnthropicApiService::class.java)
    }

    @Provides
    @Singleton
    fun provideSseParser(
        @AnthropicStreamClient streamClient: OkHttpClient
    ): AnthropicSseParser {
        return AnthropicSseParser(streamClient)
    }

    @Provides
    @Singleton
    fun provideAnthropicLlmProvider(
        apiService: AnthropicApiService,
        sseParser: AnthropicSseParser,
        @AnthropicJson json: Json,
        @AnthropicBaseUrl baseUrl: String,
        @AnthropicStreamClient streamClient: OkHttpClient
    ): AnthropicLlmProvider {
        return AnthropicLlmProvider(apiService, sseParser, json, baseUrl, streamClient)
    }
}
