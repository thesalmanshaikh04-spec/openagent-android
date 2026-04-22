package com.tanvirts.turja.openagent.search.brave.di

import com.tanvirts.turja.openagent.core.network.client.HttpClientConfig
import com.tanvirts.turja.openagent.core.network.client.HttpClientFactory
import com.tanvirts.turja.openagent.core.network.interceptor.AuthInterceptor
import com.tanvirts.turja.openagent.core.network.retrofit.RetrofitFactory
import com.tanvirts.turja.openagent.search.brave.BraveSearchProvider
import com.tanvirts.turja.openagent.search.brave.api.BraveApiService
import com.tanvirts.turja.openagent.search.brave.qualifier.BraveApiKey
import com.tanvirts.turja.openagent.search.brave.qualifier.BraveBaseUrl
import com.tanvirts.turja.openagent.search.brave.qualifier.BraveClient
import com.tanvirts.turja.openagent.search.brave.qualifier.BraveJson
import com.tanvirts.turja.openagent.search.brave.qualifier.BraveRetrofit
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
object BraveModule {

    @Provides
    @Singleton
    @BraveBaseUrl
    fun provideBaseUrl(): String = "https://api.search.brave.com/res/v1/"

    @Provides
    @Singleton
    @BraveApiKey
    fun provideApiKey(): String = ""

    @Provides
    @Singleton
    @BraveJson
    fun provideJson(): Json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        encodeDefaults = true
    }

    @Provides
    @Singleton
    @BraveClient
    fun provideClient(
        httpClientFactory: HttpClientFactory,
        @BraveApiKey apiKey: String
    ): OkHttpClient {
        val authInterceptor = if (apiKey.isNotEmpty()) {
            AuthInterceptor(
                headerName = "X-Subscription-Token",
                valuePrefix = "",
                credentialProvider = { apiKey }
            )
        } else {
            null
        }

        val config = HttpClientConfig(
            connectTimeout = 30L,
            readTimeout = 60L,
            writeTimeout = 30L,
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
    @BraveRetrofit
    fun provideRetrofit(
        retrofitFactory: RetrofitFactory,
        @BraveClient client: OkHttpClient,
        @BraveBaseUrl baseUrl: String,
        @BraveJson json: Json
    ): Retrofit = retrofitFactory.create(baseUrl, client, json)

    @Provides
    @Singleton
    fun provideApiService(@BraveRetrofit retrofit: Retrofit): BraveApiService =
        retrofit.create(BraveApiService::class.java)

    @Provides
    @Singleton
    fun provideSearchProvider(
        apiService: BraveApiService,
        httpClientFactory: HttpClientFactory
    ): BraveSearchProvider {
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
        return BraveSearchProvider(apiService, fetchClient)
    }
}
