package com.vyrocut.app

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TimelineVisualMetricsTest {
    @Test
    fun sourceRangeMetadataAppearsOnlyForSelectedClipsWithEnoughWidth() {
        assertEquals(176, VyroCutTimelineVisualMetrics.AudioSourceRangeLabelMinimumWidthDp)
        assertEquals(false, shouldShowAudioSourceRangeLabel(false, 240f, 1f))
        assertEquals(false, shouldShowAudioSourceRangeLabel(true, 175.9f, 1f))
        assertEquals(true, shouldShowAudioSourceRangeLabel(true, 176f, 1f))
        assertEquals(false, shouldShowAudioSourceRangeLabel(true, 351.9f, 2f))
        assertEquals(true, shouldShowAudioSourceRangeLabel(true, 352f, 2f))
        assertEquals(true, shouldShowAudioSourceRangeLabel(true, 704f, 5f))
        assertEquals(false, shouldShowAudioSourceRangeLabel(true, Float.NaN, 1f))
        assertEquals(false, shouldShowAudioSourceRangeLabel(true, Float.POSITIVE_INFINITY, 1f))
        assertEquals(false, shouldShowAudioSourceRangeLabel(true, -1f, 1f))
    }

    @Test
    fun audioClipLabelWeightEmphasizesOnlyTheSelectedClip() {
        assertEquals(
            VyroCutTypography.TimelineAudioClipLabelWeight,
            timelineAudioClipLabelWeight(isSelected = false),
        )
        assertEquals(
            VyroCutTypography.TimelineSelectedAudioClipLabelWeight,
            timelineAudioClipLabelWeight(isSelected = true),
        )
        assertTrue(
            timelineAudioClipLabelWeight(isSelected = true).weight >
                timelineAudioClipLabelWeight(isSelected = false).weight,
        )
    }

    @Test
    fun selectedAudioLaneHeaderUsesClearTintAndExplicitAccessibilityLabel() {
        val active = timelineLaneHeaderEmphasis(" MUSIC ", isActive = true)
        assertEquals(0.22f, active.tintAlpha, 0f)
        assertEquals(8, active.dotSizeDp)
        assertEquals("MUSIC, selected audio lane", active.accessibilityLabel)

        val inactive = timelineLaneHeaderEmphasis("VOICE", isActive = false)
        assertEquals(0f, inactive.tintAlpha, 0f)
        assertEquals(TIMELINE_LANE_LABEL_DOT_SIZE_DP, inactive.dotSizeDp)
        assertEquals("VOICE", inactive.accessibilityLabel)
        assertTrue(active.tintAlpha > inactive.tintAlpha)
        assertTrue(active.dotSizeDp > inactive.dotSizeDp)
        assertEquals("", timelineLaneHeaderEmphasis("  ", isActive = true).accessibilityLabel)
    }

    @Test
    fun audioLaneHeaderAccessibilityLabelCollapsesUnicodeWhitespace() {
        assertEquals(
            "MUSIC TRACK, selected audio lane",
            timelineLaneHeaderEmphasis(" MUSIC\u2003TRACK\u0085 ", isActive = true).accessibilityLabel,
        )
        assertEquals(
            "VOICE LANE",
            timelineLaneHeaderEmphasis("VOICE\u3000LANE", isActive = false).accessibilityLabel,
        )
        assertEquals(
            "",
            timelineLaneHeaderEmphasis("\u2003\u0085", isActive = true).accessibilityLabel,
        )
    }

    @Test
    fun defaultTimelineMetricsUseClearerTypographyAndBaselineHeights() {
        val metrics = timelineReadabilityMetrics(1f)

        assertEquals(11, TIMELINE_TRACK_LABEL_FONT_SP)
        assertEquals(10, TIMELINE_TRACK_DETAIL_FONT_SP)
        assertEquals(10, TIMELINE_RULER_LABEL_FONT_SP)
        assertEquals(11, TIMELINE_CLIP_LABEL_FONT_SP)
        assertEquals(10, TIMELINE_CLIP_META_FONT_SP)
        assertEquals(TIMELINE_RULER_HEIGHT_DP, metrics.rulerHeightDp)
        assertEquals(TIMELINE_VIDEO_TRACK_HEIGHT_DP, metrics.videoTrackHeightDp)
        assertEquals(TIMELINE_TEXT_ROW_HEIGHT_DP, metrics.textRowHeightDp)
        assertEquals(TIMELINE_STICKER_ROW_HEIGHT_DP, metrics.stickerRowHeightDp)
        assertEquals(TIMELINE_SOURCE_TRACK_HEIGHT_DP, metrics.sourceTrackHeightDp)
        assertEquals(TIMELINE_SOURCE_WAVEFORM_HEIGHT_DP, metrics.sourceWaveformHeightDp)
        assertEquals(TIMELINE_AUDIO_LANE_HEIGHT_DP, metrics.audioLaneHeightDp)
        assertEquals(TIMELINE_AUDIO_WAVEFORM_HEIGHT_DP, metrics.audioWaveformHeightDp)
    }

    @Test
    fun sharedAccessibilityFontScalePolicyCapsResponsiveSurfacesAtFourTimes() {
        assertEquals(4f, VyroCutAccessibilityMetrics.MaxSupportedFontScale, 0f)
        assertEquals(
            VyroCutAccessibilityMetrics.MaxSupportedFontScale,
            VyroCutControlMetrics.ToolDockMaxFontScale,
            0f,
        )
        assertEquals(
            VyroCutAccessibilityMetrics.MaxSupportedFontScale,
            VyroCutEditorLayoutMetrics.HeaderBrandTitleMaxFontScale,
            0f,
        )
    }

    @Test
    fun timelineRulerTickSpacingUsesCanonicalAccessibilityFontScaleNormalization() {
        val fontScales = listOf(
            0.5f,
            1f,
            1.5f,
            4f,
            4.5f,
            0f,
            -1f,
            Float.NaN,
            Float.POSITIVE_INFINITY,
            Float.NEGATIVE_INFINITY,
        )

        fontScales.forEach { fontScale ->
            assertEquals(
                8f * normalizedAccessibilityFontScale(fontScale),
                timelineRulerMinimumTickSpacingDp(fontScale),
                0f,
            )
        }
    }

    @Test
    fun rulerLabelSpacingAccountsForTimecodeWidthAndSystemFontScale() {
        assertEquals(39, timelineRulerLabelMinimumSpacingDp(5, 1f))
        assertEquals(55, timelineRulerLabelMinimumSpacingDp(5, 1.5f))
        assertEquals(70, timelineRulerLabelMinimumSpacingDp(5, 2f))
        assertEquals(132, timelineRulerLabelMinimumSpacingDp(5, 4f))
        assertEquals(
            timelineRulerLabelMinimumSpacingDp(5, 4f),
            timelineRulerLabelMinimumSpacingDp(5, 4.5f),
        )
    }

    @Test
    fun rulerLabelSpacingUsesCanonicalHorizontalPaddingAndInterLabelGap() {
        val characterCount = 5
        val fontScale = 1.5f
        val glyphEstimate = characterCount *
            VyroCutTimelineRulerMetrics.LabelFontSp *
            VyroCutTimelineRulerMetrics.LabelGlyphWidthFactor *
            normalizedAccessibilityFontScale(fontScale)
        val expectedMinimumSpacing = kotlin.math.ceil(
            glyphEstimate +
                2f * VyroCutTimelineRulerMetrics.LabelHorizontalPaddingDp +
                VyroCutTimelineRulerMetrics.LabelInterLabelGapDp,
        ).toInt()

        assertEquals(
            expectedMinimumSpacing,
            timelineRulerLabelMinimumSpacingDp(characterCount, fontScale),
        )
        assertEquals(
            expectedMinimumSpacing - VyroCutTimelineRulerMetrics.LabelInterLabelGapDp,
            timelineRulerLabelWidthDp(characterCount, fontScale),
        )
    }

    @Test
    fun timelineZoomControlsUseCanonicalTypography() {
        val metrics = VyroCutTimelineZoomMetrics

        assertEquals(
            VyroCutTimelineVisualMetrics.TrackDetailFontSp.toFloat(),
            metrics.ZoomActionLabelStyle.fontSize.value,
            0f,
        )
        assertEquals(VyroCutPalette.TextMuted, metrics.ScaleLabelStyle.color)
        assertEquals(
            VyroCutTypography.LabelSp.toFloat(),
            metrics.ScaleLabelStyle.fontSize.value,
            0f,
        )
        assertEquals(
            VyroCutEditorChromeMetrics.TimelineZoomButtonHorizontalPaddingDp.dp,
            metrics.ZoomButtonContentPadding.calculateLeftPadding(
                androidx.compose.ui.unit.LayoutDirection.Ltr,
            ),
        )
        assertEquals(
            VyroCutEditorChromeMetrics.TimelineZoomButtonHorizontalPaddingDp.dp,
            metrics.ZoomButtonContentPadding.calculateRightPadding(
                androidx.compose.ui.unit.LayoutDirection.Rtl,
            ),
        )
        assertEquals(
            VyroCutSpacing.NoneDp.dp,
            metrics.ZoomButtonContentPadding.calculateTopPadding(),
        )
        assertEquals(
            VyroCutSpacing.NoneDp.dp,
            metrics.ZoomButtonContentPadding.calculateBottomPadding(),
        )
    }

    @Test
    fun timelineZoomScaleStepsAreOrderedAndStayWithinCanonicalBounds() {
        val metrics = VyroCutTimelineZoomMetrics

        assertEquals(metrics.MinimumScale, metrics.ScaleSteps.first(), 0f)
        assertEquals(metrics.MaximumScale, metrics.ScaleSteps.last(), 0f)
        assertTrue(metrics.ScaleSteps.contains(metrics.DefaultScale))
        assertTrue(metrics.ScaleSteps.zipWithNext().all { (current, next) -> current < next })
        assertTrue(metrics.ScaleSteps.all { it.isFinite() && it in metrics.MinimumScale..metrics.MaximumScale })
    }

    @Test
    fun rulerTimecodePillUsesCanonicalContainerAndAccessibleTextStyle() {
        val metrics = VyroCutTimelineRulerMetrics

        assertEquals(VyroCutPalette.TimelineRulerLabelBackground, metrics.LabelContainerColor)
        assertEquals(3.dp, metrics.LabelContentPadding.calculateLeftPadding(androidx.compose.ui.unit.LayoutDirection.Ltr))
        assertEquals(3.dp, metrics.LabelContentPadding.calculateRightPadding(androidx.compose.ui.unit.LayoutDirection.Ltr))
        assertEquals(1.dp, metrics.LabelContentPadding.calculateTopPadding())
        assertEquals(1.dp, metrics.LabelContentPadding.calculateBottomPadding())
        assertEquals(11, metrics.LabelVerticalOffsetDp)
        assertEquals(VyroCutPalette.TimelineRulerLabelText, metrics.LabelTextStyle.color)
        assertEquals(metrics.LabelFontSp.toFloat(), metrics.LabelTextStyle.fontSize.value, 0f)
        assertEquals(VyroCutTypography.MonospaceFamily, metrics.LabelTextStyle.fontFamily)
        assertEquals(VyroCutTypography.MediumWeight, metrics.LabelTextStyle.fontWeight)
        assertTrue(
            contrastRatio(metrics.LabelTextStyle.color, metrics.LabelContainerColor) >= 4.5f,
        )
    }

    @Test
    fun rulerTickSpacingScalesWithAccessibilityFontScaleAndCapsAtFourTimes() {
        assertEquals(8f, timelineRulerMinimumTickSpacingDp(1f), 0f)
        assertEquals(12f, timelineRulerMinimumTickSpacingDp(1.5f), 0f)
        assertEquals(16f, timelineRulerMinimumTickSpacingDp(2f), 0f)
        assertEquals(32f, timelineRulerMinimumTickSpacingDp(4f), 0f)
        assertEquals(
            timelineRulerMinimumTickSpacingDp(4f),
            timelineRulerMinimumTickSpacingDp(4.5f),
            0f,
        )
        assertEquals(8f, timelineRulerMinimumTickSpacingDp(Float.NaN), 0f)
        assertEquals(8f, timelineRulerMinimumTickSpacingDp(0f), 0f)
    }

    @Test
    fun rulerLabelSpacingBoundsMalformedCharacterCountsAndFontScales() {
        assertEquals(
            timelineRulerLabelMinimumSpacingDp(1, 1f),
            timelineRulerLabelMinimumSpacingDp(0, Float.NaN),
        )
        assertEquals(405, timelineRulerLabelMinimumSpacingDp(100, 2f))
        assertEquals(802, timelineRulerLabelMinimumSpacingDp(100, 4f))
        assertEquals(
            timelineRulerLabelMinimumSpacingDp(5, 4f),
            timelineRulerLabelMinimumSpacingDp(5, Float.MAX_VALUE),
        )
        assertEquals(
            timelineRulerLabelMinimumSpacingDp(5, 1f),
            timelineRulerLabelMinimumSpacingDp(5, Float.NEGATIVE_INFINITY),
        )
    }

    @Test
    fun trackHeaderBadgesUseCompactMetricsWithoutExtraVerticalPadding() {
        assertEquals(6, TIMELINE_TRACK_HEADER_BADGE_HORIZONTAL_PADDING_DP)
        assertEquals(4, TIMELINE_TRACK_HEADER_CORNER_RADIUS_DP)
        assertEquals(5, TIMELINE_TRACK_HEADER_DOT_SIZE_DP)
        assertEquals(4, TIMELINE_TRACK_HEADER_DOT_GAP_DP)
        assertEquals(8, TIMELINE_TRACK_HEADER_DETAIL_GAP_DP)
        assertEquals(11, TIMELINE_TRACK_LABEL_FONT_SP)
        assertTrue(TIMELINE_TRACK_HEADER_DOT_SIZE_DP < TIMELINE_TRACK_LABEL_FONT_SP)
    }

    @Test
    fun majorAndMinorRulerTicksHaveAVisibleVisualHierarchy() {
        val major = timelineRulerTickVisualMetrics(isMajor = true)
        val minor = timelineRulerTickVisualMetrics(isMajor = false)

        assertEquals(2, major.widthDp)
        assertEquals(10, major.heightDp)
        assertEquals(1, minor.widthDp)
        assertEquals(5, minor.heightDp)
        assertTrue(major.widthDp > minor.widthDp)
        assertTrue(major.heightDp > minor.heightDp)
    }

    @Test
    fun rulerLabelWidthIncludesPillPaddingAndRespectsFontScale() {
        assertEquals(37, timelineRulerLabelWidthDp(5, 1f))
        assertEquals(53, timelineRulerLabelWidthDp(5, 1.5f))
        assertEquals(68, timelineRulerLabelWidthDp(5, 2f))
        assertEquals(130, timelineRulerLabelWidthDp(5, 4f))
        assertEquals(
            timelineRulerLabelWidthDp(5, 4f),
            timelineRulerLabelWidthDp(5, 4.5f),
        )
    }

    @Test
    fun rulerLabelsStayInsideTimelineContentAtBothEdges() {
        val first = timelineRulerLabelPlacement(0f, 40, 200f)
        val middle = timelineRulerLabelPlacement(100f, 40, 200f)
        val last = timelineRulerLabelPlacement(200f, 40, 200f)

        assertEquals(0f, first.offsetDp, 0f)
        assertEquals(TimelineRulerLabelAlignment.START, first.alignment)
        assertEquals(80f, middle.offsetDp, 0f)
        assertEquals(TimelineRulerLabelAlignment.CENTER, middle.alignment)
        assertEquals(160f, last.offsetDp, 0f)
        assertEquals(TimelineRulerLabelAlignment.END, last.alignment)
    }

    @Test
    fun rulerLabelPlacementUsesSafeBoundsForMalformedGeometry() {
        val placement = timelineRulerLabelPlacement(Float.NaN, 0, Float.NaN)

        assertEquals(0f, placement.offsetDp, 0f)
        assertEquals(TimelineRulerLabelAlignment.START, placement.alignment)
    }

    @Test
    fun rulerLabelPlacementKeepsExtremeFiniteTicksInsideContentBounds() {
        val farBeforeStart = timelineRulerLabelPlacement(-Float.MAX_VALUE, 40, 200f)
        val farAfterEnd = timelineRulerLabelPlacement(Float.MAX_VALUE, 40, 200f)

        assertEquals(0f, farBeforeStart.offsetDp, 0f)
        assertEquals(TimelineRulerLabelAlignment.START, farBeforeStart.alignment)
        assertEquals(160f, farAfterEnd.offsetDp, 0f)
        assertEquals(TimelineRulerLabelAlignment.END, farAfterEnd.alignment)
    }


    @Test
    fun playheadOutlineAndCapStayCenteredOnTheNeedle() {
        val metrics = timelinePlayheadVisualMetrics()
        val geometry = timelinePlayheadGeometry(48f)
        val lineCenter = geometry.lineLeftDp + metrics.lineWidthDp / 2f

        assertEquals(2, metrics.lineWidthDp)
        assertEquals(4, metrics.outlineWidthDp)
        assertEquals(14, metrics.capWidthDp)
        assertEquals(9, metrics.capHeightDp)
        assertEquals(lineCenter, geometry.outlineLeftDp + metrics.outlineWidthDp / 2f, 0.001f)
        assertEquals(lineCenter, geometry.capLeftDp + metrics.capWidthDp / 2f, 0.001f)
    }

    @Test
    fun malformedPlayheadOffsetsFallBackToTheTimelineOrigin() {
        assertEquals(0f, timelinePlayheadGeometry(Float.NaN).lineLeftDp, 0f)
        assertEquals(0f, timelinePlayheadGeometry(Float.POSITIVE_INFINITY).lineLeftDp, 0f)
        assertEquals(-1f, timelinePlayheadGeometry(Float.NEGATIVE_INFINITY).outlineLeftDp, 0f)
    }

    @Test
    fun selectedClipGetsAnOutlineWhileUnselectedClipsDoNot() {
        assertEquals(TIMELINE_SELECTED_CLIP_BORDER_WIDTH_DP, timelineClipSelectionBorderWidthDp(true))
        assertEquals(0, timelineClipSelectionBorderWidthDp(false))
    }

    @Test
    fun videoClipBoundariesRemainVisibleAndSelectionRemainsStronger() {
        assertEquals(1, TIMELINE_VIDEO_CLIP_BOUNDARY_BORDER_WIDTH_DP)
        assertEquals(TIMELINE_VIDEO_CLIP_BOUNDARY_BORDER_WIDTH_DP, timelineVideoClipBorderWidthDp(false))
        assertEquals(TIMELINE_SELECTED_CLIP_BORDER_WIDTH_DP, timelineVideoClipBorderWidthDp(true))
        assertTrue(timelineVideoClipBorderWidthDp(true) > timelineVideoClipBorderWidthDp(false))
    }

    @Test
    fun audioClipSelectionOutlineFollowsTheSelectedStableId() {
        assertEquals(
            TIMELINE_SELECTED_CLIP_BORDER_WIDTH_DP,
            timelineAudioClipSelectionBorderWidthDp("audio-1", "audio-1"),
        )
        assertEquals(0, timelineAudioClipSelectionBorderWidthDp("audio-1", "audio-2"))
        assertEquals(0, timelineAudioClipSelectionBorderWidthDp("audio-1", null))
        assertEquals(0, timelineAudioClipSelectionBorderWidthDp("", ""))
    }

    @Test
    fun overlaySelectionOutlineRequiresMatchingClipAndLayer() {
        assertEquals(
            TIMELINE_SELECTED_CLIP_BORDER_WIDTH_DP,
            timelineOverlaySelectionBorderWidthDp(1, 0, 1, 0),
        )
        assertEquals(0, timelineOverlaySelectionBorderWidthDp(0, 0, 1, 0))
        assertEquals(0, timelineOverlaySelectionBorderWidthDp(1, 1, 1, 0))
        assertEquals(0, timelineOverlaySelectionBorderWidthDp(1, 0, 1, -1))
        assertEquals(0, timelineOverlaySelectionBorderWidthDp(-1, 0, -1, 0))
    }

    @Test
    fun timedEffectSelectionUsesTheSharedTwoDpOutline() {
        assertEquals(TIMELINE_SELECTED_CLIP_BORDER_WIDTH_DP, TIMED_EFFECT_SELECTED_BORDER_WIDTH_DP)
        assertEquals(
            TIMELINE_SELECTED_CLIP_BORDER_WIDTH_DP,
            timelineTimedEffectSelectionBorderWidthDp(true),
        )
        assertEquals(0, timelineTimedEffectSelectionBorderWidthDp(false))
        assertTrue(
            timelineTimedEffectSelectionBorderWidthDp(true) >
                timelineVideoClipBorderWidthDp(false),
        )
    }

    @Test
    fun timedEffectLabelsReserveTrimHandleSpaceOnlyWhileSelected() {
        assertEquals(48f, timelineTimedEffectLabelHorizontalInsetDp(true, 48f), 0f)
        assertEquals(0f, timelineTimedEffectLabelHorizontalInsetDp(false, 48f), 0f)
        assertEquals(0f, timelineTimedEffectLabelHorizontalInsetDp(true, Float.NaN), 0f)
        assertEquals(0f, timelineTimedEffectLabelHorizontalInsetDp(true, Float.POSITIVE_INFINITY), 0f)
        assertEquals(0f, timelineTimedEffectLabelHorizontalInsetDp(true, -1f), 0f)
        assertEquals(0f, timelineTimedEffectLabelHorizontalInsetDp(true, 0f), 0f)
    }

    @Test
    fun selectedTimedEffectLabelUsesStrongWeightAndReservesExtraGlyphWidth() {
        assertEquals(VyroCutTypography.StrongWeight, timelineTimedEffectLabelWeight(true))
        assertEquals(VyroCutTypography.RegularWeight, timelineTimedEffectLabelWeight(false))

        assertEquals(
            "Vignette",
            timelineTimedEffectDisplayLabel("Vignette", 40, 56f, false, 0f, 1f),
        )
        assertEquals(
            "40%",
            timelineTimedEffectDisplayLabel("Vignette", 40, 56f, true, 0f, 1f),
        )
    }

    @Test
    fun disabledTimedEffectLabelShowsPresetOnlyWithoutZeroPercentBadge() {
        assertEquals(
            "Vignette",
            timelineTimedEffectDisplayLabel("Vignette", 0, 100f, false, 0f, 1f),
        )
        assertNull(timelineTimedEffectDisplayLabel("Vignette", 0, 20f, false, 0f, 1f))
        assertNull(timelineTimedEffectDisplayLabel("Vignette", 0, 100f, true, 48f, 1f))
    }

    @Test
    fun timedEffectTimelineLabelsDegradeGracefullyAsSegmentsGetNarrower() {
        assertEquals(
            "Vignette 40%",
            timelineTimedEffectDisplayLabel("Vignette", 40, 100f, false, 0f, 1f),
        )
        assertEquals(
            "Vignette",
            timelineTimedEffectDisplayLabel("Vignette", 40, 70f, false, 0f, 1f),
        )
        assertEquals(
            "40%",
            timelineTimedEffectDisplayLabel("Vignette", 40, 50f, false, 0f, 1f),
        )
        assertNull(timelineTimedEffectDisplayLabel("Vignette", 40, 20f, false, 0f, 1f))
    }

    @Test
    fun timedEffectLabelWidthCountsJoinedEmojiAsOneGrapheme() {
        val familyEmoji = "👨‍👩‍👧‍👦"

        assertEquals(
            "$familyEmoji 40%",
            timelineTimedEffectDisplayLabel(familyEmoji, 40, 60f, false, 0f, 1f),
        )
    }

    @Test
    fun timedEffectTimelineLabelsReserveSelectedHandlesAndScaleForAccessibility() {
        assertEquals(
            "40%",
            timelineTimedEffectDisplayLabel("Vignette", 40, 130f, true, 48f, 1f),
        )
        assertNull(timelineTimedEffectDisplayLabel("Vignette", 40, 120f, true, 48f, 1f))
        assertEquals(
            "Vignette",
            timelineTimedEffectDisplayLabel("Vignette", 40, 102f, false, 0f, 2f),
        )
        assertEquals(
            "40%",
            timelineTimedEffectDisplayLabel("Vignette", 40, 100f, false, 0f, 3f),
        )
        assertNull(timelineTimedEffectDisplayLabel("Vignette", 40, 50f, false, 0f, 4f))
        assertNull(timelineTimedEffectDisplayLabel(" ", 40, 100f, false, 0f, 1f))
        assertNull(timelineTimedEffectDisplayLabel("Vignette", 101, 100f, false, 0f, 1f))
        assertNull(timelineTimedEffectDisplayLabel("Vignette", 40, Float.NaN, false, 0f, 1f))
    }

    @Test
    fun timedEffectLabelsNormalizeUnicodeWhitespace() {
        val presetLabel = "  Color\u2003Boost\u0085Effect\u202F "

        assertEquals(
            "Color Boost Effect 40%",
            timelineTimedEffectDisplayLabel(presetLabel, 40, 200f, false, 0f, 1f),
        )
        assertEquals(
            "Color Boost Effect effect, 40 percent intensity",
            timelineTimedEffectAccessibilityLabel(presetLabel, 40, false),
        )
    }

    @Test
    fun timedEffectAccessibilityLabelRetainsFullNameStrengthAndSelection() {
        assertEquals(
            "Vignette effect, 40 percent intensity",
            timelineTimedEffectAccessibilityLabel(" Vignette ", 40, false),
        )
        assertEquals(
            "Selected Vignette effect, 40 percent intensity",
            timelineTimedEffectAccessibilityLabel("Vignette", 40, true),
        )
        assertEquals(
            "Vignette effect, disabled, 0 percent intensity",
            timelineTimedEffectAccessibilityLabel("Vignette", 0, false),
        )
        assertEquals(
            "Selected Vignette effect, disabled, 0 percent intensity",
            timelineTimedEffectAccessibilityLabel("Vignette", 0, true),
        )
        assertEquals(
            "Selected timed effect, disabled, invalid intensity",
            timelineTimedEffectAccessibilityLabel(" ", 101, true),
        )
        assertEquals(
            "Timed effect, disabled, invalid intensity",
            timelineTimedEffectAccessibilityLabel(" ", 101, false),
        )
        assertEquals(
            "Vignette effect, disabled, invalid intensity",
            timelineTimedEffectAccessibilityLabel("Vignette", -1, false),
        )
    }

    @Test
    fun selectedTimedEffectStrengthStatusMatchesTheRendererEnablementBoundary() {
        assertEquals(
            TimelineTimedEffectStrengthState.DISABLED,
            timelineTimedEffectStrengthState(0),
        )
        assertEquals(
            TimelineTimedEffectStrengthState.ENABLED,
            timelineTimedEffectStrengthState(1),
        )
        assertEquals(
            TimelineTimedEffectStrengthState.ENABLED,
            timelineTimedEffectStrengthState(100),
        )
        assertEquals(
            TimelineTimedEffectStrengthState.DISABLED,
            timelineTimedEffectStrengthState(-1),
        )
        assertEquals(
            TimelineTimedEffectStrengthState.DISABLED,
            timelineTimedEffectStrengthState(101),
        )
        assertEquals("Enabled", TimelineTimedEffectStrengthState.ENABLED.label)
        assertEquals("Disabled", TimelineTimedEffectStrengthState.DISABLED.label)
    }

    @Test
    fun stickerAndEffectTrimHandlesShareVisibleGripMetricsWithoutChangingHitTargets() {
        assertEquals(48, VyroCutTimelineVisualMetrics.TrimHandleHitWidthDp)
        assertEquals(
            VyroCutTimelineVisualMetrics.TrimHandleHitWidthDp,
            VyroCutTimelineVisualMetrics.TimedEffectTrimHandleHitWidthDp,
        )
        assertEquals(6, TIMED_EFFECT_TRIM_HANDLE_WIDTH_DP)
        assertEquals(0.82f, TIMED_EFFECT_TRIM_HANDLE_HEIGHT_FRACTION, 0f)
        assertEquals(1, TIMED_EFFECT_TRIM_HANDLE_OUTLINE_WIDTH_DP)
        assertEquals(2, TIMED_EFFECT_TRIM_HANDLE_CORNER_RADIUS_DP)

        assertEquals(48f, timelineTrimHandleHitWidthDp(160f), 0f)
        assertEquals(48f, timelineTrimHandleHitWidthDp(96f), 0f)
        assertEquals(24f, timelineTrimHandleHitWidthDp(48f), 0f)
        assertEquals(1f, timelineTrimHandleHitWidthDp(2f), 0f)
        assertEquals(0.125f, timelineTrimHandleHitWidthDp(0.25f), 0f)
        assertEquals(0f, timelineTrimHandleHitWidthDp(0f), 0f)
        assertEquals(0f, timelineTrimHandleHitWidthDp(Float.NaN), 0f)
        assertEquals(0f, timelineTrimHandleHitWidthDp(-10f), 0f)

        listOf(0.25f, 0.5f, 1f, 1.5f, 2f, 24f, 48f, 95f, 96f, 160f).forEach { segmentWidth ->
            val edgeHitWidth = timelineTrimHandleHitWidthDp(segmentWidth)
            assertTrue(edgeHitWidth >= 0f)
            assertTrue(edgeHitWidth * 2f <= segmentWidth + 0.001f)
        }
    }

    @Test
    fun trimHandleGripMarksAreVisibleAndFitInsideTheExistingHandle() {
        assertEquals(3, TIMELINE_TRIM_HANDLE_GRIP_MARK_COUNT)
        assertEquals(3, TIMELINE_TRIM_HANDLE_GRIP_MARK_WIDTH_DP)
        assertEquals(1.5f, TIMELINE_TRIM_HANDLE_GRIP_MARK_HEIGHT_DP, 0f)
        assertEquals(2f, TIMELINE_TRIM_HANDLE_GRIP_MARK_SPACING_DP, 0f)

        val markStackHeightDp =
            TIMELINE_TRIM_HANDLE_GRIP_MARK_COUNT * TIMELINE_TRIM_HANDLE_GRIP_MARK_HEIGHT_DP +
                (TIMELINE_TRIM_HANDLE_GRIP_MARK_COUNT - 1) * TIMELINE_TRIM_HANDLE_GRIP_MARK_SPACING_DP
        val visualHandleHeightDp =
            TIMED_EFFECT_TRIM_HANDLE_HEIGHT_FRACTION *
                VyroCutTimelineVisualMetrics.TimedEffectTrackHeightDp

        assertTrue(TIMELINE_TRIM_HANDLE_GRIP_MARK_WIDTH_DP < TIMED_EFFECT_TRIM_HANDLE_WIDTH_DP)
        assertTrue(markStackHeightDp < visualHandleHeightDp)
        assertEquals(48, VyroCutTimelineVisualMetrics.TrimHandleHitWidthDp)
    }

    @Test
    fun largerSystemFontScaleExpandsRowsAndWaveformsTogether() {
        val baseline = timelineReadabilityMetrics(1f)
        val large = timelineReadabilityMetrics(1.5f)

        assertTrue(large.rulerHeightDp > baseline.rulerHeightDp)
        assertTrue(large.videoTrackHeightDp > baseline.videoTrackHeightDp)
        assertTrue(large.textRowHeightDp > baseline.textRowHeightDp)
        assertTrue(large.stickerRowHeightDp > baseline.stickerRowHeightDp)
        assertTrue(large.sourceTrackHeightDp > baseline.sourceTrackHeightDp)
        assertTrue(large.sourceWaveformHeightDp > baseline.sourceWaveformHeightDp)
        assertTrue(large.audioLaneHeightDp > baseline.audioLaneHeightDp)
        assertTrue(large.audioWaveformHeightDp > baseline.audioWaveformHeightDp)
    }

    @Test
    fun fourTimesFontScaleExpandsEveryTimelineRowAndWaveform() {
        val twoTimes = timelineReadabilityMetrics(2f)
        val fourTimes = timelineReadabilityMetrics(4f)

        assertTrue(fourTimes.rulerHeightDp > twoTimes.rulerHeightDp)
        assertTrue(fourTimes.videoTrackHeightDp > twoTimes.videoTrackHeightDp)
        assertTrue(fourTimes.textRowHeightDp > twoTimes.textRowHeightDp)
        assertTrue(fourTimes.stickerRowHeightDp > twoTimes.stickerRowHeightDp)
        assertTrue(fourTimes.sourceTrackHeightDp > twoTimes.sourceTrackHeightDp)
        assertTrue(fourTimes.sourceWaveformHeightDp > twoTimes.sourceWaveformHeightDp)
        assertTrue(fourTimes.audioLaneHeightDp > twoTimes.audioLaneHeightDp)
        assertTrue(fourTimes.audioWaveformHeightDp > twoTimes.audioWaveformHeightDp)
    }

    @Test
    fun videoTrackKeepsThumbnailFixedWhileScalingOnlyItsLabel() {
        assertEquals(TIMELINE_VIDEO_TRACK_HEIGHT_DP, timelineReadabilityMetrics(1f).videoTrackHeightDp)
        assertEquals(77, timelineReadabilityMetrics(1.5f).videoTrackHeightDp)
        assertEquals(84, timelineReadabilityMetrics(2f).videoTrackHeightDp)
        assertEquals(114, timelineReadabilityMetrics(4f).videoTrackHeightDp)
    }

    @Test
    fun invalidOrSmallerThanDefaultFontScaleUsesReadableBaseline() {
        val baseline = timelineReadabilityMetrics(1f)

        assertEquals(baseline, timelineReadabilityMetrics(Float.NaN))
        assertEquals(baseline, timelineReadabilityMetrics(Float.POSITIVE_INFINITY))
        assertEquals(baseline, timelineReadabilityMetrics(0f))
        assertEquals(baseline, timelineReadabilityMetrics(0.85f))
    }

    @Test
    fun extremeFontScaleIsBoundedAtFourTimes() {
        val fourTimes = timelineReadabilityMetrics(4f)
        assertEquals(fourTimes, timelineReadabilityMetrics(4.5f))
        assertEquals(fourTimes, timelineReadabilityMetrics(Float.MAX_VALUE))
        assertTrue(fourTimes.rulerHeightDp > timelineReadabilityMetrics(2f).rulerHeightDp)
        assertTrue(fourTimes.videoTrackHeightDp > timelineReadabilityMetrics(2f).videoTrackHeightDp)
        assertTrue(fourTimes.audioLaneHeightDp > timelineReadabilityMetrics(2f).audioLaneHeightDp)
    }

    @Test
    fun textTrackHeightUsesOneRowForEmptyOrInvalidLayerCounts() {
        assertEquals(TIMELINE_TEXT_ROW_HEIGHT_DP, timelineTextTrackHeightDp(0))
        assertEquals(TIMELINE_TEXT_ROW_HEIGHT_DP, timelineTextTrackHeightDp(-2))
    }

    @Test
    fun stickerTrackHeightUsesOneRowForEmptyOrInvalidLayerCounts() {
        assertEquals(TIMELINE_STICKER_ROW_HEIGHT_DP, timelineStickerTrackHeightDp(0))
        assertEquals(TIMELINE_STICKER_ROW_HEIGHT_DP, timelineStickerTrackHeightDp(-2))
    }

    @Test
    fun stickerTrackHeightScalesAndRespectsOverlayLimit() {
        assertEquals(TIMELINE_STICKER_ROW_HEIGHT_DP, timelineStickerTrackHeightDp(1))
        assertEquals(2 * TIMELINE_STICKER_ROW_HEIGHT_DP, timelineStickerTrackHeightDp(2))
        assertEquals(
            MAX_CLIP_STICKER_OVERLAYS * TIMELINE_STICKER_ROW_HEIGHT_DP,
            timelineStickerTrackHeightDp(MAX_CLIP_STICKER_OVERLAYS + 2),
        )
        assertEquals(3 * 36, timelineStickerTrackHeightDp(3, 36))
    }

    @Test
    fun textTrackHeightScalesAndRespectsOverlayLimit() {
        assertEquals(TIMELINE_TEXT_ROW_HEIGHT_DP, timelineTextTrackHeightDp(1))
        assertEquals(2 * TIMELINE_TEXT_ROW_HEIGHT_DP, timelineTextTrackHeightDp(2))
        assertEquals(
            MAX_CLIP_TEXT_OVERLAYS * TIMELINE_TEXT_ROW_HEIGHT_DP,
            timelineTextTrackHeightDp(MAX_CLIP_TEXT_OVERLAYS + 2),
        )
        assertEquals(3 * 34, timelineTextTrackHeightDp(3, 34))
    }

    @Test
    fun customTrackRowHeightCannotOverflowIntegerBounds() {
        assertEquals(Int.MAX_VALUE, timelineTextTrackHeightDp(MAX_CLIP_TEXT_OVERLAYS, Int.MAX_VALUE))
    }
    @Test
    fun timelineShapeMetricsPreserveExistingVisualRadii() {
        assertEquals(1, TIMELINE_RULER_TICK_CORNER_RADIUS_DP)
        assertEquals(2, TIMELINE_PLAYHEAD_CAP_INNER_CORNER_RADIUS_DP)
        assertEquals(2, TIMELINE_MEDIA_BADGE_CORNER_RADIUS_DP)
        assertEquals(3, TIMELINE_PLAYHEAD_CAP_OUTER_CORNER_RADIUS_DP)
        assertEquals(4, TIMELINE_TRACK_SEGMENT_CORNER_RADIUS_DP)
        assertEquals(4, VyroCutTimelineVisualMetrics.TrackSegmentCornerRadiusDp)
        assertEquals(TIMELINE_TRACK_SEGMENT_CORNER_RADIUS_DP, TIMELINE_TRACK_HEADER_CORNER_RADIUS_DP)
        assertEquals(5, TIMELINE_VIDEO_CLIP_CORNER_RADIUS_DP)
    }

    @Test
    fun selectedVideoClipLabelUsesStrongWeightAndInactiveLabelKeepsRegularWeight() {
        assertEquals(VyroCutTypography.StrongWeight, timelineVideoClipLabelWeight(true))
        assertEquals(VyroCutTypography.RegularWeight, timelineVideoClipLabelWeight(false))
    }

    @Test
    fun selectedTextOverlayLabelUsesStrongWeightAndInactiveLabelKeepsRegularWeight() {
        assertEquals(VyroCutTypography.StrongWeight, timelineTextOverlayLabelWeight(true))
        assertEquals(VyroCutTypography.RegularWeight, timelineTextOverlayLabelWeight(false))
    }

    @Test
    fun selectedStickerSymbolGetsExtraEmphasisWithoutChangingInactiveSize() {
        assertEquals(14, timelineStickerSymbolFontSizeSp(false))
        assertEquals(16, timelineStickerSymbolFontSizeSp(true))
        assertEquals(
            TIMELINE_STICKER_SYMBOL_FONT_SP,
            timelineStickerSymbolFontSizeSp(false),
        )
        assertTrue(timelineStickerSymbolFontSizeSp(true) > timelineStickerSymbolFontSizeSp(false))
    }

    @Test
    fun timelineTypographyUsesSharedDesignSystemTokens() {
        assertEquals(VyroCutTypography.LabelSp, TIMELINE_TRACK_LABEL_FONT_SP)
        assertEquals(VyroCutTypography.CaptionSp, TIMELINE_TRACK_DETAIL_FONT_SP)
        assertEquals(VyroCutTypography.CaptionSp, TIMELINE_RULER_LABEL_FONT_SP)
        assertEquals(VyroCutTypography.LabelSp, TIMELINE_CLIP_LABEL_FONT_SP)
        assertEquals(VyroCutTypography.CaptionSp, TIMELINE_CLIP_META_FONT_SP)
        assertEquals(VyroCutTypography.TimelineStickerSymbolSp, TIMELINE_STICKER_SYMBOL_FONT_SP)
        assertEquals(16, TIMELINE_SELECTED_STICKER_SYMBOL_FONT_SP)
        assertEquals(0.62f, VyroCutTimelineVisualMetrics.LaneLabelGlyphWidthFactor, 0f)
        assertEquals(1.3f, VyroCutTypography.TimelineSectionLetterSpacingSp, 0f)
    }

    @Test
    fun trailingTrackHintYieldsSpaceToTrackDetailOnCompactTimelines() {
        assertEquals(false, timelineTrackHeaderShowsTrailingDetail(319.9f, 1f))
        assertEquals(true, timelineTrackHeaderShowsTrailingDetail(320f, 1f))
        assertEquals(false, timelineTrackHeaderShowsTrailingDetail(639.9f, 2f))
        assertEquals(true, timelineTrackHeaderShowsTrailingDetail(640f, 2f))
        assertEquals(false, timelineTrackHeaderShowsTrailingDetail(1279.9f, 4f))
        assertEquals(true, timelineTrackHeaderShowsTrailingDetail(1280f, 4f))
        assertEquals(
            timelineTrackHeaderShowsTrailingDetail(1280f, 4f),
            timelineTrackHeaderShowsTrailingDetail(1280f, 4.5f),
        )
        assertEquals(false, timelineTrackHeaderShowsTrailingDetail(Float.NaN, 1f))
        assertEquals(true, timelineTrackHeaderShowsTrailingDetail(320f, Float.NaN))
        assertEquals(true, timelineTrackHeaderShowsTrailingDetail(320f, 0.8f))
    }

    @Test
    fun narrowTrackHeadersStackDescriptionsAndScaleTheInlineThreshold() {
        assertEquals(168, TIMELINE_TRACK_HEADER_INLINE_MINIMUM_WIDTH_DP)
        assertEquals(true, timelineTrackHeaderStacksDetail(167.9f, 1f))
        assertEquals(false, timelineTrackHeaderStacksDetail(168f, 1f))
        assertEquals(true, timelineTrackHeaderStacksDetail(335.9f, 2f))
        assertEquals(false, timelineTrackHeaderStacksDetail(336f, 2f))
        assertEquals(true, timelineTrackHeaderStacksDetail(671.9f, 4f))
        assertEquals(false, timelineTrackHeaderStacksDetail(672f, 4f))
        assertEquals(true, timelineTrackHeaderStacksDetail(Float.NaN, 1f))
        assertEquals(false, timelineTrackHeaderStacksDetail(168f, Float.NaN))
        assertEquals(false, timelineTrackHeaderStacksDetail(168f, 0.8f))
    }


    @Test
    fun laneGutterAdaptsToViewportWidthAndSystemFontScale() {
        assertEquals(72, timelineLaneGutterWidthDp(360f, 1f))
        assertEquals(72, timelineLaneGutterWidthDp(320f, 1f))
        assertEquals(60, timelineLaneGutterWidthDp(240f, 1f))
        assertEquals(50, timelineLaneGutterWidthDp(200f, 1f))
        assertEquals(80, timelineLaneGutterWidthDp(320f, 1.5f))
        assertEquals(88, timelineLaneGutterWidthDp(360f, 2f))
        assertEquals(88, timelineLaneGutterWidthDp(360f, 4f))
        assertEquals(
            timelineLaneGutterWidthDp(360f, 4f),
            timelineLaneGutterWidthDp(360f, 4.5f),
        )
    }

    @Test
    fun zeroWidthTimelineViewportDoesNotReserveLaneGutter() {
        assertEquals(0, timelineLaneGutterWidthDp(0f, 1f))
        assertEquals(0, timelineLaneGutterWidthDp(0f, 4f))
        assertEquals(0, timelineLaneGutterWidthDp(0f, Float.NaN))
    }

    @Test
    fun subFourDpTimelineViewportDoesNotLoseItsEntireTimeAxisToTheLaneGutter() {
        listOf(0.25f, 1f, 2.9f, 3.99f).forEach { viewportWidthDp ->
            assertEquals(0, timelineLaneGutterWidthDp(viewportWidthDp, 4f))
        }
        assertEquals(1, timelineLaneGutterWidthDp(4f, 4f))
        assertEquals(1, timelineLaneGutterWidthDp(7.9f, 4f))
        assertEquals(2, timelineLaneGutterWidthDp(8f, 4f))

        listOf(0.25f, 1f, 2.9f, 3.99f, 4f, 7.9f, 8f, 160f).forEach { viewportWidthDp ->
            val gutterWidthDp = timelineLaneGutterWidthDp(viewportWidthDp, 4f)
            val budgetDp = (viewportWidthDp * TIMELINE_LANE_GUTTER_VIEWPORT_FRACTION).toInt()
            assertTrue(
                "Gutter $gutterWidthDp dp must not exceed $budgetDp dp at viewport $viewportWidthDp dp",
                gutterWidthDp <= budgetDp,
            )
        }
    }

    @Test
    fun maximumFiniteViewportWidthKeepsTheLaneGutterWithinItsDesignBounds() {
        val gutterWidthDp = timelineLaneGutterWidthDp(Float.MAX_VALUE, fontScale = 4f)

        assertEquals(TIMELINE_LANE_GUTTER_MAX_WIDTH_DP, gutterWidthDp)
        assertTrue(gutterWidthDp <= TIMELINE_LANE_GUTTER_MAX_WIDTH_DP)
        assertTrue(gutterWidthDp >= TIMELINE_LANE_GUTTER_MIN_WIDTH_DP)
    }

    @Test
    fun narrowSplitScreenGutterNeverConsumesMoreThanOneQuarterOfTheViewport() {
        listOf(160f, 180f, 200f, 240f, 255f, 256f).forEach { viewportWidthDp ->
            val gutterWidthDp = timelineLaneGutterWidthDp(viewportWidthDp, fontScale = 4f)
            val viewportBudgetDp = (viewportWidthDp * TIMELINE_LANE_GUTTER_VIEWPORT_FRACTION).toInt()

            assertTrue(
                "Gutter $gutterWidthDp dp must stay within the 25% budget for $viewportWidthDp dp",
                gutterWidthDp <= viewportBudgetDp,
            )
            assertTrue(gutterWidthDp > 0)
        }
    }

    @Test
    fun zeroWidthLaneGutterDoesNotProduceAVisibleAbbreviation() {
        assertEquals("", timelineLaneDisplayLabel("MUSIC", 0, 1f))
        assertEquals("", timelineLaneDisplayLabel("MUSIC", 0, 4f))
        assertEquals("", timelineLaneDisplayLabel("MUSIC", -1, 1f))
    }

    @Test
    fun laneLabelsNormalizeUnicodeWhitespaceBeforeEstimatingAndAbbreviating() {
        assertEquals(
            timelineLaneDisplayLabel("MUSIC TRACK", 88, 1f),
            timelineLaneDisplayLabel(" MUSIC\u2003TRACK\u0085 ", 88, 1f),
        )
        assertEquals(
            timelineLaneDisplayLabel("MUSIC TRACK", 50, 2f),
            timelineLaneDisplayLabel("MUSIC\u3000TRACK", 50, 2f),
        )
        assertEquals(
            "",
            timelineLaneDisplayLabel("\u2003\u0085\u3000", 88, 1f),
        )
    }

    @Test
    fun laneLabelsStayHiddenWhenNoEstimatedGlyphCanFit() {
        // Lane padding, marker, and marker gap consume 19 dp before text.
        assertEquals("", timelineLaneDisplayLabel("MUSIC", 19, 1f))
        assertEquals("M", timelineLaneDisplayLabel("MUSIC", 25, 1f))
        assertEquals("", timelineLaneDisplayLabel("MUSIC", 25, 4f))
        assertEquals("M", timelineLaneDisplayLabel("MUSIC", 26, 1f))
        assertEquals("M", timelineLaneDisplayLabel("MUSIC", 27, 1f))
        assertEquals("", timelineLaneDisplayLabel("MUSIC", 27, 4f))
    }

    @Test
    fun fallbackLaneLabelsDoNotSplitJoinedEmojiWhenGutterIsNarrow() {
        val family = "👨‍👩‍👧‍👦"
        val label = timelineLaneDisplayLabel(
            family + "draft",
            gutterWidthDp = 35,
            fontScale = 1f,
        )

        // The gutter may fit one additional grapheme after the family emoji;
        // the contract is that the joined symbol itself is never split.
        assertTrue(label.startsWith(family))
        assertEquals(family, timelineMediaGraphemePrefix(label, 1))
    }

    @Test
    fun laneLabelsEstimateAgainstTheActualNarrowGutterWidth() {
        assertEquals("STKR", timelineLaneDisplayLabel("STICKER", 50, 1f))
        assertEquals("ST", timelineLaneDisplayLabel("STICKER", 50, 2f))
        assertEquals("S", timelineLaneDisplayLabel("STICKER", 50, 4f))
    }

    @Test
    fun laneGutterUsesSafeDefaultsForMalformedViewportAndFontScale() {
        assertEquals(72, timelineLaneGutterWidthDp(Float.NaN, 1f))
        assertEquals(72, timelineLaneGutterWidthDp(Float.POSITIVE_INFINITY, 1f))
        assertEquals(72, timelineLaneGutterWidthDp(360f, Float.NaN))
        assertEquals(72, timelineLaneGutterWidthDp(360f, Float.NEGATIVE_INFINITY))
    }

    @Test
    fun laneLabelsAbbreviateOnlyWhenTheGutterCannotFitTheirEstimatedWidth() {
        assertEquals("STICKER", timelineLaneDisplayLabel("STICKER", 88, 1.5f))
        assertEquals("STKR", timelineLaneDisplayLabel("STICKER", 88, 2f))
        assertEquals("VIDEO", timelineLaneDisplayLabel("VIDEO", 88, 2f))
        assertEquals("VID", timelineLaneDisplayLabel("VIDEO", 88, 4f))
        assertEquals("ST", timelineLaneDisplayLabel("STICKER", 64, 4f))
        assertEquals("STKR", timelineLaneDisplayLabel("STICKER", 50, 1f))
        assertEquals("ST", timelineLaneDisplayLabel("STICKER", 50, 2f))
        assertEquals("S", timelineLaneDisplayLabel("STICKER", 50, 4f))
        assertEquals(
            timelineLaneDisplayLabel("STICKER", 88, 4f),
            timelineLaneDisplayLabel("STICKER", 88, 4.5f),
        )
    }

    @Test
    fun laneLabelCompactionUsesSafeDefaultsForInvalidInputs() {
        assertEquals("", timelineLaneDisplayLabel("  ", 88, 1f))
        assertEquals(
            timelineLaneDisplayLabel("STICKER", 88, 1f),
            timelineLaneDisplayLabel("STICKER", 88, Float.NaN),
        )
        assertEquals(
            timelineLaneDisplayLabel("STICKER", 88, 1f),
            timelineLaneDisplayLabel("STICKER", 88, Float.POSITIVE_INFINITY),
        )
        assertEquals("STK", timelineLaneDisplayLabel("STICKER", 88, Float.MAX_VALUE))
    }

    @Test
    fun trackHeadersCounterScrollAgainstTheSharedTimelineOffset() {
        assertEquals(0f, timelineTrackHeaderPinnedTranslationPx(0), 0f)
        assertEquals(96f, timelineTrackHeaderPinnedTranslationPx(96), 0f)
        assertEquals(640f, timelineTrackHeaderPinnedTranslationPx(640), 0f)
        assertEquals(0f, timelineTrackHeaderPinnedTranslationPx(-1), 0f)
        assertEquals(0f, timelineTrackHeaderPinnedTranslationPx(Int.MIN_VALUE), 0f)
    }


    @Test
    fun timelineClipAccessibilityLabelsExposeFullNameAndSelectionState() {
        assertEquals(
            "interview_take_04.mov",
            timelineClipAccessibilityLabel("interview_take_04.mov", isSelected = false),
        )
        assertEquals(
            "interview_take_04.mov, selected",
            timelineClipAccessibilityLabel("interview_take_04.mov", isSelected = true),
        )
        assertEquals(
            "Untitled clip",
            timelineClipAccessibilityLabel("   ", isSelected = false),
        )
        assertEquals(
            "Untitled clip, selected",
            timelineClipAccessibilityLabel("", isSelected = true),
        )
        assertEquals(
            "take 04.mov",
            timelineClipAccessibilityLabel("take\t04.mov", isSelected = false),
        )
        assertEquals(
            "take 04.mov, selected",
            timelineClipAccessibilityLabel("take\n\n04.mov", isSelected = true),
        )
    }

    @Test
    fun textOverlayAccessibilityLabelsExposeFullContentAndSelectionState() {
        assertEquals(
            "Text overlay: New release",
            timelineTextOverlayAccessibilityLabel("New release", isSelected = false),
        )
        assertEquals(
            "Text overlay: First line Second line, selected",
            timelineTextOverlayAccessibilityLabel("First line\nSecond line", isSelected = true),
        )
        assertEquals(
            "Text overlay: Untitled text overlay",
            timelineTextOverlayAccessibilityLabel("   ", isSelected = false),
        )
        assertEquals(
            "Text overlay: First line Second line",
            timelineTextOverlayAccessibilityLabel("First line\t  Second line", isSelected = false),
        )
        assertEquals(
            "Text overlay: Caption line Two, selected",
            timelineTextOverlayAccessibilityLabel("Caption\u00A0line\u2028Two", isSelected = true),
        )
    }

    @Test
    fun stickerOverlayAccessibilityLabelsUseHumanReadableNamesAndSelectionState() {
        assertEquals(
            "Sticker: Star",
            timelineStickerOverlayAccessibilityLabel("Star", isSelected = false),
        )
        assertEquals(
            "Sticker: Heart, selected",
            timelineStickerOverlayAccessibilityLabel("Heart", isSelected = true),
        )
        assertEquals(
            "Sticker: Unnamed sticker",
            timelineStickerOverlayAccessibilityLabel(" ", isSelected = false),
        )
        assertEquals(
            "Sticker: Star burst, selected",
            timelineStickerOverlayAccessibilityLabel("Star\n\tburst", isSelected = true),
        )
    }
    @Test
    fun timelineAccessibilityNormalizationHandlesUnicodeWhiteSpace() {
        assertEquals(
            "First Second Third",
            normalizeTimelineAccessibilityText("  First\u2003\u0085Second\u202F\u3000Third  ", "fallback"),
        )
        assertEquals(
            "Family 👨‍👩‍👧‍👦 name",
            normalizeTimelineAccessibilityText("Family 👨‍👩‍👧‍👦\u2009name", "fallback"),
        )
        assertEquals(
            "fallback",
            normalizeTimelineAccessibilityText("\u2003\u0085\u3000", "fallback"),
        )
    }

    @Test
    fun minorRulerTicksMeetNonTextContrastOnTimelineSurface() {
        assertEquals(0.58f, VyroCutPalette.TimelineRulerMinorTick.alpha, 0.002f)
        assertTrue(
            contrastRatio(
                foreground = VyroCutPalette.TimelineRulerMinorTick,
                background = VyroCutPalette.SurfaceTimeline,
            ) >= 3f,
        )
    }

    private fun contrastRatio(foreground: Color, background: Color): Float {
        fun composite(foregroundChannel: Float, backgroundChannel: Float): Float =
            foregroundChannel * foreground.alpha + backgroundChannel * (1f - foreground.alpha)

        fun linearize(channel: Float): Float =
            if (channel <= 0.04045f) {
                channel / 12.92f
            } else {
                Math.pow(((channel + 0.055f) / 1.055f).toDouble(), 2.4).toFloat()
            }

        fun luminance(color: Color, compositeOver: Color? = null): Float {
            val red = compositeOver?.let { composite(color.red, it.red) } ?: color.red
            val green = compositeOver?.let { composite(color.green, it.green) } ?: color.green
            val blue = compositeOver?.let { composite(color.blue, it.blue) } ?: color.blue
            return 0.2126f * linearize(red) +
                0.7152f * linearize(green) +
                0.0722f * linearize(blue)
        }

        val foregroundLuminance = luminance(foreground, background)
        val backgroundLuminance = luminance(background)
        return (maxOf(foregroundLuminance, backgroundLuminance) + 0.05f) /
            (minOf(foregroundLuminance, backgroundLuminance) + 0.05f)
    }

    @Test
    fun clipAccessibilityLabelKeepsFullNameAndSelectionState() {
        assertEquals("Original interview.mov", timelineClipAccessibilityLabel("Original interview.mov", false))
        assertEquals("Original interview.mov, selected", timelineClipAccessibilityLabel("Original interview.mov", true))
    }

    @Test
    fun clipAccessibilityLabelNormalizesUnicodeWhitespaceAndUsesFallbackForBlankNames() {
        assertEquals(
            "Camera roll 2026.mp4, selected",
            timelineClipAccessibilityLabel(" Camera\u2003roll\u00852026.mp4 ", true),
        )
        assertEquals("Untitled clip", timelineClipAccessibilityLabel(" \u2003\u0085 ", false))
    }

    @Test
    fun textAndStickerAccessibilityLabelsRetainIdentityAndSelection() {
        assertEquals(
            "Text overlay: Opening title, selected",
            timelineTextOverlayAccessibilityLabel(" Opening\u2003title ", true),
        )
        assertEquals(
            "Sticker: Sparkle",
            timelineStickerOverlayAccessibilityLabel(" Sparkle ", false),
        )
        assertEquals(
            "Sticker: Unnamed sticker, selected",
            timelineStickerOverlayAccessibilityLabel(" \u3000 ", true),
        )
    }

}
