package com.tanvirts.turja.openagent.feature.scheduler

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tanvirts.turja.openagent.core.designsystem.theme.ComponentShapes
import com.tanvirts.turja.openagent.core.designsystem.theme.OpenAgentColors
import java.text.SimpleDateFormat
import java.util.Locale

private val SchedulerAccent = OpenAgentColors.EmberGold
private val SchedulerAccentDim = OpenAgentColors.EmberGoldDim

@Composable
fun SchedulerSearchBar(
    query: String,
    onQueryChanged: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = ComponentShapes.SearchBarShape,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
        ),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Outlined.Search,
                contentDescription = null,
                tint = OpenAgentColors.IronGray,
                modifier = Modifier.size(20.dp),
            )
            Spacer(modifier = Modifier.width(12.dp))
            BasicTextField(
                value = query,
                onValueChange = onQueryChanged,
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyMedium.copy(
                    color = MaterialTheme.colorScheme.onSurface,
                ),
                modifier = Modifier.weight(1f),
                decorationBox = { innerTextField ->
                    if (query.isEmpty()) {
                        Text(
                            text = "Search scheduled jobs...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = OpenAgentColors.IronGray,
                        )
                    }
                    innerTextField()
                },
            )
            if (query.isNotEmpty()) {
                IconButton(
                    onClick = { onQueryChanged("") },
                    modifier = Modifier.size(20.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = "Clear",
                        tint = OpenAgentColors.IronGray,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }
        }
    }
}

@Composable
fun SchedulerFilterBar(
    filterEnabled: Boolean?,
    onFilterChanged: (Boolean?) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        FilterChip(
            selected = filterEnabled == null,
            onClick = { onFilterChanged(null) },
            label = { Text("All") },
            shape = ComponentShapes.ChipShape,
            colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = SchedulerAccent,
                selectedLabelColor = OpenAgentColors.DeepNavy,
            ),
        )
        FilterChip(
            selected = filterEnabled == true,
            onClick = { onFilterChanged(true) },
            label = { Text("Enabled") },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Filled.PlayArrow,
                    contentDescription = null,
                    modifier = Modifier.size(14.dp),
                )
            },
            shape = ComponentShapes.ChipShape,
            colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = OpenAgentColors.TealGlow,
                selectedLabelColor = OpenAgentColors.DeepNavy,
                selectedLeadingIconColor = OpenAgentColors.DeepNavy,
            ),
        )
        FilterChip(
            selected = filterEnabled == false,
            onClick = { onFilterChanged(false) },
            label = { Text("Disabled") },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Filled.Stop,
                    contentDescription = null,
                    modifier = Modifier.size(14.dp),
                )
            },
            shape = ComponentShapes.ChipShape,
            colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = OpenAgentColors.RustRed,
                selectedLabelColor = OpenAgentColors.FrostWhite,
                selectedLeadingIconColor = OpenAgentColors.FrostWhite,
            ),
        )
    }
}

@Composable
fun SchedulerJobCard(
    job: SchedulerJobItem,
    onClick: () -> Unit,
    onDelete: () -> Unit,
    onToggle: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val statusColor by animateColorAsState(
        targetValue = if (job.enabled) OpenAgentColors.TealGlow else OpenAgentColors.IronGray,
        animationSpec = tween(300),
        label = "status_color",
    )

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = ComponentShapes.CardShape,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(SchedulerAccent.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Filled.Schedule,
                    contentDescription = null,
                    tint = SchedulerAccent,
                    modifier = Modifier.size(24.dp),
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = formatJobType(job.type),
                        style = MaterialTheme.typography.labelMedium,
                        color = SchedulerAccent,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(statusColor.copy(alpha = 0.15f))
                            .padding(horizontal = 6.dp, vertical = 1.dp),
                    ) {
                        Text(
                            text = if (job.enabled) "Active" else "Paused",
                            style = MaterialTheme.typography.labelSmall,
                            color = statusColor,
                            fontWeight = FontWeight.Medium,
                        )
                    }
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = job.prompt,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = formatInterval(job.intervalType),
                        style = MaterialTheme.typography.labelSmall,
                        color = OpenAgentColors.IronGray,
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = "\u2022", color = OpenAgentColors.IronGray, fontSize = 10.sp)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "${job.runCount} runs",
                        style = MaterialTheme.typography.labelSmall,
                        color = OpenAgentColors.IronGray,
                    )
                    if (job.nextRunAt != null) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(text = "\u2022", color = OpenAgentColors.IronGray, fontSize = 10.sp)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Next: ${formatTimestamp(job.nextRunAt)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = SchedulerAccent,
                        )
                    }
                }
            }
            Column {
                Switch(
                    checked = job.enabled,
                    onCheckedChange = onToggle,
                    modifier = Modifier.size(36.dp),
                    colors = SwitchDefaults.colors(
                        checkedTrackColor = OpenAgentColors.TealGlow,
                        checkedThumbColor = OpenAgentColors.FrostWhite,
                    ),
                )
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(28.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Delete,
                        contentDescription = "Delete",
                        tint = OpenAgentColors.IronGray,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }
        }
    }
}

@Composable
fun SchedulerEmptyContent(
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(CircleShape)
                .background(SchedulerAccent.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Filled.Schedule,
                contentDescription = null,
                tint = SchedulerAccent,
                modifier = Modifier.size(28.dp),
            )
        }
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = "No Scheduled Jobs",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
            text = "Jobs can be created via the schedule tool in chat",
            style = MaterialTheme.typography.bodySmall,
            color = OpenAgentColors.IronGray,
        )
    }
}

@Composable
fun SchedulerJobDetailHeader(
    type: String,
    prompt: String,
    intervalType: String,
    enabled: Boolean,
    onToggle: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = ComponentShapes.CardShape,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(SchedulerAccent.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Schedule,
                            contentDescription = null,
                            tint = SchedulerAccent,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = formatJobType(type),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = SchedulerAccent,
                    )
                }
                Switch(
                    checked = enabled,
                    onCheckedChange = onToggle,
                    colors = SwitchDefaults.colors(
                        checkedTrackColor = OpenAgentColors.TealGlow,
                        checkedThumbColor = OpenAgentColors.FrostWhite,
                    ),
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = prompt,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.AccessTime,
                    contentDescription = null,
                    modifier = Modifier.size(14.dp),
                    tint = OpenAgentColors.IronGray,
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "Interval: ${formatInterval(intervalType)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = OpenAgentColors.IronGray,
                )
            }
        }
    }
}

@Composable
fun ScheduleRunCard(
    run: ScheduleRunItem,
    modifier: Modifier = Modifier,
) {
    val (statusColor, statusIcon) = when (run.status) {
        "SUCCESS" -> OpenAgentColors.TealGlow to Icons.Filled.Check
        "FAILED" -> OpenAgentColors.RustRed to Icons.Filled.Error
        "CANCELLED" -> OpenAgentColors.IronGray to Icons.Filled.Close
        else -> SchedulerAccent to Icons.Filled.AccessTime
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = ComponentShapes.CardShape,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
        ),
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(statusColor.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = statusIcon,
                    contentDescription = null,
                    tint = statusColor,
                    modifier = Modifier.size(18.dp),
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = run.status,
                        style = MaterialTheme.typography.labelMedium,
                        color = statusColor,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = formatTimestamp(run.startedAt),
                        style = MaterialTheme.typography.labelSmall,
                        color = OpenAgentColors.IronGray,
                    )
                }
                if (run.finishedAt != null) {
                    Spacer(modifier = Modifier.height(2.dp))
                    val duration = run.finishedAt - run.startedAt
                    Text(
                        text = "Duration: ${formatDuration(duration)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = OpenAgentColors.IronGray,
                    )
                }
                if (run.error != null) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = run.error,
                        style = MaterialTheme.typography.labelSmall,
                        color = OpenAgentColors.RustRed,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

internal fun formatJobType(type: String): String = when (type) {
    "RUN_PROMPT" -> "Run Prompt"
    "RUN_RESEARCH" -> "Run Research"
    "RUN_WORKSPACE_SUMMARY" -> "Workspace Summary"
    "RUN_MCP_TOOL" -> "MCP Tool"
    "CLEANUP_FILES" -> "Cleanup Files"
    else -> type.replace("_", " ").lowercase().replaceFirstChar { it.uppercase() }
}

internal fun formatInterval(interval: String): String = when (interval) {
    "ONE_TIME" -> "One-time"
    "HOURLY" -> "Hourly"
    "DAILY" -> "Daily"
    "WEEKLY" -> "Weekly"
    "MONTHLY" -> "Monthly"
    "CUSTOM_CRON" -> "Custom"
    else -> interval.replace("_", " ").lowercase().replaceFirstChar { it.uppercase() }
}

internal fun formatTimestamp(timestamp: Long): String {
    val sdf = SimpleDateFormat("MMM d, HH:mm", Locale.getDefault())
    return sdf.format(timestamp)
}

private fun formatDuration(millis: Long): String {
    val seconds = millis / 1000
    return when {
        seconds < 60 -> "${seconds}s"
        seconds < 3600 -> "${seconds / 60}m ${seconds % 60}s"
        else -> "${seconds / 3600}h ${(seconds % 3600) / 60}m"
    }
}
