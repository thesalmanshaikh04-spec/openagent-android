package com.tanvirts.turja.openagent.core.markdown

/**
 * Extracts ATX headings (# H1 ... ###### H6) from a markdown string and
 * returns them with stable slug anchors suitable for a TOC.
 *
 * Slug rules (port of GitHub's anchor algorithm):
 *   - lowercase
 *   - non-alphanumeric → hyphen
 *   - collapse consecutive hyphens
 *   - trim leading/trailing hyphens
 *   - duplicate slugs disambiguated with `-2`, `-3`, …
 *
 * Added in Phase 8 for the research report table-of-contents UI.
 */
object MarkdownHeadingExtractor {

    private val HEADING = Regex("^(#{1,6})\\s+(.+?)\\s*#*$")

    data class Heading(
        val level: Int,
        val text: String,
        val slug: String,
    )

    fun extract(markdown: String): List<Heading> {
        if (markdown.isBlank()) return emptyList()
        val seenSlugs = HashMap<String, Int>()
        val out = ArrayList<Heading>()
        for (line in markdown.lineSequence()) {
            val m = HEADING.matchEntire(line) ?: continue
            val level = m.groupValues[1].length
            val text = m.groupValues[2].trim()
            val baseSlug = slugify(text)
            if (baseSlug.isEmpty()) continue
            val slug = dedupe(seenSlugs, baseSlug)
            out.add(Heading(level = level, text = text, slug = slug))
        }
        return out
    }

    private fun slugify(text: String): String {
        val lowered = text.lowercase()
        val sb = StringBuilder(lowered.length)
        var prevHyphen = false
        for (ch in lowered) {
            when {
                ch.isLetterOrDigit() -> {
                    sb.append(ch)
                    prevHyphen = false
                }
                !prevHyphen -> {
                    sb.append('-')
                    prevHyphen = true
                }
            }
        }
        return sb.toString().trim('-')
    }

    private fun dedupe(seen: HashMap<String, Int>, base: String): String {
        val count = seen[base] ?: 0
        val next = count + 1
        seen[base] = next
        return if (next == 1) base else "$base-$next"
    }
}
