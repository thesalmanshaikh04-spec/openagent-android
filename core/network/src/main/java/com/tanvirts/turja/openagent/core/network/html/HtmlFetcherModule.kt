package com.tanvirts.turja.openagent.core.network.html

import com.tanvirts.turja.openagent.core.network.client.HttpClientConfig
import com.tanvirts.turja.openagent.core.network.client.HttpClientFactory
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import java.util.concurrent.TimeUnit
import javax.inject.Qualifier
import javax.inject.Singleton

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class HtmlFetchClient

@Module
@InstallIn(SingletonComponent::class)
object HtmlFetcherModule {

    /**
     * Dedicated OkHttp client for [DefaultHtmlContentFetcher]. Independent of
     * any search provider's own fetch client so per-provider timeout tuning
     * doesn't leak into HTML content extraction.
     *
     * Default timeouts match the prior copy-pasted scrapers: 30s connect,
     * 60s read, 30s write.
     */
    @Provides
    @Singleton
    @HtmlFetchClient
    fun provideHtmlFetchClient(factory: HttpClientFactory): OkHttpClient = factory.create(
        HttpClientConfig(
            connectTimeout = 30L,
            readTimeout = 60L,
            writeTimeout = 30L,
            connectTimeoutUnit = TimeUnit.SECONDS,
            readTimeoutUnit = TimeUnit.SECONDS,
            writeTimeoutUnit = TimeUnit.SECONDS,
            retryOnConnectionFailure = true,
            enableLogging = true,
        ),
    )

    @Provides
    @Singleton
    fun provideSsrfGuard(): SsrfGuard = SsrfGuard()

    @Provides
    @Singleton
    fun provideHtmlContentFetcher(
        @HtmlFetchClient client: OkHttpClient,
        ssrfGuard: SsrfGuard,
    ): DefaultHtmlContentFetcher = DefaultHtmlContentFetcher(client, ssrfGuard)

    @Provides
    @Singleton
    fun provideHtmlContentFetcherInterface(
        impl: DefaultHtmlContentFetcher,
    ): HtmlContentFetcher = impl
}
