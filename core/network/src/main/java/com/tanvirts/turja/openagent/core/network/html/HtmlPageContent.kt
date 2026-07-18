package com.tanvirts.turja.openagent.core.network.html

/**
 * Result of fetching and parsing a web page. Mirrors the structured
 * extraction done by `odysseus/services/search/content.py`.
 *
 * @property title       `<title>` tag.
 * @property content     Main body text (optionally truncated to [maxChars]).
 * @property links       Anchor text + absolute URL, filtered to non-empty.
 * @property metaDescription  `<meta name="description">`.
 * @property metaKeywords     `<meta name="keywords">`.
 * @property ogImage          Best representative Open Graph / Twitter image.
 * @property lists            One list per `<ul>`/`<ol>`, each its `<li>` items.
 * @property tables           One entry per `<table>`, each a list of rows.
 * @property codeBlocks       Text of each `<pre>` and `<code>` block.
 * @property jsFrameworkDetected  True if React/Angular/Vue/etc detected in
 *                                scripts — used as a hint that the page is a
 *                                client-rendered SPA and body text may be thin.
 * @property error            Non-null when the fetch was blocked (SSRF) or
 *                            failed (HTTP error, network). When non-null,
 *                            other fields may be empty.
 */
data class HtmlPageContent(
    val url: String,
    val title: String = "",
    val content: String = "",
    val links: List<HtmlLink> = emptyList(),
    val metaDescription: String = "",
    val metaKeywords: String = "",
    val ogImage: String = "",
    val lists: List<List<String>> = emptyList(),
    val tables: List<List<List<String>>> = emptyList(),
    val codeBlocks: List<String> = emptyList(),
    val jsFrameworkDetected: Boolean = false,
    val error: String? = null,
)

data class HtmlLink(
    val text: String,
    val url: String,
)
