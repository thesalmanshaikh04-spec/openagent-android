package com.tanvirts.turja.openagent.core.designsystem.component

import androidx.compose.animation.animateColorAsState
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Terminal
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.tanvirts.turja.openagent.core.designsystem.theme.ComponentShapes
import com.tanvirts.turja.openagent.core.designsystem.theme.CodeTextStyle

enum class ToolCallStatus { Running, Success, Error, Pending }

@Composable
fun ToolCallCard(
    toolName: String,
    modifier: Modifier = Modifier,
    status: ToolCallStatus = ToolCallStatus.Pending,
    inputPreview: String? = null,
    outputPreview: String? = null,
    executionTimeMs: Long? = null,
) {
    val statusColor by animateColorAsState(
        targetValue = when (status) {
            ToolCallStatus.Running -> MaterialTheme.colorScheme.tertiary
            ToolCallStatus.Success -> com.tanvirts.turja.openagent.core.designsystem.theme.OpenAgentColors.SageLeaf
            ToolCallStatus.Error -> MaterialTheme.colorScheme.error
            ToolCallStatus.Pending -> MaterialTheme.colorScheme.outline
        },
        animationSpec = tween(300),
        label = "tool_status_color",
    )

    val statusLabel = when (status) {
        ToolCallStatus.Running -> "Running"
        ToolCallStatus.Success -> "Done"
        ToolCallStatus.Error -> "Error"
        ToolCallStatus.Pending -> "Pending"
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(ComponentShapes.ToolCallShape)
            .background(
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
            )
            .padding(14.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(statusColor.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Terminal,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = statusColor,
                    )
                }

                Spacer(Modifier.width(10.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = toolName,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(statusColor.copy(alpha = 0.15f))
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                ) {
                    Text(
                        text = statusLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = statusColor,
                    )
                }
            }

            if (inputPreview != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(ComponentShapes.ToolCallShape)
                        .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.8f))
                        .padding(10.dp),
                ) {
                    Column {
                        Text(
                            text = "INPUT",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = inputPreview,
                            style = CodeTextStyle.copy(
                                color = MaterialTheme.colorScheme.onSurface,
                            ),
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }

            if (outputPreview != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(ComponentShapes.ToolCallShape)
                        .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.8f))
                        .padding(10.dp),
                ) {
                    Column {
                        Text(
                            text = "OUTPUT",
                            style = MaterialTheme.typography.labelSmall,
                            color = statusColor,
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = outputPreview,
                            style = CodeTextStyle.copy(
                                color = MaterialTheme.colorScheme.onSurface,
                            ),
                            maxLines = 5,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }

            if (executionTimeMs != null) {
                Text(
                    text = "${executionTimeMs}ms",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
