package com.tanvirts.turja.openagent.feature.workspace

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.StickyNote2
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.tanvirts.turja.openagent.core.designsystem.component.AppTopBar
import com.tanvirts.turja.openagent.core.designsystem.component.EmptyState
import com.tanvirts.turja.openagent.core.designsystem.component.ErrorState
import com.tanvirts.turja.openagent.core.designsystem.component.LoadingState
import com.tanvirts.turja.openagent.core.designsystem.theme.ComponentShapes
import com.tanvirts.turja.openagent.core.designsystem.theme.OpenAgentColors
import com.tanvirts.turja.openagent.core.designsystem.theme.OpenAgentGradients

@Composable
fun WorkspaceDetailScreen(
    onNavigateBack: () -> Unit,
    onNavigateToFile: (String) -> Unit,
    onNavigateToNote: (String, String) -> Unit,
    onNavigateToCreateNote: (String) -> Unit,
    viewModel: WorkspaceDetailViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsState()
    val navigationEvents = viewModel.navigationEvents

    LaunchedEffect(Unit) {
        navigationEvents.collect { event ->
            when (event) {
                is WorkspaceNavigationEvent.OpenFile -> onNavigateToFile(event.fileId)
                is WorkspaceNavigationEvent.OpenNote -> onNavigateToNote(event.workspaceId, event.noteId)
                is WorkspaceNavigationEvent.CreateNote -> onNavigateToCreateNote(event.workspaceId)
                WorkspaceNavigationEvent.NavigateBack -> onNavigateBack()
            }
        }
    }

    Scaffold(
        topBar = {
            AppTopBar(
                title = uiState.workspaceName.ifBlank { "Workspace" },
                navigationIcon = Icons.Default.ArrowBack,
                onNavigationClick = onNavigateBack,
                accentColor = OpenAgentColors.SlateElevated,
            )
        },
        floatingActionButton = {
            if (uiState.activeTab == WorkspaceTab.NOTES) {
                FloatingActionButton(
                    onClick = { viewModel.onEvent(WorkspaceDetailEvent.CreateNote(uiState.workspaceId)) },
                    shape = ComponentShapes.FloatingActionButtonShape,
                    containerColor = OpenAgentColors.SlateElevated,
                    contentColor = OpenAgentColors.FrostWhite,
                ) {
                    Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = "New note",
                    )
                }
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
                uiState.isLoading -> {
                    LoadingState(message = "Loading workspace...")
                }
                uiState.error != null -> {
                    ErrorState(
                        title = "Failed to Load",
                        message = uiState.error ?: "Unknown error",
                        onRetry = { viewModel.onEvent(WorkspaceDetailEvent.Refresh) },
                        secondaryActionLabel = "Dismiss",
                        onSecondaryAction = { viewModel.onEvent(WorkspaceDetailEvent.DismissError) },
                    )
                }
                else -> {
                    Column(modifier = Modifier.fillMaxSize()) {
                        WorkspaceInfoHeader(
                            name = uiState.workspaceName,
                            description = uiState.workspaceDescription,
                            fileCount = uiState.files.size,
                            noteCount = uiState.notes.size,
                            totalSize = uiState.totalFileSize,
                            modifier = Modifier.padding(16.dp),
                        )

                        WorkspaceSearchBar(
                            query = uiState.searchQuery,
                            onQueryChanged = { viewModel.onEvent(WorkspaceDetailEvent.Search(it)) },
                            modifier = Modifier.padding(horizontal = 16.dp),
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        WorkspaceTabSelector(
                            activeTab = uiState.activeTab,
                            onTabSelected = { viewModel.onEvent(WorkspaceDetailEvent.TabSelected(it)) },
                            fileCount = uiState.files.size,
                            noteCount = uiState.notes.size,
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        LazyColumn(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxSize(),
                        ) {
                            when (uiState.activeTab) {
                                WorkspaceTab.FILES -> {
                                    if (uiState.files.isEmpty()) {
                                        item {
                                            if (uiState.searchQuery.isBlank()) {
                                                WorkspaceEmptyFiles()
                                            } else {
                                                EmptyState(
                                                    title = "No Results",
                                                    message = "No files match \"${uiState.searchQuery}\"",
                                                    icon = Icons.Outlined.Search,
                                                )
                                            }
                                        }
                                    } else {
                                        items(
                                            items = uiState.files,
                                            key = { it.id },
                                        ) { file ->
                                            WorkspaceFileCard(
                                                file = file,
                                                onClick = { viewModel.onEvent(WorkspaceDetailEvent.FileClicked(file.id)) },
                                                onDelete = { viewModel.onEvent(WorkspaceDetailEvent.DeleteFile(file.id)) },
                                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                                            )
                                        }
                                    }
                                }
                                WorkspaceTab.NOTES -> {
                                    if (uiState.notes.isEmpty()) {
                                        item {
                                            if (uiState.searchQuery.isBlank()) {
                                                WorkspaceEmptyNotes(
                                                    onCreateNote = {
                                                        viewModel.onEvent(
                                                            WorkspaceDetailEvent.CreateNote(uiState.workspaceId)
                                                        )
                                                    },
                                                )
                                            } else {
                                                EmptyState(
                                                    title = "No Results",
                                                    message = "No notes match \"${uiState.searchQuery}\"",
                                                    icon = Icons.Outlined.StickyNote2,
                                                )
                                            }
                                        }
                                    } else {
                                        items(
                                            items = uiState.notes,
                                            key = { it.id },
                                        ) { note ->
                                            WorkspaceNoteCard(
                                                note = note,
                                                onClick = { viewModel.onEvent(WorkspaceDetailEvent.NoteClicked(note.id)) },
                                                onDelete = { viewModel.onEvent(WorkspaceDetailEvent.DeleteNote(note.id)) },
                                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
