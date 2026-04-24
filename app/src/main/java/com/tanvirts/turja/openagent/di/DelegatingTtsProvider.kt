package com.tanvirts.turja.openagent.di

import com.tanvirts.turja.openagent.core.datastore.UserPreferencesRepository
import com.tanvirts.turja.openagent.speech.api.TextToSpeechProvider
import com.tanvirts.turja.openagent.speech.api.VoiceInfo
import com.tanvirts.turja.openagent.speech.api.model.AudioFormat
import com.tanvirts.turja.openagent.speech.api.model.SynthesisRequest
import com.tanvirts.turja.openagent.speech.api.model.SynthesisResponse
import com.tanvirts.turja.openagent.speech.tts_cloud.qualifier.CloudTts
import com.tanvirts.turja.openagent.speech.tts_local.qualifier.LocalTts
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
class DelegatingTtsProvider @Inject constructor(
    @LocalTts private val local: TextToSpeechProvider,
    @CloudTts private val cloud: TextToSpeechProvider,
    preferencesRepository: UserPreferencesRepository,
) : TextToSpeechProvider {

    private val activeProviderId: StateFlow<String?> = preferencesRepository.userPreferences
        .map { it.defaultTtsProviderId }
        .stateIn(
            CoroutineScope(SupervisorJob() + Dispatchers.IO),
            SharingStarted.Eagerly,
            null,
        )

    private fun delegate(): TextToSpeechProvider {
        return when (activeProviderId.value) {
            "local" -> local
            "cloud" -> cloud
            else -> local
        }
    }

    override suspend fun synthesize(request: SynthesisRequest): SynthesisResponse =
        delegate().synthesize(request)

    override fun stream(request: SynthesisRequest): Flow<ByteArray> =
        delegate().stream(request)

    override suspend fun getAvailableVoices(): List<VoiceInfo> =
        delegate().getAvailableVoices()

    override fun getSupportedFormats(): List<AudioFormat> =
        delegate().getSupportedFormats()
}
