package com.vyrocut.app

import org.junit.Assert.assertEquals
import org.junit.Test

class VyroCutEditorTransportControlsTest {
    @Test
    fun playbackSpeedAccessibilityLabelAddsControlContext() {
        assertEquals(
            "Playback speed: 1×",
            editorPlaybackSpeedAccessibilityLabel("1×"),
        )
        assertEquals(
            "Playback speed: 0.5×",
            editorPlaybackSpeedAccessibilityLabel(" 0.5× "),
        )
    }

    @Test
    fun blankPlaybackSpeedLabelFallsBackToControlName() {
        assertEquals("Playback speed", editorPlaybackSpeedAccessibilityLabel(""))
        assertEquals("Playback speed", editorPlaybackSpeedAccessibilityLabel("   "))
    }
}
