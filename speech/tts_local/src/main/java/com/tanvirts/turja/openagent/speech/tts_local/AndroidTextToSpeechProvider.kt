package com.tanvirts.turja.openagent.speech.tts_local

import android.content.Context
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import com.tanvirts.turja.openagent.speech.api.TextToSpeechProvider
import com.tanvirts.turja.openagent.speech.api.VoiceGender
import com.tanvirts.turja.openagent.speech.api.VoiceInfo
import com.tanvirts.turja.openagent.speech.api.model.AudioFormat
import com.tanvirts.turja.openagent.speech.api.model.SynthesisRequest
import com.tanvirts.turja.openagent.speech.api.model.SynthesisResponse
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.suspendCancellableCoroutine
import java.io.ByteArrayOutputStream
import java.util.Locale
import javax.inject.Singleton
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

@Singleton
class AndroidTextToSpeechProvider(
    private val context: Context
) : TextToSpeechProvider {

    private var tts: TextToSpeech? = null

    private fun ensureTts(): TextToSpeech {
        return tts ?: TextToSpeech(context, null).also { tts = it }
    }

    override suspend fun synthesize(request: SynthesisRequest): SynthesisResponse {
        val engine = ensureTts()
        return suspendCancellableCoroutine { continuation ->
            val utteranceId = "tts_${System.currentTimeMillis()}"
            val tempFile = java.io.File.createTempFile("tts_", ".wav")

            val locale = runCatching {
                val parts = request.language.split("-")
                if (parts.size >= 2) Locale(parts[0], parts[1])
                else Locale(parts[0])
            }.getOrDefault(Locale.US)

            engine.language = locale
            engine.setSpeechRate(request.speed)
            engine.setPitch(request.pitch)

            request.voiceId?.let { voiceId ->
                engine.voices?.find { it.name == voiceId }?.let { engine.voice = it }
            }

            engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                override fun onStart(utteranceId: String?) {}

                override fun onDone(utteranceId: String?) {
                    val audioData = tempFile.readBytes()
                    tempFile.delete()
                    continuation.resume(
                        SynthesisResponse(
                            audioData = audioData,
                            format = AudioFormat.WAV,
                            duration = estimateDuration(audioData.size)
                        )
                    )
                }

                override fun onError(utteranceId: String?) {
                    tempFile.delete()
                    continuation.resumeWithException(
                        TTSException("TTS synthesis failed")
                    )
                }
            })

            engine.synthesizeToFile(request.text, Bundle(), tempFile, utteranceId)

            continuation.invokeOnCancellation {
                engine.stop()
            }
        }
    }

    override fun stream(request: SynthesisRequest): Flow<ByteArray> = callbackFlow {
        val engine = ensureTts()
        val utteranceId = "tts_stream_${System.currentTimeMillis()}"

        val locale = runCatching {
            val parts = request.language.split("-")
            if (parts.size >= 2) Locale(parts[0], parts[1])
            else Locale(parts[0])
        }.getOrDefault(Locale.US)

        engine.language = locale
        engine.setSpeechRate(request.speed)
        engine.setPitch(request.pitch)

        val buffer = ByteArrayOutputStream()

        engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) {}

            override fun onDone(utteranceId: String?) {
                val chunk = buffer.toByteArray()
                if (chunk.isNotEmpty()) {
                    trySend(chunk)
                }
                channel.close()
            }

            override fun onError(utteranceId: String?) {
                close(TTSException("TTS streaming failed"))
            }

            override fun onAudioAvailable(utteranceId: String?, audio: ByteArray?) {
                audio?.let {
                    trySend(it)
                }
            }
        })

        engine.speak(request.text, TextToSpeech.QUEUE_FLUSH, null, utteranceId)

        awaitClose { engine.stop() }
    }

    override suspend fun getAvailableVoices(): List<VoiceInfo> {
        val engine = ensureTts()
        return engine.voices?.map { voice ->
            val gender = when {
                voice.name.contains("female", ignoreCase = true) -> VoiceGender.FEMALE
                voice.name.contains("male", ignoreCase = true) -> VoiceGender.MALE
                else -> VoiceGender.NEUTRAL
            }
            VoiceInfo(
                id = voice.name,
                name = voice.name,
                language = voice.locale.toLanguageTag(),
                gender = gender
            )
        } ?: emptyList()
    }

    override fun getSupportedFormats(): List<AudioFormat> = listOf(AudioFormat.WAV)

    private fun estimateDuration(byteCount: Int): Float {
        return byteCount / (16000f * 2)
    }
}

class TTSException(message: String) : Exception(message)
