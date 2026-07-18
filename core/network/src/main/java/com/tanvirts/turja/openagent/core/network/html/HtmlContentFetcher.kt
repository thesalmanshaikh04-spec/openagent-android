package com.tanvirts.turja.openagent.core.network.html

/**
 * Public contract for fetching a web page and extracting structured content.
 * Implementations live in [DefaultHtmlContentFetcher].
 *
 * Direct port of `fetch_webpage_content` in
 * `odysseus/services/search/content.py`. Used by every search provider's
 * `fetch()` method to extract page text/links/meta instead of each one
 * hand-rolling its own Jsoup scrape.
 */
interface HtmlContentFetcher {

    /**
     * Fetch [url] and parse it.
     *
     * SSRF safety: URLs that resolve to private / loopback / link-local /
     * internal addresses are rejected — the returned [HtmlPageContent.error]
     * is set to "Blocked private/internal URL" and all other fields are empty.
     *
     * @param url           Absolute http(s) URL to fetch.
     * @param maxChars      If non-null, truncate [HtmlPageContent.content] to
     *                      this many characters (callers should pass a sane
     *                      cap, e.g. 5000 for chat tools, 15000 for research).
     * @param includeLinks  If false, [HtmlPageContent.links] is left empty
     *                      (skips the per-anchor work for callers that don't
     *                      need it).
     * @param followRedirects  Max redirects to follow (each one re-checked
     *                      against the SSRF guard). Default 5.
     */
    suspend fun fetch(
        url: String,
        maxChars: Int? = null,
        includeLinks: Boolean = true,
        followRedirects: Int = 5,
    ): HtmlPageContent
}
