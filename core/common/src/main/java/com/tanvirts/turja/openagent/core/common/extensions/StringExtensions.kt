package com.tanvirts.turja.openagent.core.common.extensions

fun String.truncate(maxLength: Int): String =
    if (length <= maxLength) this else take(maxLength - 1) + "…"

fun String.sanitizeFileName(): String =
    replace(Regex("[^a-zA-Z0-9._-]"), "_")

fun String.isNullOrBlank(): Boolean = isBlank()

fun String?.orDefault(default: String): String = this ?: default

fun String.containsIgnoreCase(other: String): Boolean =
    lowercase().contains(other.lowercase())

fun String.toWordCount(): Int = trim().split(Regex("\\s+")).count { it.isNotEmpty() }

fun String.estimateTokenCount(): Int =
    (length / 4.0).toInt().coerceAtLeast(1)

fun String.formatFileSize(): String {
    val bytes = toLongOrNull() ?: return this
    return bytes.formatFileSize()
}

fun Long.formatFileSize(): String = when {
    this < 1024 -> "$this B"
    this < 1024 * 1024 -> "${"%.1f".format(this / 1024.0)} KB"
    this < 1024 * 1024 * 1024 -> "${"%.1f".format(this / (1024.0 * 1024.0))} MB"
    else -> "${"%.1f".format(this / (1024.0 * 1024.0 * 1024.0))} GB"
}
