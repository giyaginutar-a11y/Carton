package com.example

import com.example.data.util.SubtitleParser
import com.example.data.api.subsource.SubSourceService
import com.example.data.api.subsource.SubSourceSubtitle
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

class SubtitleParserTest {
    @Test
    fun matchesSubtitleEpisodeOnlyForRequestedSeason() {
        val subtitle = SubSourceSubtitle(
            subtitleId = 1L,
            movieId = 1L,
            language = "id",
            releaseInfo = listOf("Show.S02E03.1080p")
        )

        assertTrue(subtitle.matchesEpisode(episode = 3, season = 2))
        assertFalse(subtitle.matchesEpisode(episode = 3, season = 1))
    }

    @Test
    fun recognizesIndonesianLanguageCodes() {
        val subtitle = SubSourceSubtitle(
            subtitleId = 1L,
            movieId = 1L,
            language = "id"
        )

        assertTrue(subtitle.isIndonesian())
    }

    @Test
    fun parsesAssDialogueAndLineBreaks() {
        val content = """
            [Events]
            Format: Layer, Start, End, Style, Name, MarginL, MarginR, MarginV, Effect, Text
            Dialogue: 0,0:00:01.00,0:00:03.50,Default,,0,0,0,,Hello\Nworld
        """.trimIndent()

        val cues = SubtitleParser.parse(content)

        assertEquals(1, cues.size)
        assertEquals(1f, cues.single().startSec)
        assertEquals(3.5f, cues.single().endSec)
        assertEquals("Hello\nworld", cues.single().text)
    }

    @Test
    fun parsesWebVttTimestampCues() {
        val content = """WEBVTT

            00:00:01.000 --> 00:00:02.500
            Hello
        """.trimIndent()

        val cues = SubtitleParser.parse(content)

        assertEquals(1, cues.size)
        assertEquals("Hello", cues.single().text)
        assertTrue(cues.single().endSec > cues.single().startSec)
    }

    @Test
    fun extractsRawSubtitleText() {
        val content = "1\n00:00:01,000 --> 00:00:02,000\nHello\n"

        val extracted = SubSourceService.extractSubtitleContent(
            ByteArrayInputStream(content.toByteArray())
        )

        assertEquals(content, extracted)
    }

    @Test
    fun extractsSubtitleTextFromZip() {
        val content = "1\n00:00:01,000 --> 00:00:02,000\nHello\n"
        val zipBytes = ByteArrayOutputStream().use { output ->
            ZipOutputStream(output).use { zip ->
                zip.putNextEntry(ZipEntry("captions.srt"))
                zip.write(content.toByteArray())
                zip.closeEntry()
            }
            output.toByteArray()
        }

        val extracted = SubSourceService.extractSubtitleContent(ByteArrayInputStream(zipBytes))

        assertEquals(content, extracted)
    }
}