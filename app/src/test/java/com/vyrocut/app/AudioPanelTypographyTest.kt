package com.vyrocut.app

import androidx.compose.ui.unit.sp
import org.junit.Assert.assertEquals
import org.junit.Test

class AudioPanelTypographyTest {
    @Test
    fun clipVolumeAndFadeValuesKeepCanonicalAccentAndLabelSize() {
        val style = VyroCutAudioPanelMetrics.ClipVolumeValueTextStyle

        assertEquals(VyroCutPalette.Accent, style.color)
        assertEquals(VyroCutTypography.LabelSp.sp, style.fontSize)
    }
}
