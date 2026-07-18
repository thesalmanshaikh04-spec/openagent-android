package com.tanvirts.turja.openagent.core.designsystem.component

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Reply
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.unit.dp
import com.tanvirts.turja.openagent.core.designsystem.theme.ComponentShapes

enum class MessageSource { User, Assistant, System }

@Composable
fun MessageBubble(
    text: AnnotatedString,
    source: MessageSource,
    modifier: Modifier = Modifier,
    timestamp: String? = null,
    isStreaming: Boolean = false,
    onCopy: (() -> Unit)? = null,
    onReply: (() -> Unit)? = null,
) {
    val bubbleColor by animateColorAsState(
        targetValue = when (source) {
            MessageSource.User -> MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
            MessageSource.Assistant -> MaterialTheme.colorScheme.surfaceVariant
            MessageSource.System -> MaterialTheme.colorScheme.tertiary.copy(alpha = 0.08f)
        },
        animationSpec = tween(300),
        label = "bubble_color",
    )

    val shape = when (source) {
        MessageSource.User -> ComponentShapes.MessageUserShape
        MessageSource.Assistant -> ComponentShapes.MessageAssistantShape
        MessageSource.System -> ComponentShapes.ToolCallShape
    }

    val contentAlignment = when (source) {
        MessageSource.User -> Alignment.TopEnd
        MessageSource.Assistant -> Alignment.TopStart
        MessageSource.System -> Alignment.TopCenter
    }

    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = contentAlignment,
    ) {
        Column(
            horizontalAlignment = when (source) {
                MessageSource.User -> Alignment.End
                else -> Alignment.Start
            },
        ) {
            Box(
                modifier = Modifier
                    .widthIn(max = 320.dp)
                    .clip(shape)
                    .background(bubbleColor)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
            ) {
                Column {
                    if (source == MessageSource.Assistant) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(bottom = 6.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary),
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "Assistant",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                    }

                    Text(
                        text = text,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )

                    if (isStreaming) {
                        StreamingIndicator(
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(top = 4.dp),
                        )
                    }
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(top = 4.dp, start = 8.dp, end = 8.dp),
            ) {
                if (timestamp != null) {
                    Text(
                        text = timestamp,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                if (onReply != null) {
                    IconButton(
                        onClick = onReply,
                        modifier = Modifier.size(28.dp),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Reply,
                            contentDescription = "Reply",
                            modifier = Modifier.size(14.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                if (onCopy != null) {
                    IconButton(
                        onClick = onCopy,
                        modifier = Modifier.size(28.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.ContentCopy,
                            contentDescription = "Copy",
                            modifier = Modifier.size(14.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}

/**
 * Markdown-aware assistant bubble. Renders the message body via
 * [com.tanvirts.turja.openagent.core.markdown.MarkdownText] so headings,
 * bold, italic, code blocks, lists, links, etc. are styled correctly.
 * Use this overload for Assistant messages; keep the plain-text overload
 * above for user input (no rendering needed, prevents LLM-emitted markdown
 * in echoed user text from being interpreted).
 */
@Composable
fun MarkdownMessageBubble(
    markdown: String,
    modifier: Modifier = Modifier,
    timestamp: String? = null,
    isStreaming: Boolean = false,
    onCopy: (() -> Unit)? = null,
    onLinkClick: ((String) -> Unit)? = null,
) {
    val bubbleColor by animateColorAsState(
        targetValue = MaterialTheme.colorScheme.surfaceVariant,
        animationSpec = tween(300),
        label = "bubble_color",
    )
    val shape = ComponentShapes.MessageAssistantShape

    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.TopStart,
    ) {
        Column(horizontalAlignment = Alignment.Start) {
            Box(
                modifier = Modifier
                    .widthIn(max = 360.dp)
                    .clip(shape)
                    .background(bubbleColor)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
            ) {
                Column {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(bottom = 6.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary),
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "Assistant",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }

                    com.tanvirts.turja.openagent.core.markdown.MarkdownText(
                        markdown = markdown,
                        onLinkClick = onLinkClick,
                    )

                    if (isStreaming) {
                        StreamingIndicator(
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(top = 4.dp),
                        )
                    }
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(top = 4.dp, start = 8.dp, end = 8.dp),
            ) {
                if (timestamp != null) {
                    Text(
                        text = timestamp,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                if (onCopy != null) {
                    IconButton(
                        onClick = onCopy,
                        modifier = Modifier.size(28.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.ContentCopy,
                            contentDescription = "Copy",
                            modifier = Modifier.size(14.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun MessageBubble(
    text: String,
    source: MessageSource,
    modifier: Modifier = Modifier,
    timestamp: String? = null,
    isStreaming: Boolean = false,
    onCopy: (() -> Unit)? = null,
    onReply: (() -> Unit)? = null,
) {
    MessageBubble(
        text = buildAnnotatedString { append(text) },
        source = source,
        modifier = modifier,
        timestamp = timestamp,
        isStreaming = isStreaming,
        onCopy = onCopy,
        onReply = onReply,
    )
}

@Composable
private fun StreamingIndicator(
    color: Color,
    modifier: Modifier = Modifier,
) {
    val infiniteTransition = rememberInfiniteTransition(label = "streaming")
    val alpha by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(600),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "streaming_alpha",
    )

    Row(
        horizontalArrangement = Arrangement.spacedBy(3.dp),
        modifier = modifier,
    ) {
        repeat(3) {
            Box(
                modifier = Modifier
                    .size(4.dp)
                    .clip(CircleShape)
                    .background(color.copy(alpha = alpha)),
            )
        }
    }
}
