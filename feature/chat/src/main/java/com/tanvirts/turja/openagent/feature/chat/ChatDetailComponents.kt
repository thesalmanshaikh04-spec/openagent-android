package com.tanvirts.turja.openagent.feature.chat

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.tanvirts.turja.openagent.core.designsystem.component.MessageBubble
import com.tanvirts.turja.openagent.core.designsystem.component.MessageSource
import com.tanvirts.turja.openagent.core.designsystem.component.ToolCallCard
import com.tanvirts.turja.openagent.core.designsystem.theme.OpenAgentColors
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ChatMessageRow(
    item: ChatMessageItem,
    isLastAssistant: Boolean,
    onRegenerate: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val source = when (item.role) {
        MessageRole.USER -> MessageSource.User
        MessageRole.ASSISTANT -> MessageSource.Assistant
        MessageRole.SYSTEM -> MessageSource.System
        MessageRole.TOOL -> MessageSource.System
    }

    val timestamp = formatMessageTime(item.timestamp)

    Column(modifier = modifier.fillMaxWidth()) {
        if (item.toolCalls.isNotEmpty()) {
            item.toolCalls.forEach { toolCall ->
                ToolCallCard(
                    toolName = toolCall.toolName,
                    status = toolCall.status,
                    inputPreview = toolCall.inputPreview,
                    outputPreview = toolCall.outputPreview,
                    executionTimeMs = toolCall.executionTimeMs,
                    modifier = Modifier.padding(
                        start = 20.dp, end = 20.dp, top = 4.dp, bottom = 4.dp
                    ),
                )
            }
        }

        MessageBubble(
            text = item.content,
            source = source,
            timestamp = timestamp,
            isStreaming = item.isStreaming,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 2.dp),
        )

        if (item.role == MessageRole.ASSISTANT && isLastAssistant && !item.isStreaming) {
            Row(
                modifier = Modifier.padding(start = 28.dp, top = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (onRegenerate != null) {
                    IconButton(
                        onClick = onRegenerate,
                        modifier = Modifier.size(24.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Refresh,
                            contentDescription = "Regenerate",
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
fun StreamingMessageItem(
    content: String,
    modifier: Modifier = Modifier,
) {
    val infiniteTransition = rememberInfiniteTransition(label = "streaming_dot")
    val alpha by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(600),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "streaming_alpha",
    )

    Column(modifier = modifier.fillMaxWidth()) {
        MessageBubble(
            text = content.ifEmpty { " " },
            source = MessageSource.Assistant,
            isStreaming = content.isEmpty(),
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 2.dp),
        )
    }
}

@Composable
fun ChatEmptyContent(
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Outlined.ChatBubbleOutline,
                    contentDescription = null,
                    modifier = Modifier.size(28.dp),
                    tint = MaterialTheme.colorScheme.primary,
                )
            }
            Spacer(Modifier.height(16.dp))
            Text(
                text = "Start a conversation",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Send a message to begin chatting with the AI.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

private fun formatMessageTime(timestampMs: Long): String {
    val sdf = SimpleDateFormat("h:mm a", Locale.getDefault())
    return sdf.format(Date(timestampMs))
}
