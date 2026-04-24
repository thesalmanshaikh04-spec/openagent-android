package com.tanvirts.turja.openagent.feature.research

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.tanvirts.turja.openagent.core.designsystem.component.AppTopBar
import com.tanvirts.turja.openagent.core.designsystem.component.ErrorState
import com.tanvirts.turja.openagent.core.designsystem.component.LoadingState
import com.tanvirts.turja.openagent.core.designsystem.theme.OpenAgentColors
import com.tanvirts.turja.openagent.core.designsystem.theme.OpenAgentGradients

@Composable
fun SourceViewerScreen(
    onNavigateBack: () -> Unit,
    viewModel: SourceViewerViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    Scaffold(
        topBar = {
            AppTopBar(
                title = "Source",
                navigationIcon = Icons.AutoMirrored.Filled.ArrowBack,
                onNavigationClick = onNavigateBack,
                accentColor = OpenAgentColors.SoftViolet,
                actionIcon = Icons.Filled.OpenInNew,
                onActionClick = {
                    if (uiState.url.isNotBlank()) {
                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(uiState.url))
                        context.startActivity(intent)
                    }
                },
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
                uiState.isLoading -> LoadingState(message = "Loading source...")
                uiState.error != null -> ErrorState(
                    title = "Failed to load source",
                    message = uiState.error ?: "Unknown error",
                    onRetry = { viewModel.onEvent(SourceViewerEvent.RetryLoad) },
                    secondaryActionLabel = "Dismiss",
                    onSecondaryAction = { viewModel.onEvent(SourceViewerEvent.DismissError) },
                )
                else -> SourceContent(
                    state = uiState,
                    onOpenInBrowser = {
                        if (uiState.url.isNotBlank()) {
                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(uiState.url))
                            context.startActivity(intent)
                        }
                    },
                )
            }
        }
    }
}

@Composable
private fun SourceContent(
    state: SourceViewerUiState,
    onOpenInBrowser: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 8.dp),
    ) {
        SourceHeader(
            title = state.title,
            domain = state.domain,
            onOpenInBrowser = onOpenInBrowser,
        )

        Spacer(modifier = Modifier.height(16.dp))

        if (state.content.isNotBlank()) {
            Text(
                text = state.content,
                style = MaterialTheme.typography.bodyMedium.copy(
                    lineHeight = 22.sp,
                ),
                color = MaterialTheme.colorScheme.onSurface,
            )
        } else {
            Text(
                text = "No content available for this source.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun SourceHeader(
    title: String,
    domain: String,
    onOpenInBrowser: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(OpenAgentColors.SoftViolet.copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Filled.Language,
                contentDescription = null,
                tint = OpenAgentColors.SoftViolet,
                modifier = Modifier.size(20.dp),
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.SemiBold,
                ),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = domain,
                style = MaterialTheme.typography.labelSmall.copy(
                    color = OpenAgentColors.SoftViolet,
                    fontWeight = FontWeight.Medium,
                ),
            )
        }

        IconButton(onClick = onOpenInBrowser) {
            Icon(
                imageVector = Icons.Filled.OpenInNew,
                contentDescription = "Open in browser",
                tint = OpenAgentColors.SoftViolet,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}
