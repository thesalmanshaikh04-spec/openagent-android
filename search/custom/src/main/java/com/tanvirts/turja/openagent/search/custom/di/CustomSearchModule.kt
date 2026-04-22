package com.tanvirts.turja.openagent.search.custom.di

import com.tanvirts.turja.openagent.core.network.client.HttpClientConfig
import com.tanvirts.turja.openagent.core.network.client.HttpClientFactory
import com.tanvirts.turja.openagent.core.network.interceptor.AuthInterceptor
import com.tanvirts.turja.openagent.core.network.retrofit.RetrofitFactory
import com.tanvirts.turja.openagent.search.custom.CustomSearchProvider
import com.tanvirts.turja.openagent.search.custom.api.CustomSearchApiService
import com.tanvirts.turja.openagent.search.custom.config.CustomSearchConfig
import com.tanvirts.turja.openagent.search.custom.qualifier.CustomSearchBaseUrl
import com.tanvirts.turja.openagent.search.custom.qualifier.CustomSearchClient
import com.tanvirts.turja.openagent.search.custom.qualifier.CustomSearchJson
import com.tanvirts.turja.openagent.search.custom.qualifier.CustomSearchRetrofit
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
object CustomSearchModule {

    @Provides
    @Singleton
    @CustomSearchBaseUrl
    fun provideBaseUrl(): String = ""

    @Provides
    @Singleton
    fun provideConfig(
        @CustomSearchBaseUrl baseUrl: String
    ): CustomSearchConfig = CustomSearchConfig(baseUrl = baseUrl)

    @Provides
    @Singleton
    @CustomSearchJson
    fun provideJson(): Json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        encodeDefaults = true
    }

    @Provides
    @Singleton
    @CustomSearchClient
    fun provideClient(
        httpClientFactory: HttpClientFactory,
        config: CustomSearchConfig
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

        val config2 = HttpClientConfig(
            connectTimeout = 30L,
            readTimeout = config.timeoutSeconds,
            writeTimeout = 30L,
            connectTimeoutUnit = TimeUnit.SECONDS,
            readTimeoutUnit = TimeUnit.SECONDS,
            writeTimeoutUnit = TimeUnit.SECONDS,
            interceptors = listOfNotNull(authInterceptor),
            retryOnConnectionFailure = true,
            enableLogging = true
        )
        return httpClientFactory.create(config2)
    }

    @Provides
    @Singleton
    @CustomSearchRetrofit
    fun provideRetrofit(
        retrofitFactory: RetrofitFactory,
        @CustomSearchClient client: OkHttpClient,
        config: CustomSearchConfig,
        @CustomSearchJson json: Json
    ): Retrofit {
        val baseUrl = if (config.baseUrl.isNotEmpty()) config.baseUrl else "http://localhost"
        return retrofitFactory.create(baseUrl, client, json)
    }

    @Provides
    @Singleton
    fun provideApiService(@CustomSearchRetrofit retrofit: Retrofit): CustomSearchApiService =
        retrofit.create(CustomSearchApiService::class.java)

    @Provides
    @Singleton
    fun provideSearchProvider(
        apiService: CustomSearchApiService,
        config: CustomSearchConfig,
        httpClientFactory: HttpClientFactory
    ): CustomSearchProvider {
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
        return CustomSearchProvider(apiService, config, fetchClient)
    }
}
