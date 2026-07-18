package com.tanvirts.turja.openagent.core.markdown

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration

/**
 * Converts inline markdown (bold, italic, strikethrough, code, links) into
 * a Compose [AnnotatedString] with appropriate [SpanStyle]s. Used for
 * paragraphs, list items, and quote lines.
 *
 * Single left-to-right scanner with these markers in precedence order:
 *
 *   1. `` `code` `` and `` ``code`` `` (any even backtick count)
 *   2. `**bold**` / `__bold__`
 *   3. `~~strikethrough~~`
 *   4. `*italic*` / `_italic_`
 *   5. `[text](url)` and bare `<http://...>` autolinks
 *
 * Escapes (`\`) are honoured for the markers above. Unmatched markers
 * emit as literal text.
 */
internal object InlineFormatter {

    fun format(text: String, style: MarkdownStyle): AnnotatedString = buildAnnotatedString {
        appendInline(text, style)
    }

    private fun androidx.compose.ui.text.AnnotatedString.Builder.appendInline(
        text: String,
        style: MarkdownStyle,
    ) {
        var i = 0
        while (i < text.length) {
            val c = text[i]

            // Escape: emit next char verbatim.
            if (c == '\\' && i + 1 < text.length) {
                append(text[i + 1])
                i += 2
                continue
            }

            // Newline within a paragraph → space (paragraph gathering joins with \n).
            if (c == '\n') {
                append(' ')
                i++
                continue
            }

            // Inline code: `...` or ``...``.
            if (c == '`') {
                val matched = consumeCodeSpan(text, i)
                if (matched != null) {
                    pushStyle(style.codeInline)
                    append(matched.first)
                    pop()
                    i = matched.second
                    continue
                }
            }

            // Link: [text](url).
            if (c == '[') {
                val matched = consumeLink(text, i)
                if (matched != null) {
                    val (label, url, end) = matched
                    pushStringAnnotation(tag = "URL", annotation = url)
                    pushStyle(SpanStyle(
                        color = style.linkColor,
                        textDecoration = TextDecoration.Underline,
                    ))
                    append(label)
                    pop()
                    pop()
                    i = end
                    continue
                }
            }

            // Autolink: <http(s)://...>.
            if (c == '<') {
                val matched = consumeAutolink(text, i)
                if (matched != null) {
                    val (url, end) = matched
                    pushStringAnnotation(tag = "URL", annotation = url)
                    pushStyle(SpanStyle(
                        color = style.linkColor,
                        textDecoration = TextDecoration.Underline,
                    ))
                    append(url)
                    pop()
                    pop()
                    i = end
                    continue
                }
            }

            // Bold: **x** / __x__.
            if ((c == '*' && text.startsWith("**", i)) ||
                (c == '_' && text.startsWith("__", i))
            ) {
                val matched = consumeDelimited(text, i, text.substring(i, i + 2))
                if (matched != null) {
                    val (content, end) = matched
                    pushStyle(style.boldSpan)
                    appendInline(content, style)
                    pop()
                    i = end
                    continue
                }
            }

            // Strikethrough: ~~x~~.
            if (c == '~' && text.startsWith("~~", i)) {
                val matched = consumeDelimited(text, i, "~~")
                if (matched != null) {
                    val (content, end) = matched
                    pushStyle(style.strikeSpan)
                    appendInline(content, style)
                    pop()
                    i = end
                    continue
                }
            }

            // Italic: *x* / _x_.
            if (c == '*' || c == '_') {
                val matched = consumeDelimited(text, i, c.toString())
                if (matched != null) {
                    val (content, end) = matched
                    pushStyle(style.italicSpan)
                    appendInline(content, style)
                    pop()
                    i = end
                    continue
                }
            }

            append(c)
            i++
        }
    }

    /** Returns (decoded content, index-after-close) or null if no balanced close. */
    private fun consumeCodeSpan(text: String, start: Int): Pair<String, Int>? {
        var backticks = 0
        var i = start
        while (i < text.length && text[i] == '`') { backticks++; i++ }
        val openerEnd = i
        val closer = "`".repeat(backticks)
        val closeIdx = text.indexOf(closer, openerEnd)
        if (closeIdx < 0) return null
        val content = text.substring(openerEnd, closeIdx)
        return content to (closeIdx + backticks)
    }

    /** Returns (label, url, index-after-paren) or null. */
    private fun consumeLink(text: String, start: Int): Triple<String, String, Int>? {
        val closeLabel = text.indexOf(']', start + 1)
        if (closeLabel < 0 || closeLabel + 1 >= text.length || text[closeLabel + 1] != '(') return null
        val label = text.substring(start + 1, closeLabel)
        val urlStart = closeLabel + 2
        val closeUrl = text.indexOf(')', urlStart)
        if (closeUrl < 0) return null
        val url = text.substring(urlStart, closeUrl).trim()
        if (url.isEmpty()) return null
        return Triple(label, url, closeUrl + 1)
    }

    /** Returns (url, index-after-close-bracket) or null. */
    private fun consumeAutolink(text: String, start: Int): Pair<String, Int>? {
        val close = text.indexOf('>', start + 1)
        if (close < 0) return null
        val content = text.substring(start + 1, close)
        if (!content.startsWith("http://") && !content.startsWith("https://")) return null
        return content to (close + 1)
    }

    /**
     * Generic `marker…marker` consumer. Returns (content, index-after-close)
     * or null if no balanced close. Honours backslash escapes inside the
     * content span.
     */
    private fun consumeDelimited(text: String, start: Int, marker: String): Pair<String, Int>? {
        val contentStart = start + marker.length
        val closeIdx = findClosing(text, contentStart, marker)
        if (closeIdx < 0) return null
        val content = text.substring(contentStart, closeIdx)
        return content to (closeIdx + marker.length)
    }

    private fun findClosing(text: String, from: Int, marker: String): Int {
        var i = from
        while (i < text.length) {
            if (text[i] == '\\' && i + marker.length < text.length) {
                i += 2
                continue
            }
            if (text.regionMatches(i, marker, 0, marker.length, ignoreCase = false)) {
                // For single-char markers (* or _), skip over doubled (** or __)
                // instances because they belong to a nested bold/strong span,
                // not to this italic span. This is what makes nested formatting work.
                if (marker.length == 1 && i + 1 < text.length && text[i + 1] == marker[0]) {
                    // Skip the doubled marker; let the bold consumer handle it.
                    i += 2
                    continue
                }
                return i
            }
            i++
        }
        return -1
    }

    /** No-op: kept for tests that pass a dummy style. */
    @Suppress("unused")
    private val colorBlack: Color = Color.Black
    @Suppress("unused")
    private val weightBold: FontWeight = FontWeight.Bold
    @Suppress("unused")
    private val styleItalic: FontStyle = FontStyle.Italic
}
