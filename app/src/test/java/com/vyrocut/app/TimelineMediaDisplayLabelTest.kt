package com.vyrocut.app

import org.junit.Assert.assertEquals
import org.junit.Test

class TimelineMediaDisplayLabelTest {
    @Test
    fun removesCommonVideoAudioAndImageExtensionsCaseInsensitively() {
        assertEquals("launch cut", timelineMediaDisplayLabel("launch cut.MP4"))
        assertEquals("voice-over", timelineMediaDisplayLabel("voice-over.wav"))
        assertEquals("thumbnail", timelineMediaDisplayLabel("thumbnail.JpEg"))
    }

    @Test
    fun preservesEarlierDotsAndUnknownExtensions() {
        assertEquals("mix.final.take", timelineMediaDisplayLabel("mix.final.take.m4a"))
        assertEquals("archive.movx", timelineMediaDisplayLabel("archive.movx"))
        assertEquals("custom.project", timelineMediaDisplayLabel("custom.project"))
    }

    @Test
    fun preservesDotfilesAndNamesWithTrailingDots() {
        assertEquals(".mp4", timelineMediaDisplayLabel(".mp4"))
        assertEquals("clip.", timelineMediaDisplayLabel("clip."))
    }

    @Test
    fun trimsOuterWhitespaceAndKeepsTheOriginalWhenTheBaseWouldBeEmpty() {
        assertEquals("my clip", timelineMediaDisplayLabel("  my clip.MOV  "))
        assertEquals(".mp4", timelineMediaDisplayLabel("  .mp4  "))
        assertEquals("", timelineMediaDisplayLabel("   "))
    }
}
