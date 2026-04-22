package com.tanvirts.turja.openagent.provider.openai.di

import com.tanvirts.turja.openagent.core.network.client.HttpClientConfig
import com.tanvirts.turja.openagent.core.network.client.HttpClientFactory
import com.tanvirts.turja.openagent.core.network.interceptor.AuthInterceptor
import com.tanvirts.turja.openagent.core.network.retrofit.RetrofitFactory
import com.tanvirts.turja.openagent.provider.openai.OpenAiLlmProvider
import com.tanvirts.turja.openagent.provider.openai.api.OpenAiApiService
import com.tanvirts.turja.openagent.provider.openai.streaming.OpenAiSseParser
import com.tanvirts.turja.openagent.provider.openai.qualifier.OpenAiApiKey
import com.tanvirts.turja.openagent.provider.openai.qualifier.OpenAiBaseUrl
import com.tanvirts.turja.openagent.provider.openai.qualifier.OpenAiClient
import com.tanvirts.turja.openagent.provider.openai.qualifier.OpenAiRetrofit
import com.tanvirts.turja.openagent.provider.openai.qualifier.OpenAiStreamClient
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
object OpenAiModule {

    @Provides
    @Singleton
    @OpenAiBaseUrl
    fun provideBaseUrl(): String = "https://api.openai.com"

    @Provides
    @Singleton
    @OpenAiApiKey
    fun provideApiKey(): String = ""

    @Provides
    @Singleton
    fun provideJson(): Json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        encodeDefaults = true
    }

    @Provides
    @Singleton
    @OpenAiClient
    fun provideOpenAiClient(
        httpClientFactory: HttpClientFactory,
        @OpenAiApiKey apiKey: String
    ): OkHttpClient {
        val authInterceptor = if (apiKey.isNotEmpty()) {
            AuthInterceptor(
                headerName = "Authorization",
                valuePrefix = "Bearer ",
                credentialProvider = { apiKey }
            )
        } else {
            null
        }

        val config = HttpClientConfig(
            connectTimeout = 30L,
            readTimeout = 120L,
            writeTimeout = 60L,
            connectTimeoutUnit = TimeUnit.SECONDS,
            readTimeoutUnit = TimeUnit.SECONDS,
            writeTimeoutUnit = TimeUnit.SECONDS,
            interceptors = listOfNotNull(authInterceptor),
            retryOnConnectionFailure = true,
            enableLogging = true
        )

        return httpClientFactory.create(config)
    }

    @Provides
    @Singleton
    @OpenAiStreamClient
    fun provideStreamClient(
        httpClientFactory: HttpClientFactory,
        @OpenAiApiKey apiKey: String
    ): OkHttpClient {
        val authInterceptor = if (apiKey.isNotEmpty()) {
            AuthInterceptor(
                headerName = "Authorization",
                valuePrefix = "Bearer ",
                credentialProvider = { apiKey }
            )
        } else {
            null
        }

        val config = HttpClientConfig(
            connectTimeout = 30L,
            readTimeout = 300L,
            writeTimeout = 60L,
            connectTimeoutUnit = TimeUnit.SECONDS,
            readTimeoutUnit = TimeUnit.SECONDS,
            writeTimeoutUnit = TimeUnit.SECONDS,
            interceptors = listOfNotNull(authInterceptor),
            retryOnConnectionFailure = true,
            enableLogging = true
        )

        return httpClientFactory.create(config)
    }

    @Provides
    @Singleton
    @OpenAiRetrofit
    fun provideRetrofit(
        retrofitFactory: RetrofitFactory,
        @OpenAiClient openAiClient: OkHttpClient,
        @OpenAiBaseUrl baseUrl: String,
        json: Json
    ): Retrofit {
        return retrofitFactory.create(baseUrl, openAiClient, json)
    }

    @Provides
    @Singleton
    fun provideApiService(@OpenAiRetrofit retrofit: Retrofit): OpenAiApiService {
        return retrofit.create(OpenAiApiService::class.java)
    }

    @Provides
    @Singleton
    fun provideSseParser(
        @OpenAiStreamClient streamClient: OkHttpClient
    ): OpenAiSseParser {
        return OpenAiSseParser(streamClient)
    }

    @Provides
    @Singleton
    fun provideOpenAiLlmProvider(
        apiService: OpenAiApiService,
        sseParser: OpenAiSseParser,
        json: Json,
        @OpenAiBaseUrl baseUrl: String,
        @OpenAiStreamClient streamClient: OkHttpClient
    ): OpenAiLlmProvider {
        return OpenAiLlmProvider(apiService, sseParser, json, baseUrl, streamClient)
    }
}
