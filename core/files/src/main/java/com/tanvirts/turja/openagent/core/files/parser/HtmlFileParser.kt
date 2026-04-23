package com.tanvirts.turja.openagent.core.files.parser

import org.jsoup.Jsoup
import javax.inject.Inject

class HtmlFileParser @Inject constructor() : FileParser {

    override fun supports(mime: String): Boolean = mime == "text/html" || mime == "application/xhtml+xml"

    override fun parse(text: String): String {
        val doc = Jsoup.parse(text)
        val title = doc.title()
        val bodyText = doc.body()?.text().orEmpty()
        return if (title.isNotBlank()) {
            "$title\n\n$bodyText"
        } else {
            bodyText
        }
    }
}
