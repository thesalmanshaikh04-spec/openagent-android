package com.tanvirts.turja.openagent.speech.api

import com.tanvirts.turja.openagent.speech.api.model.TranscriptionChunk
import com.tanvirts.turja.openagent.speech.api.model.TranscriptionRequest
import com.tanvirts.turja.openagent.speech.api.model.TranscriptionResponse
import kotlinx.coroutines.flow.Flow

interface SpeechToTextProvider {

    suspend fun transcribe(request: TranscriptionRequest): TranscriptionResponse

    fun stream(request: TranscriptionRequest): Flow<TranscriptionChunk>
}
