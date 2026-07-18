package com.tanvirts.turja.openagent.core.markdown

/**
 * Splits raw markdown into a list of [MarkdownBlock]s. Line-based — does
 * not build a full AST, which keeps it small, fast, and tolerant of
 * malformed input (LLMs occasionally emit broken markdown).
 */
internal object MarkdownParser {

    private val HEADING = Regex("^(#{1,6})\\s+(.+?)\\s*#*$")
    private val HR = Regex("^(-{3,}|\\*{3,}|_{3,})\\s*$")
    private val BULLET = Regex("^(\\s*)([-*+])\\s+(.+)$")
    private val ORDERED = Regex("^(\\s*)(\\d+)\\.\\s+(.+)$")
    private val QUOTE = Regex("^>\\s?(.*)$")
    private val FENCE = Regex("^```(.*)$")

    fun parse(markdown: String): List<MarkdownBlock> {
        if (markdown.isBlank()) return emptyList()
        val lines = markdown.lines()
        val out = mutableListOf<MarkdownBlock>()
        var i = 0
        while (i < lines.size) {
            val line = lines[i]
            if (line.isBlank()) { i++; continue }

            // Fenced code block: gather until closing ``` (or EOF).
            val fenceMatch = FENCE.matchEntire(line)
            if (fenceMatch != null) {
                val lang = fenceMatch.groupValues[1].trim().takeIf { it.isNotEmpty() }
                val code = StringBuilder()
                i++
                while (i < lines.size && !FENCE.matches(lines[i])) {
                    code.append(lines[i])
                    code.append('\n')
                    i++
                }
                if (i < lines.size) i++ // skip closing fence
                out.add(MarkdownBlock.CodeBlock(code.toString().trimEnd('\n'), lang))
                continue
            }

            // Heading
            val headingMatch = HEADING.matchEntire(line)
            if (headingMatch != null) {
                out.add(MarkdownBlock.Heading(
                    level = headingMatch.groupValues[1].length,
                    text = headingMatch.groupValues[2].trim(),
                ))
                i++
                continue
            }

            // Horizontal rule
            if (HR.matches(line)) {
                out.add(MarkdownBlock.HorizontalRule)
                i++
                continue
            }

            // Block quote — gather consecutive `>` lines
            if (QUOTE.matches(line)) {
                val quoteLines = mutableListOf<String>()
                while (i < lines.size) {
                    val qm = QUOTE.matchEntire(lines[i])
                    if (qm != null) {
                        quoteLines.add(qm.groupValues[1])
                        i++
                    } else break
                }
                out.add(MarkdownBlock.BlockQuote(quoteLines))
                continue
            }

            // List — gather consecutive bullet / ordered lines
            val bulletMatch = BULLET.matchEntire(line)
            val orderedMatch = ORDERED.matchEntire(line)
            if (bulletMatch != null || orderedMatch != null) {
                val ordered = orderedMatch != null
                val items = mutableListOf<MarkdownBlock.ListItem>()
                var counter = 1
                while (i < lines.size) {
                    val bm = BULLET.matchEntire(lines[i])
                    val om = ORDERED.matchEntire(lines[i])
                    when {
                        bm != null && !ordered -> {
                            items.add(MarkdownBlock.ListItem(
                                text = bm.groupValues[3].trim(),
                                number = counter++,
                                indent = bm.groupValues[1].length,
                            ))
                            i++
                        }
                        om != null && ordered -> {
                            items.add(MarkdownBlock.ListItem(
                                text = om.groupValues[3].trim(),
                                number = om.groupValues[2].toIntOrNull() ?: items.size + 1,
                                indent = om.groupValues[1].length,
                            ))
                            i++
                        }
                        lines[i].startsWith("    ") && items.isNotEmpty() -> {
                            // Continuation line for the previous item.
                            val appended = items.last().copy(
                                text = items.last().text + " " + lines[i].trim()
                            )
                            items[items.lastIndex] = appended
                            i++
                        }
                        lines[i].isBlank() -> {
                            // Peek ahead: keep going if another list item follows.
                            if (i + 1 < lines.size && (BULLET.matches(lines[i + 1]) || ORDERED.matches(lines[i + 1]))) {
                                i++
                            } else break
                        }
                        else -> break
                    }
                }
                out.add(MarkdownBlock.ListBlock(ordered = ordered, items = items))
                continue
            }

            // Paragraph — gather until blank line or special block starter
            val para = StringBuilder(line)
            i++
            while (i < lines.size) {
                val next = lines[i]
                if (next.isBlank() || HEADING.matches(next) || HR.matches(next) ||
                    FENCE.matches(next) || QUOTE.matches(next) ||
                    BULLET.matches(next) || ORDERED.matches(next)
                ) break
                para.append('\n')
                para.append(next)
                i++
            }
            out.add(MarkdownBlock.Paragraph(para.toString()))
        }
        return out
    }
}
