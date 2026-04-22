package com.tanvirts.turja.openagent.provider.custom.streaming

import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import okhttp3.Call
import okhttp3.Callback
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import java.io.IOException

class CustomSseParser(
    private val client: OkHttpClient
) {

    fun <T> stream(
        url: String,
        requestBody: String,
        headers: Map<String, String> = emptyMap(),
        parser: (String) -> T?
    ): Flow<T> = callbackFlow {
        val requestBuilder = Request.Builder()
            .url(url)
            .post(requestBody.toRequestBody(CONTENT_TYPE))

        headers.forEach { (name, value) ->
            requestBuilder.addHeader(name, value)
        }

        val request = requestBuilder.build()
        val call = client.newCall(request)

        call.enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                close(e)
            }

            override fun onResponse(call: Call, response: Response) {
                if (!response.isSuccessful) {
                    val errorBody = response.body?.string() ?: "Unknown error"
                    close(IOException("Custom API error ${response.code}: $errorBody"))
                    return
                }

                try {
                    val source = response.body?.source() ?: run {
                        close(IOException("Empty response body"))
                        return
                    }

                    var currentData = StringBuilder()

                    while (!source.exhausted()) {
                        val line = source.readUtf8Line() ?: continue

                        when {
                            line.startsWith("data: ") -> {
                                val data = line.removePrefix("data: ").trim()
                                if (data == "[DONE]") {
                                    break
                                }
                                currentData.append(data)
                            }
                            line.isEmpty() && currentData.isNotEmpty() -> {
                                val parsed = parser(currentData.toString())
                                if (parsed != null) {
                                    trySend(parsed)
                                }
                                currentData = StringBuilder()
                            }
                            else -> {
                                if (line.isNotEmpty() && !line.startsWith(":")) {
                                    currentData.append(line)
                                }
                            }
                        }
                    }

                    if (currentData.isNotEmpty()) {
                        val parsed = parser(currentData.toString())
                        if (parsed != null) {
                            trySend(parsed)
                        }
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

    companion object {
        private val CONTENT_TYPE = "application/json; charset=utf-8".toMediaType()
    }
}
