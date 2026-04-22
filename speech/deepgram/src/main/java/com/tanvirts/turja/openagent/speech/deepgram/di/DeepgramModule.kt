package com.tanvirts.turja.openagent.speech.deepgram.di

import com.tanvirts.turja.openagent.core.network.client.HttpClientConfig
import com.tanvirts.turja.openagent.core.network.client.HttpClientFactory
import com.tanvirts.turja.openagent.speech.api.SpeechToTextProvider
import com.tanvirts.turja.openagent.speech.deepgram.DeepgramSttProvider
import com.tanvirts.turja.openagent.speech.deepgram.qualifier.DeepgramApiKey
import com.tanvirts.turja.openagent.speech.deepgram.qualifier.DeepgramBaseUrl
import com.tanvirts.turja.openagent.speech.deepgram.qualifier.DeepgramClient
import com.tanvirts.turja.openagent.speech.deepgram.qualifier.DeepgramJson
import com.tanvirts.turja.openagent.speech.deepgram.qualifier.DeepgramStt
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
object DeepgramModule {

    @Provides
    @Singleton
    @DeepgramBaseUrl
    fun provideBaseUrl(): String = "https://api.deepgram.com"

    @Provides
    @Singleton
    @DeepgramApiKey
    fun provideApiKey(): String = ""

    @Provides
    @Singleton
    @DeepgramJson
    fun provideJson(): Json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        encodeDefaults = true
    }

    @Provides
    @Singleton
    @DeepgramClient
    fun provideDeepgramClient(
        httpClientFactory: HttpClientFactory
    ): OkHttpClient {
        val config = HttpClientConfig(
            connectTimeout = 30L,
            readTimeout = 120L,
            writeTimeout = 120L,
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
    @DeepgramStt
    fun provideDeepgramSttProvider(
        @DeepgramClient client: OkHttpClient,
        @DeepgramJson json: Json,
        @DeepgramBaseUrl baseUrl: String,
        @DeepgramApiKey apiKey: String
    ): SpeechToTextProvider = DeepgramSttProvider(client, json, baseUrl, apiKey)
}
