package com.tanvirts.turja.openagent.core.files.parser

import javax.inject.Inject

class PlainTextParser @Inject constructor() : FileParser {

    private val supportedMimes = setOf(
        "text/plain",
        "text/csv",
        "application/json",
        "application/xml",
        "text/xml",
        "text/x-log",
        "text/tab-separated-values"
    )

    override fun supports(mime: String): Boolean {
        return mime in supportedMimes || mime.startsWith("text/") && mime !in setOf(
            "text/html",
            "text/markdown",
            "text/x-markdown"
        )
    }

    override fun parse(text: String): String = text
}
