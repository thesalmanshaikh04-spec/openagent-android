package com.tanvirts.turja.openagent.speech.whisper.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class WhisperTranscriptionResponse(
    val text: String = "",
    val language: String? = null,
    val duration: Float? = null,
    val segments: List<WhisperSegment> = emptyList()
)

@Serializable
data class WhisperSegment(
    val id: Int = 0,
    val seek: Int = 0,
    val start: Float = 0f,
    val end: Float = 0f,
    val text: String = "",
    val temperature: Float = 0f,
    val avg_logprob: Float = 0f,
    @SerialName("compression_ratio")
    val compressionRatio: Float = 0f,
    @SerialName("no_speech_prob")
    val noSpeechProb: Float = 0f,
    val confidence: Float? = null
)

@Serializable
data class WhisperErrorResponse(
    val error: WhisperErrorDetail? = null
)

@Serializable
data class WhisperErrorDetail(
    val message: String = "",
    val type: String = "",
    val code: String? = null
)
