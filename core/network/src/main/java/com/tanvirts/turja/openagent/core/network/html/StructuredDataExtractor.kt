package com.tanvirts.turja.openagent.core.network.html

import org.jsoup.nodes.Document
import org.jsoup.nodes.Element

/**
 * Extracts structured data from a Jsoup-parsed HTML document.
 *
 * Consolidates the parsing logic that was copy-pasted across
 * Brave / SerpApi / SearXng / Custom providers (Phase 3 consolidation),
 * and adds the richer extraction (meta, OG image, lists, tables, code
 * blocks, JS-framework detection) ported from
 * `odysseus/services/search/content.py:116-200`.
 */
internal object StructuredDataExtractor {

    fun extract(
        doc: Document,
        baseUrl: String,
        includeLinks: Boolean,
        maxChars: Int?,
    ): HtmlPageContent {
        val body = doc.body()
        val rawContent = body?.text().orEmpty()
        val content = if (maxChars != null && maxChars > 0) rawContent.take(maxChars) else rawContent

        return HtmlPageContent(
            url = baseUrl,
            title = doc.title().trim(),
            content = content,
            links = if (includeLinks) extractLinks(doc) else emptyList(),
            metaDescription = metaContent(doc, "description"),
            metaKeywords = metaContent(doc, "keywords"),
            ogImage = extractOgImage(doc),
            lists = extractLists(doc),
            tables = extractTables(doc),
            codeBlocks = extractCodeBlocks(doc),
            jsFrameworkDetected = detectJsFramework(doc),
        )
    }

    private fun extractLinks(doc: Document): List<HtmlLink> {
        val seen = HashSet<String>()
        val out = ArrayList<HtmlLink>()
        for (anchor in doc.select("a[href]")) {
            val text = anchor.text().trim()
            val absUrl = anchor.absUrl("href").trim()
            if (text.isEmpty() || absUrl.isEmpty()) continue
            if (absUrl in seen) continue
            seen.add(absUrl)
            out.add(HtmlLink(text = text, url = absUrl))
        }
        return out
    }

    /** `<meta name="X" content="...">` (case-insensitive on name). */
    private fun metaContent(doc: Document, name: String): String {
        val tag = doc.selectFirst("meta[name=$name]") ?: return ""
        return tag.attr("content").trim()
    }

    /**
     * Best representative OG image. Returns an absolute `http(s)` URL only.
     * Port of `_extract_og_image` in content.py:129-148.
     */
    private fun extractOgImage(doc: Document): String {
        val candidates = mutableListOf<String>()
        for (prop in listOf("og:image", "og:image:url", "og:image:secure_url")) {
            doc.selectFirst("meta[property=$prop]")?.attr("content")?.trim()
                ?.let { candidates.add(it) }
        }
        doc.selectFirst("meta[name=twitter:image]")?.attr("content")?.trim()?.let { candidates.add(it) }
        doc.selectFirst("meta[name=thumbnail]")?.attr("content")?.trim()?.let { candidates.add(it) }
        for (url in candidates) {
            if ((url.startsWith("https://") || url.startsWith("http://")) &&
                !url.endsWith(".svg") && !url.endsWith(".ico")
            ) {
                return url
            }
        }
        return ""
    }

    /** One inner list per `<ul>`/`<ol>`. */
    private fun extractLists(doc: Document): List<List<String>> {
        val out = ArrayList<List<String>>()
        for (list in doc.select("ul, ol")) {
            val items = list.select(":root > li").map { it.text().trim() }.filter { it.isNotEmpty() }
            if (items.isNotEmpty()) out.add(items)
        }
        return out
    }

    /** One outer entry per `<table>`; each entry is a list of rows; each row a list of cells. */
    private fun extractTables(doc: Document): List<List<List<String>>> {
        val out = ArrayList<List<List<String>>>()
        for (table in doc.select("table")) {
            val rows = ArrayList<List<String>>()
            for (tr in table.select("tr")) {
                val cells = tr.select("td, th").map { it.text().trim() }.filter { it.isNotEmpty() }
                if (cells.isNotEmpty()) rows.add(cells)
            }
            if (rows.isNotEmpty()) out.add(rows)
        }
        return out
    }

    /** Text of each `<pre>` and standalone `<code>` block. */
    private fun extractCodeBlocks(doc: Document): List<String> {
        val out = ArrayList<String>()
        for (tag in doc.select("pre, code")) {
            val txt = tag.text().trim()
            if (txt.isNotEmpty()) out.add(txt)
        }
        return out
    }

    /**
     * Naive detection of common client-rendered SPA frameworks. If true, the
     * page is likely a JS app whose body text is thin because content is
     * rendered at runtime, not in the served HTML.
     */
    private fun detectJsFramework(doc: Document): Boolean {
        val indicators = listOf(
            "react", "angular", "vue", "svelte", "next", "nuxt",
            "ember", "backbone", "jquery", "polymer", "mithril",
        )
        for (script in doc.select("script")) {
            val src = script.attr("src").lowercase()
            if (indicators.any { it in src }) return true
            val body = script.data().lowercase()
            if (indicators.any { it in body }) return true
        }
        if (doc.selectFirst("[data-reactroot]") != null) return true
        if (doc.selectFirst("[ng-app]") != null) return true
        return false
    }

    @Suppress("unused") // kept for parity with content.py
    private fun Element.textOrEmpty(): String = this.text().trim()
}
