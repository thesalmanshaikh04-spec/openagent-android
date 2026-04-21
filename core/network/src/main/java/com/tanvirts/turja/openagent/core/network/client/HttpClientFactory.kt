package com.tanvirts.turja.openagent.core.network.client

import okhttp3.OkHttpClient

interface HttpClientFactory {
    fun create(config: HttpClientConfig = HttpClientConfig()): OkHttpClient
}
