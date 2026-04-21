package com.tanvirts.turja.openagent.core.network.retrofit

import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import javax.inject.Inject

class DefaultRetrofitFactory @Inject constructor() : RetrofitFactory {

    private val defaultJson: Json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        encodeDefaults = true
    }

    override fun create(baseUrl: String, client: OkHttpClient): Retrofit {
        return create(baseUrl, client, defaultJson)
    }

    override fun create(baseUrl: String, client: OkHttpClient, json: Json): Retrofit {
        return Retrofit.Builder()
            .baseUrl(baseUrl.ensureTrailingSlash())
            .client(client)
            .addConverterFactory(json.asConverterFactory(CONTENT_TYPE))
            .build()
    }

    private fun String.ensureTrailingSlash(): String {
        return if (endsWith("/")) this else "$this/"
    }

    companion object {
        private val CONTENT_TYPE = "application/json".toMediaType()
    }
}
