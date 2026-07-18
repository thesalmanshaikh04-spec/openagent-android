package com.tanvirts.turja.openagent.core.markdown

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MarkdownParserTest {

    @Test fun `empty input returns empty list`() {
        assertTrue(MarkdownParser.parse("").isEmpty())
        assertTrue(MarkdownParser.parse("   ").isEmpty())
        assertTrue(MarkdownParser.parse("\n\n").isEmpty())
    }

    @Test fun `paragraph splits on blank line`() {
        val blocks = MarkdownParser.parse("hello world\n\nsecond paragraph")
        assertEquals(2, blocks.size)
        assertEquals(MarkdownBlock.Paragraph::class, blocks[0]::class)
        assertEquals("hello world", (blocks[0] as MarkdownBlock.Paragraph).content)
        assertEquals("second paragraph", (blocks[1] as MarkdownBlock.Paragraph).content)
    }

    @Test fun `paragraph merges consecutive non-blank lines`() {
        val blocks = MarkdownParser.parse("line 1\nline 2\nline 3")
        assertEquals(1, blocks.size)
        val para = blocks[0] as MarkdownBlock.Paragraph
        assertTrue(para.content.contains("line 1"))
        assertTrue(para.content.contains("line 3"))
    }

    @Test fun `headings levels 1 to 6 detected`() {
        for (level in 1..6) {
            val hashes = "#".repeat(level)
            val blocks = MarkdownParser.parse("$hashes Title $level")
            assertEquals(1, blocks.size)
            val heading = blocks[0] as MarkdownBlock.Heading
            assertEquals(level, heading.level)
            assertEquals("Title $level", heading.text)
        }
    }

    @Test fun `heading with trailing hashes stripped`() {
        val blocks = MarkdownParser.parse("## Title ##")
        val heading = blocks[0] as MarkdownBlock.Heading
        assertEquals(2, heading.level)
        assertEquals("Title", heading.text)
    }

    @Test fun `horizontal rule variants`() {
        for (rule in listOf("---", "***", "___", "------", "********")) {
            val blocks = MarkdownParser.parse(rule)
            assertEquals("Expected HR for '$rule': $blocks", 1, blocks.size)
            assertEquals(MarkdownBlock.HorizontalRule, blocks[0])
        }
    }

    @Test fun `fenced code block captures content and language`() {
        val md = """
            ```kotlin
            fun foo() = 1
            ```
        """.trimIndent()
        val blocks = MarkdownParser.parse(md)
        assertEquals(1, blocks.size)
        val code = blocks[0] as MarkdownBlock.CodeBlock
        assertEquals("kotlin", code.language)
        assertTrue(code.code.contains("fun foo()"))
    }

    @Test fun `fenced code block without language`() {
        val md = "```\ncode here\n```"
        val blocks = MarkdownParser.parse(md)
        val code = blocks[0] as MarkdownBlock.CodeBlock
        assertEquals(null, code.language)
        assertEquals("code here", code.code)
    }

    @Test fun `unordered list items grouped`() {
        val md = """
            - first
            - second
            - third
        """.trimIndent()
        val blocks = MarkdownParser.parse(md)
        assertEquals(1, blocks.size)
        val list = blocks[0] as MarkdownBlock.ListBlock
        assertEquals(false, list.ordered)
        assertEquals(3, list.items.size)
        assertEquals("first", list.items[0].text)
        assertEquals("third", list.items[2].text)
    }

    @Test fun `ordered list preserves source numbers`() {
        val md = "1. one\n2. two\n3. three"
        val blocks = MarkdownParser.parse(md)
        val list = blocks[0] as MarkdownBlock.ListBlock
        assertTrue(list.ordered)
        assertEquals(3, list.items.size)
        assertEquals(1, list.items[0].number)
        assertEquals(3, list.items[2].number)
    }

    @Test fun `ordered list with repeated numbers still increments for bullet path`() {
        val md = "- a\n- b"
        val blocks = MarkdownParser.parse(md)
        val list = blocks[0] as MarkdownBlock.ListBlock
        assertEquals(false, list.ordered)
        assertEquals(1, list.items[0].number)
        assertEquals(2, list.items[1].number)
    }

    @Test fun `bullet variants all recognised`() {
        for (bullet in listOf("-", "*", "+")) {
            val md = "$bullet item"
            val blocks = MarkdownParser.parse(md)
            assertEquals("Expected list for '$bullet': $blocks", 1, blocks.size)
            assertEquals(false, (blocks[0] as MarkdownBlock.ListBlock).ordered)
        }
    }

    @Test fun `block quote gathers consecutive lines`() {
        val md = "> line 1\n> line 2\n> line 3"
        val blocks = MarkdownParser.parse(md)
        assertEquals(1, blocks.size)
        val quote = blocks[0] as MarkdownBlock.BlockQuote
        assertEquals(3, quote.lines.size)
        assertEquals("line 1", quote.lines[0])
    }

    @Test fun `mixed document parses in order`() {
        val md = """
            # Title

            Paragraph one.

            - bullet
            - bullet

            > quote

            ```
            code
            ```
        """.trimIndent()
        val blocks = MarkdownParser.parse(md)
        assertEquals(5, blocks.size)
        assertEquals(MarkdownBlock.Heading::class, blocks[0]::class)
        assertEquals(MarkdownBlock.Paragraph::class, blocks[1]::class)
        assertEquals(MarkdownBlock.ListBlock::class, blocks[2]::class)
        assertEquals(MarkdownBlock.BlockQuote::class, blocks[3]::class)
        assertEquals(MarkdownBlock.CodeBlock::class, blocks[4]::class)
    }

    @Test fun `malformed input doesn't crash`() {
        // Unmatched fence, random characters, etc.
        val md = "```\nunterminated fence with **bold**"
        val blocks = MarkdownParser.parse(md)
        assertTrue(blocks.isNotEmpty())
        assertTrue(blocks[0] is MarkdownBlock.CodeBlock)
    }

    @Test fun `list with continuation lines`() {
        val md = "- item one\n    continued on next line\n- item two"
        val blocks = MarkdownParser.parse(md)
        val list = blocks[0] as MarkdownBlock.ListBlock
        assertEquals(2, list.items.size)
        assertTrue(list.items[0].text.contains("continued"))
    }
}
