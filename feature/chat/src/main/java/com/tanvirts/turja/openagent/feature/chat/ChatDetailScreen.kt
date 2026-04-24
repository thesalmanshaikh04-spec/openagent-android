package com.tanvirts.turja.openagent.feature.chat

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.tanvirts.turja.openagent.core.designsystem.component.AppTopBar
import com.tanvirts.turja.openagent.core.designsystem.component.ErrorState
import com.tanvirts.turja.openagent.core.designsystem.component.LoadingState
import com.tanvirts.turja.openagent.core.designsystem.theme.OpenAgentColors
import com.tanvirts.turja.openagent.core.designsystem.theme.OpenAgentGradients
import kotlinx.coroutines.launch

@Composable
fun ChatDetailScreen(
    onNavigateBack: () -> Unit,
    viewModel: ChatDetailViewModel = hiltViewModel(),
    modifier: Modifier = Modifier,
) {
    val state by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.navigationEvents.collect { event ->
            when (event) {
                is ChatNavigationEvent.NavigateBack -> onNavigateBack()
                is ChatNavigationEvent.OpenChatDetail -> { }
                ChatNavigationEvent.OpenNewChat -> { }
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(brush = OpenAgentGradients.surfaceGradient()),
    ) {
        AppTopBar(
            title = state.title,
            subtitle = buildSubtitle(state),
            navigationIcon = Icons.AutoMirrored.Filled.ArrowBack,
            onNavigationClick = { viewModel.onEvent(ChatDetailEvent.GoBack) },
            accentColor = OpenAgentColors.EmberGold,
        )

        Box(modifier = Modifier.weight(1f)) {
            when {
                state.isLoading -> LoadingState(message = "Loading chat")
                state.error != null -> ErrorState(
                    title = "Something went wrong",
                    message = state.error ?: "Unknown error",
                    onRetry = { viewModel.onEvent(ChatDetailEvent.RetryLoad) },
                    secondaryActionLabel = "Dismiss",
                    onSecondaryAction = { viewModel.onEvent(ChatDetailEvent.DismissError) },
                )
                else -> ChatMessagesContent(
                    state = state,
                    onEvent = viewModel::onEvent,
                )
            }
        }

        MessageInputBar(
            text = state.inputText,
            onTextChange = { viewModel.onEvent(ChatDetailEvent.InputChanged(it)) },
            onSend = { viewModel.onEvent(ChatDetailEvent.SendMessage) },
            isStreaming = state.isStreaming,
            onStop = { viewModel.onEvent(ChatDetailEvent.StopStreaming) },
            sendWithEnter = state.sendWithEnter,
            modifier = Modifier.imePadding(),
        )
    }
}

@Composable
private fun ChatMessagesContent(
    state: ChatDetailUiState,
    onEvent: (ChatDetailEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()

    LaunchedEffect(state.messages.size) {
        if (state.messages.isNotEmpty()) {
            listState.animateScrollToItem(state.messages.size - 1)
        }
    }

    LaunchedEffect(state.isStreaming) {
        if (state.isStreaming) {
            kotlinx.coroutines.delay(300)
            coroutineScope.launch {
                val target = if (state.streamingContent.isNotEmpty()) state.messages.size else state.messages.size - 1
                if (target >= 0) listState.animateScrollToItem(target)
            }
        }
    }

    if (state.messages.isEmpty() && !state.isStreaming) {
        ChatEmptyContent(modifier = modifier.fillMaxSize())
    } else {
        LazyColumn(
            state = listState,
            modifier = modifier.fillMaxSize(),
        ) {
            item { Spacer(Modifier.height(12.dp)) }

            items(
                items = state.messages,
                key = { it.id },
            ) { message ->
                val isStreamingAssistant = message.role == MessageRole.ASSISTANT &&
                    state.isStreaming &&
                    state.messages.indexOf(message) == state.messages.lastIndex

                if (isStreamingAssistant) return@items

                val isLastAssistant = message.role == MessageRole.ASSISTANT &&
                    state.messages.indexOf(message) == state.messages.lastIndex &&
                    !state.isStreaming

                ChatMessageRow(
                    item = message,
                    isLastAssistant = isLastAssistant,
                    onRegenerate = { onEvent(ChatDetailEvent.RegenerateFrom(message.id)) },
                )
            }

            if (state.isStreaming && state.streamingContent.isNotEmpty()) {
                item {
                    StreamingMessageItem(
                        content = state.streamingContent,
                    )
                }
            }

            if (state.isStreaming && state.streamingContent.isEmpty()) {
                item {
                    StreamingMessageItem(content = "")
                }
            }

            item { Spacer(Modifier.height(12.dp)) }
        }
    }
}

private fun buildSubtitle(state: ChatDetailUiState): String? {
    val parts = mutableListOf<String>()
    if (state.activeProviderName != null) parts.add(state.activeProviderName)
    if (state.activeModelId != null) parts.add(state.activeModelId)
    if (state.showTokenCount && state.tokenCount != null) {
        parts.add("${state.tokenCount} tokens")
    }
    return if (parts.isEmpty()) null else parts.joinToString(" \u00B7 ")
}
