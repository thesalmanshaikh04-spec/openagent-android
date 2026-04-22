package com.tanvirts.turja.openagent.speech.tts_cloud

import com.tanvirts.turja.openagent.speech.api.TextToSpeechProvider
import com.tanvirts.turja.openagent.speech.api.VoiceGender
import com.tanvirts.turja.openagent.speech.api.VoiceInfo
import com.tanvirts.turja.openagent.speech.api.model.AudioFormat
import com.tanvirts.turja.openagent.speech.api.model.SynthesisRequest
import com.tanvirts.turja.openagent.speech.api.model.SynthesisResponse
import com.tanvirts.turja.openagent.speech.tts_cloud.dto.TtsRequest
import com.tanvirts.turja.openagent.speech.tts_cloud.mapper.toTtsRequest
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.serialization.json.Json
import okhttp3.Call
import okhttp3.Callback
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import java.io.IOException
import javax.inject.Singleton

@Singleton
class TtsCloudProvider(
    private val client: OkHttpClient,
    private val json: Json,
    private val baseUrl: String
) : TextToSpeechProvider {

    override suspend fun synthesize(request: SynthesisRequest): SynthesisResponse {
        val url = "${baseUrl.ensureTrailingSlash()}v1/audio/speech"
        val ttsRequest = request.toTtsRequest()
        val requestBody = json.encodeToString(
            kotlinx.serialization.serializer<TtsRequest>(),
            ttsRequest
        )

        val httpRequest = Request.Builder()
            .url(url)
            .post(requestBody.toRequestBody("application/json".toMediaType()))
            .build()

        val response = client.newCall(httpRequest).execute()

        response.use {
            if (!it.isSuccessful) {
                val errorBody = it.body?.string() ?: "Unknown error"
                throw IOException("TTS Cloud API error ${it.code}: $errorBody")
            }
            val audioData = it.body?.bytes() ?: throw IOException("Empty response body")
            return SynthesisResponse(
                audioData = audioData,
                format = request.format,
                duration = estimateDuration(audioData.size, request.format)
            )
        }
    }

    override fun stream(request: SynthesisRequest): Flow<ByteArray> = callbackFlow {
        val url = "${baseUrl.ensureTrailingSlash()}v1/audio/speech"
        val ttsRequest = request.toTtsRequest()
        val requestBody = json.encodeToString(
            kotlinx.serialization.serializer<TtsRequest>(),
            ttsRequest
        )

        val httpRequest = Request.Builder()
            .url(url)
            .post(requestBody.toRequestBody("application/json".toMediaType()))
            .build()

        val call = client.newCall(httpRequest)

        call.enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                close(e)
            }

            override fun onResponse(call: Call, response: Response) {
                if (!response.isSuccessful) {
                    val errorBody = response.body?.string() ?: "Unknown error"
                    response.close()
                    close(IOException("TTS Cloud API error ${response.code}: $errorBody"))
                    return
                }

                try {
                    val bytes = response.body?.bytes() ?: byteArrayOf()
                    val chunkSize = 4096
                    var offset = 0
                    while (offset < bytes.size) {
                        val end = minOf(offset + chunkSize, bytes.size)
                        val chunk = bytes.copyOfRange(offset, end)
                        trySend(chunk)
                        offset = end
                    }
                } catch (e: Exception) {
                    close(e)
                } finally {
                    response.close()
                    channel.close()
                }
            }
        })

        awaitClose { call.cancel() }
    }

    override suspend fun getAvailableVoices(): List<VoiceInfo> {
        val url = "${baseUrl.ensureTrailingSlash()}v1/audio/speech/voices"

        val httpRequest = Request.Builder()
            .url(url)
            .get()
            .build()

        val response = client.newCall(httpRequest).execute()

        response.use {
            if (!it.isSuccessful) return FALLBACK_VOICES
            val responseBody = it.body?.string() ?: return FALLBACK_VOICES
            val voicesResponse = runCatching {
                json.decodeFromString<VoicesListResponse>(responseBody)
            }.getOrNull() ?: return FALLBACK_VOICES
            return voicesResponse.data.map { voice ->
                VoiceInfo(
                    id = voice.id,
                    name = voice.name,
                    language = "en-US",
                    gender = inferGender(voice.id)
                )
            }
        }
    }

    override fun getSupportedFormats(): List<AudioFormat> =
        listOf(AudioFormat.MP3, AudioFormat.OGG_OPUS, AudioFormat.FLAC, AudioFormat.WAV, AudioFormat.PCM_16BIT)

    private fun inferGender(voiceId: String): VoiceGender = when (voiceId) {
        "alloy" -> VoiceGender.NEUTRAL
        "echo" -> VoiceGender.MALE
        "fable" -> VoiceGender.NEUTRAL
        "onyx" -> VoiceGender.MALE
        "nova" -> VoiceGender.FEMALE
        "shimmer" -> VoiceGender.FEMALE
        else -> VoiceGender.NEUTRAL
    }

    private fun estimateDuration(byteCount: Int, format: AudioFormat): Float {
        val bitrate = when (format) {
            AudioFormat.MP3 -> 128000
            AudioFormat.OGG_OPUS -> 96000
            AudioFormat.FLAC -> 320000
            AudioFormat.WAV -> 256000
            AudioFormat.PCM_16BIT -> 256000
        }
        return byteCount.toFloat() / bitrate
    }

    private fun String.ensureTrailingSlash(): String =
        if (endsWith("/")) this else "$this/"

    @kotlinx.serialization.Serializable
    data class VoicesListResponse(
        val data: List<VoiceData> = emptyList()
    )

    @kotlinx.serialization.Serializable
    data class VoiceData(
        val id: String = "",
        val name: String = ""
    )

    companion object {
        private val FALLBACK_VOICES = listOf(
            VoiceInfo("alloy", "Alloy", "en-US", VoiceGender.NEUTRAL),
            VoiceInfo("echo", "Echo", "en-US", VoiceGender.MALE),
            VoiceInfo("fable", "Fable", "en-US", VoiceGender.NEUTRAL),
            VoiceInfo("onyx", "Onyx", "en-US", VoiceGender.MALE),
            VoiceInfo("nova", "Nova", "en-US", VoiceGender.FEMALE),
            VoiceInfo("shimmer", "Shimmer", "en-US", VoiceGender.FEMALE)
        )
    }
}
