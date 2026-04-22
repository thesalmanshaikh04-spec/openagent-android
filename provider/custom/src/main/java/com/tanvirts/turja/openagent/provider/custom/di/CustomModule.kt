package com.tanvirts.turja.openagent.provider.custom.di

import com.tanvirts.turja.openagent.core.network.client.HttpClientConfig
import com.tanvirts.turja.openagent.core.network.client.HttpClientFactory
import com.tanvirts.turja.openagent.core.network.interceptor.AuthInterceptor
import com.tanvirts.turja.openagent.core.network.retrofit.RetrofitFactory
import com.tanvirts.turja.openagent.provider.custom.CustomLlmProvider
import com.tanvirts.turja.openagent.provider.custom.api.CustomApiService
import com.tanvirts.turja.openagent.provider.custom.config.CustomProviderConfig
import com.tanvirts.turja.openagent.provider.custom.qualifier.CustomApiKey
import com.tanvirts.turja.openagent.provider.custom.qualifier.CustomBaseUrl
import com.tanvirts.turja.openagent.provider.custom.qualifier.CustomClient
import com.tanvirts.turja.openagent.provider.custom.qualifier.CustomJson
import com.tanvirts.turja.openagent.provider.custom.qualifier.CustomRetrofit
import com.tanvirts.turja.openagent.provider.custom.qualifier.CustomStreamClient
import com.tanvirts.turja.openagent.provider.custom.streaming.CustomSseParser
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
object CustomModule {

    @Provides
    @Singleton
    @CustomBaseUrl
    fun provideBaseUrl(): String = ""

    @Provides
    @Singleton
    @CustomApiKey
    fun provideApiKey(): String = ""

    @Provides
    @Singleton
    @CustomJson
    fun provideJson(): Json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        encodeDefaults = true
    }

    @Provides
    @Singleton
    fun provideCustomProviderConfig(
        @CustomBaseUrl baseUrl: String,
        @CustomApiKey apiKey: String
    ): CustomProviderConfig = CustomProviderConfig(
        baseUrl = baseUrl,
        apiKey = apiKey
    )

    @Provides
    @Singleton
    @CustomClient
    fun provideCustomClient(
        httpClientFactory: HttpClientFactory,
        config: CustomProviderConfig
    ): OkHttpClient {
        val authInterceptor = if (config.apiKey.isNotEmpty()) {
            AuthInterceptor(
                headerName = config.authHeaderName,
                valuePrefix = config.authValuePrefix,
                credentialProvider = { config.apiKey }
            )
        } else {
            null
        }

        val clientConfig = HttpClientConfig(
            connectTimeout = config.connectTimeoutSeconds,
            readTimeout = config.readTimeoutSeconds,
            writeTimeout = config.writeTimeoutSeconds,
            connectTimeoutUnit = TimeUnit.SECONDS,
            readTimeoutUnit = TimeUnit.SECONDS,
            writeTimeoutUnit = TimeUnit.SECONDS,
            interceptors = listOfNotNull(authInterceptor),
            retryOnConnectionFailure = true,
            enableLogging = true
        )

        return httpClientFactory.create(clientConfig)
    }

    @Provides
    @Singleton
    @CustomStreamClient
    fun provideStreamClient(
        httpClientFactory: HttpClientFactory,
        config: CustomProviderConfig
    ): OkHttpClient {
        val authInterceptor = if (config.apiKey.isNotEmpty()) {
            AuthInterceptor(
                headerName = config.authHeaderName,
                valuePrefix = config.authValuePrefix,
                credentialProvider = { config.apiKey }
            )
        } else {
            null
        }

        val clientConfig = HttpClientConfig(
            connectTimeout = config.connectTimeoutSeconds,
            readTimeout = config.readTimeoutSeconds * 2,
            writeTimeout = config.writeTimeoutSeconds,
            connectTimeoutUnit = TimeUnit.SECONDS,
            readTimeoutUnit = TimeUnit.SECONDS,
            writeTimeoutUnit = TimeUnit.SECONDS,
            interceptors = listOfNotNull(authInterceptor),
            retryOnConnectionFailure = true,
            enableLogging = true
        )

        return httpClientFactory.create(clientConfig)
    }

    @Provides
    @Singleton
    @CustomRetrofit
    fun provideRetrofit(
        retrofitFactory: RetrofitFactory,
        @CustomClient customClient: OkHttpClient,
        @CustomBaseUrl baseUrl: String,
        @CustomJson json: Json
    ): Retrofit {
        val effectiveBaseUrl = baseUrl.ifEmpty { "http://localhost" }
        return retrofitFactory.create(effectiveBaseUrl, customClient, json)
    }

    @Provides
    @Singleton
    fun provideApiService(@CustomRetrofit retrofit: Retrofit): CustomApiService {
        return retrofit.create(CustomApiService::class.java)
    }

    @Provides
    @Singleton
    fun provideSseParser(
        @CustomStreamClient streamClient: OkHttpClient
    ): CustomSseParser {
        return CustomSseParser(streamClient)
    }

    @Provides
    @Singleton
    fun provideCustomLlmProvider(
        apiService: CustomApiService,
        sseParser: CustomSseParser,
        @CustomJson json: Json,
        config: CustomProviderConfig,
        @CustomStreamClient streamClient: OkHttpClient
    ): CustomLlmProvider {
        return CustomLlmProvider(apiService, sseParser, json, config, streamClient)
    }
}
