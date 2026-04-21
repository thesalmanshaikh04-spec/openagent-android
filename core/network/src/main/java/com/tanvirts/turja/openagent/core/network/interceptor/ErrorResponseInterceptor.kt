package com.tanvirts.turja.openagent.core.network.interceptor

import com.tanvirts.turja.openagent.core.network.dto.ApiErrorResponse
import kotlinx.serialization.json.Json
import okhttp3.Interceptor
import okhttp3.Response
import java.io.IOException

class ErrorResponseInterceptor(
    private val json: Json = Json { ignoreUnknownKeys = true }
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val response = chain.proceed(chain.request())

        if (response.isSuccessful) return response

        val errorBody = response.peekBody(MAX_ERROR_BODY_SIZE.toLong())
        val errorBodyString = errorBody.string()

        val apiError = try {
            json.decodeFromString<ApiErrorResponse>(errorBodyString)
        } catch (_: Exception) {
            null
        }

        val errorMessage = apiError?.error?.message
            ?: apiError?.message
            ?: apiError?.detail
            ?: errorBodyString.takeIf { it.isNotBlank() }
            ?: "HTTP ${response.code}"

        throw ApiException(
            code = response.code,
            message = errorMessage,
            errorType = apiError?.type ?: apiError?.error?.type,
            errorCode = apiError?.code ?: apiError?.error?.code
        )
    }

    companion object {
        private const val MAX_ERROR_BODY_SIZE = 1024 * 64
    }
}

class ApiException(
    val code: Int,
    override val message: String,
    val errorType: String? = null,
    val errorCode: String? = null
) : IOException(message)
