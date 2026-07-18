package com.tanvirts.turja.openagent.core.markdown

/**
 * Block-level markdown elements produced by [MarkdownParser]. One element
 * per visually-distinct chunk of the source (heading, paragraph, code
 * fence, list, block quote, horizontal rule).
 */
sealed class MarkdownBlock {

    /** `# Heading` — [level] is 1..6. */
    data class Heading(val level: Int, val text: String) : MarkdownBlock()

    /** Plain paragraph — may contain inline formatting. */
    data class Paragraph(val content: String) : MarkdownBlock()

    /** Fenced (```) or indented code block — [code] is raw, no inline formatting. */
    data class CodeBlock(val code: String, val language: String?) : MarkdownBlock()

    /** `> quote` — [lines] are the individual quoted lines (inline formatting allowed). */
    data class BlockQuote(val lines: List<String>) : MarkdownBlock()

    /**
     * Ordered or unordered list. [ordered] distinguishes them; each [ListItem]
     * carries its own [number] (1-based) so ordered lists can render `1. 2. 3.`
     * even if the source used `1. 1. 1.` (a common LLM quirk).
     */
    data class ListBlock(
        val ordered: Boolean,
        val items: List<ListItem>,
    ) : MarkdownBlock()

    data class ListItem(
        val text: String,
        val number: Int,
        val indent: Int,
    )

    /** `---` / `***` / `___`. */
    data object HorizontalRule : MarkdownBlock()
}
