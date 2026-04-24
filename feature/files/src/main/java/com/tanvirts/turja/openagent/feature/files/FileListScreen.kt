package com.tanvirts.turja.openagent.feature.files

import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.InsertDriveFile
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.tanvirts.turja.openagent.core.designsystem.component.AppTopBar
import com.tanvirts.turja.openagent.core.designsystem.component.EmptyState
import com.tanvirts.turja.openagent.core.designsystem.component.ErrorState
import com.tanvirts.turja.openagent.core.designsystem.component.LoadingState
import com.tanvirts.turja.openagent.core.designsystem.theme.ComponentShapes
import com.tanvirts.turja.openagent.core.designsystem.theme.OpenAgentColors
import com.tanvirts.turja.openagent.core.designsystem.theme.OpenAgentGradients
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun FileListScreen(
    onNavigateBack: () -> Unit,
    onNavigateToImport: () -> Unit,
    viewModel: FileListViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.navigationEvents.collect { event ->
            when (event) {
                FileNavigationEvent.OpenImport -> onNavigateToImport()
                FileNavigationEvent.NavigateBack -> onNavigateBack()
            }
        }
    }

    Scaffold(
        topBar = {
            AppTopBar(
                title = "Files",
                navigationIcon = Icons.AutoMirrored.Filled.ArrowBack,
                onNavigationClick = onNavigateBack,
                accentColor = OpenAgentColors.TealGlow,
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { viewModel.onEvent(FileListEvent.NavigateToImport) },
                containerColor = OpenAgentColors.TealGlow,
                contentColor = OpenAgentColors.DeepNavy,
                shape = ComponentShapes.FloatingActionButtonShape,
            ) {
                Icon(
                    imageVector = Icons.Filled.Add,
                    contentDescription = "Import file",
                )
            }
        },
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(OpenAgentGradients.surfaceGradient()),
        ) {
            when {
                state.isLoading -> LoadingState(message = "Loading files...")
                state.error != null -> ErrorState(
                    title = "Error",
                    message = state.error ?: "Unknown error",
                    onRetry = { viewModel.onEvent(FileListEvent.Refresh) },
                    secondaryActionLabel = "Dismiss",
                    onSecondaryAction = { viewModel.onEvent(FileListEvent.DismissError) },
                )
                else -> {
                    val filtered = if (state.searchQuery.isBlank()) state.files
                    else state.files.filter {
                        it.name.contains(state.searchQuery, ignoreCase = true)
                    }

                    Column(modifier = Modifier.fillMaxSize()) {
                        FileSearchBar(
                            query = state.searchQuery,
                            onQueryChanged = { viewModel.onEvent(FileListEvent.Search(it)) },
                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
                        )

                        if (filtered.isEmpty()) {
                            EmptyState(
                                title = if (state.files.isEmpty()) "No Files Yet"
                                else "No results",
                                message = if (state.files.isEmpty())
                                    "Import files to browse and search their content."
                                else
                                    "Try a different search term.",
                                actionLabel = if (state.files.isEmpty()) "Import" else null,
                                onAction = if (state.files.isEmpty()) {
                                    { viewModel.onEvent(FileListEvent.NavigateToImport) }
                                } else null,
                            )
                        } else {
                            LazyColumn(modifier = Modifier.weight(1f)) {
                                items(
                                    items = filtered,
                                    key = { it.id },
                                ) { file ->
                                    FileCard(
                                        file = file,
                                        onDelete = { viewModel.onEvent(FileListEvent.DeleteFile(file.id)) },
                                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 3.dp),
                                    )
                                }

                                item { Spacer(modifier = Modifier.height(80.dp)) }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FileSearchBar(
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
                            text = "Search files...",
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
private fun FileCard(
    file: FileListItem,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val (icon, accentColor) = fileIconAndColor(file.mimeType)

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
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(accentColor.copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accentColor,
                modifier = Modifier.size(20.dp),
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = file.name,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.Medium,
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Row(
                modifier = Modifier.padding(top = 2.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (file.workspaceName != null) {
                    Text(
                        text = file.workspaceName,
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = accentColor,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                        ),
                    )
                }
                Text(
                    text = formatFileSize(file.size),
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                        fontSize = 10.sp,
                    ),
                )
                Text(
                    text = formatDate(file.importedAt),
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

private fun fileIconAndColor(mime: String): Pair<ImageVector, Color> {
    return when {
        mime.startsWith("text/html") -> Icons.Filled.Description to OpenAgentColors.EmberGold
        mime.startsWith("text/") -> Icons.Filled.InsertDriveFile to OpenAgentColors.TealGlow
        mime.startsWith("application/pdf") -> Icons.Filled.PictureAsPdf to OpenAgentColors.RustRed
        else -> Icons.Filled.InsertDriveFile to OpenAgentColors.MistSilver
    }
}

private fun formatFileSize(bytes: Long): String {
    return when {
        bytes < 1024 -> "$bytes B"
        bytes < 1024 * 1024 -> "${bytes / 1024} KB"
        else -> "${bytes / (1024 * 1024)} MB"
    }
}

private fun formatDate(timestamp: Long): String {
    val sdf = SimpleDateFormat("MMM d, yyyy", Locale.getDefault())
    return sdf.format(Date(timestamp))
}
