package com.tanvirts.turja.openagent.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.Composable
import com.tanvirts.turja.openagent.core.designsystem.theme.ComponentShapes

enum class AttachmentKind { Document, Image, Audio, Video, Code, Archive, Other }

@Composable
fun FileAttachmentCard(
    fileName: String,
    fileSize: String,
    modifier: Modifier = Modifier,
    kind: AttachmentKind = AttachmentKind.Document,
    mimeType: String? = null,
    onClick: (() -> Unit)? = null,
    onRemove: (() -> Unit)? = null,
) {
    val icon = when (kind) {
        AttachmentKind.Document -> Icons.Outlined.Description
        AttachmentKind.Image -> Icons.Outlined.Image
        else -> Icons.Outlined.Description
    }

    val accentColor = when (kind) {
        AttachmentKind.Document -> MaterialTheme.colorScheme.primary
        AttachmentKind.Image -> MaterialTheme.colorScheme.secondary
        AttachmentKind.Audio -> MaterialTheme.colorScheme.tertiary
        AttachmentKind.Video -> MaterialTheme.colorScheme.tertiary
        AttachmentKind.Code -> MaterialTheme.colorScheme.primary
        AttachmentKind.Archive -> MaterialTheme.colorScheme.onSurfaceVariant
        AttachmentKind.Other -> MaterialTheme.colorScheme.outline,
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(ComponentShapes.ToolCallShape)
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
            .then(
                if (onClick != null) Modifier.clickable { onClick() } else Modifier
            )
            .padding(12.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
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
                    modifier = Modifier.size(20.dp),
                    tint = accentColor,
                )
            }

            Spacer(Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = fileName,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = fileSize,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    if (mimeType != null) {
                        Text(
                            text = mimeType,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}
