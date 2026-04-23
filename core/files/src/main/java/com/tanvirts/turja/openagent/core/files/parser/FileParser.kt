package com.tanvirts.turja.openagent.core.files.parser

interface FileParser {
    fun supports(mime: String): Boolean

    fun parse(text: String): String
}
