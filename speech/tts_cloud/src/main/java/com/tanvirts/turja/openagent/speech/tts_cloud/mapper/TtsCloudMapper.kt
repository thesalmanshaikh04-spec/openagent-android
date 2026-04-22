package com.tanvirts.turja.openagent.speech.tts_cloud.mapper

import com.tanvirts.turja.openagent.speech.api.model.AudioFormat
import com.tanvirts.turja.openagent.speech.api.model.SynthesisRequest
import com.tanvirts.turja.openagent.speech.tts_cloud.dto.TtsRequest

fun SynthesisRequest.toTtsRequest(): TtsRequest = TtsRequest(
    model = "tts-1",
    input = text,
    voice = voiceId ?: "alloy",
    responseFormat = format.toTtsFormat(),
    speed = speed
)

private fun AudioFormat.toTtsFormat(): String = when (this) {
    AudioFormat.MP3 -> "mp3"
    AudioFormat.OGG_OPUS -> "opus"
    AudioFormat.FLAC -> "flac"
    AudioFormat.WAV -> "wav"
    AudioFormat.PCM_16BIT -> "pcm"
}
