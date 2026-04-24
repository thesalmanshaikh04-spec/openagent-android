package com.tanvirts.turja.openagent.core.files.parser

import org.intellij.markdown.MarkdownTokenTypes
import org.intellij.markdown.ast.getTextInNode
import org.intellij.markdown.flavours.commonmark.CommonMarkFlavourDescriptor
import org.intellij.markdown.parser.MarkdownParser
import javax.inject.Inject

class MarkdownFileParser @Inject constructor() : FileParser {

    private val textContentTypes = setOf(
        MarkdownTokenTypes.TEXT,
        MarkdownTokenTypes.CODE_FENCE_CONTENT,
        MarkdownTokenTypes.CODE_LINE,
        MarkdownTokenTypes.ATX_CONTENT,
        MarkdownTokenTypes.SETEXT_CONTENT,
        MarkdownTokenTypes.BLOCK_QUOTE,
        MarkdownTokenTypes.SETEXT_1,
        MarkdownTokenTypes.SETEXT_2,
        MarkdownTokenTypes.ATX_HEADER,
        MarkdownTokenTypes.EMPH
    )

    override fun supports(mime: String): Boolean =
        mime == "text/markdown" || mime == "text/x-markdown"

    override fun parse(text: String): String {
        val flavour = CommonMarkFlavourDescriptor()
        val parsedTree = MarkdownParser(flavour).buildMarkdownTreeFromString(text)
        val sb = StringBuilder()

        for (node in parsedTree.children) {
            val raw = node.getTextInNode(text).toString().trim()
            if (raw.isEmpty()) continue

            if (node.type in textContentTypes) {
                val inner = extractLeafText(node, text)
                if (inner.isNotBlank()) sb.appendLine(inner)
            } else {
                if (raw.isNotBlank()) sb.appendLine(raw)
            }
        }

        return sb.toString().trim()
    }

    private fun extractLeafText(node: org.intellij.markdown.ast.ASTNode, source: String): String {
        val children = node.children
        if (children.isEmpty()) {
            return node.getTextInNode(source).toString().trim()
        }
        val parts = mutableListOf<String>()
        for (child in children) {
            val childText = extractLeafText(child, source)
            if (childText.isNotEmpty()) parts.add(childText)
        }
        return parts.joinToString(" ")
    }
}
