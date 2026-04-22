package com.tanvirts.turja.openagent.core.testing.provider

import com.tanvirts.turja.openagent.speech.api.SpeechToTextProvider
import com.tanvirts.turja.openagent.speech.api.model.TranscriptionChunk
import com.tanvirts.turja.openagent.speech.api.model.TranscriptionRequest
import com.tanvirts.turja.openagent.speech.api.model.TranscriptionResponse
import com.tanvirts.turja.openagent.speech.api.model.TranscriptionSegment
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FakeSpeechToTextProvider @Inject constructor() : SpeechToTextProvider {

    var streamingDelayMs: Long = DEFAULT_STREAMING_DELAY_MS
    var cannedTranscription: String = DEFAULT_TRANSCRIPTION
    var shouldFail: Boolean = false
    var failureMessage: String = "Fake STT error"

    override suspend fun transcribe(request: TranscriptionRequest): TranscriptionResponse {
        guard()
        val text = request.prompt?.let { prompt ->
            "$cannedTranscription (prompted: $prompt)"
        } ?: cannedTranscription
        return TranscriptionResponse(
            text = text,
            language = request.language ?: "en",
            duration = 3.5f,
            segments = listOf(
                TranscriptionSegment(text = text, start = 0f, end = 3.5f, confidence = 0.95f)
            )
        )
    }

    override fun stream(request: TranscriptionRequest): Flow<TranscriptionChunk> = flow {
        guard()
        val words = cannedTranscription.split(" ")
        val buffer = StringBuilder()
        for ((index, word) in words.withIndex()) {
            buffer.append(if (index == 0) word else " $word")
            val isLast = index == words.lastIndex
            emit(
                TranscriptionChunk(
                    text = buffer.toString(),
                    isFinal = isLast
                )
            )
            delay(streamingDelayMs)
        }
    }

    private fun guard() {
        if (shouldFail) {
            throw IllegalStateException(failureMessage)
        }
    }

    companion object {
        const val DEFAULT_STREAMING_DELAY_MS = 100L
        const val DEFAULT_TRANSCRIPTION = "This is a fake transcription from the test speech provider."
    }
}
