package com.tanvirts.turja.openagent.core.markdown

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.PaddingValues
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class InlineFormatterTest {

    /**
     * A minimal style for testing — uses plain defaults and unique colours
     * so we can assert on the rendered output without depending on M3.
     */
    private val testStyle = MarkdownStyle(
        body = TextStyle(),
        h1 = TextStyle(), h2 = TextStyle(), h3 = TextStyle(),
        h4 = TextStyle(), h5 = TextStyle(), h6 = TextStyle(),
        quote = TextStyle(),
        code = TextStyle(),
        codeInline = SpanStyle(background = Color.Gray),
        textColor = Color.Black,
        linkColor = Color.Blue,
        boldSpan = SpanStyle(fontWeight = FontWeight.Bold),
        italicSpan = SpanStyle(fontStyle = FontStyle.Italic),
        strikeSpan = SpanStyle(textDecoration = TextDecoration.LineThrough),
        codeBlockBackground = Color.DarkGray,
        codeBlockText = Color.White,
        codeBlockCornerRadius = 0.dp,
        codeBlockPadding = PaddingValues(0.dp),
        quoteBackground = Color.Transparent,
        quoteBar = Color.Black,
        ruleColor = Color.Black,
        blockSpacing = 0.dp,
    )

    @Test fun `plain text passes through verbatim`() {
        val s = InlineFormatter.format("hello world", testStyle)
        assertEquals("hello world", s.text)
    }

    @Test fun `backslash escape emits literal char`() {
        val s = InlineFormatter.format("""\*not italic\*""", testStyle)
        assertEquals("*not italic*", s.text)
    }

    @Test fun `inline code emits monospace`() {
        val s = InlineFormatter.format("foo `bar` baz", testStyle)
        assertEquals("foo bar baz", s.text)
        // Span style with background applied to the code portion.
        val codeStyles = s.spanStyles.filter { it.start == 4 && it.end == 7 }
        assertTrue("Expected code span at [4,7): ${s.spanStyles}", codeStyles.isNotEmpty())
    }

    @Test fun `bold double asterisk emits bold span`() {
        val s = InlineFormatter.format("a **bold** b", testStyle)
        assertEquals("a bold b", s.text)
        val bold = s.spanStyles.filter { it.start == 2 && it.end == 6 }
        assertTrue("Expected bold span at [2,6): ${s.spanStyles}", bold.isNotEmpty())
    }

    @Test fun `bold double underscore emits bold span`() {
        val s = InlineFormatter.format("a __bold__ b", testStyle)
        assertEquals("a bold b", s.text)
        assertTrue(s.spanStyles.any { it.start == 2 && it.end == 6 })
    }

    @Test fun `italic single asterisk emits italic span`() {
        val s = InlineFormatter.format("a *italic* b", testStyle)
        assertEquals("a italic b", s.text)
        assertTrue(s.spanStyles.any { it.start == 2 && it.end == 8 })
    }

    @Test fun `strikethrough emits strike span`() {
        val s = InlineFormatter.format("a ~~gone~~ b", testStyle)
        assertEquals("a gone b", s.text)
        assertTrue(s.spanStyles.any { it.start == 2 && it.end == 6 })
    }

    @Test fun `link emits text plus URL annotation`() {
        val s = InlineFormatter.format("see [Kotlin](https://kotlinlang.org) now", testStyle)
        assertEquals("see Kotlin now", s.text)
        val urlAnnotations = s.getStringAnnotations("URL", 0, s.length)
        assertTrue("Expected one URL annotation: $urlAnnotations", urlAnnotations.size == 1)
        assertEquals("https://kotlinlang.org", urlAnnotations[0].item)
        // URL annotation spans the link label only.
        assertEquals(4, urlAnnotations[0].start)
        assertEquals(10, urlAnnotations[0].end)
    }

    @Test fun `autolink emits URL annotation`() {
        val s = InlineFormatter.format("visit <https://example.com> today", testStyle)
        assertEquals("visit https://example.com today", s.text)
        val urls = s.getStringAnnotations("URL", 0, s.length)
        assertEquals(1, urls.size)
        assertEquals("https://example.com", urls[0].item)
    }

    @Test fun `non-http autolink passes through literal`() {
        val s = InlineFormatter.format("not a <link> here", testStyle)
        assertEquals("not a <link> here", s.text)
        assertEquals(0, s.getStringAnnotations("URL", 0, s.length).size)
    }

    @Test fun `unmatched markers emit literal`() {
        val s = InlineFormatter.format("just *asterisk", testStyle)
        assertEquals("just *asterisk", s.text)
        assertTrue(s.spanStyles.isEmpty())
    }

    @Test fun `nested bold inside italic works`() {
        val s = InlineFormatter.format("*italic **both** italic*", testStyle)
        assertEquals("italic both italic", s.text)
        // Both an italic span covering the whole thing AND a bold span for "both".
        assertTrue(s.spanStyles.any { it.start == 0 && it.end == 18 })
        assertTrue(s.spanStyles.any { it.start == 7 && it.end == 11 })
    }

    @Test fun `newline within paragraph collapses to space`() {
        val s = InlineFormatter.format("line one\nline two", testStyle)
        assertEquals("line one line two", s.text)
    }
}
