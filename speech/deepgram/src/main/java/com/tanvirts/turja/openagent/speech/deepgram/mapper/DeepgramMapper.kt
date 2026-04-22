package com.tanvirts.turja.openagent.speech.deepgram.mapper

import com.tanvirts.turja.openagent.speech.api.model.TranscriptionChunk
import com.tanvirts.turja.openagent.speech.api.model.TranscriptionResponse
import com.tanvirts.turja.openagent.speech.api.model.TranscriptionSegment
import com.tanvirts.turja.openagent.speech.deepgram.dto.DeepgramPreRecordedResponse
import com.tanvirts.turja.openagent.speech.deepgram.dto.DeepgramResponse
import com.tanvirts.turja.openagent.speech.deepgram.dto.DeepgramWord

fun DeepgramResponse.toTranscriptionChunk(): TranscriptionChunk {
    val transcript = channel?.alternatives?.firstOrNull()?.transcript ?: ""
    val isFinal = channel?.alternatives?.firstOrNull()?.words?.isNotEmpty() == true
    return TranscriptionChunk(text = transcript, isFinal = isFinal)
}

fun DeepgramPreRecordedResponse.toTranscriptionResponse(): TranscriptionResponse {
    val channel = results?.channels?.firstOrNull()
    val alternative = channel?.alternatives?.firstOrNull()
    return TranscriptionResponse(
        text = alternative?.transcript ?: "",
        duration = results?.duration,
        segments = alternative?.words?.map { it.toTranscriptionSegment() } ?: emptyList()
    )
}

private fun DeepgramWord.toTranscriptionSegment(): TranscriptionSegment =
    TranscriptionSegment(
        text = punctuated_word ?: word,
        start = start,
        end = end,
        confidence = confidence
    )
