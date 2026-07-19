package com.tanvirts.turja.openagent.feature.research

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.outlined.Article
import androidx.compose.material.icons.outlined.Checklist
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tanvirts.turja.openagent.core.common.model.ResearchStatus
import com.tanvirts.turja.openagent.core.designsystem.theme.ComponentShapes
import com.tanvirts.turja.openagent.core.designsystem.theme.OpenAgentColors
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

@Composable
fun ResearchSearchBar(
    query: String,
    onQueryChanged: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    BasicTextField(
        value = query,
        onValueChange = onQueryChanged,
        modifier = modifier
            .fillMaxWidth()
            .clip(ComponentShapes.SearchBarShape)
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        singleLine = true,
        textStyle = TextStyle(
            color = MaterialTheme.colorScheme.onSurface,
            fontSize = 14.sp,
        ),
        decorationBox = { innerTextField ->
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = Icons.Filled.Search,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp),
                )
                Box(modifier = Modifier.weight(1f)) {
                    if (query.isEmpty()) {
                        Text(
                            text = "Search research sessions...",
                            style = TextStyle(
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                                fontSize = 14.sp,
                            ),
                        )
                    }
                    innerTextField()
                }
            }
        },
    )
}

@Composable
fun ResearchSessionCard(
    session: ResearchSessionListItem,
    onClick: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val statusColor = when (session.status) {
        ResearchStatus.COMPLETE -> OpenAgentColors.TealGlow
        ResearchStatus.ERROR -> OpenAgentColors.RustRed
        ResearchStatus.QUEUED -> MaterialTheme.colorScheme.onSurfaceVariant
        else -> OpenAgentColors.SoftViolet
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(ComponentShapes.CardShape)
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.surface,
                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                    ),
                ),
            )
            .clickable(onClick = onClick)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(OpenAgentColors.SoftViolet.copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center,
        ) {
            if (session.status == ResearchStatus.COMPLETE) {
                Icon(
                    imageVector = Icons.Filled.Check,
                    contentDescription = null,
                    tint = OpenAgentColors.SoftViolet,
                    modifier = Modifier.size(20.dp),
                )
            } else if (session.status == ResearchStatus.ERROR) {
                Icon(
                    imageVector = Icons.Filled.Close,
                    contentDescription = null,
                    tint = OpenAgentColors.RustRed,
                    modifier = Modifier.size(20.dp),
                )
            } else {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    strokeWidth = 2.dp,
                    color = OpenAgentColors.SoftViolet,
                )
            }
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = session.query,
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontWeight = FontWeight.Medium,
                ),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )

            Row(
                modifier = Modifier.padding(top = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = session.status.name.lowercase().replaceFirstChar { it.uppercase() },
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = statusColor,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 10.sp,
                    ),
                )

                if (session.sourceCount > 0) {
                    Text(
                        text = "${session.sourceCount} sources",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                            fontSize = 10.sp,
                        ),
                    )
                }

                Text(
                    text = formatRelativeTime(session.updatedAt),
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                        fontSize = 10.sp,
                    ),
                )
            }
        }

        IconButton(onClick = onDelete, modifier = Modifier.size(32.dp)) {
            Icon(
                imageVector = Icons.Filled.Delete,
                contentDescription = "Delete",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(16.dp),
            )
        }
    }
}

@Composable
fun ResearchEmptyContent(
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .size(80.dp)
                .clip(CircleShape)
                .background(OpenAgentColors.SoftViolet.copy(alpha = 0.1f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Outlined.Checklist,
                contentDescription = null,
                tint = OpenAgentColors.SoftViolet,
                modifier = Modifier.size(36.dp),
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Start Research",
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.SemiBold,
            ),
        )

        Text(
            text = "Search the web and synthesize knowledge",
            style = MaterialTheme.typography.bodyMedium.copy(
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            ),
            modifier = Modifier.padding(top = 4.dp),
        )
    }
}

@Composable
fun ResearchQueryInput(
    query: String,
    onQueryChanged: (String) -> Unit,
    onSubmit: () -> Unit,
    isResearching: Boolean,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(ComponentShapes.SearchBarShape)
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        if (isResearching) {
            CircularProgressIndicator(
                modifier = Modifier.size(20.dp),
                strokeWidth = 2.dp,
                color = OpenAgentColors.SoftViolet,
            )
        } else {
            Icon(
                imageVector = Icons.Filled.Search,
                contentDescription = null,
                tint = OpenAgentColors.SoftViolet,
                modifier = Modifier.size(20.dp),
            )
        }

        BasicTextField(
            value = query,
            onValueChange = onQueryChanged,
            modifier = Modifier.weight(1f),
            singleLine = true,
            textStyle = TextStyle(
                color = MaterialTheme.colorScheme.onSurface,
                fontSize = 14.sp,
            ),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(
                onSearch = { onSubmit() },
            ),
            decorationBox = { innerTextField ->
                Box {
                    if (query.isEmpty()) {
                        Text(
                            text = "Enter research query...",
                            style = TextStyle(
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                                fontSize = 14.sp,
                            ),
                        )
                    }
                    innerTextField()
                }
            },
        )

        if (isResearching) {
            IconButton(onClick = onCancel, modifier = Modifier.size(32.dp)) {
                Icon(
                    imageVector = Icons.Filled.Stop,
                    contentDescription = "Cancel",
                    tint = OpenAgentColors.RustRed,
                    modifier = Modifier.size(18.dp),
                )
            }
        } else if (query.isNotBlank()) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(OpenAgentColors.SoftViolet)
                    .clickable(onClick = onSubmit),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Filled.Search,
                    contentDescription = "Search",
                    tint = OpenAgentColors.DeepNavy,
                    modifier = Modifier.size(16.dp),
                )
            }
        }
    }
}

@Composable
fun ResearchProgressStepper(
    status: ResearchStatus,
    modifier: Modifier = Modifier,
) {
    val phases = listOf(
        ResearchStatus.QUEUED to "Queue",
        ResearchStatus.SEARCHING to "Search",
        ResearchStatus.FETCHING to "Fetch",
        ResearchStatus.SYNTHESIZING to "Synthesize",
        ResearchStatus.COMPLETE to "Done",
    )

    val currentIndex = phases.indexOfFirst { it.first == status }
        .coerceAtLeast(0)

    val isError = status == ResearchStatus.ERROR

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        phases.forEachIndexed { index, (_, label) ->
            val isActive = index <= currentIndex && !isError
            val isCurrent = index == currentIndex && !isError

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.weight(1f),
            ) {
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(
                            when {
                                isError && index == currentIndex -> OpenAgentColors.RustRed
                                isActive -> OpenAgentColors.SoftViolet
                                else -> MaterialTheme.colorScheme.surfaceVariant
                            },
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    if (isCurrent && status != ResearchStatus.COMPLETE) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(14.dp),
                            strokeWidth = 2.dp,
                            color = OpenAgentColors.DeepNavy,
                        )
                    } else if (isActive) {
                        Icon(
                            imageVector = Icons.Filled.Check,
                            contentDescription = null,
                            tint = OpenAgentColors.DeepNavy,
                            modifier = Modifier.size(14.dp),
                        )
                    }
                }

                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 9.sp,
                        color = when {
                            isError && index == currentIndex -> OpenAgentColors.RustRed
                            isActive -> OpenAgentColors.SoftViolet
                            else -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                        },
                        fontWeight = if (isCurrent) FontWeight.SemiBold else FontWeight.Normal,
                    ),
                    modifier = Modifier.padding(top = 2.dp),
                )
            }

            if (index < phases.lastIndex) {
                val lineWidth by animateDpAsState(
                    targetValue = if (isActive && index < currentIndex) 16.dp else 12.dp,
                    animationSpec = tween(300),
                    label = "stepper_line",
                )
                Box(
                    modifier = Modifier
                        .width(lineWidth)
                        .height(2.dp)
                        .background(
                            if (isActive && index < currentIndex) OpenAgentColors.SoftViolet
                            else MaterialTheme.colorScheme.surfaceVariant,
                        ),
                )
            }
        }
    }
}

@Composable
fun ResearchSourceCard(
    source: ResearchSourceItem,
    onToggleSelect: () -> Unit,
    onViewSource: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(ComponentShapes.CardShape)
            .background(
                if (source.selected) {
                    OpenAgentColors.SoftViolet.copy(alpha = 0.08f)
                } else {
                    MaterialTheme.colorScheme.surface
                },
            )
            .clickable(onClick = onViewSource)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(
                    if (source.selected) OpenAgentColors.SoftViolet.copy(alpha = 0.2f)
                    else MaterialTheme.colorScheme.surfaceVariant,
                ),
            contentAlignment = Alignment.Center,
        ) {
            if (source.selected) {
                Icon(
                    imageVector = Icons.Filled.Check,
                    contentDescription = "Selected",
                    tint = OpenAgentColors.SoftViolet,
                    modifier = Modifier.size(18.dp),
                )
            } else {
                Icon(
                    imageVector = Icons.Filled.Language,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(16.dp),
                )
            }
        }

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = source.title,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.Medium,
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )

            Row(
                modifier = Modifier.padding(top = 2.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = source.domain,
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = OpenAgentColors.SoftViolet,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                    ),
                )

                if (source.score != null) {
                    Text(
                        text = "${(source.score * 100).toInt()}%",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                            fontSize = 10.sp,
                        ),
                    )
                }

                if (source.hasExtractedText) {
                    Text(
                        text = "Fetched",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = OpenAgentColors.TealGlow,
                            fontSize = 10.sp,
                        ),
                    )
                }
            }

            if (source.snippet.isNotBlank()) {
                Text(
                    text = source.snippet,
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    ),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 4.dp),
                )
            }
        }

        IconButton(
            onClick = onToggleSelect,
            modifier = Modifier.size(28.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(20.dp)
                    .clip(CircleShape)
                    .background(
                        if (source.selected) OpenAgentColors.SoftViolet
                        else MaterialTheme.colorScheme.surfaceVariant,
                    )
                    .padding(0.dp),
            )
        }
    }
}

@Composable
fun ResearchSummarySection(
    summary: String,
    streamingContent: String,
    isStreaming: Boolean,
    modifier: Modifier = Modifier,
) {
    val displayText = if (isStreaming && streamingContent.isNotBlank()) streamingContent else summary

    if (displayText.isBlank()) return

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(ComponentShapes.CardShape)
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        OpenAgentColors.SoftViolet.copy(alpha = 0.06f),
                        MaterialTheme.colorScheme.surface,
                    ),
                ),
            )
            .padding(16.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(
                imageVector = Icons.Outlined.Article,
                contentDescription = null,
                tint = OpenAgentColors.SoftViolet,
                modifier = Modifier.size(18.dp),
            )

            Text(
                text = "Summary",
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.SemiBold,
                    color = OpenAgentColors.SoftViolet,
                ),
            )

            if (isStreaming) {
                LinearProgressIndicator(
                    modifier = Modifier
                        .weight(1f)
                        .height(2.dp)
                        .clip(CircleShape),
                    color = OpenAgentColors.SoftViolet,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Phase 7+8: render the markdown-formatted summary via the shared
        // MarkdownText component. Headings / bold / lists / code blocks now
        // display correctly instead of as plain text.
        if (isStreaming) {
            // While streaming we still use plain Text so partial markdown
            // doesn't render awkwardly (half-finished code fences etc).
            Text(
                text = displayText,
                style = MaterialTheme.typography.bodyMedium.copy(
                    lineHeight = 22.sp,
                ),
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "...",
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                ),
            )
        } else {
            com.tanvirts.turja.openagent.core.markdown.MarkdownText(
                markdown = displayText,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

private fun formatRelativeTime(timestamp: Long): String {
    val diff = System.currentTimeMillis() - timestamp
    return when {
        diff < TimeUnit.MINUTES.toMillis(1) -> "Just now"
        diff < TimeUnit.HOURS.toMillis(1) -> "${TimeUnit.MILLISECONDS.toMinutes(diff)}m ago"
        diff < TimeUnit.DAYS.toMillis(1) -> "${TimeUnit.MILLISECONDS.toHours(diff)}h ago"
        diff < TimeUnit.DAYS.toMillis(7) -> "${TimeUnit.MILLISECONDS.toDays(diff)}d ago"
        else -> SimpleDateFormat("MMM d", Locale.getDefault()).format(Date(timestamp))
    }
}
