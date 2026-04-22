package com.tanvirts.turja.openagent.speech.deepgram

import com.tanvirts.turja.openagent.speech.api.SpeechToTextProvider
import com.tanvirts.turja.openagent.speech.api.model.TranscriptionChunk
import com.tanvirts.turja.openagent.speech.api.model.TranscriptionRequest
import com.tanvirts.turja.openagent.speech.api.model.TranscriptionResponse
import com.tanvirts.turja.openagent.speech.deepgram.dto.DeepgramPreRecordedResponse
import com.tanvirts.turja.openagent.speech.deepgram.dto.DeepgramResponse
import com.tanvirts.turja.openagent.speech.deepgram.mapper.toTranscriptionChunk
import com.tanvirts.turja.openagent.speech.deepgram.mapper.toTranscriptionResponse
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.serialization.json.Json
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import java.io.File
import java.io.IOException
import javax.inject.Singleton

@Singleton
class DeepgramSttProvider(
    private val client: OkHttpClient,
    private val json: Json,
    private val baseUrl: String,
    private val apiKey: String
) : SpeechToTextProvider {

    override suspend fun transcribe(request: TranscriptionRequest): TranscriptionResponse {
        val urlBuilder = "${baseUrl.ensureTrailingSlash()}v1/listen".toHttpUrl().newBuilder()
            .addQueryParameter("punctuate", "true")
            .addQueryParameter("utterances", "true")

        request.language?.let { urlBuilder.addQueryParameter("language", it) }
        request.model?.let { urlBuilder.addQueryParameter("model", it) }

        val audioBytes = when {
            request.audioPath != null -> {
                val file = File(request.audioPath)
                if (!file.exists()) throw IOException("Audio file not found: ${request.audioPath}")
                file.readBytes()
            }
            request.audioData.isNotEmpty() -> request.audioData
            else -> throw IllegalArgumentException("No audio data or path provided")
        }

        val httpRequest = Request.Builder()
            .url(urlBuilder.build())
            .header("Authorization", "Token $apiKey")
            .header("Content-Type", "audio/wav")
            .post(audioBytes.toRequestBody())
            .build()

        val response = client.newCall(httpRequest).execute()

        response.use {
            if (!it.isSuccessful) {
                val errorBody = it.body?.string() ?: "Unknown error"
                throw IOException("Deepgram API error ${it.code}: $errorBody")
            }
            val responseBody = it.body?.string() ?: throw IOException("Empty response body")
            val deepgramResponse = json.decodeFromString<DeepgramPreRecordedResponse>(responseBody)
            return deepgramResponse.toTranscriptionResponse()
        }
    }

    override fun stream(request: TranscriptionRequest): Flow<TranscriptionChunk> = callbackFlow {
        val wsBaseUrl = baseUrl
            .ensureTrailingSlash()
            .replace("https://", "wss://")
            .replace("http://", "ws://")

        val urlBuilder = "${wsBaseUrl}v1/listen".toHttpUrl().newBuilder()
            .addQueryParameter("encoding", "linear16")
            .addQueryParameter("sample_rate", "16000")
            .addQueryParameter("interim_results", "true")
            .addQueryParameter("punctuate", "true")

        request.language?.let { urlBuilder.addQueryParameter("language", it) }
        request.model?.let { urlBuilder.addQueryParameter("model", it) }

        val wsRequest = Request.Builder()
            .url(urlBuilder.build())
            .header("Authorization", "Token $apiKey")
            .build()

        val webSocket = client.newWebSocket(wsRequest, object : WebSocketListener() {
            override fun onOpen(webSocket: WebSocket, response: Response) {
                response.close()

                if (request.audioData.isNotEmpty()) {
                    webSocket.send(okio.ByteString.of(*request.audioData))
                } else if (request.audioPath != null) {
                    val file = File(request.audioPath)
                    if (file.exists()) {
                        webSocket.send(okio.ByteString.of(*file.readBytes()))
                    }
                }
                webSocket.close(1000, "Done")
            }

            override fun onMessage(webSocket: WebSocket, text: String) {
                val response = runCatching {
                    json.decodeFromString<DeepgramResponse>(text)
                }.getOrNull() ?: return
                val chunk = response.toTranscriptionChunk()
                if (chunk.text.isNotEmpty()) {
                    trySend(chunk)
                }
            }

            override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
                response?.close()
                close(IOException("Deepgram WebSocket error", t))
            }

            override fun onClosed(webSocket: WebSocket, code: Int, reason: String) {
                channel.close()
            }
        })

        awaitClose { webSocket.close(1000, "Cancelled") }
    }

    private fun String.ensureTrailingSlash(): String =
        if (endsWith("/")) this else "$this/"
}
