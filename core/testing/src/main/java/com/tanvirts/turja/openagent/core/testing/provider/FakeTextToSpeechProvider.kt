package com.tanvirts.turja.openagent.core.testing.provider

import com.tanvirts.turja.openagent.speech.api.TextToSpeechProvider
import com.tanvirts.turja.openagent.speech.api.VoiceGender
import com.tanvirts.turja.openagent.speech.api.VoiceInfo
import com.tanvirts.turja.openagent.speech.api.model.AudioFormat
import com.tanvirts.turja.openagent.speech.api.model.SynthesisRequest
import com.tanvirts.turja.openagent.speech.api.model.SynthesisResponse
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FakeTextToSpeechProvider @Inject constructor() : TextToSpeechProvider {

    var streamingDelayMs: Long = DEFAULT_STREAMING_DELAY_MS
    var shouldFail: Boolean = false
    var failureMessage: String = "Fake TTS error"

    override suspend fun synthesize(request: SynthesisRequest): SynthesisResponse {
        guard()
        val estimatedDuration = request.text.length / AVERAGE_CHARS_PER_SECOND
        val audioSize = (estimatedDuration * SAMPLE_RATE * BYTES_PER_SAMPLE).toInt()
        return SynthesisResponse(
            audioData = ByteArray(audioSize),
            format = request.format,
            duration = estimatedDuration
        )
    }

    override fun stream(request: SynthesisRequest): Flow<ByteArray> = flow {
        guard()
        val totalBytes = (request.text.length / AVERAGE_CHARS_PER_SECOND * SAMPLE_RATE * BYTES_PER_SAMPLE).toInt()
        val chunkSize = SAMPLE_RATE * BYTES_PER_SAMPLE / 10
        var emitted = 0
        while (emitted < totalBytes) {
            val remaining = totalBytes - emitted
            val size = minOf(chunkSize, remaining)
            emit(ByteArray(size))
            emitted += size
            delay(streamingDelayMs)
        }
    }

    override suspend fun getAvailableVoices(): List<VoiceInfo> {
        guard()
        return FAKE_VOICES
    }

    override fun getSupportedFormats(): List<AudioFormat> {
        return AudioFormat.entries
    }

    private fun guard() {
        if (shouldFail) {
            throw IllegalStateException(failureMessage)
        }
    }

    companion object {
        const val DEFAULT_STREAMING_DELAY_MS = 50L
        const val SAMPLE_RATE = 24000
        const val BYTES_PER_SAMPLE = 2
        const val AVERAGE_CHARS_PER_SECOND = 15f

        val FAKE_VOICES = listOf(
            VoiceInfo(id = "alloy", name = "Alloy", language = "en-US", gender = VoiceGender.NEUTRAL),
            VoiceInfo(id = "echo", name = "Echo", language = "en-US", gender = VoiceGender.MALE),
            VoiceInfo(id = "fable", name = "Fable", language = "en-US", gender = VoiceGender.NEUTRAL),
            VoiceInfo(id = "onyx", name = "Onyx", language = "en-US", gender = VoiceGender.MALE),
            VoiceInfo(id = "nova", name = "Nova", language = "en-US", gender = VoiceGender.FEMALE),
            VoiceInfo(id = "shimmer", name = "Shimmer", language = "en-US", gender = VoiceGender.FEMALE)
        )
    }
}
