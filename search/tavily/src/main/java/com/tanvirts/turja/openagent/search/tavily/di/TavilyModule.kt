package com.tanvirts.turja.openagent.search.tavily.di

import com.tanvirts.turja.openagent.core.network.client.HttpClientConfig
import com.tanvirts.turja.openagent.core.network.client.HttpClientFactory
import com.tanvirts.turja.openagent.core.network.retrofit.RetrofitFactory
import com.tanvirts.turja.openagent.search.tavily.TavilySearchProvider
import com.tanvirts.turja.openagent.search.tavily.api.TavilyApiService
import com.tanvirts.turja.openagent.search.tavily.qualifier.TavilyApiKey
import com.tanvirts.turja.openagent.search.tavily.qualifier.TavilyBaseUrl
import com.tanvirts.turja.openagent.search.tavily.qualifier.TavilyClient
import com.tanvirts.turja.openagent.search.tavily.qualifier.TavilyJson
import com.tanvirts.turja.openagent.search.tavily.qualifier.TavilyRetrofit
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
object TavilyModule {

    @Provides
    @Singleton
    @TavilyBaseUrl
    fun provideBaseUrl(): String = "https://api.tavily.com"

    @Provides
    @Singleton
    @TavilyApiKey
    fun provideApiKey(): String = ""

    @Provides
    @Singleton
    @TavilyJson
    fun provideJson(): Json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        encodeDefaults = true
    }

    @Provides
    @Singleton
    @TavilyClient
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
    @TavilyRetrofit
    fun provideRetrofit(
        retrofitFactory: RetrofitFactory,
        @TavilyClient client: OkHttpClient,
        @TavilyBaseUrl baseUrl: String,
        @TavilyJson json: Json
    ): Retrofit = retrofitFactory.create(baseUrl, client, json)

    @Provides
    @Singleton
    fun provideApiService(@TavilyRetrofit retrofit: Retrofit): TavilyApiService =
        retrofit.create(TavilyApiService::class.java)

    @Provides
    @Singleton
    fun provideSearchProvider(
        apiService: TavilyApiService,
        @TavilyApiKey apiKey: String,
        fetcher: com.tanvirts.turja.openagent.core.network.html.HtmlContentFetcher,
    ): TavilySearchProvider = TavilySearchProvider(apiService, apiKey, fetcher)
}
