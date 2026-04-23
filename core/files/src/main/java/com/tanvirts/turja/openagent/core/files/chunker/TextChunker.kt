package com.tanvirts.turja.openagent.core.files.chunker

import javax.inject.Inject

data class ChunkConfig(
    val chunkSize: Int = 1000,
    val overlap: Int = 200,
    val minChunkSize: Int = 100
)

class TextChunker @Inject constructor() {

    fun chunk(text: String, config: ChunkConfig = ChunkConfig()): List<String> {
        if (text.isBlank()) return emptyList()
        if (text.length <= config.chunkSize) return listOf(text)

        val paragraphs = text.split(Regex("\n\\s*\n"))
        val chunks = mutableListOf<String>()
        val currentChunk = StringBuilder()
        var currentLength = 0

        for (paragraph in paragraphs) {
            val trimmed = paragraph.trim()
            if (trimmed.isEmpty()) continue

            val neededLength = if (currentLength > 0) trimmed.length + 2 else trimmed.length

            if (currentLength + neededLength > config.chunkSize && currentLength > 0) {
                chunks.add(currentChunk.toString().trim())
                val overlapText = extractOverlap(currentChunk.toString(), config.overlap)
                currentChunk.clear()
                if (overlapText.isNotEmpty()) {
                    currentChunk.append(overlapText)
                }
                currentLength = overlapText.length
            }

            if (currentLength > 0) currentChunk.append("\n\n")
            currentChunk.append(trimmed)
            currentLength = currentChunk.length
        }

        if (currentLength > 0) {
            val last = currentChunk.toString().trim()
            if (last.length >= config.minChunkSize || chunks.isEmpty()) {
                chunks.add(last)
            } else if (chunks.isNotEmpty()) {
                chunks[chunks.lastIndex] = (chunks.last() + "\n\n" + last).trim()
            }
        }

        return chunks
    }

    private fun extractOverlap(text: String, overlapSize: Int): String {
        if (overlapSize <= 0) return ""
        if (text.length <= overlapSize) return text
        val tail = text.takeLast(overlapSize)
        val sentenceBreak = tail.indexOf("\n\n")
        return if (sentenceBreak >= 0) {
            tail.drop(sentenceBreak).trim()
        } else {
            tail
        }
    }
}
