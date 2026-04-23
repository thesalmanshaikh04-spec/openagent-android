package com.tanvirts.turja.openagent.feature.workspace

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
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.InsertDriveFile
import androidx.compose.material.icons.filled.Note
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.StickyNote2
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tanvirts.turja.openagent.core.designsystem.theme.ComponentShapes
import com.tanvirts.turja.openagent.core.designsystem.theme.OpenAgentColors
import com.tanvirts.turja.openagent.core.designsystem.theme.OpenAgentGradients
import java.text.SimpleDateFormat
import java.util.Locale

private val WorkspaceAccent = OpenAgentColors.SlateElevated
private val WorkspaceAccentLight = OpenAgentColors.StormGray
private val WorkspaceAccentBright = OpenAgentColors.MistSilver

@Composable
fun WorkspaceSearchBar(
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
                            text = "Search files & notes...",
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
                        contentDescription = "Clear search",
                        tint = OpenAgentColors.IronGray,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }
        }
    }
}

@Composable
fun WorkspaceTabSelector(
    activeTab: WorkspaceTab,
    onTabSelected: (WorkspaceTab) -> Unit,
    fileCount: Int,
    noteCount: Int,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        FilterChip(
            selected = activeTab == WorkspaceTab.FILES,
            onClick = { onTabSelected(WorkspaceTab.FILES) },
            label = { Text("Files ($fileCount)") },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Filled.Folder,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                )
            },
            shape = ComponentShapes.ChipShape,
            colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = WorkspaceAccent,
                selectedLabelColor = OpenAgentColors.FrostWhite,
                selectedLeadingIconColor = OpenAgentColors.FrostWhite,
            ),
        )
        FilterChip(
            selected = activeTab == WorkspaceTab.NOTES,
            onClick = { onTabSelected(WorkspaceTab.NOTES) },
            label = { Text("Notes ($noteCount)") },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Filled.StickyNote2,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                )
            },
            shape = ComponentShapes.ChipShape,
            colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = WorkspaceAccent,
                selectedLabelColor = OpenAgentColors.FrostWhite,
                selectedLeadingIconColor = OpenAgentColors.FrostWhite,
            ),
        )
    }
}

@Composable
fun WorkspaceFileCard(
    file: FileItemUi,
    onClick: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val iconTint by animateColorAsState(
        targetValue = mimeToColor(file.mime),
        animationSpec = tween(300),
        label = "mime_color",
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
                    .background(iconTint.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = mimeToIcon(file.mime),
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(24.dp),
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = file.name,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = formatFileSize(file.size),
                        style = MaterialTheme.typography.bodySmall,
                        color = OpenAgentColors.IronGray,
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "\u2022",
                        color = OpenAgentColors.IronGray,
                        fontSize = 10.sp,
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = formatDate(file.updatedAt),
                        style = MaterialTheme.typography.bodySmall,
                        color = OpenAgentColors.IronGray,
                    )
                }
                if (file.status != "READY") {
                    Spacer(modifier = Modifier.height(4.dp))
                    FileStatusBadge(status = file.status)
                }
            }
            IconButton(
                onClick = onDelete,
                modifier = Modifier.size(32.dp),
            ) {
                Icon(
                    imageVector = Icons.Filled.Delete,
                    contentDescription = "Delete file",
                    tint = OpenAgentColors.IronGray,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}

@Composable
fun WorkspaceNoteCard(
    note: NoteItemUi,
    onClick: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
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
        Column(modifier = Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(WorkspaceAccent.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Filled.Note,
                        contentDescription = null,
                        tint = WorkspaceAccentBright,
                        modifier = Modifier.size(20.dp),
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = note.title.ifBlank { "Untitled Note" },
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = formatDate(note.updatedAt),
                        style = MaterialTheme.typography.bodySmall,
                        color = OpenAgentColors.IronGray,
                    )
                }
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(32.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Delete,
                        contentDescription = "Delete note",
                        tint = OpenAgentColors.IronGray,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
            if (note.body.isNotBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = note.body,
                    style = MaterialTheme.typography.bodySmall,
                    color = OpenAgentColors.AshGray,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            if (note.tags != "[]") {
                Spacer(modifier = Modifier.height(6.dp))
                NoteTagsRow(tags = note.tags)
            }
        }
    }
}

@Composable
fun WorkspaceEmptyFiles(modifier: Modifier = Modifier) {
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
                .background(WorkspaceAccent.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Filled.Folder,
                contentDescription = null,
                tint = WorkspaceAccentBright,
                modifier = Modifier.size(28.dp),
            )
        }
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = "No Files",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
            text = "Import files to this workspace",
            style = MaterialTheme.typography.bodySmall,
            color = OpenAgentColors.IronGray,
        )
    }
}

@Composable
fun WorkspaceEmptyNotes(
    onCreateNote: () -> Unit,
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
                .background(WorkspaceAccent.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Filled.StickyNote2,
                contentDescription = null,
                tint = WorkspaceAccentBright,
                modifier = Modifier.size(28.dp),
            )
        }
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = "No Notes",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Create a note to get started",
            style = MaterialTheme.typography.bodySmall,
            color = OpenAgentColors.IronGray,
        )
    }
}

@Composable
fun WorkspaceInfoHeader(
    name: String,
    description: String,
    fileCount: Int,
    noteCount: Int,
    totalSize: Long,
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
            Text(
                text = name,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
            )
            if (description.isNotBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = OpenAgentColors.AshGray,
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                StatChip(label = "$fileCount files", icon = Icons.Filled.Folder)
                StatChip(label = "$noteCount notes", icon = Icons.Filled.StickyNote2)
                StatChip(label = formatFileSize(totalSize), icon = Icons.Filled.Description)
            }
        }
    }
}

@Composable
private fun StatChip(
    label: String,
    icon: ImageVector,
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(14.dp),
            tint = OpenAgentColors.IronGray,
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = OpenAgentColors.IronGray,
        )
    }
}

@Composable
fun DocumentChunkCard(
    chunk: DocumentChunkUi,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = ComponentShapes.CardShape,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
        ),
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(WorkspaceAccent.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "${chunk.index + 1}",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = WorkspaceAccentBright,
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                if (chunk.sectionTitle != null) {
                    Text(
                        text = chunk.sectionTitle,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
                if (chunk.pageNumber != null) {
                    Spacer(modifier = Modifier.weight(1f))
                    Text(
                        text = "p. ${chunk.pageNumber}",
                        style = MaterialTheme.typography.labelSmall,
                        color = OpenAgentColors.IronGray,
                    )
                }
                if (chunk.tokenCount != null) {
                    Spacer(modifier = Modifier.weight(1f))
                    Text(
                        text = "${chunk.tokenCount} tokens",
                        style = MaterialTheme.typography.labelSmall,
                        color = OpenAgentColors.IronGray,
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = chunk.text,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                lineHeight = 18.sp,
            )
        }
    }
}

@Composable
fun FileStatusBadge(status: String) {
    val (color, label) = when (status) {
        "IMPORTING" -> OpenAgentColors.EmberGold to "Importing"
        "PROCESSING" -> OpenAgentColors.EmberGold to "Processing"
        "ERROR" -> OpenAgentColors.RustRed to "Error"
        else -> return
    }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        if (status == "IMPORTING" || status == "PROCESSING") {
            LinearProgressIndicator(
                modifier = Modifier
                    .width(40.dp)
                    .height(2.dp)
                    .clip(RoundedCornerShape(1.dp)),
                color = color,
                trackColor = color.copy(alpha = 0.2f),
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = color,
        )
    }
}

@Composable
private fun NoteTagsRow(tags: String) {
    val parsed = parseTags(tags)
    if (parsed.isEmpty()) return
    Row(
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        parsed.take(3).forEach { tag ->
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(WorkspaceAccent.copy(alpha = 0.12f))
                    .padding(horizontal = 6.dp, vertical = 2.dp),
            ) {
                Text(
                    text = tag,
                    style = MaterialTheme.typography.labelSmall,
                    color = WorkspaceAccentBright,
                )
            }
        }
        if (parsed.size > 3) {
            Text(
                text = "+${parsed.size - 3}",
                style = MaterialTheme.typography.labelSmall,
                color = OpenAgentColors.IronGray,
                modifier = Modifier.padding(horizontal = 4.dp),
            )
        }
    }
}

private fun mimeToIcon(mime: String): ImageVector = when {
    mime.startsWith("image/") -> Icons.Filled.Image
    mime == "application/pdf" -> Icons.Filled.PictureAsPdf
    mime.startsWith("text/markdown") -> Icons.Filled.Description
    mime.startsWith("text/") -> Icons.Filled.Description
    else -> Icons.Filled.InsertDriveFile
}

private fun mimeToColor(mime: String): Color = when {
    mime.startsWith("image/") -> OpenAgentColors.TealGlow
    mime == "application/pdf" -> OpenAgentColors.RustRed
    mime.startsWith("text/markdown") -> OpenAgentColors.SoftViolet
    mime.startsWith("text/") -> OpenAgentColors.EmberGold
    else -> WorkspaceAccentBright
}

internal fun formatFileSize(bytes: Long): String = when {
    bytes < 1024 -> "$bytes B"
    bytes < 1024 * 1024 -> "${bytes / 1024} KB"
    bytes < 1024 * 1024 * 1024 -> "${"%.1f".format(bytes / (1024.0 * 1024.0))} MB"
    else -> "${"%.1f".format(bytes / (1024.0 * 1024.0 * 1024.0))} GB"
}

private fun formatDate(timestamp: Long): String {
    val sdf = SimpleDateFormat("MMM d, yyyy", Locale.getDefault())
    return sdf.format(timestamp)
}

private fun parseTags(tags: String): List<String> {
    return try {
        tags.trimStart('[').trimEnd(']')
            .split(",")
            .map { it.trim().trim('"').trim('\'') }
            .filter { it.isNotBlank() }
    } catch (_: Exception) {
        emptyList()
    }
}
