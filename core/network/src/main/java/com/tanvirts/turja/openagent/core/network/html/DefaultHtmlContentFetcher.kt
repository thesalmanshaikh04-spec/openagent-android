package com.tanvirts.turja.openagent.core.network.html

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.jsoup.Jsoup
import java.io.IOException
import java.net.URI
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Default OkHttp + Jsoup implementation.
 *
 * Direct port of `_get_public_url` + `fetch_webpage_content` from
 * `odysseus/services/search/content.py:92-412`.
 *
 * SSRF safety: every URL (initial + each redirect hop) is re-checked against
 * [SsrfGuard]. OkHttp's built-in redirect-following is disabled so we can
 * intercept each `Location` header and refuse to follow redirects to
 * private/internal addresses.
 */
@Singleton
class DefaultHtmlContentFetcher @Inject constructor(
    private val fetchClient: OkHttpClient,
    private val ssrfGuard: SsrfGuard,
) : HtmlContentFetcher {

    override suspend fun fetch(
        url: String,
        maxChars: Int?,
        includeLinks: Boolean,
        followRedirects: Int,
    ): HtmlPageContent = withContext(Dispatchers.IO) {
        if (!ssrfGuard.isPublic(url)) {
            return@withContext HtmlPageContent(url = url, error = "Blocked private/internal URL")
        }
        // One-off client derived from the injected one with auto-redirect off.
        // `newBuilder()` preserves all the parent's timeouts and interceptors.
        val noFollowClient = fetchClient.newBuilder()
            .followRedirects(false)
            .followSslRedirects(false)
            .build()

        var current = url
        val maxHops = followRedirects.coerceAtLeast(0)
        for (hop in 0..maxHops) {
            val request = Request.Builder().url(current).build()
            val response = try {
                noFollowClient.newCall(request).execute()
            } catch (e: IOException) {
                return@withContext HtmlPageContent(url = url, error = e.message ?: "Network error")
            }
            response.use {
                val code = it.code
                if (code in setOf(301, 302, 303, 307, 308)) {
                    val location = it.header("Location")?.trim().orEmpty()
                    if (location.isEmpty()) {
                        return@withContext HtmlPageContent(url = url, error = "Redirect without Location")
                    }
                    val resolved = resolveAgainst(current, location)
                    if (!ssrfGuard.isPublic(resolved)) {
                        return@withContext HtmlPageContent(
                            url = url,
                            error = "Blocked private/internal URL (redirect target)",
                        )
                    }
                    current = resolved
                    // loop continues
                } else if (!it.isSuccessful) {
                    return@withContext HtmlPageContent(url = url, error = "HTTP $code")
                } else {
                    val html = it.body?.string().orEmpty()
                    val doc = Jsoup.parse(html, current)
                    return@withContext StructuredDataExtractor.extract(
                        doc = doc,
                        baseUrl = url,
                        includeLinks = includeLinks,
                        maxChars = maxChars,
                    )
                }
            }
        }
        // Exhausted redirect budget.
        HtmlPageContent(url = url, error = "Too many redirects")
    }

    private fun resolveAgainst(base: String, location: String): String = try {
        URI(base).resolve(location).toString()
    } catch (_: Exception) {
        location
    }
}
