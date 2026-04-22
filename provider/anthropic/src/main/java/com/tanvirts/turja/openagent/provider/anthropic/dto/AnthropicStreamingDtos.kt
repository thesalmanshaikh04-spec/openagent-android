package com.tanvirts.turja.openagent.provider.anthropic.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonObject

@Serializable
data class AnthropicStreamEvent(
    val type: String = "",
    val index: Int = 0,
    val message: AnthropicMessagesResponse? = null,
    @SerialName("content_block") val contentBlock: AnthropicContentBlock? = null,
    val delta: AnthropicStreamDelta? = null,
    val usage: AnthropicUsage? = null
)

@Serializable
data class AnthropicStreamDelta(
    val type: String = "",
    val text: String? = null,
    @SerialName("partial_json") val partialJson: String? = null,
    @SerialName("stop_reason") val stopReason: String? = null,
    @SerialName("stop_sequence") val stopSequence: String? = null
)

@Serializable
data class AnthropicMessageStart(
    val type: String = "message_start",
    val message: AnthropicMessagesResponse = AnthropicMessagesResponse()
)

@Serializable
data class AnthropicContentBlockStart(
    val type: String = "content_block_start",
    val index: Int = 0,
    @SerialName("content_block") val contentBlock: AnthropicContentBlock = AnthropicContentBlock()
)

@Serializable
data class AnthropicContentBlockDelta(
    val type: String = "content_block_delta",
    val index: Int = 0,
    val delta: AnthropicStreamDelta = AnthropicStreamDelta()
)

@Serializable
data class AnthropicContentBlockStop(
    val type: String = "content_block_stop",
    val index: Int = 0
)

@Serializable
data class AnthropicMessageDeltaEvent(
    val type: String = "message_delta",
    val delta: AnthropicStreamDelta = AnthropicStreamDelta(),
    val usage: AnthropicUsage? = null
)

@Serializable
data class AnthropicMessageStop(
    val type: String = "message_stop"
)
