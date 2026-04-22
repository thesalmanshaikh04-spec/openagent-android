package com.tanvirts.turja.openagent.speech.tts_cloud.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class TtsRequest(
    val model: String = "tts-1",
    val input: String,
    val voice: String = "alloy",
    @SerialName("response_format")
    val responseFormat: String = "mp3",
    val speed: Float = 1.0f
)

@Serializable
data class TtsVoiceResponse(
    val id: String = "",
    val name: String = "",
    @SerialName("created_at")
    val createdAt: Long = 0
)

@Serializable
data class TtsErrorResponse(
    val error: TtsErrorDetail? = null
)

@Serializable
data class TtsErrorDetail(
    val message: String = "",
    val type: String = "",
    val code: String? = null
)
