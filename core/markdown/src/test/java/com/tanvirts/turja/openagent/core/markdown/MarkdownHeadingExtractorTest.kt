package com.tanvirts.turja.openagent.core.markdown

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MarkdownHeadingExtractorTest {

    @Test fun `empty input returns empty`() {
        assertTrue(MarkdownHeadingExtractor.extract("").isEmpty())
        assertTrue(MarkdownHeadingExtractor.extract("no headings here").isEmpty())
    }

    @Test fun `single heading extracted`() {
        val md = "# My Report"
        val headings = MarkdownHeadingExtractor.extract(md)
        assertEquals(1, headings.size)
        assertEquals(1, headings[0].level)
        assertEquals("My Report", headings[0].text)
        assertEquals("my-report", headings[0].slug)
    }

    @Test fun `multiple heading levels`() {
        val md = """
            # Title
            ## Section A
            ### Subsection
            ## Section B
        """.trimIndent()
        val headings = MarkdownHeadingExtractor.extract(md)
        assertEquals(4, headings.size)
        assertEquals(1, headings[0].level)
        assertEquals(2, headings[1].level)
        assertEquals(3, headings[2].level)
        assertEquals(2, headings[3].level)
    }

    @Test fun `slug lowercases`() {
        val md = "# MIXED Case Title"
        val headings = MarkdownHeadingExtractor.extract(md)
        assertEquals("mixed-case-title", headings[0].slug)
    }

    @Test fun `slug replaces non-alphanumeric with hyphen`() {
        val md = "# Hello, World! Foo & Bar"
        val headings = MarkdownHeadingExtractor.extract(md)
        assertEquals("hello-world-foo-bar", headings[0].slug)
    }

    @Test fun `slug collapses consecutive hyphens`() {
        val md = "# A---B___C"
        val headings = MarkdownHeadingExtractor.extract(md)
        assertEquals("a-b-c", headings[0].slug)
    }

    @Test fun `duplicate headings disambiguated`() {
        val md = """
            # Introduction
            ## Introduction
            ## Introduction
        """.trimIndent()
        val headings = MarkdownHeadingExtractor.extract(md)
        assertEquals(3, headings.size)
        assertEquals("introduction", headings[0].slug)
        assertEquals("introduction-2", headings[1].slug)
        assertEquals("introduction-3", headings[2].slug)
    }

    @Test fun `ignores non-heading lines`() {
        val md = """
            Plain text
            - list item
            ```code
            ```
            # Real Heading
        """.trimIndent()
        val headings = MarkdownHeadingExtractor.extract(md)
        assertEquals(1, headings.size)
        assertEquals("Real Heading", headings[0].text)
    }
}
