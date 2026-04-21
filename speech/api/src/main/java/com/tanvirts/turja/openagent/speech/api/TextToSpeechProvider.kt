package com.tanvirts.turja.openagent.speech.api

import com.tanvirts.turja.openagent.speech.api.model.AudioFormat
import com.tanvirts.turja.openagent.speech.api.model.SynthesisRequest
import com.tanvirts.turja.openagent.speech.api.model.SynthesisResponse
import kotlinx.coroutines.flow.Flow

interface TextToSpeechProvider {

    suspend fun synthesize(request: SynthesisRequest): SynthesisResponse

    fun stream(request: SynthesisRequest): Flow<ByteArray>

    suspend fun getAvailableVoices(): List<VoiceInfo>

    fun getSupportedFormats(): List<AudioFormat>
}

data class VoiceInfo(
    val id: String,
    val name: String,
    val language: String,
    val gender: VoiceGender = VoiceGender.NEUTRAL
)

enum class VoiceGender {
    MALE,
    FEMALE,
    NEUTRAL
}
