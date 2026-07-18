package com.tanvirts.turja.openagent.search.duckduckgo.api

import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Low-level DuckDuckGo HTML endpoint client.
 *
 * DuckDuckGo's public HTML endpoint at `https://html.duckduckgo.com/html/`
 * serves a server-rendered results page that requires no API key and no
 * signup. This class fetches the raw HTML; parsing lives in the mapper.
 *
 * Mirrors the HTML-fallback path in
 * `odysseus/services/search/providers.py:387-415`.
 */
internal interface DuckDuckGoApiService {
    /**
     * @param query the user's search query (unencoded)
     * @param safeSearchKp the `kp` value: `1`=strict, `-1`=moderate, `-2`=off
     * @return raw HTML body, or throws [IOException] on network/HTTP failure
     */
    @Throws(IOException::class)
    suspend fun fetchHtml(query: String, safeSearchKp: String): String
}

@Singleton
class DefaultDuckDuckGoApiService @Inject constructor(
    private val client: OkHttpClient,
    private val userAgent: String,
) : DuckDuckGoApiService {

    override suspend fun fetchHtml(query: String, safeSearchKp: String): String {
        val url = BASE_URL.toHttpUrl().newBuilder()
            .addQueryParameter("q", query)
            .addQueryParameter("kp", safeSearchKp)
            .build()

        val request = Request.Builder()
            .url(url)
            .header("User-Agent", userAgent)
            .header("Accept", "text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8")
            .header("Accept-Language", "en-US,en;q=0.5")
            .get()
            .build()

        return client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) {
                throw IOException("DuckDuckGo HTML endpoint returned HTTP ${response.code}")
            }
            response.body?.string() ?: ""
        }
    }

    private companion object {
        const val BASE_URL = "https://html.duckduckgo.com/html/"
    }
}
