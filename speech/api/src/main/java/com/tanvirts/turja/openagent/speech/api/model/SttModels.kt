package com.tanvirts.turja.openagent.speech.api.model

import kotlinx.serialization.Serializable

@Serializable
data class TranscriptionRequest(
    val audioData: ByteArray = byteArrayOf(),
    val audioPath: String? = null,
    val language: String? = null,
    val model: String? = null,
    val prompt: String? = null
) {
    override fun equals(other: Any?): Boolean = this === other
    override fun hashCode(): Int = System.identityHashCode(this)
}

@Serializable
data class TranscriptionResponse(
    val text: String,
    val language: String? = null,
    val duration: Float? = null,
    val segments: List<TranscriptionSegment> = emptyList()
)

@Serializable
data class TranscriptionSegment(
    val text: String,
    val start: Float,
    val end: Float,
    val confidence: Float? = null
)

@Serializable
data class TranscriptionChunk(
    val text: String,
    val isFinal: Boolean = false
)
