package com.tanvirts.turja.openagent.di

import com.tanvirts.turja.openagent.core.datastore.UserPreferencesRepository
import com.tanvirts.turja.openagent.speech.api.SpeechToTextProvider
import com.tanvirts.turja.openagent.speech.api.model.TranscriptionChunk
import com.tanvirts.turja.openagent.speech.api.model.TranscriptionRequest
import com.tanvirts.turja.openagent.speech.api.model.TranscriptionResponse
import com.tanvirts.turja.openagent.speech.deepgram.qualifier.DeepgramStt
import com.tanvirts.turja.openagent.speech.local.qualifier.LocalStt
import com.tanvirts.turja.openagent.speech.whisper.qualifier.WhisperStt
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DelegatingSttProvider @Inject constructor(
    @LocalStt private val local: SpeechToTextProvider,
    @WhisperStt private val whisper: SpeechToTextProvider,
    @DeepgramStt private val deepgram: SpeechToTextProvider,
    preferencesRepository: UserPreferencesRepository,
) : SpeechToTextProvider {

    private val activeProviderId: StateFlow<String?> = preferencesRepository.userPreferences
        .map { it.defaultSttProviderId }
        .stateIn(
            CoroutineScope(SupervisorJob() + Dispatchers.IO),
            SharingStarted.Eagerly,
            null,
        )

    private fun delegate(): SpeechToTextProvider {
        return when (activeProviderId.value) {
            "local" -> local
            "whisper" -> whisper
            "deepgram" -> deepgram
            else -> local
        }
    }

    override suspend fun transcribe(request: TranscriptionRequest): TranscriptionResponse =
        delegate().transcribe(request)

    override fun stream(request: TranscriptionRequest): Flow<TranscriptionChunk> =
        delegate().stream(request)
}
