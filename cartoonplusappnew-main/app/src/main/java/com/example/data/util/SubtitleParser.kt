package com.example.data.util

data class SubtitleCue(
    val startSec: Float,
    val endSec: Float,
    val text: String
)

object SubtitleParser {
    private val TIME_ARROW_REGEX = Regex(
        """((?:\d{1,2}:)?\d{1,2}:\d{2}[,.]\d{2,3})\s*-->\s*((?:\d{1,2}:)?\d{1,2}:\d{2}[,.]\d{2,3})"""
    )
    private val HTML_TAG_REGEX = Regex("""<[^>]+>""")
    private val ASS_TAG_REGEX = Regex("""\{[^}]+\}""")

    fun parse(content: String): List<SubtitleCue> {
        val cues = mutableListOf<SubtitleCue>()
        if (content.isBlank()) return cues

        val lines = content.replace("\r\n", "\n").replace("\r", "\n").split("\n")
        var assStartIndex = 1
        var assEndIndex = 2
        var assTextIndex = 9
        var i = 0
        while (i < lines.size) {
            val line = lines[i].trim()
            if (line.startsWith("Format:", ignoreCase = true)) {
                val fields = line.substringAfter(':').split(',').map { it.trim().lowercase() }
                assStartIndex = fields.indexOf("start").takeIf { it >= 0 } ?: assStartIndex
                assEndIndex = fields.indexOf("end").takeIf { it >= 0 } ?: assEndIndex
                assTextIndex = fields.indexOf("text").takeIf { it >= 0 } ?: assTextIndex
                i++
                continue
            }
            if (line.startsWith("Dialogue:", ignoreCase = true)) {
                val fields = line.substringAfter(':').split(',', limit = assTextIndex + 1)
                if (fields.size > maxOf(assStartIndex, assEndIndex, assTextIndex)) {
                    val start = parseTime(fields[assStartIndex])
                    val end = parseTime(fields[assEndIndex])
                    val text = cleanText(fields[assTextIndex])
                    if (text.isNotEmpty() && end > start) {
                        cues.add(SubtitleCue(start, end, text))
                    }
                }
                i++
                continue
            }
            val match = TIME_ARROW_REGEX.find(line)
            if (match != null) {
                val start = parseTime(match.groupValues[1])
                val end = parseTime(match.groupValues[2])
                i++
                val textLines = mutableListOf<String>()
                while (i < lines.size && lines[i].trim().isNotEmpty()) {
                    val currentLine = lines[i].trim()
                    if (TIME_ARROW_REGEX.containsMatchIn(currentLine)) {
                        break
                    }
                    val clean = cleanText(currentLine)
                    if (clean.isNotEmpty()) {
                        textLines.add(clean)
                    }
                    i++
                }
                if (textLines.isNotEmpty() && end > start) {
                    cues.add(SubtitleCue(start, end, textLines.joinToString("\n")))
                }
            } else {
                i++
            }
        }
        return cues
    }

    private fun parseTime(timeStr: String): Float {
        val normalized = timeStr.trim().replace(',', '.')
        val parts = normalized.split(':')
        return try {
            when (parts.size) {
                3 -> parts[0].toFloat() * 3600f + parts[1].toFloat() * 60f + parts[2].toFloat()
                2 -> parts[0].toFloat() * 60f + parts[1].toFloat()
                else -> 0f
            }
        } catch (_: Exception) {
            0f
        }
    }

    private fun cleanText(raw: String): String {
        return raw
            .replace(HTML_TAG_REGEX, "")
            .replace(ASS_TAG_REGEX, "")
            .replace("&amp;", "&")
            .replace("&lt;", "<")
            .replace("&gt;", ">")
            .replace("&quot;", "\"")
            .replace("&#39;", "'")
            .replace("&nbsp;", " ")
            .replace("\\N", "\n")
            .replace("\\n", "\n")
            .replace("\\h", " ")
            .trim()
    }

    fun findActiveCue(cues: List<SubtitleCue>, timeSec: Float): SubtitleCue? {
        if (cues.isEmpty() || timeSec < 0f) return null
        return cues.firstOrNull { timeSec >= it.startSec && timeSec <= it.endSec }
    }
}
