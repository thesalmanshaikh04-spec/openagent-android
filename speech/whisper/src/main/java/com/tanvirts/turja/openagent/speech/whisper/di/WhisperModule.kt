package com.tanvirts.turja.openagent.speech.whisper.di

import com.tanvirts.turja.openagent.core.network.client.HttpClientConfig
import com.tanvirts.turja.openagent.core.network.client.HttpClientFactory
import com.tanvirts.turja.openagent.core.network.interceptor.AuthInterceptor
import com.tanvirts.turja.openagent.speech.api.SpeechToTextProvider
import com.tanvirts.turja.openagent.speech.whisper.WhisperSttProvider
import com.tanvirts.turja.openagent.speech.whisper.qualifier.WhisperApiKey
import com.tanvirts.turja.openagent.speech.whisper.qualifier.WhisperBaseUrl
import com.tanvirts.turja.openagent.speech.whisper.qualifier.WhisperClient
import com.tanvirts.turja.openagent.speech.whisper.qualifier.WhisperJson
import com.tanvirts.turja.openagent.speech.whisper.qualifier.WhisperStt
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object WhisperModule {

    @Provides
    @Singleton
    @WhisperBaseUrl
    fun provideBaseUrl(): String = "https://api.openai.com"

    @Provides
    @Singleton
    @WhisperApiKey
    fun provideApiKey(): String = ""

    @Provides
    @Singleton
    @WhisperJson
    fun provideJson(): Json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        encodeDefaults = true
    }

    @Provides
    @Singleton
    @WhisperClient
    fun provideWhisperClient(
        httpClientFactory: HttpClientFactory,
        @WhisperApiKey apiKey: String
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
            writeTimeout = 120L,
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
    @WhisperStt
    fun provideWhisperSttProvider(
        @WhisperClient client: OkHttpClient,
        @WhisperJson json: Json,
        @WhisperBaseUrl baseUrl: String
    ): SpeechToTextProvider = WhisperSttProvider(client, json, baseUrl)
}
