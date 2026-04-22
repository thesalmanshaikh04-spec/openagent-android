package com.tanvirts.turja.openagent.speech.local

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import com.tanvirts.turja.openagent.speech.api.SpeechToTextProvider
import com.tanvirts.turja.openagent.speech.api.model.TranscriptionChunk
import com.tanvirts.turja.openagent.speech.api.model.TranscriptionRequest
import com.tanvirts.turja.openagent.speech.api.model.TranscriptionResponse
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import javax.inject.Singleton
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

@Singleton
class AndroidSpeechToTextProvider(
    private val context: Context
) : SpeechToTextProvider {

    override suspend fun transcribe(request: TranscriptionRequest): TranscriptionResponse =
        withContext(Dispatchers.Main) {
            val recognizer = SpeechRecognizer.createSpeechRecognizer(context)
            try {
                suspendCancellableCoroutine { continuation ->
                    val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                        putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                        putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, false)
                        request.language?.let { putExtra(RecognizerIntent.EXTRA_LANGUAGE, it) }
                        request.prompt?.let { putExtra(RecognizerIntent.EXTRA_PROMPT, it) }
                    }

                    recognizer.setRecognitionListener(object : RecognitionListener {
                        override fun onReadyForSpeech(params: Bundle?) {}
                        override fun onBeginningOfSpeech() {}
                        override fun onRmsChanged(rmsdB: Float) {}
                        override fun onBufferReceived(buffer: ByteArray?) {}
                        override fun onEndOfSpeech() {}
                        override fun onEvent(eventType: Int, params: Bundle?) {}
                        override fun onPartialResults(partialResults: Bundle?) {}

                        override fun onResults(results: Bundle?) {
                            val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                            val text = matches?.firstOrNull() ?: ""
                            continuation.resume(
                                TranscriptionResponse(text = text, language = request.language)
                            )
                        }

                        override fun onError(error: Int) {
                            continuation.resumeWithException(
                                SpeechRecognitionException("Speech recognition error code: $error")
                            )
                        }
                    })

                    continuation.invokeOnCancellation {
                        recognizer.cancel()
                    }

                    recognizer.startListening(intent)
                }
            } finally {
                recognizer.destroy()
            }
        }

    override fun stream(request: TranscriptionRequest): Flow<TranscriptionChunk> = callbackFlow {
        val recognizer = withContext(Dispatchers.Main) {
            SpeechRecognizer.createSpeechRecognizer(context).also { rec ->
                val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                    putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
                    request.language?.let { putExtra(RecognizerIntent.EXTRA_LANGUAGE, it) }
                    request.prompt?.let { putExtra(RecognizerIntent.EXTRA_PROMPT, it) }
                }

                rec.setRecognitionListener(object : RecognitionListener {
                    override fun onReadyForSpeech(params: Bundle?) {}
                    override fun onBeginningOfSpeech() {}
                    override fun onRmsChanged(rmsdB: Float) {}
                    override fun onBufferReceived(buffer: ByteArray?) {}
                    override fun onEndOfSpeech() {}
                    override fun onEvent(eventType: Int, params: Bundle?) {}

                    override fun onPartialResults(partialResults: Bundle?) {
                        val matches = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                        val text = matches?.firstOrNull() ?: ""
                        if (text.isNotEmpty()) {
                            trySend(TranscriptionChunk(text = text, isFinal = false))
                        }
                    }

                    override fun onResults(results: Bundle?) {
                        val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                        val text = matches?.firstOrNull() ?: ""
                        trySend(TranscriptionChunk(text = text, isFinal = true))
                        channel.close()
                    }

                    override fun onError(error: Int) {
                        close(SpeechRecognitionException("Speech recognition error code: $error"))
                    }
                })

                rec.startListening(intent)
            }
        }

        awaitClose {
            recognizer.cancel()
            recognizer.destroy()
        }
    }
}

class SpeechRecognitionException(message: String) : Exception(message)
