package com.tanvirts.turja.openagent.feature.settings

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
import androidx.compose.material.icons.filled.CloudQueue
import androidx.compose.material.icons.outlined.Search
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
fun ProviderListScreen(
    onNavigateToProviderEdit: (String?) -> Unit,
    onNavigateBack: () -> Unit,
    viewModel: ProviderListViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsState()
    val navigationEvents = viewModel.navigationEvents

    LaunchedEffect(Unit) {
        navigationEvents.collect { event ->
            when (event) {
                is SettingsNavigationEvent.NavigateToProviderEdit -> onNavigateToProviderEdit(event.providerId)
                is SettingsNavigationEvent.NavigateBack -> onNavigateBack()
                else -> {}
            }
        }
    }

    Scaffold(
        topBar = {
            AppTopBar(
                title = "Provider Profiles",
                accentColor = OpenAgentColors.SoftViolet,
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { viewModel.onEvent(ProviderListEvent.AddProvider) },
                shape = ComponentShapes.FloatingActionButtonShape,
                containerColor = OpenAgentColors.SoftViolet,
            ) {
                Icon(
                    imageVector = Icons.Filled.CloudQueue,
                    contentDescription = "Add Provider",
                    tint = OpenAgentColors.DeepNavy,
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
                uiState.isLoading -> {
                    LoadingState(message = "Loading providers...")
                }
                uiState.error != null -> {
                    ErrorState(
                        title = "Failed to Load",
                        message = uiState.error ?: "Unknown error",
                        onRetry = { viewModel.onEvent(ProviderListEvent.Refresh) },
                        secondaryActionLabel = "Dismiss",
                        onSecondaryAction = { viewModel.onEvent(ProviderListEvent.DismissError) },
                    )
                }
                uiState.providers.isEmpty() && uiState.searchQuery.isEmpty() -> {
                    SettingsEmptyContent(
                        icon = Icons.Filled.CloudQueue,
                        title = "No Providers",
                        subtitle = "Add a provider to get started",
                    )
                }
                else -> {
                    Column(modifier = Modifier.fillMaxSize()) {
                        SettingsSearchBar(
                            query = uiState.searchQuery,
                            onQueryChanged = { viewModel.onEvent(ProviderListEvent.Search(it)) },
                            placeholder = "Search providers...",
                            modifier = Modifier.padding(16.dp),
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        LazyColumn(modifier = Modifier.weight(1f)) {
                            items(
                                items = uiState.providers,
                                key = { it.id },
                            ) { provider ->
                                ProviderCard(
                                    provider = provider,
                                    onClick = { viewModel.onEvent(ProviderListEvent.ProviderClicked(provider.id)) },
                                    onDelete = { viewModel.onEvent(ProviderListEvent.DeleteProvider(provider.id)) },
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                                )
                            }

                            if (uiState.providers.isEmpty() && uiState.searchQuery.isNotBlank()) {
                                item {
                                    EmptyState(
                                        title = "No Results",
                                        message = "No providers match \"${uiState.searchQuery}\"",
                                        icon = Icons.Outlined.Search,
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
