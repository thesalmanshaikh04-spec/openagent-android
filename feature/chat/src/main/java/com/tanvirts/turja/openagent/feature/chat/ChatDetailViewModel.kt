package com.tanvirts.turja.openagent.feature.chat

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tanvirts.turja.openagent.core.common.dispatchers.DispatcherProvider
import com.tanvirts.turja.openagent.core.common.model.ConversationMode
import com.tanvirts.turja.openagent.core.database.dao.AttachmentDao
import com.tanvirts.turja.openagent.core.database.dao.ConversationDao
import com.tanvirts.turja.openagent.core.database.dao.MessageDao
import com.tanvirts.turja.openagent.core.database.dao.ProviderProfileDao
import com.tanvirts.turja.openagent.core.database.dao.ToolCallDao
import com.tanvirts.turja.openagent.core.database.entity.MessageEntity
import com.tanvirts.turja.openagent.core.database.entity.ConversationEntity
import com.tanvirts.turja.openagent.core.datastore.UserPreferencesRepository
import com.tanvirts.turja.openagent.core.designsystem.component.ToolCallStatus
import com.tanvirts.turja.openagent.core.tools.ToolContext
import com.tanvirts.turja.openagent.core.tools.ToolExecutor
import com.tanvirts.turja.openagent.provider.api.LlmProviderFactory
import com.tanvirts.turja.openagent.provider.api.model.ChatMessage
import com.tanvirts.turja.openagent.provider.api.model.ChatMessageRole
import com.tanvirts.turja.openagent.provider.api.model.ChatRequest
import com.tanvirts.turja.openagent.provider.api.model.FinishReason
import com.tanvirts.turja.openagent.provider.api.model.FunctionToolCall
import com.tanvirts.turja.openagent.provider.api.model.FunctionToolCallDelta
import com.tanvirts.turja.openagent.provider.api.model.Usage
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonObject
import javax.inject.Inject

@HiltViewModel
class ChatDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val conversationDao: ConversationDao,
    private val messageDao: MessageDao,
    private val toolCallDao: ToolCallDao,
    private val attachmentDao: AttachmentDao,
    private val providerProfileDao: ProviderProfileDao,
    private val userPreferencesRepository: UserPreferencesRepository,
    private val toolExecutor: ToolExecutor,
    private val llmProviderFactory: LlmProviderFactory,
    private val dispatcherProvider: DispatcherProvider,
) : ViewModel() {

    private val conversationId: String = savedStateHandle["conversationId"] ?: ""
    private val json = Json { ignoreUnknownKeys = true }

    private val _uiState = MutableStateFlow(ChatDetailUiState(conversationId = conversationId))
    val uiState: StateFlow<ChatDetailUiState> = _uiState.asStateFlow()

    private val _navigationEvents = MutableSharedFlow<ChatNavigationEvent>()
    val navigationEvents: SharedFlow<ChatNavigationEvent> = _navigationEvents.asSharedFlow()

    private var chatJob: Job? = null
    private var observeJob: Job? = null

    init {
        loadChat()
    }

    fun onEvent(event: ChatDetailEvent) {
        when (event) {
            is ChatDetailEvent.InputChanged -> _uiState.update { it.copy(inputText = event.text) }
            ChatDetailEvent.SendMessage -> sendMessage()
            ChatDetailEvent.StopStreaming -> stopStreaming()
            is ChatDetailEvent.RegenerateFrom -> regenerateFrom(event.messageId)
            ChatDetailEvent.RetryLoad -> {
                _uiState.update { it.copy(error = null, isLoading = true) }
                loadChat()
            }
            ChatDetailEvent.DismissError -> _uiState.update { it.copy(error = null) }
            ChatDetailEvent.GoBack -> viewModelScope.launch {
                _navigationEvents.emit(ChatNavigationEvent.NavigateBack)
            }
        }
    }

    private fun loadChat() {
        observeJob?.cancel()
        observeJob = viewModelScope.launch(dispatcherProvider.io) {
            try {
                userPreferencesRepository.userPreferences.flatMapLatest { prefs ->
                    combine(
                        conversationDao.observeById(conversationId),
                        messageDao.observeByConversation(conversationId),
                        providerProfileDao.observeAll(),
                    ) { conversation, messages, providers ->
                        val profile = prefs.activeProviderProfileId?.let { id ->
                            providers.find { it.id == id }
                        }

                        val messageItems = messages.map { msg ->
                            val toolCalls = runCatching {
                                toolCallDao.getByMessage(msg.id)
                            }.getOrNull().orEmpty().map { tc ->
                                ToolCallItem(
                                    id = tc.id,
                                    toolName = tc.toolName,
                                    status = if (tc.result == null) ToolCallStatus.Running
                                             else if (tc.isError) ToolCallStatus.Error
                                             else ToolCallStatus.Success,
                                    inputPreview = tc.arguments.take(200),
                                    outputPreview = tc.result?.take(300),
                                    executionTimeMs = tc.executionTimeMs,
                                )
                            }

                            val attachments = runCatching {
                                attachmentDao.getByMessage(msg.id)
                            }.getOrNull().orEmpty().map { att ->
                                AttachmentItem(
                                    id = att.id,
                                    name = att.name,
                                    mime = att.mime,
                                    size = att.size,
                                )
                            }

                            ChatMessageItem(
                                id = msg.id,
                                role = try {
                                    MessageRole.valueOf(msg.role)
                                } catch (_: IllegalArgumentException) {
                                    MessageRole.USER
                                },
                                content = msg.content,
                                timestamp = msg.createdAt,
                                isStreaming = msg.status == "STREAMING",
                                toolCalls = toolCalls,
                                attachments = attachments,
                                tokenCount = msg.tokenCount,
                            )
                        }

                        val tokenTotal = runCatching {
                            messageDao.totalTokensByConversation(conversationId)
                        }.getOrNull()

                        _uiState.update { it.copy(
                            conversationId = conversationId,
                            title = conversation?.title ?: "New Chat",
                            messages = messageItems,
                            activeProviderName = profile?.name,
                            activeModelId = profile?.modelId,
                            sendWithEnter = prefs.sendWithEnter,
                            streamResponses = prefs.streamResponses,
                            showTokenCount = prefs.showTokenCount,
                            verboseToolCalls = prefs.verboseToolCalls,
                            tokenCount = tokenTotal,
                            isLoading = false,
                            error = null,
                        ) }
                    }
                }.collect {}
            } catch (e: Exception) {
                _uiState.update { it.copy(
                    isLoading = false,
                    error = e.message ?: "Failed to load chat",
                ) }
            }
        }
    }

    private fun sendMessage() {
        val state = _uiState.value
        val text = state.inputText.trim()
        if (text.isEmpty()) return

        _uiState.update { it.copy(inputText = "") }

        chatJob?.cancel()
        chatJob = viewModelScope.launch(dispatcherProvider.io) {
            try {
                val now = System.currentTimeMillis()

                var conversation = conversationDao.getById(conversationId)
                if (conversation == null) {
                    val defaultWorkspaceId = "default_workspace"
                    conversation = ConversationEntity(
                        id = conversationId,
                        workspaceId = defaultWorkspaceId,
                        title = text.take(50).ifEmpty { "New Chat" },
                        mode = ConversationMode.CHAT.name,
                        createdAt = now,
                        updatedAt = now,
                    )
                    conversationDao.insert(conversation)
                }

                val userMsgId = java.util.UUID.randomUUID().toString()

                messageDao.insert(
                    MessageEntity(
                        id = userMsgId,
                        conversationId = conversationId,
                        role = "USER",
                        content = text,
                        createdAt = now,
                        status = "COMPLETE",
                    )
                )

                conversationDao.update(
                    conversation.copy(
                        title = if (conversation.title == "New Chat") text.take(50) else conversation.title,
                        updatedAt = now,
                    )
                )

                streamAssistantResponse()
            } catch (e: Exception) {
                _uiState.update { it.copy(
                    error = e.message ?: "Failed to send message",
                    isStreaming = false,
                ) }
            }
        }
    }

    private suspend fun streamAssistantResponse() {
        val state = _uiState.value
        val provider = llmProviderFactory.getActiveProvider()
        if (provider == null) {
            _uiState.update { it.copy(
                isStreaming = false,
                error = "No active provider configured. Please set up a provider first.",
            ) }
            return
        }

        val allMessages = messageDao.getByConversation(conversationId)

        val chatMessages = allMessages.map { msg ->
            val role = when (msg.role) {
                "USER" -> ChatMessageRole.USER
                "ASSISTANT" -> ChatMessageRole.ASSISTANT
                "SYSTEM" -> ChatMessageRole.SYSTEM
                "TOOL" -> ChatMessageRole.TOOL
                else -> ChatMessageRole.USER
            }
            val toolCalls = toolCallDao.getByMessage(msg.id).map { tc ->
                FunctionToolCall(
                    id = tc.id,
                    name = tc.toolName,
                    arguments = tc.arguments,
                )
            }
            ChatMessage(
                role = role,
                content = msg.content,
                toolCalls = toolCalls,
            )
        }

        val model = state.activeModelId ?: "gpt-3.5-turbo"
        val request = ChatRequest(
            model = model,
            messages = chatMessages,
            stream = state.streamResponses,
        )

        val assistantMsgId = java.util.UUID.randomUUID().toString()
        messageDao.insert(
            MessageEntity(
                id = assistantMsgId,
                conversationId = conversationId,
                role = "ASSISTANT",
                content = "",
                createdAt = System.currentTimeMillis(),
                status = "STREAMING",
            )
        )

        _uiState.update { it.copy(isStreaming = true, streamingContent = "") }

        val contentBuilder = StringBuilder()
        val toolCallAccumulator = mutableMapOf<Int, FunctionToolCallDelta>()
        var finishReason: FinishReason? = null
        var usage: Usage = Usage()

        try {
            provider.chat(request).collect { chunk ->
                if (chunk.content.isNotEmpty()) {
                    contentBuilder.append(chunk.content)
                    _uiState.update { it.copy(streamingContent = contentBuilder.toString()) }
                    val existing = messageDao.getById(assistantMsgId)
                    if (existing != null) {
                        messageDao.update(existing.copy(content = contentBuilder.toString()))
                    }
                }

                chunk.toolCalls.forEach { delta ->
                    val acc = toolCallAccumulator[delta.index]
                    toolCallAccumulator[delta.index] = FunctionToolCallDelta(
                        index = delta.index,
                        id = delta.id ?: acc?.id,
                        name = delta.name ?: acc?.name,
                        arguments = (acc?.arguments ?: "") + delta.arguments,
                    )
                }

                if (chunk.finishReason != null) {
                    finishReason = chunk.finishReason
                }
                if (chunk.usage.totalTokens > 0) {
                    usage = chunk.usage
                }
            }
        } catch (e: Exception) {
            val existing = messageDao.getById(assistantMsgId)
            if (existing != null) {
                messageDao.update(existing.copy(status = "ERROR", error = e.message ?: "Streaming failed"))
            }
            _uiState.update { it.copy(error = e.message) }
            return
        } finally {
            _uiState.update { it.copy(isStreaming = false, streamingContent = "") }
        }

        if (finishReason == FinishReason.TOOL_CALLS && toolCallAccumulator.isNotEmpty()) {
            val completedToolCalls = toolCallAccumulator.toSortedMap().values.map { delta ->
                FunctionToolCall(
                    id = delta.id ?: "",
                    name = delta.name ?: "",
                    arguments = delta.arguments,
                )
            }

            val existing = messageDao.getById(assistantMsgId)
            if (existing != null) {
                messageDao.update(existing.copy(content = contentBuilder.toString()))
            }

            executeToolCallsAndContinue(assistantMsgId, completedToolCalls)
        } else {
            val finalContent = contentBuilder.toString()
            val existing = messageDao.getById(assistantMsgId)
            if (existing != null) {
                messageDao.update(existing.copy(
                    content = finalContent,
                    status = "COMPLETE",
                    tokenCount = usage.totalTokens,
                ))
            }
        }

        val conv = conversationDao.getById(conversationId)
        if (conv != null) {
            conversationDao.update(conv.copy(updatedAt = System.currentTimeMillis()))
        }
    }

    private suspend fun executeToolCallsAndContinue(
        messageId: String,
        toolCalls: List<FunctionToolCall>,
    ) {
        for (call in toolCalls) {
            val args = try {
                json.parseToJsonElement(call.arguments).jsonObject
            } catch (_: Exception) {
                JsonObject(emptyMap())
            }

            val toolContext = ToolContext(
                workspaceId = "",
                conversationId = conversationId,
                messageId = messageId,
            )

            val result = try {
                toolExecutor.execute(call.name, args, toolContext)
            } catch (e: Exception) {
                com.tanvirts.turja.openagent.core.tools.ToolResult.Error(e.message ?: "Tool execution failed")
            }

            messageDao.insert(
                MessageEntity(
                    id = java.util.UUID.randomUUID().toString(),
                    conversationId = conversationId,
                    role = "TOOL",
                    content = result.toOutput(),
                    createdAt = System.currentTimeMillis(),
                    status = "COMPLETE",
                    parentMessageId = messageId,
                )
            )
        }

        streamAssistantResponse()
    }

    private fun stopStreaming() {
        chatJob?.cancel()
        chatJob = null
        _uiState.update { it.copy(isStreaming = false, streamingContent = "") }
    }

    private fun regenerateFrom(messageId: String) {
        chatJob?.cancel()
        chatJob = viewModelScope.launch(dispatcherProvider.io) {
            try {
                messageDao.deleteAfterMessage(conversationId, messageId)
                messageDao.deleteById(messageId)
                streamAssistantResponse()
            } catch (e: Exception) {
                _uiState.update { it.copy(error = e.message ?: "Failed to regenerate", isStreaming = false) }
            }
        }
    }

    fun createNewConversation(workspaceId: String) {
        viewModelScope.launch(dispatcherProvider.io) {
            val id = java.util.UUID.randomUUID().toString()
            val now = System.currentTimeMillis()
            conversationDao.insert(
                ConversationEntity(
                    id = id,
                    workspaceId = workspaceId,
                    title = "New Chat",
                    mode = ConversationMode.CHAT.name,
                    createdAt = now,
                    updatedAt = now,
                )
            )
            _navigationEvents.emit(ChatNavigationEvent.OpenChatDetail(id))
        }
    }
}
