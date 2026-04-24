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
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import com.tanvirts.turja.openagent.core.designsystem.component.AppTopBar
import com.tanvirts.turja.openagent.core.designsystem.component.ErrorState
import com.tanvirts.turja.openagent.core.designsystem.component.LoadingState
import com.tanvirts.turja.openagent.core.designsystem.theme.OpenAgentColors
import com.tanvirts.turja.openagent.core.designsystem.theme.OpenAgentGradients

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DocumentViewerScreen(
    onNavigateBack: () -> Unit,
    viewModel: DocumentViewerViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsState()
    val navigationEvents = viewModel.navigationEvents

    LaunchedEffect(Unit) {
        navigationEvents.collect { event ->
            when (event) {
                is WorkspaceNavigationEvent.NavigateBack -> onNavigateBack()
                else -> {}
            }
        }
    }

    Scaffold(
        topBar = {
            AppTopBar(
                title = uiState.fileName.ifBlank { "Document" },
                navigationIcon = Icons.Default.ArrowBack,
                onNavigationClick = { viewModel.onEvent(DocumentViewerEvent.GoBack) },
                accentColor = OpenAgentColors.SlateElevated,
            )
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
                    LoadingState(message = "Loading document...")
                }
                uiState.error != null -> {
                    ErrorState(
                        title = "Failed to Load",
                        message = uiState.error ?: "Unknown error",
                        onRetry = { viewModel.onEvent(DocumentViewerEvent.RetryLoad) },
                    )
                }
                else -> {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                    ) {
                        item {
                            DocumentInfoHeader(
                                fileName = uiState.fileName,
                                mime = uiState.mime,
                                size = uiState.size,
                                chunkCount = uiState.chunks.size,
                            )
                        }

                        item {
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = "Content",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                        }

                        if (uiState.chunks.isNotEmpty()) {
                            items(
                                items = uiState.chunks,
                                key = { it.id },
                            ) { chunk ->
                                DocumentChunkCard(
                                    chunk = chunk,
                                    modifier = Modifier.padding(vertical = 4.dp),
                                )
                            }
                        } else if (uiState.content.isNotBlank()) {
                            item {
                                Text(
                                    text = uiState.content,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        } else {
                            item {
                                Text(
                                    text = "No content available for this file.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = OpenAgentColors.IronGray,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DocumentInfoHeader(
    fileName: String,
    mime: String,
    size: Long,
    chunkCount: Int,
) {
    Column {
        Text(
            text = fileName,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "$mime \u2022 ${formatFileSize(size)} \u2022 $chunkCount chunks",
            style = MaterialTheme.typography.bodySmall,
            color = OpenAgentColors.IronGray,
        )
    }
}
