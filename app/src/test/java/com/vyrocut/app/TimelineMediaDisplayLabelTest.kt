package com.vyrocut.app

import androidx.compose.ui.unit.sp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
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

    @Test
    fun middleElisionKeepsTheBeginningAndDistinguishingEndOfLongNames() {
        assertEquals(
            "launch…final",
            timelineMediaDisplayLabel("launch.version.final.MP4", maxCharacters = 12),
        )
        assertEquals(
            "arc…ovx",
            timelineMediaDisplayLabel("archive.movx", maxCharacters = 7),
        )
        assertEquals("…", timelineMediaDisplayLabel("clip.mp4", maxCharacters = 1))
    }

    @Test
    fun middleElisionDoesNotSplitSupplementaryUnicodeCharacters() {
        assertEquals(
            "🎬sum…dit",
            timelineMediaDisplayLabel("🎬summer-edit.mp4", maxCharacters = 8),
        )
    }

    @Test
    fun middleElisionKeepsCombiningMarksAttachedToTheirBaseCharacter() {
        assertEquals(
            "a\u0301…f",
            timelineMediaDisplayLabel("a\u0301bcdef.mp4", maxCharacters = 3),
        )
        assertEquals(
            "a\u0301b…f",
            timelineMediaDisplayLabel("a\u0301bcdef.mp4", maxCharacters = 4),
        )
    }

    @Test
    fun graphemePrefixAndCountKeepJoinedEmojiAndCombiningSequencesWhole() {
        val family = "👨‍👩‍👧‍👦"
        val flag = "🇳🇬"
        val combining = "a\u0301"

        assertEquals(1, timelineMediaGraphemeCount(family))
        assertEquals(1, timelineMediaGraphemeCount(flag))
        assertEquals(1, timelineMediaGraphemeCount(combining))
        assertEquals(family, timelineMediaGraphemePrefix(family + "draft", 1))
        assertEquals(flag, timelineMediaGraphemePrefix(flag + "draft", 1))
        assertEquals(combining, timelineMediaGraphemePrefix(combining + "draft", 1))
        assertEquals("", timelineMediaGraphemePrefix(family, -1))
    }

    @Test
    fun audioClipLabelReservesSpaceForSelectedSourceRangeMetadata() {
        val withoutRange = timelineAudioClipLabelMaxCharacters(240f, 1f)
        val withRange = timelineAudioClipLabelMaxCharacters(
            clipWidthDp = 240f,
            fontScale = 1f,
            sourceRangeLabel = "IN 00:12 OUT 00:48",
        )

        assertTrue(withRange < withoutRange)
        assertTrue(withRange > 0)
    }

    @Test
    fun audioClipLabelBudgetAdaptsToWidthSelectionAndAccessibilityScale() {
        val range = "IN 00:12 OUT 00:48"
        val narrow = timelineAudioClipLabelMaxCharacters(120f, 1f, range)
        val wide = timelineAudioClipLabelMaxCharacters(280f, 1f, range)
        val selected = timelineAudioClipLabelMaxCharacters(280f, 1f, range, isSelected = true)
        val largeText = timelineAudioClipLabelMaxCharacters(280f, 2f, range)

        assertTrue(narrow < wide)
        assertTrue(selected < wide)
        assertTrue(largeText < wide)
    }

    @Test
    fun timelineTrackHeaderDetailUsesCanonicalSemanticTypography() {
        assertEquals(
            VyroCutPalette.TimelineTrackHeaderDetailText,
            VyroCutTimelineTrackHeaderMetrics.DetailTextStyle.color,
        )
        assertEquals(
            VyroCutTimelineVisualMetrics.TrackDetailFontSp.sp,
            VyroCutTimelineTrackHeaderMetrics.DetailTextStyle.fontSize,
        )
    }

    @Test
    fun audioClipLabelStyleCombinesSelectionEmphasisWithWaveformTint() {
        val waveformTint = VyroCutPalette.WaveformSelectedForeground

        val regular = timelineAudioClipLabelStyle(isSelected = false, waveformColor = waveformTint)
        val selected = timelineAudioClipLabelStyle(isSelected = true, waveformColor = waveformTint)

        assertEquals(waveformTint, regular.color)
        assertEquals(waveformTint, selected.color)
        assertEquals(
            VyroCutTimelineClipTypography.AudioLabelStyle.fontWeight,
            regular.fontWeight,
        )
        assertEquals(
            VyroCutTimelineClipTypography.SelectedAudioLabelStyle.fontWeight,
            selected.fontWeight,
        )
        assertTrue(selected.fontWeight!!.weight > regular.fontWeight!!.weight)
    }

    @Test
    fun audioClipLabelStylesAreCentralizedAndPreserveSelectionEmphasis() {
        assertEquals(
            VyroCutTimelineClipTypography.VideoLabelStyle.fontSize,
            VyroCutTimelineClipTypography.AudioLabelStyle.fontSize,
        )
        assertEquals(
            VyroCutTimelineClipTypography.AudioLabelStyle.fontSize,
            VyroCutTimelineClipTypography.SelectedAudioLabelStyle.fontSize,
        )
        assertEquals(
            VyroCutTypography.TimelineAudioClipLabelWeight,
            VyroCutTimelineClipTypography.AudioLabelStyle.fontWeight,
        )
        assertEquals(
            VyroCutTypography.TimelineSelectedAudioClipLabelWeight,
            VyroCutTimelineClipTypography.SelectedAudioLabelStyle.fontWeight,
        )
        assertTrue(
            VyroCutTimelineClipTypography.SelectedAudioLabelStyle.fontWeight!!.weight >
                VyroCutTimelineClipTypography.AudioLabelStyle.fontWeight!!.weight,
        )
    }

    @Test
    fun audioClipLabelUsesDedicatedSemanticTypographyTokens() {
        assertEquals(
            VyroCutTimelineVisualMetrics.VideoClipLabelGlyphWidthFactor,
            VyroCutTimelineVisualMetrics.AudioClipLabelGlyphWidthFactor,
        )
        assertEquals(
            VyroCutTimelineVisualMetrics.SelectedVideoClipLabelGlyphWidthFactor,
            VyroCutTimelineVisualMetrics.SelectedAudioClipLabelGlyphWidthFactor,
        )
        assertEquals(
            48,
            timelineAudioClipLabelMaxCharacters(10_000f, 1f),
        )
    }

    @Test
    fun audioClipLabelBudgetFailsSafelyForCollapsedOrInvalidGeometry() {
        assertEquals(0, timelineAudioClipLabelMaxCharacters(0f, 1f, "IN 00:00 OUT 00:10"))
        assertEquals(0, timelineAudioClipLabelMaxCharacters(6f, 1f, "IN 00:00 OUT 00:10"))
        assertEquals(0, timelineAudioClipLabelMaxCharacters(Float.NaN, 1f))
        assertEquals(
            timelineAudioClipLabelMaxCharacters(240f, 1f),
            timelineAudioClipLabelMaxCharacters(240f, Float.NaN),
        )
    }

    @Test
    fun selectedClipLabelUsesConservativeBudgetForBoldTypography() {
        val normalAt120 = timelineVideoClipLabelMaxCharacters(120f, 1f)
        val selectedAt120 = timelineVideoClipLabelMaxCharacters(120f, 1f, isSelected = true)
        val normalAt320 = timelineVideoClipLabelMaxCharacters(320f, 1f)
        val selectedAt320 = timelineVideoClipLabelMaxCharacters(320f, 1f, isSelected = true)

        assertEquals(17, normalAt120)
        assertEquals(16, selectedAt120)
        assertTrue(selectedAt120 < normalAt120)
        assertEquals(48, normalAt320)
        assertEquals(44, selectedAt320)
        assertTrue(selectedAt320 < normalAt320)
    }

    @Test
    fun videoClipLabelCharacterBudgetAdaptsToWidthAndAccessibilityScale() {
        assertEquals(17, timelineVideoClipLabelMaxCharacters(120f, 1f))
        assertEquals(48, timelineVideoClipLabelMaxCharacters(320f, 1f))
        assertEquals(8, timelineVideoClipLabelMaxCharacters(120f, 2f))
        assertEquals(4, timelineVideoClipLabelMaxCharacters(120f, 4f))
    }

    @Test
    fun videoClipLabelBudgetUsesSharedAccessibilityFontScaleNormalization() {
        val baseline = timelineVideoClipLabelMaxCharacters(120f, 1f)

        assertEquals(baseline, timelineVideoClipLabelMaxCharacters(120f, 0.5f))
        assertEquals(baseline, timelineVideoClipLabelMaxCharacters(120f, Float.NaN))
        assertEquals(baseline, timelineVideoClipLabelMaxCharacters(120f, Float.POSITIVE_INFINITY))
        assertEquals(
            timelineVideoClipLabelMaxCharacters(120f, 4f),
            timelineVideoClipLabelMaxCharacters(120f, 4.5f),
        )
    }

    @Test
    fun videoClipLabelCharacterBudgetFailsSafelyForInvalidGeometryAndFontScale() {
        assertEquals(3, timelineVideoClipLabelMaxCharacters(Float.NaN, 1f))
        assertEquals(3, timelineVideoClipLabelMaxCharacters(-10f, 1f))
        assertEquals(17, timelineVideoClipLabelMaxCharacters(120f, Float.NaN))
        assertEquals(4, timelineVideoClipLabelMaxCharacters(120f, Float.MAX_VALUE))
    }
    @Test
    fun middleElisionKeepsEmojiZwjFamiliesAsOneDisplayCharacter() {
        assertEquals(
            "👨‍👩‍👧‍👦…t",
            timelineMediaDisplayLabel("👨‍👩‍👧‍👦draft.mp4", maxCharacters = 3),
        )
    }

    @Test
    fun middleElisionKeepsRegionalIndicatorFlagsPaired() {
        assertEquals(
            "🇳🇬…",
            timelineMediaDisplayLabel("🇳🇬project.mp4", maxCharacters = 2),
        )
    }

    @Test
    fun middleElisionKeepsEmojiSkinToneAndVariationSelectorsAttached() {
        assertEquals(
            "👍🏽…",
            timelineMediaDisplayLabel("👍🏽edit.mp4", maxCharacters = 2),
        )
        assertEquals(
            "✈️…",
            timelineMediaDisplayLabel("✈️edit.mp4", maxCharacters = 2),
        )
    }

    @Test
    fun narrowOrCollapsedVideoClipsDoNotForceAnOverflowingLabel() {
        assertEquals(0, timelineVideoClipLabelMaxCharacters(0f, 1f))
        assertEquals(0, timelineVideoClipLabelMaxCharacters(6f, 1f))
        assertEquals(0, timelineVideoClipLabelMaxCharacters(10f, 1f))
        assertEquals(1, timelineVideoClipLabelMaxCharacters(13f, 1f))
        assertEquals("", timelineMediaDisplayLabel("clip.mp4", maxCharacters = 0))
        assertEquals("", timelineMediaDisplayLabel("clip.mp4", maxCharacters = -4))
    }

    @Test
    fun removesAdditionalCommonProductionMediaExtensions() {
        val extensions = listOf(
            "3g2", "amr", "ape", "arw", "asf", "caf", "cr2", "dng",
            "dsf", "f4v", "m2v", "mka", "mid", "midi", "mxf", "nef",
            "ogv", "orf", "raf", "raw", "srw", "vob", "wma",
        )

        extensions.forEach { extension ->
            assertEquals(
                "extension .$extension should be hidden from the clip label",
                "project",
                timelineMediaDisplayLabel("project.$extension"),
            )
        }
    }

    @Test
    fun middleElisionKeepsKeycapEmojiSequencesIntact() {
        assertEquals(
            "1️⃣…t",
            timelineMediaDisplayLabel("1️⃣draft.mp4", maxCharacters = 3),
        )
    }

    @Test
    fun middleElisionKeepsEmojiTagFlagsIntact() {
        val englandFlag = "\uD83C\uDFF4\uDB40\uDC67\uDB40\uDC62\uDB40\uDC65\uDB40\uDC6E\uDB40\uDC67\uDB40\uDC7F"
        assertEquals(
            "${englandFlag}…t",
            timelineMediaDisplayLabel("${englandFlag}draft.mp4", maxCharacters = 3),
        )
    }

    @Test
    fun regionalIndicatorsArePairedWithoutMergingAdjacentFlags() {
        assertEquals(
            "🇳🇬…t",
            timelineMediaDisplayLabel("🇳🇬🇬🇭project.mp4", maxCharacters = 3),
        )
    }

}
