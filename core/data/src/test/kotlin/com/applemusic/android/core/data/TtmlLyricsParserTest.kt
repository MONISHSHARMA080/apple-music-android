package com.applemusic.android.core.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TtmlLyricsParserTest {

    @Test
    fun parsesStandardAppleMusicTtmlParagraphsAndNestedSpans() {
        val ttml = """
            <tt xmlns="http://www.w3.org/ns/ttml">
              <body>
                <div>
                  <p begin="00:12.500" end="00:16.000">First &amp; bright line</p>
                  <p begin="01:02.250" end="01:05.000"><span>Word</span> <span>by</span> <span>word</span></p>
                  <p begin="15.5s" end="18.0s">Short clock format</p>
                </div>
              </body>
            </tt>
        """.trimIndent()

        val lines = TtmlLyricsParser.parse(ttml)
        assertEquals(3, lines.size)
        assertEquals(12_500L, lines[0].timestampMs)
        assertEquals("First & bright line", lines[0].text)
        assertEquals(15_500L, lines[1].timestampMs)
        assertEquals("Short clock format", lines[1].text)
        assertEquals(62_250L, lines[2].timestampMs)
        assertEquals("Word by word", lines[2].text)
    }

    @Test
    fun returnsEmptyListForBlankTtml() {
        assertTrue(TtmlLyricsParser.parse("").isEmpty())
    }
}
