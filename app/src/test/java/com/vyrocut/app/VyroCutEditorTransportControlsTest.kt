package com.vyrocut.app

import org.junit.Assert.assertEquals
import org.junit.Test

class VyroCutEditorTransportControlsTest {
    @Test
    fun playbackSpeedAccessibilityStatePreservesCurrentSpeed() {
        assertEquals("1×", editorPlaybackSpeedAccessibilityState("1×"))
        assertEquals("0.5×", editorPlaybackSpeedAccessibilityState(" 0.5× "))
    }

    @Test
    fun blankPlaybackSpeedAccessibilityStateIsExplicitlyUnavailable() {
        assertEquals("Unavailable", editorPlaybackSpeedAccessibilityState(""))
        assertEquals("Unavailable", editorPlaybackSpeedAccessibilityState("   "))
    }
}
