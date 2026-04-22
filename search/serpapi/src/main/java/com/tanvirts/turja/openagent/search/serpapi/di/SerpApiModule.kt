package com.tanvirts.turja.openagent.search.serpapi.di

import com.tanvirts.turja.openagent.core.network.client.HttpClientConfig
import com.tanvirts.turja.openagent.core.network.client.HttpClientFactory
import com.tanvirts.turja.openagent.core.network.retrofit.RetrofitFactory
import com.tanvirts.turja.openagent.search.serpapi.SerpApiSearchProvider
import com.tanvirts.turja.openagent.search.serpapi.api.SerpApiService
import com.tanvirts.turja.openagent.search.serpapi.qualifier.SerpApiApiKey
import com.tanvirts.turja.openagent.search.serpapi.qualifier.SerpApiBaseUrl
import com.tanvirts.turja.openagent.search.serpapi.qualifier.SerpApiClient
import com.tanvirts.turja.openagent.search.serpapi.qualifier.SerpApiJson
import com.tanvirts.turja.openagent.search.serpapi.qualifier.SerpApiRetrofit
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
object SerpApiModule {

    @Provides
    @Singleton
    @SerpApiBaseUrl
    fun provideBaseUrl(): String = "https://serpapi.com"

    @Provides
    @Singleton
    @SerpApiApiKey
    fun provideApiKey(): String = ""

    @Provides
    @Singleton
    @SerpApiJson
    fun provideJson(): Json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        encodeDefaults = true
    }

    @Provides
    @Singleton
    @SerpApiClient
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
    @SerpApiRetrofit
    fun provideRetrofit(
        retrofitFactory: RetrofitFactory,
        @SerpApiClient client: OkHttpClient,
        @SerpApiBaseUrl baseUrl: String,
        @SerpApiJson json: Json
    ): Retrofit = retrofitFactory.create(baseUrl, client, json)

    @Provides
    @Singleton
    fun provideApiService(@SerpApiRetrofit retrofit: Retrofit): SerpApiService =
        retrofit.create(SerpApiService::class.java)

    @Provides
    @Singleton
    fun provideSearchProvider(
        apiService: SerpApiService,
        @SerpApiApiKey apiKey: String,
        httpClientFactory: HttpClientFactory
    ): SerpApiSearchProvider {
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
        return SerpApiSearchProvider(apiService, apiKey, fetchClient)
    }
}
