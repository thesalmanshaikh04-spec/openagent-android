package com.tanvirts.turja.openagent.speech.api.model

import kotlinx.serialization.Serializable

enum class AudioFormat {
    PCM_16BIT,
    MP3,
    OGG_OPUS,
    WAV,
    FLAC
}

@Serializable
data class SynthesisRequest(
    val text: String,
    val voiceId: String? = null,
    val language: String = "en-US",
    val speed: Float = 1.0f,
    val pitch: Float = 1.0f,
    val format: AudioFormat = AudioFormat.MP3
)

@Serializable
data class SynthesisResponse(
    val audioData: ByteArray = byteArrayOf(),
    val format: AudioFormat = AudioFormat.MP3,
    val duration: Float? = null
) {
    override fun equals(other: Any?): Boolean = this === other
    override fun hashCode(): Int = System.identityHashCode(this)
}
