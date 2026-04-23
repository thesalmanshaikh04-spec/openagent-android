package com.tanvirts.turja.openagent.core.mcp.di

import com.tanvirts.turja.openagent.core.mcp.McpClient
import com.tanvirts.turja.openagent.core.mcp.McpWebSocketClient
import com.tanvirts.turja.openagent.core.mcp.qualifier.McpClientQualifier
import com.tanvirts.turja.openagent.core.mcp.qualifier.McpJson
import com.tanvirts.turja.openagent.core.network.client.HttpClientConfig
import com.tanvirts.turja.openagent.core.network.client.HttpClientFactory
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
object McpModule {

    @Provides
    @Singleton
    @McpJson
    fun provideJson(): Json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        encodeDefaults = true
        explicitNulls = false
    }

    @Provides
    @Singleton
    @McpClientQualifier
    fun provideOkHttpClient(
        httpClientFactory: HttpClientFactory
    ): OkHttpClient {
        val config = HttpClientConfig(
            connectTimeout = 15L,
            readTimeout = 0L,
            writeTimeout = 30L,
            connectTimeoutUnit = TimeUnit.SECONDS,
            readTimeoutUnit = TimeUnit.MILLISECONDS,
            writeTimeoutUnit = TimeUnit.SECONDS,
            retryOnConnectionFailure = true,
            enableLogging = true
        )
        return httpClientFactory.create(config)
    }

    @Provides
    @Singleton
    fun provideMcpClient(
        @McpClientQualifier client: OkHttpClient,
        @McpJson json: Json
    ): McpClient = McpWebSocketClient(client, json)
}
