package com.tanvirts.turja.openagent.speech.tts_cloud.di

import com.tanvirts.turja.openagent.core.network.client.HttpClientConfig
import com.tanvirts.turja.openagent.core.network.client.HttpClientFactory
import com.tanvirts.turja.openagent.core.network.interceptor.AuthInterceptor
import com.tanvirts.turja.openagent.speech.api.TextToSpeechProvider
import com.tanvirts.turja.openagent.speech.tts_cloud.TtsCloudProvider
import com.tanvirts.turja.openagent.speech.tts_cloud.qualifier.TtsCloudApiKey
import com.tanvirts.turja.openagent.speech.tts_cloud.qualifier.TtsCloudBaseUrl
import com.tanvirts.turja.openagent.speech.tts_cloud.qualifier.TtsCloudClient
import com.tanvirts.turja.openagent.speech.tts_cloud.qualifier.TtsCloudJson
import com.tanvirts.turja.openagent.speech.tts_cloud.qualifier.CloudTts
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
object TtsCloudModule {

    @Provides
    @Singleton
    @TtsCloudBaseUrl
    fun provideBaseUrl(): String = "https://api.openai.com"

    @Provides
    @Singleton
    @TtsCloudApiKey
    fun provideApiKey(): String = ""

    @Provides
    @Singleton
    @TtsCloudJson
    fun provideJson(): Json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        encodeDefaults = true
    }

    @Provides
    @Singleton
    @TtsCloudClient
    fun provideTtsCloudClient(
        httpClientFactory: HttpClientFactory,
        @TtsCloudApiKey apiKey: String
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
    @CloudTts
    fun provideTtsCloudProvider(
        @TtsCloudClient client: OkHttpClient,
        @TtsCloudJson json: Json,
        @TtsCloudBaseUrl baseUrl: String
    ): TextToSpeechProvider = TtsCloudProvider(client, json, baseUrl)
}
