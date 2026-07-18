package com.tanvirts.turja.openagent.core.markdown

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.ClickableText
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Renders a markdown string as native Compose UI. Handles the subset of
 * markdown that LLMs actually emit in chat and research reports:
 *
 *   - ATX headings (# H1, ## H2, … ###### H6)
 *   - Bold (**x** / __x__), italic (*x* / _x_), strikethrough (~~x~~)
 *   - Inline code (`code`)
 *   - Links ([text](url)) — clickable, opens via [LocalUriHandler]
 *   - Fenced code blocks (```lang\ncode\n```) — monospace, horizontally scrollable
 *   - Block quotes (> text) — left bar + tinted background
 *   - Unordered lists (- / * / + items, nested via indentation)
 *   - Ordered lists (1. items)
 *   - Horizontal rules (--- / *** / ___)
 *   - Paragraphs
 *
 * Not supported (intentionally, to keep the renderer small):
 *   - Tables (rare in chat; Phase 8 may add for research reports)
 *   - Images (Coil wiring belongs in feature modules)
 *   - HTML inline
 *
 * Malformed input falls through to plain-text rendering — never crashes.
 */
@Composable
fun MarkdownText(
    markdown: String,
    modifier: Modifier = Modifier,
    onLinkClick: ((String) -> Unit)? = null,
    style: MarkdownStyle = MarkdownStyle.default(),
) {
    val blocks = remember(markdown) { MarkdownParser.parse(markdown) }
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(style.blockSpacing),
    ) {
        for (block in blocks) {
            RenderBlock(block, style, onLinkClick)
        }
    }
}

@Composable
private fun RenderBlock(
    block: MarkdownBlock,
    style: MarkdownStyle,
    onLinkClick: ((String) -> Unit)?,
) {
    when (block) {
        is MarkdownBlock.Heading -> {
            val headingStyle = when (block.level) {
                1 -> style.h1
                2 -> style.h2
                3 -> style.h3
                4 -> style.h4
                5 -> style.h5
                else -> style.h6
            }
            Text(
                text = block.text,
                style = headingStyle,
                color = style.textColor,
                modifier = Modifier.fillMaxWidth(),
            )
        }

        is MarkdownBlock.Paragraph -> {
            val annotated = remember(block.content) {
                InlineFormatter.format(block.content, style)
            }
            ClickableInlineText(annotated, style.body, onLinkClick)
        }

        is MarkdownBlock.CodeBlock -> {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(style.codeBlockCornerRadius))
                    .background(style.codeBlockBackground)
                    .padding(style.codeBlockPadding)
                    .horizontalScroll(rememberScrollState()),
            ) {
                Text(
                    text = block.code,
                    style = style.code,
                    color = style.codeBlockText,
                )
            }
        }

        is MarkdownBlock.BlockQuote -> {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(style.quoteBackground, RoundedCornerShape(4.dp))
                    .padding(start = 12.dp, end = 8.dp, top = 6.dp, bottom = 6.dp),
            ) {
                Row {
                    Box(
                        modifier = Modifier
                            .width(3.dp)
                            .height(0.dp) // grown by text; uses Row height
                            .background(style.quoteBar),
                    )
                    Spacer(Modifier.width(8.dp))
                    Column {
                        for (line in block.lines) {
                            val annotated = remember(line) {
                                InlineFormatter.format(line, style)
                            }
                            ClickableInlineText(annotated, style.quote, onLinkClick)
                        }
                    }
                }
            }
        }

        is MarkdownBlock.ListBlock -> {
            Column(
                modifier = Modifier.fillMaxWidth().padding(start = 8.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                for (item in block.items) {
                    Row(verticalAlignment = Alignment.Top) {
                        Text(
                            text = if (block.ordered) "${item.number}." else "•",
                            style = style.body,
                            color = style.textColor,
                            modifier = Modifier.width(24.dp),
                        )
                        val annotated = remember(item.text) {
                            InlineFormatter.format(item.text, style)
                        }
                        ClickableInlineText(
                            annotated = annotated,
                            style = style.body,
                            onLinkClick = onLinkClick,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }

        is MarkdownBlock.HorizontalRule -> {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(style.ruleColor),
            )
        }
    }
}

@Composable
private fun ClickableInlineText(
    annotated: AnnotatedString,
    style: TextStyle,
    onLinkClick: ((String) -> Unit)?,
    modifier: Modifier = Modifier,
) {
    val uriHandler = LocalUriHandler.current
    ClickableText(
        text = annotated,
        style = style,
        modifier = modifier.fillMaxWidth(),
        onClick = { offset ->
            annotated.getStringAnnotations("URL", offset, offset).firstOrNull()?.let { ann ->
                val url = ann.item
                if (onLinkClick != null) onLinkClick(url)
                else runCatching { uriHandler.openUri(url) }
            }
        },
    )
}

/**
 * Padding/sizing token holder. Default pulls typography + colors from the
 * ambient MaterialTheme so callers don't have to construct it explicitly.
 */
data class MarkdownStyle(
    val body: TextStyle,
    val h1: TextStyle,
    val h2: TextStyle,
    val h3: TextStyle,
    val h4: TextStyle,
    val h5: TextStyle,
    val h6: TextStyle,
    val quote: TextStyle,
    val code: TextStyle,
    val codeInline: SpanStyle,
    val textColor: Color,
    val linkColor: Color,
    val boldSpan: SpanStyle,
    val italicSpan: SpanStyle,
    val strikeSpan: SpanStyle,
    val codeBlockBackground: Color,
    val codeBlockText: Color,
    val codeBlockCornerRadius: androidx.compose.ui.unit.Dp,
    val codeBlockPadding: androidx.compose.foundation.layout.PaddingValues,
    val quoteBackground: Color,
    val quoteBar: Color,
    val ruleColor: Color,
    val blockSpacing: androidx.compose.ui.unit.Dp,
) {
    companion object {
        @Composable
        fun default(): MarkdownStyle {
            val typography = MaterialTheme.typography
            val colors = MaterialTheme.colorScheme
            return MarkdownStyle(
                body = typography.bodyMedium,
                h1 = typography.headlineMedium,
                h2 = typography.headlineSmall,
                h3 = typography.titleLarge,
                h4 = typography.titleMedium,
                h5 = typography.titleSmall,
                h6 = typography.labelLarge,
                quote = typography.bodySmall,
                code = typography.bodyMedium.copy(fontFamily = FontFamily.Monospace, fontSize = 13.sp),
                codeInline = SpanStyle(
                    fontFamily = FontFamily.Monospace,
                    fontSize = 13.sp,
                    background = colors.surfaceVariant,
                ),
                textColor = colors.onSurface,
                linkColor = colors.primary,
                boldSpan = SpanStyle(fontWeight = FontWeight.Bold),
                italicSpan = SpanStyle(fontStyle = FontStyle.Italic),
                strikeSpan = SpanStyle(textDecoration = TextDecoration.LineThrough),
                codeBlockBackground = colors.surfaceVariant,
                codeBlockText = colors.onSurfaceVariant,
                codeBlockCornerRadius = 8.dp,
                codeBlockPadding = androidx.compose.foundation.layout.PaddingValues(12.dp),
                quoteBackground = colors.surfaceVariant.copy(alpha = 0.4f),
                quoteBar = colors.primary,
                ruleColor = colors.outlineVariant,
                blockSpacing = 10.dp,
            )
        }
    }
}
