package com.tanvirts.turja.openagent.core.security.redaction

import javax.inject.Inject
import javax.inject.Singleton

interface LogRedactor {
    fun redact(message: String): String
    fun registerSensitiveKey(key: String)
    fun clearSensitiveKeys()
}

@Singleton
class RegexLogRedactor @Inject constructor() : LogRedactor {

    companion object {
        private val DEFAULT_SENSITIVE_PATTERNS = listOf(
            "api[_\\-]?key" to "***API_KEY***",
            "\\bsecret\\b" to "***SECRET***",
            "\\bpassword\\b" to "***PASSWORD***",
            "\\btoken\\b" to "***TOKEN***",
            "\\bauth(?!or)\\b" to "***AUTH***",
            "\\bbearer\\b" to "***BEARER***",
            "\\bcredential\\b" to "***CREDENTIAL***",
            "private[_\\-]?key" to "***PRIVATE_KEY***",
        )
    }

    private val customKeys = mutableSetOf<String>()

    override fun redact(message: String): String {
        var result = message
        DEFAULT_SENSITIVE_PATTERNS.forEach { (pattern, replacement) ->
            val regex = Regex("""(?i)\b(${pattern})\s*[:=]\s*["']?([^\s"']+)""")
            result = regex.replace(result) { matchResult ->
                "${matchResult.groupValues[1]}=${replacement}"
            }
        }
        customKeys.forEach { key ->
            val regex = Regex("""(?i)\b(${Regex.escape(key)})\s*[:=]\s*["']?([^\s"']+)""")
            result = regex.replace(result) { matchResult ->
                "${matchResult.groupValues[1]}=***REDACTED***"
            }
        }
        return result
    }

    override fun registerSensitiveKey(key: String) {
        customKeys.add(key.lowercase())
    }

    override fun clearSensitiveKeys() {
        customKeys.clear()
    }
}
