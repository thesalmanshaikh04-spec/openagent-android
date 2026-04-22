package com.tanvirts.turja.openagent.provider.gemini.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonObject

@Serializable
data class GeminiGenerateRequest(
    val contents: List<GeminiContent>,
    @SerialName("system_instruction") val systemInstruction: GeminiContent? = null,
    @SerialName("generation_config") val generationConfig: GeminiGenerationConfig? = null,
    val tools: List<GeminiToolDeclaration>? = null,
    @SerialName("safety_settings") val safetySettings: List<GeminiSafetySetting>? = null
)

@Serializable
data class GeminiContent(
    val role: String? = null,
    val parts: List<GeminiPart>
)

@Serializable
data class GeminiPart(
    val text: String? = null,
    @SerialName("inline_data") val inlineData: GeminiInlineData? = null,
    @SerialName("function_call") val functionCall: GeminiFunctionCall? = null,
    @SerialName("function_response") val functionResponse: GeminiFunctionResponse? = null
)

@Serializable
data class GeminiInlineData(
    @SerialName("mime_type") val mimeType: String = "image/png",
    val data: String = ""
)

@Serializable
data class GeminiFunctionCall(
    val name: String = "",
    val args: JsonObject = JsonObject(emptyMap())
)

@Serializable
data class GeminiFunctionResponse(
    val name: String = "",
    val response: JsonObject = JsonObject(emptyMap())
)

@Serializable
data class GeminiGenerationConfig(
    val temperature: Float? = null,
    @SerialName("top_p") val topP: Float? = null,
    @SerialName("top_k") val topK: Int? = null,
    @SerialName("max_output_tokens") val maxOutputTokens: Int? = null,
    @SerialName("stop_sequences") val stopSequences: List<String>? = null,
    @SerialName("response_mime_type") val responseMimeType: String? = null
)

@Serializable
data class GeminiToolDeclaration(
    @SerialName("function_declarations") val functionDeclarations: List<GeminiFunctionDeclaration>
)

@Serializable
data class GeminiFunctionDeclaration(
    val name: String,
    val description: String = "",
    val parameters: JsonObject = JsonObject(emptyMap())
)

@Serializable
data class GeminiSafetySetting(
    val category: String = "",
    val threshold: String = "BLOCK_ONLY_HIGH"
)
