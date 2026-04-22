package com.tanvirts.turja.openagent.speech.whisper.mapper

import com.tanvirts.turja.openagent.speech.api.model.TranscriptionResponse
import com.tanvirts.turja.openagent.speech.api.model.TranscriptionSegment
import com.tanvirts.turja.openagent.speech.whisper.dto.WhisperSegment
import com.tanvirts.turja.openagent.speech.whisper.dto.WhisperTranscriptionResponse

fun WhisperTranscriptionResponse.toTranscriptionResponse(): TranscriptionResponse =
    TranscriptionResponse(
        text = text,
        language = language,
        duration = duration,
        segments = segments.map { it.toTranscriptionSegment() }
    )

private fun WhisperSegment.toTranscriptionSegment(): TranscriptionSegment =
    TranscriptionSegment(
        text = text,
        start = start,
        end = end,
        confidence = confidence
    )
