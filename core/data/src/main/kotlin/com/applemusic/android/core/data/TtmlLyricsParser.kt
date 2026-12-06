package com.applemusic.android.core.data

import com.applemusic.android.core.model.LyricLine

/**
 * Pure-Kotlin parser for Apple Music API TTML time-synced lyrics (<p begin="..." end="...">).
 */
object TtmlLyricsParser {
    private val paragraphRegex = Regex(
        pattern = """<p\b[^>]*\bbegin\s*=\s*"([^"]+)"[^>]*>(.*?)</p>""",
        options = setOf(RegexOption.DOT_MATCHES_ALL, RegexOption.IGNORE_CASE),
    )
    private val tagRegex = Regex("<[^>]+>")

    fun parse(ttml: String): List<LyricLine> {
        if (ttml.isBlank()) return emptyList()
        return paragraphRegex.findAll(ttml).mapNotNull { match ->
            val beginMs = parseClockValueMs(match.groupValues[1]) ?: return@mapNotNull null
            val text = decodeEntities(tagRegex.replace(match.groupValues[2], " "))
                .replace(Regex("\\s+"), " ")
                .trim()
            if (text.isEmpty()) null else LyricLine(timestampMs = beginMs, text = text)
        }.sortedBy { it.timestampMs }.toList()
    }

    internal fun parseClockValueMs(raw: String): Long? {
        val trimmed = raw.trim().removeSuffix("s")
        if (trimmed.isEmpty()) return null
        val parts = trimmed.split(":")
        return runCatching {
            when (parts.size) {
                1 -> (parts[0].toDouble() * 1_000.0).toLong()
                2 -> ((parts[0].toLong() * 60L) * 1_000L) + (parts[1].toDouble() * 1_000.0).toLong()
                3 -> ((parts[0].toLong() * 3_600L + parts[1].toLong() * 60L) * 1_000L) +
                    (parts[2].toDouble() * 1_000.0).toLong()
                else -> null
            }
        }.getOrNull()
    }

    private fun decodeEntities(input: String): String =
        input
            .replace("&amp;", "&")
            .replace("&quot;", "\"")
            .replace("&apos;", "'")
            .replace("&#39;", "'")
            .replace("&lt;", "<")
            .replace("&gt;", ">")
}
