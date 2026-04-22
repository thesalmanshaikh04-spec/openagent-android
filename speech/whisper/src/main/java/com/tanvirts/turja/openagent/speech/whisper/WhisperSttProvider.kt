package com.tanvirts.turja.openagent.speech.whisper

import com.tanvirts.turja.openagent.speech.api.SpeechToTextProvider
import com.tanvirts.turja.openagent.speech.api.model.TranscriptionChunk
import com.tanvirts.turja.openagent.speech.api.model.TranscriptionRequest
import com.tanvirts.turja.openagent.speech.api.model.TranscriptionResponse
import com.tanvirts.turja.openagent.speech.whisper.mapper.toTranscriptionResponse
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.File
import java.io.IOException
import javax.inject.Singleton

@Singleton
class WhisperSttProvider(
    private val client: OkHttpClient,
    private val json: Json,
    private val baseUrl: String
) : SpeechToTextProvider {

    override suspend fun transcribe(request: TranscriptionRequest): TranscriptionResponse {
        val url = "${baseUrl.ensureTrailingSlash()}v1/audio/transcriptions"

        val multipartBuilder = MultipartBody.Builder()
            .setType(MultipartBody.FORM)

        when {
            request.audioPath != null -> {
                val file = File(request.audioPath)
                if (!file.exists()) throw IOException("Audio file not found: ${request.audioPath}")
                val mediaType = inferMediaType(file.name)
                multipartBuilder.addFormDataPart(
                    "file", file.name,
                    file.asRequestBody(mediaType.toMediaType())
                )
            }
            request.audioData.isNotEmpty() -> {
                multipartBuilder.addFormDataPart(
                    "file", "audio.wav",
                    request.audioData.toRequestBody("audio/wav".toMediaType())
                )
            }
            else -> throw IllegalArgumentException("No audio data or path provided")
        }

        multipartBuilder.addFormDataPart("model", request.model ?: "whisper-1")
        request.language?.let { multipartBuilder.addFormDataPart("language", it) }
        multipartBuilder.addFormDataPart("response_format", "verbose_json")

        val httpRequest = Request.Builder()
            .url(url)
            .post(multipartBuilder.build())
            .build()

        val response = client.newCall(httpRequest).execute()

        response.use {
            if (!it.isSuccessful) {
                val errorBody = it.body?.string() ?: "Unknown error"
                throw IOException("Whisper API error ${it.code}: $errorBody")
            }
            val responseBody = it.body?.string() ?: throw IOException("Empty response body")
            val whisperResponse = json.decodeFromString<
                    com.tanvirts.turja.openagent.speech.whisper.dto.WhisperTranscriptionResponse
                    >(responseBody)
            return whisperResponse.toTranscriptionResponse()
        }
    }

    override fun stream(request: TranscriptionRequest): Flow<TranscriptionChunk> = flow {
        val response = transcribe(request)
        emit(TranscriptionChunk(text = response.text, isFinal = true))
    }

    private fun inferMediaType(filename: String): String {
        val extension = filename.substringAfterLast('.', "").lowercase()
        return when (extension) {
            "mp3" -> "audio/mpeg"
            "mp4" -> "audio/mp4"
            "wav" -> "audio/wav"
            "flac" -> "audio/flac"
            "ogg" -> "audio/ogg"
            "webm" -> "audio/webm"
            "m4a" -> "audio/mp4"
            else -> "audio/wav"
        }
    }

    private fun String.ensureTrailingSlash(): String =
        if (endsWith("/")) this else "$this/"
}
