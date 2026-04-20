package com.tanvirts.turja.openagent.core.common.result

sealed class AppError {

    data class Auth(
        val message: String,
        val providerId: String? = null
    ) : AppError()

    data class Network(
        val code: Int? = null,
        val message: String
    ) : AppError()

    data class Timeout(
        val message: String = "Request timed out"
    ) : AppError()

    data class RateLimit(
        val retryAfterSeconds: Long? = null,
        val message: String = "Rate limit exceeded"
    ) : AppError()

    data class ModelUnavailable(
        val modelId: String,
        val message: String = "Model is not available"
    ) : AppError()

    data class ToolSchema(
        val toolName: String,
        val message: String
    ) : AppError()

    data class InvalidConfig(
        val field: String,
        val message: String
    ) : AppError()

    data class Parsing(
        val message: String,
        val source: String? = null
    ) : AppError()

    data class Storage(
        val message: String
    ) : AppError()

    data class Permission(
        val permission: String,
        val message: String
    ) : AppError()

    data class Cancelled(
        val message: String = "Operation was cancelled"
    ) : AppError()

    data class Unknown(
        val throwable: Throwable? = null,
        val message: String = "An unexpected error occurred"
    ) : AppError()

    val displayMessage: String
        get() = when (this) {
            is Auth -> message
            is Network -> "Network error${if (code != null) " ($code)" else ""}: $message"
            is Timeout -> message
            is RateLimit -> message
            is ModelUnavailable -> "Model '$modelId' is unavailable: $message"
            is ToolSchema -> "Tool '$toolName': $message"
            is InvalidConfig -> "Invalid $field: $message"
            is Parsing -> message
            is Storage -> message
            is Permission -> "Permission required: $permission"
            is Cancelled -> message
            is Unknown -> throwable?.message ?: message
        }
}
