package com.tanvirts.turja.openagent.core.files.parser

import javax.inject.Inject

class FileParserFactory @Inject constructor(
    private val parsers: Set<@JvmSuppressWildcards FileParser>
) {
    fun getParser(mime: String): FileParser? {
        return parsers.firstOrNull { it.supports(mime) }
    }

    fun isSupported(mime: String): Boolean = parsers.any { it.supports(mime) }
}
