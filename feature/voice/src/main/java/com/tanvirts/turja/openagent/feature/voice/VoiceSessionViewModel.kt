package com.tanvirts.turja.openagent.feature.voice

import android.media.AudioFormat as AndroidAudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tanvirts.turja.openagent.core.common.dispatchers.DispatcherProvider
import com.tanvirts.turja.openagent.core.database.dao.ConversationDao
import com.tanvirts.turja.openagent.core.database.dao.MessageDao
import com.tanvirts.turja.openagent.core.database.dao.ProviderProfileDao
import com.tanvirts.turja.openagent.core.database.dao.ToolCallDao
import com.tanvirts.turja.openagent.core.database.entity.MessageEntity
import com.tanvirts.turja.openagent.core.datastore.UserPreferencesRepository
import com.tanvirts.turja.openagent.core.designsystem.component.ToolCallStatus
import com.tanvirts.turja.openagent.core.tools.ToolContext
import com.tanvirts.turja.openagent.core.tools.ToolResult
import com.tanvirts.turja.openagent.core.tools.ToolExecutor
import com.tanvirts.turja.openagent.provider.api.LlmProviderFactory
import com.tanvirts.turja.openagent.provider.api.model.ChatMessage
import com.tanvirts.turja.openagent.provider.api.model.ChatMessageRole
import com.tanvirts.turja.openagent.provider.api.model.ChatRequest
import com.tanvirts.turja.openagent.provider.api.model.FinishReason
import com.tanvirts.turja.openagent.provider.api.model.FunctionToolCall
import com.tanvirts.turja.openagent.provider.api.model.FunctionToolCallDelta
import com.tanvirts.turja.openagent.provider.api.model.Usage
import com.tanvirts.turja.openagent.speech.api.SpeechToTextProvider
import com.tanvirts.turja.openagent.speech.api.TextToSpeechProvider
import com.tanvirts.turja.openagent.speech.api.model.TranscriptionRequest
import com.tanvirts.turja.openagent.speech.api.model.SynthesisRequest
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
import java.util.UUID
import javax.inject.Inject

@HiltViewModel
class VoiceSessionViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val conversationDao: ConversationDao,
    private val messageDao: MessageDao,
    private val toolCallDao: ToolCallDao,
    private val providerProfileDao: ProviderProfileDao,
    private val userPreferencesRepository: UserPreferencesRepository,
    private val toolExecutor: ToolExecutor,
    private val llmProviderFactory: LlmProviderFactory,
    private val sttProvider: SpeechToTextProvider,
    private val ttsProvider: TextToSpeechProvider,
    private val dispatcherProvider: DispatcherProvider,
) : ViewModel() {

    private val conversationId: String = savedStateHandle["conversationId"] ?: ""
    private val json = Json { ignoreUnknownKeys = true }

    private val _uiState = MutableStateFlow(VoiceChatUiState(conversationId = conversationId))
    val uiState: StateFlow<VoiceChatUiState> = _uiState.asStateFlow()

    private val _navigationEvents = MutableSharedFlow<VoiceNavigationEvent>()
    val navigationEvents: SharedFlow<VoiceNavigationEvent> = _navigationEvents.asSharedFlow()

    private var chatJob: Job? = null
    private var observeJob: Job? = null
    private var recordingJob: Job? = null
    private var ttsJob: Job? = null
    private var audioRecord: AudioRecord? = null

    private val sampleAmplitudes = mutableListOf<Float>()
    private var sessionStartTime: Long = 0L

    init {
        loadSession()
    }

    fun onEvent(event: VoiceChatEvent) {
        when (event) {
            VoiceChatEvent.ToggleListening -> toggleListening()
            VoiceChatEvent.StopSpeaking -> stopSpeaking()
            VoiceChatEvent.StopStreaming -> stopStreaming()
            VoiceChatEvent.TogglePause -> togglePause()
            VoiceChatEvent.RetryLoad -> {
                _uiState.update { it.copy(error = null, isLoading = true) }
                loadSession()
            }
            VoiceChatEvent.DismissError -> _uiState.update { it.copy(error = null) }
            VoiceChatEvent.GoBack -> viewModelScope.launch {
                _navigationEvents.emit(VoiceNavigationEvent.NavigateBack)
            }
            VoiceChatEvent.NewVoiceSession -> viewModelScope.launch {
                _navigationEvents.emit(VoiceNavigationEvent.OpenNewVoiceSession)
            }
            is VoiceChatEvent.DeleteSession -> deleteSession(event.conversationId)
        }
    }

    private fun loadSession() {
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

                        val transcriptItems = messages.map { msg ->
                            val toolCalls = runCatching {
                                toolCallDao.getByMessage(msg.id)
                            }.getOrNull().orEmpty().map { tc ->
                                VoiceToolCallItem(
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

                            VoiceTranscriptItem(
                                id = msg.id,
                                role = try {
                                    VoiceMessageRole.valueOf(msg.role)
                                } catch (_: IllegalArgumentException) {
                                    VoiceMessageRole.USER
                                },
                                content = msg.content,
                                timestamp = msg.createdAt,
                                isStreaming = msg.status == "STREAMING",
                                toolCalls = toolCalls,
                            )
                        }

                        val tokenTotal = runCatching {
                            messageDao.totalTokensByConversation(conversationId)
                        }.getOrNull()

                        _uiState.update { it.copy(
                            conversationId = conversationId,
                            title = conversation?.title ?: "Voice Chat",
                            messages = transcriptItems,
                            activeProviderName = profile?.name,
                            activeModelId = profile?.modelId,
                            verboseToolCalls = prefs.verboseToolCalls,
                            autoSaveVoiceSessions = prefs.autoSaveVoiceSessions,
                            language = prefs.language,
                            tokenCount = tokenTotal,
                            isLoading = false,
                            error = null,
                        ) }
                    }
                }.collect {}
            } catch (e: Exception) {
                _uiState.update { it.copy(
                    isLoading = false,
                    error = e.message ?: "Failed to load voice session",
                ) }
            }
        }
    }

    private fun toggleListening() {
        val state = _uiState.value
        if (state.isListening) {
            stopListening()
        } else {
            startListening()
        }
    }

    private fun startListening() {
        if (_uiState.value.isStreaming || _uiState.value.isSpeaking) return

        sampleAmplitudes.clear()
        sessionStartTime = System.currentTimeMillis()

        _uiState.update { it.copy(
            isListening = true,
            currentTranscription = "",
            amplitudes = emptyList(),
            sessionDurationMs = 0L,
        ) }

        val bufferSize = AudioRecord.getMinBufferSize(
            16000,
            AndroidAudioFormat.CHANNEL_IN_MONO,
            AndroidAudioFormat.ENCODING_PCM_16BIT,
        )

        try {
            audioRecord = AudioRecord(
                MediaRecorder.AudioSource.MIC,
                16000,
                AndroidAudioFormat.CHANNEL_IN_MONO,
                AndroidAudioFormat.ENCODING_PCM_16BIT,
                bufferSize,
            )
        } catch (e: SecurityException) {
            _uiState.update { it.copy(
                isListening = false,
                error = "Microphone permission required",
            ) }
            return
        }

        val record = audioRecord ?: run {
            _uiState.update { it.copy(isListening = false) }
            return
        }

        record.startRecording()

        recordingJob = viewModelScope.launch(dispatcherProvider.io) {
            val audioBuffer = ShortArray(bufferSize)
            val audioData = mutableListOf<Byte>()
            val chunkSize = 16000 * 2 * 5

            try {
                while (_uiState.value.isListening) {
                    val read = record.read(audioBuffer, 0, bufferSize)
                    if (read > 0) {
                        for (i in 0 until read) {
                            val sample = audioBuffer[i]
                            audioData.add((sample.toInt() and 0xFF).toByte())
                            audioData.add((sample.toInt() shr 8).toByte())

                            if (i % 4 == 0) {
                                val amp = (Math.abs(sample.toInt()).toFloat() / Short.MAX_VALUE)
                                    .coerceIn(0f, 1f)
                                sampleAmplitudes.add(amp)
                            }
                        }

                        _uiState.update { it.copy(
                            amplitudes = sampleAmplitudes.takeLast(60),
                            sessionDurationMs = System.currentTimeMillis() - sessionStartTime,
                        ) }

                        if (audioData.size >= chunkSize) {
                            val chunk = audioData.toByteArray()
                            audioData.clear()
                            processPartialTranscription(chunk)
                        }
                    }
                }

                if (audioData.isNotEmpty()) {
                    processFinalTranscription(audioData.toByteArray())
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(
                    isListening = false,
                    error = e.message ?: "Recording failed",
                ) }
            } finally {
                record.stop()
                record.release()
                audioRecord = null
            }
        }
    }

    private suspend fun processPartialTranscription(audioData: ByteArray) {
        try {
            val request = TranscriptionRequest(
                audioData = audioData,
                language = _uiState.value.language.ifBlank { null },
            )
            sttProvider.stream(request).collect { chunk ->
                if (chunk.isFinal) {
                    _uiState.update { it.copy(currentTranscription = chunk.text) }
                }
            }
        } catch (_: Exception) {
            // partial transcription failures are non-critical
        }
    }

    private suspend fun processFinalTranscription(audioData: ByteArray) {
        _uiState.update { it.copy(isListening = false) }

        try {
            val request = TranscriptionRequest(
                audioData = audioData,
                language = _uiState.value.language.ifBlank { null },
            )
            val response = sttProvider.transcribe(request)
            val transcribedText = response.text.trim()

            if (transcribedText.isBlank()) return

            _uiState.update { it.copy(currentTranscription = transcribedText) }

            val now = System.currentTimeMillis()
            val userMsgId = UUID.randomUUID().toString()

            messageDao.insert(
                MessageEntity(
                    id = userMsgId,
                    conversationId = conversationId,
                    role = "USER",
                    content = transcribedText,
                    createdAt = now,
                    status = "COMPLETE",
                )
            )

            val conv = conversationDao.getById(conversationId)
            if (conv != null) {
                conversationDao.update(conv.copy(updatedAt = now))
            }

            streamAssistantResponse()
        } catch (e: Exception) {
            _uiState.update { it.copy(
                error = e.message ?: "Transcription failed",
            ) }
        }
    }

    private fun stopListening() {
        _uiState.update { it.copy(isListening = false) }
        recordingJob?.cancel()
    }

    private fun streamAssistantResponse() {
        chatJob?.cancel()
        chatJob = viewModelScope.launch(dispatcherProvider.io) {
            val provider = llmProviderFactory.getActiveProvider()
            if (provider == null) {
                _uiState.update { it.copy(
                    isStreaming = false,
                    error = "No active provider configured. Please set up a provider first.",
                ) }
                return@launch
            }

            val state = _uiState.value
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
                stream = true,
            )

            val assistantMsgId = UUID.randomUUID().toString()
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
                        _uiState.update {
                            it.copy(streamingContent = contentBuilder.toString())
                        }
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
                    messageDao.update(
                        existing.copy(
                            status = "ERROR",
                            error = e.message ?: "Streaming failed",
                        ),
                    )
                }
                _uiState.update { it.copy(error = e.message) }
                return@launch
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
                    messageDao.update(
                        existing.copy(
                            content = finalContent,
                            status = "COMPLETE",
                            tokenCount = usage.totalTokens,
                        ),
                    )
                }

                if (finalContent.isNotBlank()) {
                    speakResponse(finalContent)
                }
            }

            val conv = conversationDao.getById(conversationId)
            if (conv != null) {
                conversationDao.update(conv.copy(updatedAt = System.currentTimeMillis()))
            }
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
                ToolResult.Error(
                    e.message ?: "Tool execution failed",
                )
            }

            val toolMsgId = UUID.randomUUID().toString()
            messageDao.insert(
                MessageEntity(
                    id = toolMsgId,
                    conversationId = conversationId,
                    role = "TOOL",
                    content = result.toOutput(),
                    createdAt = System.currentTimeMillis(),
                    status = "COMPLETE",
                ),
            )
        }

        streamAssistantResponse()
    }

    private fun speakResponse(text: String) {
        ttsJob?.cancel()
        ttsJob = viewModelScope.launch(dispatcherProvider.io) {
            try {
                _uiState.update { it.copy(isSpeaking = true) }

                val request = SynthesisRequest(
                    text = text,
                    language = _uiState.value.language.ifBlank { "en-US" },
                )

                val audioChunks = mutableListOf<Byte>()
                ttsProvider.stream(request).collect { chunk ->
                    audioChunks.addAll(chunk.toList())
                }

                val totalAmplitudes = (audioChunks.size / 2).coerceAtLeast(1)
                val amplitudes = mutableListOf<Float>()
                val step = (totalAmplitudes / 60).coerceAtLeast(1)
                for (i in 0 until totalAmplitudes step step) {
                    val lo = audioChunks.getOrElse(i * 2) { 0 }.toInt() and 0xFF
                    val hi = audioChunks.getOrElse(i * 2 + 1) { 0 }.toInt() and 0xFF
                    val sample = (hi shl 8) or lo
                    val amp = (Math.abs(sample.toShort().toInt()).toFloat() / Short.MAX_VALUE)
                        .coerceIn(0f, 1f)
                    amplitudes.add(amp)
                }

                _uiState.update { it.copy(playbackAmplitudes = amplitudes) }

                val response = ttsProvider.synthesize(request)
                // In a real implementation, this would play via AudioTrack or MediaPlayer
                // For now, we simulate playback by advancing the position
                val totalBars = amplitudes.size.coerceAtMost(60)
                for (i in 0..totalBars) {
                    _uiState.update { it.copy(playbackPosition = i) }
                    kotlinx.coroutines.delay(50)
                }

                _uiState.update { it.copy(
                    isSpeaking = false,
                    playbackPosition = -1,
                    playbackAmplitudes = emptyList(),
                ) }
            } catch (e: Exception) {
                _uiState.update { it.copy(
                    isSpeaking = false,
                    playbackPosition = -1,
                ) }
            }
        }
    }

    private fun stopSpeaking() {
        ttsJob?.cancel()
        _uiState.update { it.copy(
            isSpeaking = false,
            playbackPosition = -1,
            playbackAmplitudes = emptyList(),
        ) }
    }

    private fun stopStreaming() {
        chatJob?.cancel()
        _uiState.update { it.copy(isStreaming = false, streamingContent = "") }
    }

    private fun togglePause() {
        val state = _uiState.value
        _uiState.update { it.copy(isPaused = !state.isPaused) }
    }

    private fun deleteSession(conversationId: String) {
        viewModelScope.launch(dispatcherProvider.io) {
            try {
                conversationDao.deleteById(conversationId)
            } catch (e: Exception) {
                _uiState.update { it.copy(error = e.message ?: "Failed to delete session") }
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        audioRecord?.let {
            try {
                it.stop()
                it.release()
            } catch (_: Exception) {
            }
        }
        audioRecord = null
    }
}
