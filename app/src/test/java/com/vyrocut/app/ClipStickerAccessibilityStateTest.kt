package com.vyrocut.app

import org.junit.Assert.assertEquals
import org.junit.Test

class ClipStickerAccessibilityStateTest {
    @Test
    fun scaleRotationAndOpacityValuesUseReadableUnits() {
        assertEquals("1.5 times", clipStickerAccessibilityScaleState(1.5f))
        assertEquals("Unavailable", clipStickerAccessibilityScaleState(Float.NaN))
        assertEquals("-45 degrees", clipStickerAccessibilityDegreesState(-45))
        assertEquals("75 percent", clipStickerAccessibilityPercentState(0.75f))
        assertEquals("100 percent", clipStickerAccessibilityPercentState(1.5f))
        assertEquals("Unavailable", clipStickerAccessibilityPercentState(Float.POSITIVE_INFINITY))
    }

    @Test
    fun fadeAndClipTimingValuesAreAnnouncedInSeconds() {
        assertEquals("0.0 seconds", clipStickerAccessibilitySecondsState(0L))
        assertEquals("1.5 seconds", clipStickerAccessibilitySecondsState(1_500L))
        assertEquals("3.0 seconds", clipStickerAccessibilitySecondsState(3_000L))
        assertEquals("0.0 seconds", clipStickerAccessibilitySecondsState(-1L))
    }
}
