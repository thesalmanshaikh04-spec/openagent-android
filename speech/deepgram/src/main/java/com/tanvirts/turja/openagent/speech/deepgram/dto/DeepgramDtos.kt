package com.tanvirts.turja.openagent.speech.deepgram.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class DeepgramResponse(
    val channel: DeepgramChannel? = null,
    val metadata: DeepgramMetadata? = null
)

@Serializable
data class DeepgramChannel(
    val alternatives: List<DeepgramAlternative> = emptyList()
)

@Serializable
data class DeepgramAlternative(
    val transcript: String = "",
    val confidence: Float = 0f,
    val words: List<DeepgramWord> = emptyList()
)

@Serializable
data class DeepgramWord(
    val word: String = "",
    val start: Float = 0f,
    val end: Float = 0f,
    val confidence: Float = 0f,
    val punctuated_word: String? = null
)

@Serializable
data class DeepgramMetadata(
    @SerialName("request_id")
    val requestId: String = "",
    @SerialName("created")
    val created: String = "",
    val duration: Float? = null,
    val channels: Int? = null
)

@Serializable
data class DeepgramPreRecordedResponse(
    val results: DeepgramResults? = null
)

@Serializable
data class DeepgramResults(
    val channels: List<DeepgramChannel> = emptyList(),
    val duration: Float? = null
)
