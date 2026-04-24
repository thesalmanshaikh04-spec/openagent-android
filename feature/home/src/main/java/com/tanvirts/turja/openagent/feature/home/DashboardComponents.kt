package com.tanvirts.turja.openagent.feature.home

import androidx.compose.animation.core.tween
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.tanvirts.turja.openagent.core.common.model.ConversationMode
import com.tanvirts.turja.openagent.core.designsystem.theme.ComponentShapes
import com.tanvirts.turja.openagent.core.designsystem.theme.OpenAgentColors
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun QuickActionsSection(
    onNewChat: () -> Unit,
    onNewVoiceChat: () -> Unit,
    onNewResearch: () -> Unit,
    onBrowseFiles: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        QuickActionCard(
            icon = Icons.Outlined.ChatBubbleOutline,
            label = "New Chat",
            accentColor = OpenAgentColors.EmberGold,
            onClick = onNewChat,
            modifier = Modifier.weight(1f),
        )
        QuickActionCard(
            icon = Icons.Outlined.Mic,
            label = "Voice",
            accentColor = OpenAgentColors.TealGlow,
            onClick = onNewVoiceChat,
            modifier = Modifier.weight(1f),
        )
        QuickActionCard(
            icon = Icons.Outlined.Search,
            label = "Research",
            accentColor = OpenAgentColors.SoftViolet,
            onClick = onNewResearch,
            modifier = Modifier.weight(1f),
        )
        QuickActionCard(
            icon = Icons.Outlined.FolderOpen,
            label = "Files",
            accentColor = OpenAgentColors.TealGlowDim,
            onClick = onBrowseFiles,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun QuickActionCard(
    icon: ImageVector,
    label: String,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val infiniteTransition = rememberInfiniteTransition(label = "action_pulse_$label")
    val glowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.0f,
        targetValue = 0.12f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "glow_alpha_$label",
    )

    Box(
        modifier = modifier
            .clip(ComponentShapes.CardShape)
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.surface,
                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                    )
                )
            )
            .border(
                width = 1.dp,
                color = accentColor.copy(alpha = glowAlpha),
                shape = ComponentShapes.CardShape,
            )
            .clickable { onClick() }
            .padding(vertical = 16.dp, horizontal = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(accentColor.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(20.dp),
                )
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}

@Composable
fun StatsBar(
    totalConversations: Int,
    totalWorkspaces: Int,
    totalFiles: Int,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        StatChip(
            label = "Conversations",
            value = totalConversations,
            accentColor = OpenAgentColors.EmberGold,
            modifier = Modifier.weight(1f),
        )
        StatChip(
            label = "Workspaces",
            value = totalWorkspaces,
            accentColor = OpenAgentColors.TealGlow,
            modifier = Modifier.weight(1f),
        )
        StatChip(
            label = "Files",
            value = totalFiles,
            accentColor = OpenAgentColors.SoftViolet,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun StatChip(
    label: String,
    value: Int,
    accentColor: Color,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
            .padding(horizontal = 16.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = value.toString(),
                style = MaterialTheme.typography.titleLarge,
                color = accentColor,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier,
) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onSurface,
        modifier = modifier,
    )
}

@Composable
fun RecentChatCard(
    chat: RecentChatItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val modeIcon = when (chat.mode) {
        ConversationMode.CHAT -> Icons.Outlined.ChatBubbleOutline
        ConversationMode.VOICE -> Icons.Outlined.Mic
        ConversationMode.RESEARCH -> Icons.Outlined.Search
    }

    val modeColor = when (chat.mode) {
        ConversationMode.CHAT -> OpenAgentColors.EmberGold
        ConversationMode.VOICE -> OpenAgentColors.TealGlow
        ConversationMode.RESEARCH -> OpenAgentColors.SoftViolet
    }

    val timeLabel = formatRelativeTime(chat.updatedAt)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(ComponentShapes.CardShape)
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.surface,
                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                    )
                )
            )
            .clickable { onClick() }
            .padding(16.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(modeColor.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = modeIcon,
                    contentDescription = null,
                    tint = modeColor,
                    modifier = Modifier.size(18.dp),
                )
            }

            Spacer(Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = chat.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (chat.workspaceName != null) {
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = chat.workspaceName,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            Spacer(Modifier.width(8.dp))

            Text(
                text = timeLabel,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            if (chat.pinned) {
                Spacer(Modifier.width(6.dp))
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(OpenAgentColors.EmberGold),
                )
            }
        }
    }
}

@Composable
fun MoreActionsRow(
    onSettings: () -> Unit,
    onScheduler: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        MoreActionChip(
            icon = Icons.Outlined.Settings,
            label = "Settings",
            accentColor = OpenAgentColors.MistSilver,
            onClick = onSettings,
            modifier = Modifier.weight(1f),
        )
        MoreActionChip(
            icon = Icons.Outlined.Schedule,
            label = "Scheduler",
            accentColor = OpenAgentColors.TealGlow,
            onClick = onScheduler,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun MoreActionChip(
    icon: ImageVector,
    label: String,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .clip(ComponentShapes.ChipShape)
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
            .clickable { onClick() }
            .padding(horizontal = 12.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accentColor,
                modifier = Modifier.size(16.dp),
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}

private fun formatRelativeTime(timestampMs: Long): String {
    val now = System.currentTimeMillis()
    val diff = now - timestampMs
    return when {
        diff < 60_000L -> "Just now"
        diff < 3_600_000L -> "${diff / 60_000L}m ago"
        diff < 86_400_000L -> "${diff / 3_600_000L}h ago"
        diff < 604_800_000L -> "${diff / 86_400_000L}d ago"
        else -> {
            val sdf = SimpleDateFormat("MMM d", Locale.getDefault())
            sdf.format(Date(timestampMs))
        }
    }
}
