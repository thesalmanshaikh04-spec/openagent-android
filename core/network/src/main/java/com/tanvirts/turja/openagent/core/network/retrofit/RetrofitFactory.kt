package com.tanvirts.turja.openagent.core.network.retrofit

import okhttp3.OkHttpClient
import retrofit2.Retrofit

interface RetrofitFactory {
    fun create(baseUrl: String, client: OkHttpClient): Retrofit
    fun create(baseUrl: String, client: OkHttpClient, json: kotlinx.serialization.json.Json): Retrofit
}
