package com.tanvirts.turja.openagent.core.network.dto

import kotlinx.serialization.Serializable

@Serializable
data class ApiErrorResponse(
    val error: ApiErrorDetail? = null,
    val message: String? = null,
    val detail: String? = null,
    val status: Int? = null,
    val type: String? = null,
    val code: String? = null
)

@Serializable
data class ApiErrorDetail(
    val message: String? = null,
    val type: String? = null,
    val param: String? = null,
    val code: String? = null
)

@Serializable
data class StreamingChunk(
    val id: String? = null,
    val `object`: String? = null,
    val created: Long? = null,
    val choices: List<StreamingChoice>? = null
)

@Serializable
data class StreamingChoice(
    val index: Int = 0,
    val delta: StreamingDelta? = null,
    val finishReason: String? = null
)

@Serializable
data class StreamingDelta(
    val role: String? = null,
    val content: String? = null,
    val toolCalls: List<StreamingToolCall>? = null
)

@Serializable
data class StreamingToolCall(
    val index: Int = 0,
    val id: String? = null,
    val type: String? = null,
    val function: StreamingFunction? = null
)

@Serializable
data class StreamingFunction(
    val name: String? = null,
    val arguments: String? = null
)
