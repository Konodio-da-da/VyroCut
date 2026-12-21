package com.vyrocut.app

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class VyroCutDesignSystemTest {
    @Test
    fun timelineFooterTimecodesUseCanonicalMutedCaptionStyle() {
        val style = VyroCutTimelineRulerMetrics.FooterTimeStyle

        assertEquals(VyroCutPalette.TextMuted, style.color)
        assertEquals(VyroCutTimelineRulerMetrics.LabelFontSp.sp, style.fontSize)
        assertEquals(null, style.fontWeight)
        assertEquals(null, style.fontFamily)
    }

    @Test
    fun creativeEffectPanelActionsUseCanonicalChipAndActionTypography() {
        assertEquals(
            VyroCutTypography.CaptionSp.sp,
            VyroCutEffectsPanelMetrics.CategoryChipLabelStyle.fontSize,
        )
        assertEquals(
            VyroCutTypography.LabelSp.sp,
            VyroCutEffectsPanelMetrics.PresetChipLabelStyle.fontSize,
        )
        assertEquals(
            VyroCutTypography.CaptionSp.sp,
            VyroCutEffectsPanelMetrics.ActionLabelStyle.fontSize,
        )
        assertEquals(
            VyroCutEffectsPanelMetrics.ActionLabelStyle,
            VyroCutEffectsPanelMetrics.OriginalActionLabelStyle,
        )
    }

    @Test
    fun stickerFilterChipLabelsUseCanonicalCompactTypography() {
        assertEquals(
            VyroCutTypography.ToolLabelSp.sp,
            VyroCutStickerPanelTypography.FilterChipLabelStyle.fontSize,
        )
    }

    @Test
    fun stickerLayerNamesAndActionsUseCanonicalPrimaryCaptionStyle() {
        val style = VyroCutStickerPanelTypography.LayerLabelStyle

        assertEquals(VyroCutPalette.TextPrimary, style.color)
        assertEquals(VyroCutTypography.CaptionSp.sp, style.fontSize)
        assertEquals(null, style.fontWeight)
    }

    @Test
    fun stickerDestructiveActionUsesCanonicalDangerCaptionStyle() {
        val style = VyroCutStickerPanelTypography.DangerActionLabelStyle

        assertEquals(VyroCutPalette.Danger, style.color)
        assertEquals(VyroCutTypography.CaptionSp.sp, style.fontSize)
        assertEquals(null, style.fontWeight)
    }

    @Test
    fun timelineSectionHeadingStyleUsesCanonicalTypographyTokens() {
        val style = VyroCutTimelineSectionHeaderMetrics.Style

        assertEquals(VyroCutTypography.CaptionSp.sp, style.fontSize)
        assertEquals(VyroCutTypography.TimelineSectionLetterSpacingSp.sp, style.letterSpacing)
        assertEquals(VyroCutTypography.StrongWeight, style.fontWeight)
    }

    @Test
    fun waveformStripAmplitudeHeightFractionIsCanonicalAndFitsHalfCanvas() {
        assertEquals(0.46f, VyroCutWaveformMetrics.StripAmplitudeHeightFraction, 0f)
        assertTrue(VyroCutWaveformMetrics.StripAmplitudeHeightFraction in 0f..0.5f)
    }

    @Test
    fun editorBrandTitleUsesCanonicalHeaderTypography() {
        val style = VyroCutEditorHeaderTypography.BrandTitleStyle

        assertEquals(VyroCutPalette.TextPrimary, style.color)
        assertEquals(VyroCutTypography.BrandSp.sp, style.fontSize)
        assertEquals(VyroCutTypography.StrongWeight, style.fontWeight)
    }

    @Test
    fun monospacedTimelineLabelsUseCanonicalFontFamily() {
        assertEquals(FontFamily.Monospace, VyroCutTypography.MonospaceFamily)
    }

    @Test
    fun editorScrubberTimecodesUseCanonicalDistinctStyles() {
        val position = VyroCutEditorScrubberTypography.PositionStyle
        val duration = VyroCutEditorScrubberTypography.DurationStyle

        assertEquals(VyroCutPalette.AccentSoft, position.color)
        assertEquals(VyroCutPalette.TextMuted, duration.color)
        assertEquals(VyroCutTimelineRulerMetrics.LabelFontSp.sp, position.fontSize)
        assertEquals(position.fontSize, duration.fontSize)
        assertEquals(VyroCutTypography.StrongWeight, position.fontWeight)
        assertEquals(VyroCutTypography.MediumWeight, duration.fontWeight)
        assertEquals(FontFamily.Monospace, position.fontFamily)
        assertEquals(position.fontFamily, duration.fontFamily)
    }

    @Test
    fun typographyWeightsUseSharedSemanticRoles() {
        assertEquals(FontWeight.Normal, VyroCutTypography.RegularWeight)
        assertEquals(FontWeight.Medium, VyroCutTypography.MediumWeight)
        assertEquals(FontWeight.SemiBold, VyroCutTypography.EmphasisWeight)
        assertEquals(FontWeight.Bold, VyroCutTypography.StrongWeight)
        assertEquals(FontWeight.ExtraBold, VyroCutTypography.ExtraStrongWeight)
        assertEquals(VyroCutTypography.MediumWeight, VyroCutTypography.TimelineAudioClipLabelWeight)
        assertEquals(VyroCutTypography.EmphasisWeight, VyroCutTypography.TimelineSelectedAudioClipLabelWeight)
    }

    @Test
    fun sharedPaletteMatchesTheApprovedDesignReference() {
        assertEquals(Color(0xFF131313), VyroCutPalette.Background)
        assertEquals(Color(0xFF1C1B1B), VyroCutPalette.Surface)
        assertEquals(Color(0xFF0FE8B8), VyroCutPalette.Accent)
        assertEquals(Color(0xFF00E5FF), VyroCutPalette.AccentSecondary)
        assertEquals(Color(0xFFE5EDEA), VyroCutPalette.TextPrimary)
        assertEquals(Color(0xFFA0B0A9), VyroCutPalette.TextMuted)
    }

    @Test
    fun exportSizeSummaryUsesCanonicalLabelAndValueStyles() {
        val labelStyle = VyroCutExportPanelMetrics.SizeSummaryLabelStyle
        assertEquals(VyroCutPalette.TextMuted, labelStyle.color)
        assertEquals(VyroCutTypography.ToolLabelSp.sp, labelStyle.fontSize)
        assertEquals(VyroCutTypography.StrongWeight, labelStyle.fontWeight)

        val valueStyle = VyroCutExportPanelMetrics.SizeSummaryValueStyle
        assertEquals(VyroCutPalette.TextPrimary, valueStyle.color)
        assertEquals(VyroCutTypography.CaptionSp.sp, valueStyle.fontSize)
        assertEquals(VyroCutTypography.RegularWeight, valueStyle.fontWeight)
    }

    @Test
    fun exportPrimarySummaryTextUsesCanonicalEmphasizedTypography() {
        val style = VyroCutExportPanelMetrics.PrimarySummaryTextStyle

        assertEquals(VyroCutPalette.TextPrimary, style.color)
        assertEquals(VyroCutTypography.CaptionSp.sp, style.fontSize)
        assertEquals(VyroCutTypography.EmphasisWeight, style.fontWeight)
    }

    @Test
    fun exportPresetChipLabelsUseCanonicalCaptionStyle() {
        assertEquals(
            VyroCutTypography.CaptionSp.sp,
            VyroCutExportPanelMetrics.PresetChipLabelStyle.fontSize,
        )
    }

    @Test
    fun exportProgressLabelsUseCanonicalSizeAndDistinctEmphasis() {
        val stage = VyroCutExportPanelMetrics.ProgressStageLabelStyle
        val value = VyroCutExportPanelMetrics.ProgressValueStyle

        assertEquals(VyroCutTypography.LabelSp.sp, stage.fontSize)
        assertEquals(VyroCutTypography.LabelSp.sp, value.fontSize)
        assertEquals(VyroCutTypography.EmphasisWeight, stage.fontWeight)
        assertEquals(VyroCutTypography.StrongWeight, value.fontWeight)
    }

    @Test
    fun exportProgressPhaseLabelsUseCanonicalCompactTypography() {
        val active = VyroCutExportPanelMetrics.ProgressPhaseActiveLabelStyle
        val inactive = VyroCutExportPanelMetrics.ProgressPhaseInactiveLabelStyle

        assertEquals(VyroCutTypography.ToolLabelSp.sp, active.fontSize)
        assertEquals(VyroCutTypography.ToolLabelSp.sp, inactive.fontSize)
        assertEquals(VyroCutTypography.StrongWeight, active.fontWeight)
        assertEquals(VyroCutTypography.MediumWeight, inactive.fontWeight)
    }

    @Test
    fun exportSettingsSectionLabelsUseCanonicalTypography() {
        val style = VyroCutExportPanelMetrics.SettingsSectionLabelStyle
        assertEquals(VyroCutPalette.TextMuted, style.color)
        assertEquals(VyroCutTypography.ToolLabelSp.sp, style.fontSize)
        assertEquals(VyroCutTypography.StrongWeight, style.fontWeight)
        assertEquals(style, VyroCutExportPanelMetrics.SizeSummaryLabelStyle)
    }

    @Test
    fun exportSettingsHelperCopyUsesCanonicalTypography() {
        val style = VyroCutExportPanelMetrics.SettingsHelperTextStyle
        assertEquals(VyroCutPalette.TextMuted, style.color)
        assertEquals(VyroCutTypography.ToolLabelSp.sp, style.fontSize)
        assertEquals(VyroCutTypography.RegularWeight, style.fontWeight)
    }

    @Test
    fun exportSettingsLabelsAndHelperCopyShareCanonicalColorAndSize() {
        val metrics = VyroCutExportPanelMetrics
        assertEquals(VyroCutPalette.TextMuted, metrics.SettingsLabelColor)
        assertEquals(VyroCutTypography.ToolLabelSp, metrics.SettingsLabelFontSizeSp)
        assertEquals(metrics.SettingsLabelColor, metrics.SettingsSectionLabelStyle.color)
        assertEquals(metrics.SettingsLabelColor, metrics.SettingsHelperTextStyle.color)
        assertEquals(metrics.SettingsLabelFontSizeSp.sp, metrics.SettingsSectionLabelStyle.fontSize)
        assertEquals(metrics.SettingsLabelFontSizeSp.sp, metrics.SettingsHelperTextStyle.fontSize)
        assertEquals(
            metrics.SettingsSectionLabelStyle.copy(fontWeight = VyroCutTypography.RegularWeight),
            metrics.SettingsHelperTextStyle,
        )
    }

    @Test
    fun timelineTrackHeaderBadgeTintUsesCanonicalOpacity() {
        assertEquals(0.14f, VyroCutTimelineTrackHeaderMetrics.BadgeTintAlpha, 0f)
    }

    @Test
    fun timelineTrackHeaderBadgeTextMeetsContrastAcrossLaneAccents() {
        val laneAccents = listOf(
            VyroCutPalette.MusicTrack,
            VyroCutPalette.SfxTrack,
            VyroCutPalette.VoiceoverTrack,
        )

        laneAccents.forEach { accent ->
            val badgeSurface = accent.copy(
                alpha = VyroCutTimelineTrackHeaderMetrics.BadgeTintAlpha,
            ).compositeOver(VyroCutPalette.SurfaceTimeline)
            assertTrue(
                "Timeline track badge text must meet 4.5:1 contrast for $accent",
                contrastRatio(VyroCutPalette.TimelineTrackHeaderBadgeText, badgeSurface) >= 4.5,
            )
        }
    }

    @Test
    fun timelineSemanticTokensReuseInitializedSourcePaletteValues() {
        assertEquals(VyroCutPalette.Accent, VyroCutPalette.TimelinePlayhead)
        assertEquals(VyroCutPalette.AccentSoft, VyroCutPalette.TimelineSelectionOutline)
        assertEquals(VyroCutPalette.Background, VyroCutPalette.TimelinePlayheadOutline)
        assertEquals(VyroCutPalette.Accent.copy(alpha = 0.28f), VyroCutPalette.TimelineFadeRamp)
    }

    @Test
    fun rulerTickColorsUseSemanticPaletteTokensWithoutChangingAppearance() {
        assertEquals(
            VyroCutPalette.AccentSoft.copy(alpha = 0.9f),
            VyroCutPalette.TimelineRulerMajorTick,
        )
        assertEquals(
            VyroCutPalette.TextMuted.copy(alpha = 0.58f),
            VyroCutPalette.TimelineRulerMinorTick,
        )
        assertEquals(0.9f, VyroCutPalette.TimelineRulerMajorTick.alpha, 0.002f)
        assertEquals(0.58f, VyroCutPalette.TimelineRulerMinorTick.alpha, 0.002f)
    }

    @Test
    fun timelineRulerLabelColorsUseSemanticTokensWithoutChangingAppearance() {
        assertEquals(VyroCutPalette.SurfaceBadge, VyroCutPalette.TimelineRulerLabelBackground)
        assertEquals(VyroCutPalette.TextPrimary, VyroCutPalette.TimelineRulerLabelText)
        assertTrue(
            "Timeline ruler label text must meet 4.5:1 contrast on its semantic pill surface",
            contrastRatio(
                VyroCutPalette.TimelineRulerLabelText,
                VyroCutPalette.TimelineRulerLabelBackground,
            ) >= 4.5,
        )
    }

    @Test
    fun timelinePlayheadUsesAStableAccessibleMarkerDescription() {
        assertEquals(
            "Timeline playhead marker",
            VyroCutTimelineVisualMetrics.PlayheadContentDescription,
        )
    }

    @Test
    fun timedEffectTimelineColorsReuseTheSecondaryAccentWithoutChangingOpacity() {
        assertEquals(VyroCutPalette.AccentSecondary, VyroCutPalette.TimelineTimedEffectAccent)
        assertEquals(
            VyroCutPalette.TimelineTimedEffectAccent.copy(alpha = 0.22f),
            VyroCutPalette.TimelineTimedEffectFill,
        )
        assertEquals(VyroCutPalette.TimelineTimedEffectAccent, VyroCutPalette.TimelineTimedEffectTrimHandle)
    }

    @Test
    fun disabledTimedEffectPaletteUsesReadableMutedTokens() {
        assertEquals(VyroCutPalette.SurfaceBadge, VyroCutPalette.TimelineTimedEffectDisabledFill)
        assertEquals(VyroCutPalette.TextMuted, VyroCutPalette.TimelineTimedEffectDisabledAccent)
        assertTrue(
            contrastRatio(
                VyroCutPalette.TimelineTimedEffectDisabledAccent,
                VyroCutPalette.TimelineTimedEffectDisabledFill,
            ) >= 4.5,
        )
    }

    @Test
    fun selectedTimedEffectStatusColorsUseSemanticTokensWithReadableContrast() {
        assertEquals(VyroCutPalette.Accent, VyroCutPalette.TimedEffectStatusEnabled)
        assertEquals(VyroCutPalette.TextMuted, VyroCutPalette.TimedEffectStatusDisabled)
        assertTrue(
            contrastRatio(VyroCutPalette.TimedEffectStatusEnabled, VyroCutPalette.Surface) >= 4.5,
        )
        assertTrue(
            contrastRatio(VyroCutPalette.TimedEffectStatusDisabled, VyroCutPalette.SurfaceBadge) >= 4.5,
        )
    }

    @Test
    fun semanticCanvasAndMediaColorsStayCentralized() {
        assertEquals(Color.Black, VyroCutPalette.CanvasBlack)
        assertEquals(Color.White, VyroCutPalette.CanvasWhite)
        assertEquals(Color.White, VyroCutPalette.MediaOverlayText)
        assertEquals(0xFFFFFFFF.toInt(), VyroCutPalette.MediaOverlayText.toArgb())
        assertEquals(Color.Black.copy(alpha = 0.68f), VyroCutPalette.MediaOverlayScrim)
        assertEquals(Color.White.copy(alpha = 0.9f), VyroCutPalette.WaveformForeground)
        assertEquals(Color.Black, VyroCutPalette.OnDanger)
        assertEquals(Color(0xFF39423F), VyroCutPalette.Outline)
    }

    @Test
    fun timelineEmphasisColorsHaveStrongContrastAgainstTrackSurfaces() {
        val trackSurfaces = listOf(
            VyroCutPalette.SurfaceClip,
            VyroCutPalette.SurfaceTimeline,
            VyroCutPalette.SurfaceSelected,
            VyroCutPalette.SurfaceSelectedTimeline,
            VyroCutPalette.HeroGradientStart,
        )
        trackSurfaces.forEach { surface ->
            assertTrue(
                "Playhead must remain distinguishable from $surface",
                contrastRatio(VyroCutPalette.TimelinePlayhead, surface) >= 3.0,
            )
        }
        assertTrue(
            contrastRatio(VyroCutPalette.TimelineSelectionOutline, VyroCutPalette.SurfaceSelected) >= 3.0,
        )
        assertTrue(
            contrastRatio(VyroCutPalette.TimelinePlayheadOutline, VyroCutPalette.TimelinePlayhead) >= 3.0,
        )
    }

    @Test
    fun videoClipBoundaryHasDedicatedContrastWithoutRivalingSelection() {
        assertEquals(Color(0xFF586E65), VyroCutPalette.TimelineClipBoundary)
        assertTrue(
            contrastRatio(VyroCutPalette.TimelineClipBoundary, VyroCutPalette.SurfaceClip) >= 2.5,
        )
        assertTrue(
            contrastRatio(VyroCutPalette.TimelineSelectionOutline, VyroCutPalette.SurfaceSelected) >
                contrastRatio(VyroCutPalette.TimelineClipBoundary, VyroCutPalette.SurfaceClip),
        )
    }

    @Test
    fun materialColorSchemeUsesTheSharedPalette() {
        val scheme = vyroCutColorScheme()

        assertEquals(VyroCutPalette.Accent, scheme.primary)
        assertEquals(VyroCutPalette.AccentSecondary, scheme.secondary)
        assertEquals(VyroCutPalette.Background, scheme.background)
        assertEquals(VyroCutPalette.Surface, scheme.surface)
        assertEquals(VyroCutPalette.TextPrimary, scheme.onSurface)
        assertEquals(VyroCutPalette.Danger, scheme.error)
        assertEquals(VyroCutPalette.OnDanger, scheme.onError)
        assertEquals(VyroCutPalette.Outline, scheme.outline)
    }


    @Test
    fun sharedLayoutTokensKeepTheExistingSpacingAndShapeScaleOrdered() {
        assertEquals(
            listOf(2, 4, 6, 7, 8, 12, 16, 24),
            listOf(
                VyroCutSpacing.XXSmallDp,
                VyroCutSpacing.XSmallDp,
                VyroCutSpacing.CompactGapDp,
                VyroCutSpacing.CompactPanelSectionGapDp,
                VyroCutSpacing.SmallDp,
                VyroCutSpacing.MediumDp,
                VyroCutSpacing.LargeDp,
                VyroCutSpacing.XLargeDp,
            ),
        )
        assertEquals(
            listOf(8, 9, 12, 16, 20, 24),
            listOf(
                VyroCutShapes.SmallCornerDp,
                VyroCutShapes.ToolItemCornerDp,
                VyroCutShapes.MediumCornerDp,
                VyroCutShapes.LargeCornerDp,
                VyroCutShapes.CardCornerDp,
                VyroCutShapes.PillCornerDp,
            ),
        )
    }


    @Test
    fun timelineZoomScaleAndClipGeometryUseCanonicalDesignMetrics() {
        assertEquals(24f, VyroCutTimelineZoomMetrics.BasePixelsPerSecondDp)
        assertEquals(VyroCutSpacing.CompactGapDp, VyroCutTimelineZoomMetrics.ClipGapDp)
        assertEquals(120f, VyroCutTimelineZoomMetrics.MinimumClipWidthDp)
        assertEquals(320f, VyroCutTimelineZoomMetrics.MaximumClipWidthDp)
        assertEquals(0.75f, VyroCutTimelineZoomMetrics.MinimumScale)
        assertEquals(1f, VyroCutTimelineZoomMetrics.DefaultScale)
        assertEquals(2f, VyroCutTimelineZoomMetrics.MaximumScale)
        assertEquals(
            listOf(0.75f, 1f, 1.25f, 1.5f, 1.75f, 2f),
            VyroCutTimelineZoomMetrics.ScaleSteps,
        )
        assertTrue(VyroCutTimelineZoomMetrics.ScaleSteps.all {
            it in VyroCutTimelineZoomMetrics.MinimumScale..VyroCutTimelineZoomMetrics.MaximumScale
        })
    }

    @Test
    fun compactPanelInsetsReuseOneCanonicalInsetToken() {
        assertEquals(6, VyroCutInsets.CompactInsetDp)
        assertEquals(VyroCutSpacing.CompactGapDp, VyroCutInsets.CompactInsetDp)
        assertEquals(VyroCutInsets.CompactInsetDp, VyroCutStickerPanelMetrics.LayerVerticalPaddingDp)
        assertEquals(VyroCutInsets.CompactInsetDp, VyroCutAudioPanelMetrics.ClipCardVerticalPaddingDp)
        assertEquals(VyroCutInsets.CompactInsetDp, VyroCutTimelinePanelMetrics.StickerAddLabelVerticalPaddingDp)
    }

    @Test
    fun compactEditorGapsReuseOneCanonicalSpacingToken() {
        assertEquals(6, VyroCutSpacing.CompactGapDp)
        assertEquals(VyroCutSpacing.CompactGapDp, VyroCutEditorChromeMetrics.EmptyPreviewIconGapDp)
        assertEquals(VyroCutSpacing.CompactGapDp, VyroCutClipActionMetrics.ButtonGapDp)
        assertEquals(VyroCutSpacing.CompactGapDp, VyroCutEffectsPanelMetrics.SectionGapDp)
        assertEquals(VyroCutSpacing.CompactGapDp, VyroCutTextPanelMetrics.ChipGapDp)
        assertEquals(VyroCutSpacing.CompactGapDp, VyroCutStickerPanelMetrics.ChipGapDp)
        assertEquals(VyroCutSpacing.CompactGapDp, VyroCutAudioPanelMetrics.LaneChipGapDp)
        assertEquals(VyroCutSpacing.CompactGapDp, VyroCutExportPanelMetrics.PresetChipGapDp)
        assertEquals(VyroCutSpacing.CompactGapDp, VyroCutTimelinePanelMetrics.EmptyStateSectionGapDp)
        assertEquals(VyroCutSpacing.CompactGapDp, VyroCutTimelinePanelMetrics.TrackVerticalGapDp)
    }

    @Test
    fun toolDockPaddingUsesCanonicalCompactDockSpacing() {
        assertEquals(7, VyroCutSpacing.CompactDockPaddingDp)
        assertTrue(VyroCutControlMetrics.MinimumTouchTargetDp >= 48)
        assertTrue(VyroCutControlMetrics.ToolButtonWidthDp >= VyroCutControlMetrics.MinimumTouchTargetDp)
        assertTrue(VyroCutControlMetrics.ToolButtonHeightDp >= VyroCutControlMetrics.MinimumTouchTargetDp)
        assertTrue(VyroCutControlMetrics.ToolIconSizeDp > 0)
        assertTrue(VyroCutControlMetrics.ToolIndicatorWidthDp > 0)
        assertTrue(VyroCutControlMetrics.ToolIndicatorHeightDp > 0)
        assertEquals(
            listOf(
                VyroCutSpacing.CompactDockPaddingDp,
                VyroCutSpacing.CompactDockPaddingDp,
                VyroCutSpacing.CompactDockPaddingDp,
                2,
            ),
            listOf(
                VyroCutControlMetrics.ToolDockHorizontalPaddingDp,
                VyroCutControlMetrics.ToolDockVerticalPaddingDp,
                VyroCutControlMetrics.ToolItemHorizontalPaddingDp,
                VyroCutControlMetrics.ToolIndicatorCornerDp,
            ),
        )
    }
    @Test
    fun editorChromeMetricsPreserveExistingLayoutDimensions() {
        assertEquals(
            listOf(10, 4, 28, 9, 8, 38, 6, 36, 18, 48, 24, 24, 5, 2, 8),
            listOf(
                VyroCutEditorChromeMetrics.HorizontalContentPaddingDp,
                VyroCutEditorChromeMetrics.ProjectNavigationButtonHorizontalPaddingDp,
                VyroCutEditorChromeMetrics.BrandIconSizeDp,
                VyroCutEditorChromeMetrics.BrandTitleStartPaddingDp,
                VyroCutEditorChromeMetrics.PreviewCanvasCornerDp,
                VyroCutEditorChromeMetrics.EmptyPreviewIconSizeDp,
                VyroCutEditorChromeMetrics.EmptyPreviewIconGapDp,
                VyroCutEditorChromeMetrics.CompactIconButtonSizeDp,
                VyroCutEditorChromeMetrics.TransportIconSizeDp,
                VyroCutEditorChromeMetrics.TransportSeekButtonSizeDp,
                VyroCutEditorChromeMetrics.TransportSeekIconSizeDp,
                VyroCutEditorChromeMetrics.PlaybackButtonIconSizeDp,
                VyroCutEditorChromeMetrics.PlaybackSpeedButtonHorizontalPaddingDp,
                VyroCutEditorChromeMetrics.ScrubberSectionGapDp,
                VyroCutEditorChromeMetrics.TimelineActionButtonHorizontalPaddingDp,
            ),
        )
    }

    @Test
    fun clipActionRowMetricsPreserveExistingGeometry() {
        assertEquals(6, VyroCutClipActionMetrics.ButtonGapDp)
        assertEquals(VyroCutShapes.CompactPanelCornerDp, VyroCutClipActionMetrics.ButtonCornerDp)
        assertEquals(10, VyroCutClipActionMetrics.ButtonCornerDp)
        assertEquals(6, VyroCutClipActionMetrics.CompactButtonHorizontalPaddingDp)
        assertEquals(24, VyroCutClipActionMetrics.StandardButtonHorizontalPaddingDp)
        assertEquals(10, VyroCutClipActionMetrics.ButtonVerticalPaddingDp)
        assertEquals(16, VyroCutClipActionMetrics.CompactIconSizeDp)
        assertEquals(24, VyroCutClipActionMetrics.StandardIconSizeDp)
        assertEquals(48, VyroCutControlMetrics.MinimumTouchTargetDp)
    }

    @Test
    fun sharedTypographyTokensRemainPositiveAndOrdered() {
        assertEquals(
            listOf(8, 9, 10, 11, 12, 14, 20, 22, 23),
            listOf(
                VyroCutTypography.BadgeSp,
                VyroCutTypography.ToolLabelSp,
                VyroCutTypography.CaptionSp,
                VyroCutTypography.LabelSp,
                VyroCutTypography.SmallBodySp,
                VyroCutTypography.BodySp,
                VyroCutTypography.SectionTitleSp,
                VyroCutTypography.BrandSp,
                VyroCutTypography.HeroTitleSp,
            ),
        )
    }


    @Test
    fun editorTypographyUsesSharedTokensWithoutChangingRenderedSizes() {
        assertEquals(12, VyroCutTypography.SmallBodySp)
        assertEquals(VyroCutTypography.SmallBodySp, VyroCutHomeMetrics.SearchPlaceholderSp)
        assertEquals(11, VyroCutTypography.LabelSp)
        assertEquals(10, VyroCutTypography.CaptionSp)
        assertEquals(22, VyroCutTypography.BrandSp)
    }

    @Test
    fun projectHomeMetricsPreserveExistingLayoutDimensions() {
        assertEquals(
            listOf(
                14, 50, 12, 18, 42, 27, 13, 9, 7, 176, 18, 14, 13, 34, 10,
                17, 5, 30, 38, 13, 11, 76, 68, 27, 3, 5, 2,
            ),
            listOf(
                VyroCutHomeMetrics.ProjectListItemGapDp,
                VyroCutHomeMetrics.SearchFieldHeightDp,
                VyroCutHomeMetrics.SearchPlaceholderSp,
                VyroCutHomeMetrics.SearchIconSizeDp,
                VyroCutHomeMetrics.ImportButtonSizeDp,
                VyroCutHomeMetrics.ImportIconSizeDp,
                VyroCutHomeMetrics.OfflineBannerHorizontalPaddingDp,
                VyroCutHomeMetrics.OfflineBannerVerticalPaddingDp,
                VyroCutHomeMetrics.OfflineIndicatorSizeDp,
                VyroCutHomeMetrics.HeroCardHeightDp,
                VyroCutHomeMetrics.HeroCardHorizontalPaddingDp,
                VyroCutHomeMetrics.HeroIconCornerDp,
                VyroCutHomeMetrics.HeroIconPaddingDp,
                VyroCutHomeMetrics.HeroIconSizeDp,
                VyroCutHomeMetrics.HeroTitleGapDp,
                VyroCutHomeMetrics.SortIconSizeDp,
                VyroCutHomeMetrics.SortLabelGapDp,
                VyroCutHomeMetrics.EmptyStateVerticalPaddingDp,
                VyroCutHomeMetrics.EmptyStateIconSizeDp,
                VyroCutHomeMetrics.ProjectCardCornerDp,
                VyroCutHomeMetrics.ProjectCardPaddingDp,
                VyroCutHomeMetrics.ProjectThumbnailWidthDp,
                VyroCutHomeMetrics.ProjectThumbnailHeightDp,
                VyroCutHomeMetrics.ProjectThumbnailIconSizeDp,
                VyroCutHomeMetrics.ProjectBadgeCornerDp,
                VyroCutHomeMetrics.ProjectBadgeHorizontalPaddingDp,
                VyroCutHomeMetrics.ProjectBadgeVerticalPaddingDp,
            ),
        )
    }

    @Test
    fun panelTypographyTokensPreserveSharedSemanticRoles() {
        assertEquals(1f, VyroCutTypography.PanelHeaderLetterSpacingSp, 0f)
        assertEquals(0.8f, VyroCutTypography.PanelCategoryLetterSpacingSp, 0f)
        assertEquals(VyroCutTypography.CaptionSp, VyroCutTextPanelMetrics.HeaderFontSizeSp)
        assertEquals(VyroCutTypography.CaptionSp, VyroCutTextPanelMetrics.HelperFontSizeSp)
        assertEquals(VyroCutTypography.ToolLabelSp, VyroCutTextPanelMetrics.CaptionFontSizeSp)
        assertEquals(VyroCutTypography.CaptionSp, VyroCutTextPanelMetrics.ChipLabelFontSizeSp)
    }

    @Test
    fun sevenDpSpacingAliasesReuseCanonicalCompactMediumToken() {
        assertEquals(7, VyroCutSpacing.CompactMediumDp)
        assertEquals(
            VyroCutSpacing.CompactMediumDp,
            VyroCutSpacing.CompactPanelSectionGapDp,
        )
        assertEquals(
            VyroCutSpacing.CompactMediumDp,
            VyroCutSpacing.CompactDockPaddingDp,
        )
        assertEquals(
            VyroCutSpacing.CompactMediumDp,
            VyroCutPanelMetrics.CompactVerticalPaddingDp,
        )
    }

    @Test
    fun panelSectionGapsAndStandardVerticalPaddingReuseSharedSpacingTokens() {
        assertEquals(7, VyroCutSpacing.CompactPanelSectionGapDp)
        assertEquals(
            VyroCutSpacing.CompactPanelSectionGapDp,
            VyroCutTextPanelMetrics.SectionGapDp,
        )
        assertEquals(
            VyroCutSpacing.CompactPanelSectionGapDp,
            VyroCutAudioPanelMetrics.LaneSectionGapDp,
        )

        assertEquals(8, VyroCutPanelMetrics.StandardVerticalPaddingDp)
        assertEquals(
            VyroCutSpacing.SmallDp,
            VyroCutPanelMetrics.StandardVerticalPaddingDp,
        )
        assertEquals(
            VyroCutPanelMetrics.StandardVerticalPaddingDp,
            VyroCutTextPanelMetrics.VerticalPaddingDp,
        )
        assertEquals(
            VyroCutSpacing.SmallDp,
            VyroCutCanvasPanelMetrics.SectionGapDp,
        )
    }

    @Test
    fun compactPanelVerticalPaddingUsesOneCanonicalToken() {
        assertEquals(7, VyroCutPanelMetrics.CompactVerticalPaddingDp)
        assertEquals(
            VyroCutPanelMetrics.CompactVerticalPaddingDp,
            VyroCutVisualPanelMetrics.VerticalPaddingDp,
        )
        assertEquals(
            VyroCutPanelMetrics.CompactVerticalPaddingDp,
            VyroCutCanvasPanelMetrics.VerticalPaddingDp,
        )
        assertEquals(
            VyroCutPanelMetrics.CompactVerticalPaddingDp,
            VyroCutAudioPanelMetrics.ClipVolumePanelVerticalPaddingDp,
        )
    }

    @Test
    fun effectsPanelMetricsPreserveExistingLayoutDimensions() {
        assertEquals(
            listOf(10, 9, 6, 6, VyroCutSpacing.NoneDp),
            listOf(
                VyroCutEffectsPanelMetrics.HorizontalPaddingDp,
                VyroCutEffectsPanelMetrics.VerticalPaddingDp,
                VyroCutEffectsPanelMetrics.SectionGapDp,
                VyroCutEffectsPanelMetrics.ResetButtonHorizontalPaddingDp,
                VyroCutEffectsPanelMetrics.ResetButtonVerticalPaddingDp,
            ),
        )
        assertEquals(VyroCutTypography.PanelHeaderLetterSpacingSp, VyroCutEffectsPanelMetrics.HeaderLetterSpacingSp)
        assertEquals(VyroCutTypography.PanelCategoryLetterSpacingSp, VyroCutEffectsPanelMetrics.CategoryLetterSpacingSp)
        assertEquals(VyroCutSpacing.SmallDp, VyroCutEffectsPanelMetrics.TimedPresetChipGapDp)
        assertEquals(VyroCutTypography.CaptionSp, VyroCutEffectsPanelMetrics.PresetDescriptionFontSizeSp)
        assertEquals(
            VyroCutTypography.CaptionSp.sp,
            VyroCutEffectsPanelMetrics.OriginalActionLabelStyle.fontSize,
        )
        assertEquals(
            VyroCutEffectsPanelMetrics.SelectedEffectActionLabelStyle.fontSize,
            VyroCutEffectsPanelMetrics.OriginalActionLabelStyle.fontSize,
        )
        assertEquals(12, VyroCutShapes.MediumCornerDp)
        assertEquals(8, VyroCutSpacing.SmallDp)
        assertEquals(10, VyroCutTypography.CaptionSp)
        assertEquals(11, VyroCutTypography.LabelSp)
    }

    @Test
    fun filtersAndAdjustPanelMetricsPreserveExistingLayoutDimensions() {
        assertEquals(
            listOf(10, 7, 10, 6, VyroCutSpacing.NoneDp),
            listOf(
                VyroCutVisualPanelMetrics.HorizontalPaddingDp,
                VyroCutVisualPanelMetrics.VerticalPaddingDp,
                VyroCutVisualPanelMetrics.SectionGapDp,
                VyroCutVisualPanelMetrics.ResetButtonHorizontalPaddingDp,
                VyroCutVisualPanelMetrics.ResetButtonVerticalPaddingDp,
            ),
        )
        assertEquals(VyroCutTypography.PanelHeaderLetterSpacingSp, VyroCutVisualPanelMetrics.HeaderLetterSpacingSp)
        assertEquals(VyroCutShapes.MediumCornerDp, 12)
        assertEquals(VyroCutSpacing.SmallDp, 8)
        assertEquals(VyroCutTypography.LabelSp, 11)
        assertEquals(VyroCutTypography.CaptionSp, 10)
    }

    @Test
    fun ratioAndCanvasPanelMetricsPreserveExistingLayoutDimensions() {
        assertEquals(
            listOf(10, 7, 8),
            listOf(
                VyroCutCanvasPanelMetrics.HorizontalPaddingDp,
                VyroCutCanvasPanelMetrics.VerticalPaddingDp,
                VyroCutCanvasPanelMetrics.SectionGapDp,
            ),
        )
        assertEquals(12, VyroCutShapes.MediumCornerDp)
        assertEquals(8, VyroCutSpacing.SmallDp)
        assertEquals(11, VyroCutTypography.LabelSp)
    }

    @Test
    fun textPanelMetricsPreserveExistingLayoutDimensions() {
        assertEquals(
            listOf(10, 8, 7, 6),
            listOf(
                VyroCutTextPanelMetrics.HorizontalPaddingDp,
                VyroCutTextPanelMetrics.VerticalPaddingDp,
                VyroCutTextPanelMetrics.SectionGapDp,
                VyroCutTextPanelMetrics.ChipGapDp,
            ),
        )
        assertEquals(10, VyroCutShapes.CompactPanelCornerDp)
        assertEquals(VyroCutTypography.CaptionSp, VyroCutTextPanelMetrics.HeaderFontSizeSp)
        assertEquals(VyroCutTypography.PanelHeaderLetterSpacingSp, VyroCutTextPanelMetrics.HeaderLetterSpacingSp)
        assertEquals(VyroCutTypography.CaptionSp, VyroCutTextPanelMetrics.HelperFontSizeSp)
        assertEquals(VyroCutTypography.ToolLabelSp, VyroCutTextPanelMetrics.CaptionFontSizeSp)
        assertEquals(VyroCutTypography.CaptionSp, VyroCutTextPanelMetrics.ChipLabelFontSizeSp)
        assertEquals(8, VyroCutSpacing.SmallDp)
    }

    @Test
    fun stickerPanelMetricsPreserveExistingLayoutDimensions() {
        assertEquals(
            listOf(10, 9, 6, 6, 3, 6, 18, 24),
            listOf(
                VyroCutStickerPanelMetrics.HorizontalPaddingDp,
                VyroCutStickerPanelMetrics.VerticalPaddingDp,
                VyroCutStickerPanelMetrics.ChipGapDp,
                VyroCutStickerPanelMetrics.LayerVerticalPaddingDp,
                VyroCutStickerPanelMetrics.LayerItemGapDp,
                VyroCutStickerPanelMetrics.RemoveButtonHorizontalPaddingDp,
                VyroCutStickerPanelMetrics.AssetIconSizeDp,
                VyroCutStickerPanelMetrics.LayerAssetIconSizeDp,
            ),
        )
        assertEquals(19, VyroCutStickerPanelMetrics.SymbolChipFontSizeSp)
        assertEquals(20, VyroCutStickerPanelMetrics.LayerSymbolFontSizeSp)
        assertEquals(10, VyroCutShapes.CompactPanelCornerDp)
        assertEquals(8, VyroCutShapes.SmallCornerDp)
        assertEquals(8, VyroCutSpacing.SmallDp)
        assertEquals(11, VyroCutTypography.LabelSp)
        assertEquals(10, VyroCutTypography.CaptionSp)
        assertEquals(9, VyroCutTypography.ToolLabelSp)
    }

    @Test
    fun audioPanelMetricsPreserveExistingLayoutDimensions() {
        assertEquals(
            listOf(10, 7, 6, 6, 32, 17, 7, 5, 6, 4),
            listOf(
                VyroCutAudioPanelMetrics.PanelHorizontalPaddingDp,
                VyroCutAudioPanelMetrics.LaneSectionGapDp,
                VyroCutAudioPanelMetrics.LaneChipGapDp,
                VyroCutAudioPanelMetrics.ClipCardVerticalPaddingDp,
                VyroCutAudioPanelMetrics.DeleteButtonSizeDp,
                VyroCutAudioPanelMetrics.DeleteIconSizeDp,
                VyroCutAudioPanelMetrics.ClipVolumePanelVerticalPaddingDp,
                VyroCutAudioPanelMetrics.ClipVolumeSectionGapDp,
                VyroCutAudioPanelMetrics.MuteButtonHorizontalPaddingDp,
                VyroCutAudioPanelMetrics.ActionButtonHorizontalPaddingDp,
            ),
        )
        assertEquals(6, VyroCutAudioPanelMetrics.ClipCardCornerDp)
        assertEquals(VyroCutTypography.PanelHeaderLetterSpacingSp, VyroCutAudioPanelMetrics.HeaderLetterSpacingSp)
        assertEquals(10, VyroCutShapes.CompactPanelCornerDp)
        assertEquals(8, VyroCutSpacing.SmallDp)
        assertEquals(8, VyroCutTypography.BadgeSp)
        assertEquals(9, VyroCutTypography.ToolLabelSp)
        assertEquals(10, VyroCutTypography.CaptionSp)
        assertEquals(11, VyroCutTypography.LabelSp)
    }

    @Test
    fun eightDpLayoutGapsReuseCanonicalSmallSpacing() {
        assertEquals(8, VyroCutSpacing.SmallDp)
        assertEquals(VyroCutSpacing.SmallDp, VyroCutExportPanelMetrics.SettingsRowGapDp)
        assertEquals(VyroCutSpacing.SmallDp, VyroCutExportPanelMetrics.ProgressCardSectionGapDp)
        assertEquals(VyroCutSpacing.SmallDp, VyroCutExportPanelMetrics.ProgressPhaseGapDp)
        assertEquals(VyroCutSpacing.SmallDp, VyroCutTimelineRulerMetrics.MinimumTickSpacingDp)
        assertEquals(VyroCutSpacing.SmallDp.toFloat(), VyroCutTimelineRulerMetrics.LabelGapDp, 0f)
        assertEquals(VyroCutSpacing.SmallDp, VyroCutTimelineVisualMetrics.TrackHeaderDetailGapDp)
    }

    @Test
    fun tenDpSpacingReusesCanonicalMediumSmallToken() {
        assertEquals(10, VyroCutSpacing.MediumSmallDp)
        assertEquals(VyroCutSpacing.MediumSmallDp, VyroCutInsets.StandardHorizontalDp)
        assertEquals(VyroCutSpacing.MediumSmallDp, VyroCutClipActionMetrics.ButtonVerticalPaddingDp)
        assertEquals(VyroCutSpacing.MediumSmallDp, VyroCutHomeMetrics.HeroTitleGapDp)
        assertEquals(VyroCutSpacing.MediumSmallDp, VyroCutVisualPanelMetrics.SectionGapDp)
    }

    @Test
    fun exportPanelMetricsPreserveExistingLayoutDimensions() {
        assertEquals(
            listOf(8, 2, 6, 8, 4, 10, 12),
            listOf(
                VyroCutExportPanelMetrics.SettingsRowGapDp,
                VyroCutExportPanelMetrics.SizeSummaryGapDp,
                VyroCutExportPanelMetrics.PresetChipGapDp,
                VyroCutExportPanelMetrics.ProgressCardSectionGapDp,
                VyroCutExportPanelMetrics.CompletionCardSectionGapDp,
                VyroCutExportPanelMetrics.CardCornerDp,
                VyroCutExportPanelMetrics.CardPaddingDp,
            ),
        )
    }


    @Test
    fun semanticTextColorsMeetNormalTextContrastAcrossStudioSurfaces() {
        val surfaces = listOf(
            VyroCutPalette.Background,
            VyroCutPalette.Surface,
            VyroCutPalette.SurfaceElevated,
            VyroCutPalette.SurfaceToolbar,
            VyroCutPalette.SurfaceSelected,
            VyroCutPalette.SurfaceSelectedTimeline,
            VyroCutPalette.SurfaceTimeline,
            VyroCutPalette.SurfaceClip,
            VyroCutPalette.SurfaceBadge,
            VyroCutPalette.SurfaceTrack,
        )

        surfaces.forEach { surface ->
            assertTrue(
                "Muted text contrast on $surface must meet 4.5:1",
                contrastRatio(VyroCutPalette.TextMuted, surface) >= 4.5,
            )
            assertTrue(
                "Primary text contrast on $surface must meet 4.5:1",
                contrastRatio(VyroCutPalette.TextPrimary, surface) >= 4.5,
            )
            assertTrue(
                "Danger text contrast on $surface must meet 4.5:1",
                contrastRatio(VyroCutPalette.Danger, surface) >= 4.5,
            )
        }
    }

    @Test
    fun subtleWaveformColorKeepsNonTextContrastOnUnselectedAudioClipSurface() {
        assertTrue(
            contrastRatio(VyroCutPalette.TextSubtle, VyroCutPalette.SurfaceClip) >= 3.0,
        )
    }

    @Test
    fun timelineRulerMinorTickKeepsNonTextContrastAfterAlphaCompositing() {
        val minorTick = VyroCutPalette.TimelineRulerMinorTick.compositeOver(
            VyroCutPalette.SurfaceTimeline,
        )
        assertTrue(
            "Timeline minor tick must meet 3:1 non-text contrast against the track",
            contrastRatio(minorTick, VyroCutPalette.SurfaceTimeline) >= 3.0,
        )
    }

    private fun contrastRatio(first: Color, second: Color): Double {
        val firstLuminance = relativeLuminance(first)
        val secondLuminance = relativeLuminance(second)
        val lighter = maxOf(firstLuminance, secondLuminance)
        val darker = minOf(firstLuminance, secondLuminance)
        return (lighter + 0.05) / (darker + 0.05)
    }

    private fun relativeLuminance(color: Color): Double {
        fun linear(channel: Float): Double {
            val value = channel.toDouble()
            return if (value <= 0.04045) value / 12.92
            else Math.pow((value + 0.055) / 1.055, 2.4)
        }
        return 0.2126 * linear(color.red) +
            0.7152 * linear(color.green) +
            0.0722 * linear(color.blue)
    }

    @Test
    fun mediaOverlayRendererColorsPreserveExistingArgbValues() {
        assertEquals(0x99000000.toInt(), VyroCutPalette.MediaOverlayTextShadow.toArgb())
        assertEquals(0xB8000000.toInt(), VyroCutPalette.MediaOverlayCaptionBackground.toArgb())
        assertEquals(0xAA000000.toInt(), VyroCutPalette.StickerFallbackTextShadow.toArgb())
    }

    @Test
    fun audioLaneHeaderLabelsMeetNormalTextContrastOnActiveAndInactiveSurfaces() {
        val labelColor = VyroCutPalette.TimelineLaneHeaderLabelText
        assertEquals(VyroCutPalette.TextMuted, labelColor)

        listOf(
            VyroCutPalette.MusicTrack,
            VyroCutPalette.SfxTrack,
            VyroCutPalette.VoiceoverTrack,
        ).forEach { laneAccent ->
            val selectedSurface = laneAccent.copy(
                alpha = VyroCutTimelineVisualMetrics.SelectedAudioLaneHeaderTintAlpha,
            ).compositeOver(VyroCutPalette.SurfaceTimeline)

            assertTrue(
                "Inactive lane header text must meet 4.5:1 contrast",
                contrastRatio(labelColor, VyroCutPalette.SurfaceTimeline) >= 4.5,
            )
            assertTrue(
                "Selected lane header text must meet 4.5:1 contrast over $selectedSurface",
                contrastRatio(labelColor, selectedSurface) >= 4.5,
            )
        }
    }

    @Test
    fun selectedAudioWaveformForegroundContrastsWithEveryAudioLane() {
        assertEquals(VyroCutPalette.AccentSoft, VyroCutPalette.WaveformSelectedForeground)
        listOf(
            VyroCutPalette.MusicTrack,
            VyroCutPalette.SfxTrack,
            VyroCutPalette.VoiceoverTrack,
        ).forEach { laneSurface ->
            assertTrue(
                "Selected waveform must remain distinguishable from $laneSurface",
                contrastRatio(VyroCutPalette.WaveformSelectedForeground, laneSurface) >= 4.5,
            )
        }
    }

    @Test
    fun audioToolWaveformColorsUseSemanticTokensAndPreserveCardContrast() {
        assertEquals(VyroCutPalette.TextSubtle, VyroCutPalette.AudioPanelWaveformForeground)
        assertEquals(VyroCutPalette.Accent, VyroCutPalette.AudioPanelWaveformSelectedForeground)
        assertEquals(
            VyroCutPalette.AudioPanelWaveformForeground,
            audioPanelWaveformForegroundColor(isSelected = false),
        )
        assertEquals(
            VyroCutPalette.AudioPanelWaveformSelectedForeground,
            audioPanelWaveformForegroundColor(isSelected = true),
        )
        assertTrue(
            "Unselected Audio tool waveform must remain distinguishable from its card",
            contrastRatio(VyroCutPalette.AudioPanelWaveformForeground, VyroCutPalette.SurfaceClip) >= 3.0,
        )
        assertTrue(
            "Selected Audio tool waveform must remain distinguishable from its card",
            contrastRatio(VyroCutPalette.AudioPanelWaveformSelectedForeground, VyroCutPalette.SurfaceSelected) >= 3.0,
        )
    }

    @Test
    fun waveformRendererTokensPreserveExistingAppearance() {
        assertEquals(
            listOf(24f, 0.28f, 1f, 0.58f, 1f, 3f, 1f),
            listOf(
                VyroCutWaveformMetrics.StripDefaultHeightDp,
                VyroCutWaveformMetrics.StripBaselineAlpha,
                VyroCutWaveformMetrics.StripBaselineStrokeWidthDp,
                VyroCutWaveformMetrics.StripStrokeWidthRatio,
                VyroCutWaveformMetrics.StripMinimumStrokeWidthDp,
                VyroCutWaveformMetrics.StripMaximumStrokeWidthDp,
                VyroCutWaveformMetrics.StripMinimumBarHalfHeightDp,
            ),
        )
        assertEquals(
            listOf(0.45f, 1f, 1.5f, 1f, 2f, 0.06f, 0.45f, 0.55f),
            listOf(
                VyroCutWaveformMetrics.ClipBaselineAlpha,
                VyroCutWaveformMetrics.ClipBaselineStrokeWidthDp,
                VyroCutWaveformMetrics.ClipBarGapDp,
                VyroCutWaveformMetrics.ClipBarMinimumWidthDp,
                VyroCutWaveformMetrics.ClipBarMinimumHeightDp,
                VyroCutWaveformMetrics.ClipAmplitudeFloor,
                VyroCutWaveformMetrics.ClipBarBaseAlpha,
                VyroCutWaveformMetrics.ClipBarPeakAlpha,
            ),
        )
        assertEquals(1f, VyroCutWaveformMetrics.ClipBarBaseAlpha + VyroCutWaveformMetrics.ClipBarPeakAlpha, 0f)
    }

    @Test
    fun waveformMinimumBucketWidthPreservesAVisibleGapBetweenCompactBars() {
        assertEquals(1.75f, VyroCutWaveformMetrics.StripMinimumBucketWidthDp, 0f)
        assertTrue(
            VyroCutWaveformMetrics.StripMinimumBucketWidthDp >
                VyroCutWaveformMetrics.StripMinimumStrokeWidthDp /
                VyroCutWaveformMetrics.StripStrokeWidthRatio,
        )
    }

    @Test
    fun timelinePanelMetricsPreserveExistingLayoutDimensions() {
        assertEquals(
            listOf(6, 18, 6, 3, 4, 2, 6, 6, 6, 4, 5),
            listOf(
                VyroCutTimelinePanelMetrics.EmptyStateSectionGapDp,
                VyroCutTimelinePanelMetrics.EmptyStateVerticalPaddingDp,
                VyroCutTimelinePanelMetrics.TrackVerticalGapDp,
                VyroCutTimelinePanelMetrics.VideoClipContentPaddingDp,
                VyroCutTimelinePanelMetrics.ClipMetaBadgeHorizontalPaddingDp,
                VyroCutTimelinePanelMetrics.ClipMetaBadgeVerticalPaddingDp,
                VyroCutTimelinePanelMetrics.TextOverlaySegmentHorizontalPaddingDp,
                VyroCutTimelinePanelMetrics.StickerAddLabelHorizontalPaddingDp,
                VyroCutTimelinePanelMetrics.StickerAddLabelVerticalPaddingDp,
                VyroCutTimelinePanelMetrics.StickerSegmentHorizontalPaddingDp,
                VyroCutTimelinePanelMetrics.AudioSegmentHorizontalPaddingDp,
            ),
        )
    }


    @Test
    fun timelineVisualTokensPreserveTheCurrentEditorGeometry() {
        assertEquals(
            listOf(28, 72, 42, 30, 30, 32, 22, 36, 14),
            listOf(
                VyroCutTimelineVisualMetrics.RulerHeightDp,
                VyroCutTimelineVisualMetrics.VideoTrackHeightDp,
                VyroCutTimelineVisualMetrics.VideoThumbnailHeightDp,
                VyroCutTimelineVisualMetrics.TextRowHeightDp,
                VyroCutTimelineVisualMetrics.StickerRowHeightDp,
                VyroCutTimelineVisualMetrics.SourceTrackHeightDp,
                VyroCutTimelineVisualMetrics.SourceWaveformHeightDp,
                VyroCutTimelineVisualMetrics.AudioLaneHeightDp,
                VyroCutTimelineVisualMetrics.AudioWaveformHeightDp,
            ),
        )
        assertEquals(
            listOf(6, 4, 5, 3, 2, 1, 5, 4, 8, 320),
            listOf(
                VyroCutTimelineVisualMetrics.TrackHeaderBadgeHorizontalPaddingDp,
                VyroCutTimelineVisualMetrics.TrackSegmentCornerRadiusDp,
                VyroCutTimelineVisualMetrics.VideoClipCornerRadiusDp,
                VyroCutTimelineVisualMetrics.PlayheadCapOuterCornerRadiusDp,
                VyroCutTimelineVisualMetrics.PlayheadCapInnerCornerRadiusDp,
                VyroCutTimelineVisualMetrics.RulerTickCornerRadiusDp,
                VyroCutTimelineVisualMetrics.TrackHeaderDotSizeDp,
                VyroCutTimelineVisualMetrics.TrackHeaderDotGapDp,
                VyroCutTimelineVisualMetrics.TrackHeaderDetailGapDp,
                VyroCutTimelineVisualMetrics.TrackHeaderTrailingDetailMinWidthDp,
            ),
        )
        assertEquals(
            listOf(2, 4, 14, 9, 2, 2, 1, 10, 5, 3, 1, 11, 3, 2, 8),
            listOf(
                VyroCutTimelineVisualMetrics.PlayheadLineWidthDp,
                VyroCutTimelineVisualMetrics.PlayheadOutlineWidthDp,
                VyroCutTimelineVisualMetrics.PlayheadCapWidthDp,
                VyroCutTimelineVisualMetrics.PlayheadCapHeightDp,
                VyroCutTimelineVisualMetrics.SelectedClipBorderWidthDp,
                VyroCutTimelineVisualMetrics.RulerMajorTickWidthDp,
                VyroCutTimelineVisualMetrics.RulerMinorTickWidthDp,
                VyroCutTimelineVisualMetrics.RulerMajorTickHeightDp,
                VyroCutTimelineVisualMetrics.RulerMinorTickHeightDp,
                VyroCutTimelineVisualMetrics.RulerLabelHorizontalPaddingDp,
                VyroCutTimelineVisualMetrics.RulerLabelVerticalPaddingDp,
                VyroCutTimelineVisualMetrics.RulerLabelVerticalOffsetDp,
                VyroCutTimelineVisualMetrics.RulerLabelCornerRadiusDp,
                VyroCutTimelineVisualMetrics.RulerLabelInterLabelGapDp,
                VyroCutTimelineVisualMetrics.RulerMinimumTickSpacingDp,
            ),
        )
        assertEquals(VyroCutTypography.LabelSp, VyroCutTimelineVisualMetrics.TrackLabelFontSp)
        assertEquals(VyroCutTypography.CaptionSp, VyroCutTimelineVisualMetrics.TrackDetailFontSp)
        assertEquals(VyroCutTypography.CaptionSp, VyroCutTimelineVisualMetrics.RulerLabelFontSp)
        assertEquals(VyroCutTypography.LabelSp, VyroCutTimelineVisualMetrics.ClipLabelFontSp)
        assertEquals(VyroCutTypography.CaptionSp, VyroCutTimelineVisualMetrics.ClipMetaFontSp)
        assertEquals(VyroCutTypography.TimelineStickerSymbolSp, VyroCutTimelineVisualMetrics.StickerSymbolFontSp)
        assertEquals(0.62f, VyroCutTimelineVisualMetrics.RulerLabelGlyphWidthFactor, 0f)
        assertEquals(8f, VyroCutTimelineVisualMetrics.RulerLabelGapDp, 0f)
        assertEquals(32, VyroCutTimelineVisualMetrics.MaximumRulerLabelCharacters)
        assertEquals(
            VyroCutTimelineVisualMetrics.TrackSegmentCornerRadiusDp,
            VyroCutTimelineVisualMetrics.TrackHeaderCornerRadiusDp,
        )
        assertTrue(VyroCutTimelineVisualMetrics.TimedEffectTrackHeightDp >= VyroCutControlMetrics.MinimumTouchTargetDp)
        assertTrue(VyroCutTimelineVisualMetrics.TimedEffectTrimHandleHitWidthDp >= VyroCutControlMetrics.MinimumTouchTargetDp)
    }


    @Test
    fun timedEffectTrimHandleGeometryUsesCentralDesignTokens() {
        assertEquals(6, VyroCutTimelineVisualMetrics.TimedEffectTrimHandleWidthDp)
        assertEquals(0.82f, VyroCutTimelineVisualMetrics.TimedEffectTrimHandleHeightFraction, 0f)
        assertEquals(2, VyroCutTimelineVisualMetrics.TimedEffectTrimHandleCornerRadiusDp)
        assertEquals(1, VyroCutTimelineVisualMetrics.TrimHandleOutlineWidthDp)
        assertEquals(
            VyroCutTimelineVisualMetrics.TrimHandleHitWidthDp,
            VyroCutTimelineVisualMetrics.TimedEffectTrimHandleHitWidthDp,
        )
        assertTrue(VyroCutTimelineVisualMetrics.TimedEffectTrimHandleWidthDp > 0)
        assertTrue(VyroCutTimelineVisualMetrics.TimedEffectTrimHandleHeightFraction in 0f..1f)
        assertTrue(VyroCutTimelineVisualMetrics.TimedEffectTrimHandleCornerRadiusDp >= 0)
    }

    @Test
    fun responsiveEditorLayoutTokensPreserveCurrentWindowAndAccessibilityBreakpoints() {
        assertEquals(
            listOf(112, 88, 100, 112, 144, 168),
            listOf(
                VyroCutEditorLayoutMetrics.MinPreviewHeightDp,
                VyroCutEditorLayoutMetrics.MinCompactPreviewHeightDp,
                VyroCutEditorLayoutMetrics.MinTightPreviewHeightDp,
                VyroCutEditorLayoutMetrics.MaxCompactPreviewHeightDp,
                VyroCutEditorLayoutMetrics.MaxTightPreviewHeightDp,
                VyroCutEditorLayoutMetrics.MaxPreviewHeightDp,
            ),
        )
        assertEquals(
            listOf(520, 600, 440, 64, 680, 336, 48, 560, 439),
            listOf(
                VyroCutEditorLayoutMetrics.TightWindowHeightDp,
                VyroCutEditorLayoutMetrics.CompactWindowHeightDp,
                VyroCutEditorLayoutMetrics.CompactWindowWidthDp,
                VyroCutEditorLayoutMetrics.RelinkActionExtraWidthDp,
                VyroCutEditorLayoutMetrics.ClipActionStandardLabelMinWidthDp,
                VyroCutEditorLayoutMetrics.ClipActionControlsMinimumContentWidthDp,
                VyroCutEditorLayoutMetrics.ClipActionControlsFontScaleWidthGrowthDp,
                VyroCutEditorLayoutMetrics.LayoutFallbackWindowHeightDp,
                VyroCutEditorLayoutMetrics.LayoutFallbackWindowWidthDp,
            ),
        )
        assertEquals(1, VyroCutEditorLayoutMetrics.PreviewInlineSubtitleMaxLines)
        assertEquals(2, VyroCutEditorLayoutMetrics.PreviewStackedSubtitleMaxLines)
        assertEquals(1.15f, VyroCutEditorLayoutMetrics.LargeFontScaleThreshold, 0f)
        assertEquals(0.30f, VyroCutEditorLayoutMetrics.PreviewReductionPerFontScale, 0f)
        assertEquals(0.12f, VyroCutEditorLayoutMetrics.MaxFontScalePreviewReduction, 0f)
        assertEquals(
            listOf(3, 2, 4, 6),
            listOf(
                VyroCutEditorLayoutMetrics.TightSectionSpacingDp,
                VyroCutEditorLayoutMetrics.TightContentPaddingVerticalDp,
                VyroCutEditorLayoutMetrics.CompactSectionSpacingDp,
                VyroCutEditorLayoutMetrics.DefaultSectionSpacingDp,
            ),
        )
    }

    @Test
    fun editorWorkspaceViewportTokensPreserveCurrentFixedChromeAllocation() {
        assertEquals(
            listOf(0.14f, 0.20f, 0.20f, 0.04f),
            listOf(
                VyroCutEditorWorkspaceMetrics.ExpandedToolTimelineViewportFraction,
                VyroCutEditorWorkspaceMetrics.DefaultTimelineViewportFraction,
                VyroCutEditorWorkspaceMetrics.ToolPanelViewportFraction,
                VyroCutEditorWorkspaceMetrics.ExpandedToolPreviewReductionFraction,
            ),
        )
        assertEquals(
            listOf(88, 112, 144, 240, 96, 176, 12),
            listOf(
                VyroCutEditorWorkspaceMetrics.ExpandedToolTimelineViewportMinHeightDp,
                VyroCutEditorWorkspaceMetrics.DefaultTimelineViewportMinHeightDp,
                VyroCutEditorWorkspaceMetrics.ExpandedToolTimelineViewportMaxHeightDp,
                VyroCutEditorWorkspaceMetrics.DefaultTimelineViewportMaxHeightDp,
                VyroCutEditorWorkspaceMetrics.ToolPanelViewportMinHeightDp,
                VyroCutEditorWorkspaceMetrics.ToolPanelViewportMaxHeightDp,
                VyroCutEditorWorkspaceMetrics.ExpandedToolPreviewReductionMinDp,
            ),
        )
        assertEquals(
            listOf(520, 48),
            listOf(
                VyroCutEditorWorkspaceMetrics.ViewportMinimumScaleReferenceHeightDp,
                VyroCutEditorWorkspaceMetrics.ViewportAbsoluteMinimumHeightDp,
            ),
        )
        assertTrue(
            VyroCutEditorWorkspaceMetrics.ExpandedToolTimelineViewportMinHeightDp <=
                VyroCutEditorWorkspaceMetrics.ExpandedToolTimelineViewportMaxHeightDp,
        )
        assertTrue(
            VyroCutEditorWorkspaceMetrics.DefaultTimelineViewportMinHeightDp <=
                VyroCutEditorWorkspaceMetrics.DefaultTimelineViewportMaxHeightDp,
        )
        assertTrue(
            VyroCutEditorWorkspaceMetrics.ToolPanelViewportMinHeightDp <=
                VyroCutEditorWorkspaceMetrics.ToolPanelViewportMaxHeightDp,
        )
    }

    @Test
    fun editorSpacingAndThumbnailCornerTokensPreserveExistingDimensions() {
        assertEquals(8, VyroCutSpacing.SmallDp)
        assertEquals(6, VyroCutEditorChromeMetrics.RelinkButtonHorizontalPaddingDp)
        assertEquals(6, VyroCutTimelineVisualMetrics.VideoThumbnailCornerRadiusDp)
    }

    @Test
    fun smallActionAndCircularIndicatorStylesUseSharedTokens() {
        assertEquals(16, VyroCutEffectsPanelMetrics.AddActionIconSizeDp)
        assertEquals(50, VyroCutShapes.CircularIndicatorCornerDp)
    }


    @Test
    fun noSpacingTokenPreservesExplicitZeroDpPadding() {
        assertEquals(0, VyroCutSpacing.NoneDp)
    }

    
    @Test
    fun panelMetricsReuseTheSharedHorizontalInsetAndCompactCardCorner() {
        assertEquals(10, VyroCutInsets.StandardHorizontalDp)
        assertEquals(VyroCutInsets.StandardHorizontalDp, VyroCutPanelMetrics.StandardHorizontalPaddingDp)
        assertEquals(VyroCutInsets.StandardHorizontalDp, VyroCutEditorChromeMetrics.HorizontalContentPaddingDp)
        assertEquals(VyroCutPanelMetrics.StandardHorizontalPaddingDp, VyroCutEffectsPanelMetrics.HorizontalPaddingDp)
        assertEquals(VyroCutPanelMetrics.StandardHorizontalPaddingDp, VyroCutVisualPanelMetrics.HorizontalPaddingDp)
        assertEquals(VyroCutPanelMetrics.StandardHorizontalPaddingDp, VyroCutCanvasPanelMetrics.HorizontalPaddingDp)
        assertEquals(VyroCutPanelMetrics.StandardHorizontalPaddingDp, VyroCutTextPanelMetrics.HorizontalPaddingDp)
        assertEquals(VyroCutPanelMetrics.StandardHorizontalPaddingDp, VyroCutStickerPanelMetrics.HorizontalPaddingDp)
        assertEquals(VyroCutPanelMetrics.StandardHorizontalPaddingDp, VyroCutAudioPanelMetrics.PanelHorizontalPaddingDp)
        assertEquals(9, VyroCutPanelMetrics.ComfortableVerticalPaddingDp)
        assertEquals(VyroCutPanelMetrics.ComfortableVerticalPaddingDp, VyroCutEffectsPanelMetrics.VerticalPaddingDp)
        assertEquals(VyroCutPanelMetrics.ComfortableVerticalPaddingDp, VyroCutStickerPanelMetrics.VerticalPaddingDp)
        assertEquals(VyroCutShapes.CompactPanelCornerDp, VyroCutExportPanelMetrics.CardCornerDp)
    }

    @Test
    fun timelineRulerTokensAreCentralizedWithoutChangingExistingDimensions() {
        assertEquals(
            listOf(28, 1, 10, 5, 2, 1, 3, 1, 11, 3, 2, 8, 32),
            listOf(
                VyroCutTimelineRulerMetrics.HeightDp,
                VyroCutTimelineRulerMetrics.TickCornerRadiusDp,
                VyroCutTimelineRulerMetrics.MajorTickHeightDp,
                VyroCutTimelineRulerMetrics.MinorTickHeightDp,
                VyroCutTimelineRulerMetrics.MajorTickWidthDp,
                VyroCutTimelineRulerMetrics.MinorTickWidthDp,
                VyroCutTimelineRulerMetrics.LabelHorizontalPaddingDp,
                VyroCutTimelineRulerMetrics.LabelVerticalPaddingDp,
                VyroCutTimelineRulerMetrics.LabelVerticalOffsetDp,
                VyroCutTimelineRulerMetrics.LabelCornerRadiusDp,
                VyroCutTimelineRulerMetrics.LabelInterLabelGapDp,
                VyroCutTimelineRulerMetrics.MinimumTickSpacingDp,
                VyroCutTimelineRulerMetrics.MaximumLabelCharacters,
            ),
        )
        assertEquals(VyroCutTypography.CaptionSp, VyroCutTimelineRulerMetrics.LabelFontSp)
        assertEquals(0.62f, VyroCutTimelineRulerMetrics.LabelGlyphWidthFactor, 0f)
        assertEquals(8f, VyroCutTimelineRulerMetrics.LabelGapDp, 0f)

        // Existing call sites keep their compatibility values while the new
        // ruler-specific object becomes the single styling source of truth.
        assertEquals(VyroCutTimelineRulerMetrics.HeightDp, VyroCutTimelineVisualMetrics.RulerHeightDp)
        assertEquals(VyroCutTimelineRulerMetrics.TickCornerRadiusDp, VyroCutTimelineVisualMetrics.RulerTickCornerRadiusDp)
        assertEquals(VyroCutTimelineRulerMetrics.LabelFontSp, VyroCutTimelineVisualMetrics.RulerLabelFontSp)
        assertEquals(VyroCutTimelineRulerMetrics.MajorTickWidthDp, VyroCutTimelineVisualMetrics.RulerMajorTickWidthDp)
        assertEquals(VyroCutTimelineRulerMetrics.MinorTickWidthDp, VyroCutTimelineVisualMetrics.RulerMinorTickWidthDp)
        assertEquals(VyroCutTimelineRulerMetrics.LabelHorizontalPaddingDp, VyroCutTimelineVisualMetrics.RulerLabelHorizontalPaddingDp)
        assertEquals(VyroCutTimelineRulerMetrics.LabelVerticalPaddingDp, VyroCutTimelineVisualMetrics.RulerLabelVerticalPaddingDp)
        assertEquals(VyroCutTimelineRulerMetrics.LabelVerticalOffsetDp, VyroCutTimelineVisualMetrics.RulerLabelVerticalOffsetDp)
        assertEquals(VyroCutTimelineRulerMetrics.LabelCornerRadiusDp, VyroCutTimelineVisualMetrics.RulerLabelCornerRadiusDp)
        assertEquals(VyroCutTimelineRulerMetrics.MinimumTickSpacingDp, TIMELINE_RULER_MIN_TICK_SPACING_DP)
        assertEquals(VyroCutTimelineRulerMetrics.HeightDp, TIMELINE_RULER_HEIGHT_DP)
        assertEquals(VyroCutTimelineRulerMetrics.TickCornerRadiusDp, TIMELINE_RULER_TICK_CORNER_RADIUS_DP)
        assertEquals(VyroCutTimelineRulerMetrics.LabelFontSp, TIMELINE_RULER_LABEL_FONT_SP)
        assertEquals(VyroCutTimelineRulerMetrics.MajorTickWidthDp, TIMELINE_RULER_MAJOR_TICK_WIDTH_DP)
        assertEquals(VyroCutTimelineRulerMetrics.MinorTickWidthDp, TIMELINE_RULER_MINOR_TICK_WIDTH_DP)
        assertEquals(VyroCutTimelineRulerMetrics.MajorTickHeightDp, TIMELINE_RULER_MAJOR_TICK_HEIGHT_DP)
        assertEquals(VyroCutTimelineRulerMetrics.MinorTickHeightDp, TIMELINE_RULER_MINOR_TICK_HEIGHT_DP)
        assertEquals(VyroCutTimelineRulerMetrics.LabelHorizontalPaddingDp, TIMELINE_RULER_LABEL_HORIZONTAL_PADDING_DP)
        assertEquals(VyroCutTimelineRulerMetrics.LabelVerticalPaddingDp, TIMELINE_RULER_LABEL_VERTICAL_PADDING_DP)
        assertEquals(VyroCutTimelineRulerMetrics.LabelVerticalOffsetDp, TIMELINE_RULER_LABEL_VERTICAL_OFFSET_DP)
        assertEquals(VyroCutTimelineRulerMetrics.LabelCornerRadiusDp, TIMELINE_RULER_LABEL_CORNER_RADIUS_DP)
        assertEquals(VyroCutTimelineRulerMetrics.LabelInterLabelGapDp, TIMELINE_RULER_LABEL_INTER_LABEL_GAP_DP)
    }


    @Test
    fun panelHeaderTypographyUsesCanonicalTokens() {
        assertEquals(11, VyroCutPanelHeaderMetrics.StandardFontSizeSp)
        assertEquals(10, VyroCutPanelHeaderMetrics.CompactFontSizeSp)
        assertEquals(1f, VyroCutPanelHeaderMetrics.LetterSpacingSp, 0f)
        assertEquals(FontWeight.Bold, VyroCutPanelHeaderMetrics.Weight)
        assertEquals(VyroCutTypography.StrongWeight, VyroCutPanelHeaderMetrics.Weight)
        assertEquals(11.sp, VyroCutPanelHeaderMetrics.StandardStyle.fontSize)
        assertEquals(FontWeight.Bold, VyroCutPanelHeaderMetrics.StandardStyle.fontWeight)
        assertEquals(1.sp, VyroCutPanelHeaderMetrics.StandardStyle.letterSpacing)
        assertEquals(10.sp, VyroCutPanelHeaderMetrics.CompactStyle.fontSize)
        assertEquals(FontWeight.Bold, VyroCutPanelHeaderMetrics.CompactStyle.fontWeight)
        assertEquals(1.sp, VyroCutPanelHeaderMetrics.CompactStyle.letterSpacing)
        assertEquals(
            VyroCutTypography.LabelSp,
            VyroCutPanelHeaderMetrics.StandardFontSizeSp,
        )
        assertEquals(
            VyroCutTypography.CaptionSp,
            VyroCutPanelHeaderMetrics.CompactFontSizeSp,
        )
        assertEquals(
            VyroCutPanelHeaderMetrics.LetterSpacingSp,
            VyroCutTypography.PanelHeaderLetterSpacingSp,
            0f,
        )
        assertEquals(
            VyroCutPanelHeaderMetrics.StandardFontSizeSp,
            VyroCutEffectsPanelMetrics.HeaderFontSizeSp,
        )
        assertEquals(
            VyroCutPanelHeaderMetrics.StandardFontSizeSp,
            VyroCutVisualPanelMetrics.HeaderFontSizeSp,
        )
        assertEquals(
            VyroCutPanelHeaderMetrics.CompactFontSizeSp,
            VyroCutTextPanelMetrics.HeaderFontSizeSp,
        )
        assertEquals(
            VyroCutPanelHeaderMetrics.CompactFontSizeSp,
            VyroCutAudioPanelMetrics.HeaderFontSizeSp,
        )
        assertEquals(
            VyroCutPanelHeaderMetrics.LetterSpacingSp,
            VyroCutEffectsPanelMetrics.HeaderLetterSpacingSp,
            0f,
        )
        assertEquals(
            VyroCutPanelHeaderMetrics.LetterSpacingSp,
            VyroCutVisualPanelMetrics.HeaderLetterSpacingSp,
            0f,
        )
        assertEquals(
            VyroCutPanelHeaderMetrics.LetterSpacingSp,
            VyroCutTextPanelMetrics.HeaderLetterSpacingSp,
            0f,
        )
        assertEquals(
            VyroCutPanelHeaderMetrics.LetterSpacingSp,
            VyroCutAudioPanelMetrics.HeaderLetterSpacingSp,
            0f,
        )
    }

    @Test
    fun editorAndTimelineZoomButtonsReuseCanonicalExtraSmallSpacing() {
        assertEquals(
            VyroCutSpacing.XSmallDp,
            VyroCutEditorChromeMetrics.ProjectNavigationButtonHorizontalPaddingDp,
        )
        assertEquals(
            VyroCutEditorChromeMetrics.ProjectNavigationButtonHorizontalPaddingDp,
            VyroCutEditorChromeMetrics.TimelineZoomButtonHorizontalPaddingDp,
        )
        assertEquals(4, VyroCutEditorChromeMetrics.TimelineZoomButtonHorizontalPaddingDp)
    }

    @Test
    fun nineDpComfortableSpacingMetricsReuseCanonicalToken() {
        assertEquals(9, VyroCutSpacing.ComfortableDp)
        assertEquals(VyroCutSpacing.ComfortableDp, VyroCutPanelMetrics.ComfortableVerticalPaddingDp)
        assertEquals(VyroCutSpacing.ComfortableDp, VyroCutEditorChromeMetrics.BrandTitleStartPaddingDp)
        assertEquals(VyroCutSpacing.ComfortableDp, VyroCutHomeMetrics.OfflineBannerVerticalPaddingDp)
    }

    @Test
    fun fiveDpSpacingMetricsReuseCanonicalCompactInset() {
        assertEquals(5, VyroCutSpacing.CompactInsetMediumDp)
        listOf(
            VyroCutEditorChromeMetrics.PlaybackSpeedButtonHorizontalPaddingDp,
            VyroCutHomeMetrics.SortLabelGapDp,
            VyroCutHomeMetrics.ProjectBadgeHorizontalPaddingDp,
            VyroCutAudioPanelMetrics.ClipVolumeSectionGapDp,
            VyroCutTimelinePanelMetrics.AudioSegmentHorizontalPaddingDp,
            VyroCutTimelineVisualMetrics.LaneLabelHorizontalPaddingDp,
        ).forEach { value ->
            assertEquals(VyroCutSpacing.CompactInsetMediumDp, value)
        }
    }

    @Test
    fun compactSixDpHorizontalPaddingMetricsReuseCanonicalInset() {
        assertEquals(6, VyroCutInsets.CompactInsetDp)
        listOf(
            VyroCutClipActionMetrics.CompactButtonHorizontalPaddingDp,
            VyroCutEffectsPanelMetrics.ResetButtonHorizontalPaddingDp,
            VyroCutVisualPanelMetrics.ResetButtonHorizontalPaddingDp,
            VyroCutStickerPanelMetrics.CompactActionButtonHorizontalPaddingDp,
            VyroCutAudioPanelMetrics.MuteButtonHorizontalPaddingDp,
            VyroCutTimelinePanelMetrics.TextOverlaySegmentHorizontalPaddingDp,
            VyroCutTimelinePanelMetrics.StickerAddLabelHorizontalPaddingDp,
            VyroCutEditorChromeMetrics.RelinkButtonHorizontalPaddingDp,
            VyroCutTimelineVisualMetrics.TrackHeaderBadgeHorizontalPaddingDp,
        ).forEach { value ->
            assertEquals(VyroCutInsets.CompactInsetDp, value)
        }
    }

    @Test
    fun timelineTrackHeaderBadgeUsesCanonicalTextStyle() {
        val style = VyroCutTimelineTrackHeaderMetrics.BadgeTextStyle
        assertEquals(VyroCutPalette.TimelineTrackHeaderBadgeText, style.color)
        assertEquals(VyroCutTimelineVisualMetrics.TrackLabelFontSp.sp, style.fontSize)
        assertEquals(VyroCutTypography.StrongWeight, style.fontWeight)
    }

    @Test
    fun timelineTrackHeaderDetailUsesCanonicalMutedCaptionStyle() {
        val style = VyroCutTimelineTrackHeaderMetrics.DetailTextStyle
        assertEquals(VyroCutPalette.TimelineTrackHeaderDetailText, style.color)
        assertEquals(VyroCutTimelineVisualMetrics.TrackDetailFontSp.sp, style.fontSize)
        assertEquals(null, style.fontWeight)
    }

    @Test
    fun timelineLaneHeaderLabelStylesUseCanonicalTypographyTokens() {
        assertEquals(VyroCutTypography.ToolLabelSp, VyroCutTimelineVisualMetrics.LaneLabelFontSp)
        val regular = VyroCutTimelineLaneHeaderMetrics.LabelStyle
        val active = VyroCutTimelineLaneHeaderMetrics.ActiveLabelStyle

        assertEquals(VyroCutPalette.TimelineLaneHeaderLabelText, regular.color)
        assertEquals(VyroCutTimelineVisualMetrics.LaneLabelFontSp.sp, regular.fontSize)
        assertEquals(VyroCutTypography.StrongWeight, regular.fontWeight)
        assertEquals(regular.color, active.color)
        assertEquals(regular.fontSize, active.fontSize)
        assertEquals(VyroCutTypography.ExtraStrongWeight, active.fontWeight)
    }

    @Test
    fun timelineRulerLabelTextStyleUsesCanonicalTypography() {
        assertEquals(VyroCutPalette.TimelineRulerLabelText, VyroCutTimelineRulerMetrics.LabelTextStyle.color)
        assertEquals(VyroCutTimelineRulerMetrics.LabelFontSp.sp, VyroCutTimelineRulerMetrics.LabelTextStyle.fontSize)
        assertEquals(VyroCutTypography.MonospaceFamily, VyroCutTimelineRulerMetrics.LabelTextStyle.fontFamily)
        assertEquals(VyroCutTypography.MediumWeight, VyroCutTimelineRulerMetrics.LabelTextStyle.fontWeight)
    }

    @Test
    fun remainingEditorGapsReuseCanonicalSpacingTokens() {
        assertEquals(2, VyroCutSpacing.XXSmallDp)
        assertEquals(4, VyroCutSpacing.XSmallDp)
        assertEquals(8, VyroCutSpacing.SmallDp)

        assertEquals(VyroCutSpacing.XSmallDp, VyroCutControlMetrics.CompactToolItemHorizontalPaddingDp)
        assertEquals(VyroCutSpacing.XXSmallDp, VyroCutEditorChromeMetrics.ScrubberSectionGapDp)
        assertEquals(VyroCutSpacing.SmallDp, VyroCutEditorChromeMetrics.TimelineActionButtonHorizontalPaddingDp)
        assertEquals(VyroCutSpacing.XXSmallDp, VyroCutHomeMetrics.ProjectBadgeVerticalPaddingDp)
        assertEquals(VyroCutSpacing.XSmallDp, VyroCutAudioPanelMetrics.ActionButtonHorizontalPaddingDp)
        assertEquals(VyroCutSpacing.XXSmallDp, VyroCutExportPanelMetrics.SizeSummaryGapDp)
        assertEquals(VyroCutSpacing.XSmallDp, VyroCutExportPanelMetrics.CompletionCardSectionGapDp)
        assertEquals(VyroCutSpacing.XSmallDp, VyroCutTimelinePanelMetrics.ClipMetaBadgeHorizontalPaddingDp)
        assertEquals(VyroCutSpacing.XXSmallDp, VyroCutTimelinePanelMetrics.ClipMetaBadgeVerticalPaddingDp)
        assertEquals(VyroCutSpacing.XSmallDp, VyroCutTimelinePanelMetrics.StickerSegmentHorizontalPaddingDp)
        assertEquals(VyroCutSpacing.XSmallDp, VyroCutTimelineVisualMetrics.TimedEffectLabelHorizontalPaddingDp)
    }

    @Test
    fun accessibilityFontScaleNormalizationIsSharedAndBounded() {
        assertEquals(1f, normalizedAccessibilityFontScale(1f), 0f)
        assertEquals(1f, normalizedAccessibilityFontScale(0.75f), 0f)
        assertEquals(1f, normalizedAccessibilityFontScale(0f), 0f)
        assertEquals(1f, normalizedAccessibilityFontScale(-1f), 0f)
        assertEquals(1f, normalizedAccessibilityFontScale(Float.NaN), 0f)
        assertEquals(1f, normalizedAccessibilityFontScale(Float.POSITIVE_INFINITY), 0f)
        assertEquals(1.5f, normalizedAccessibilityFontScale(1.5f), 0f)
        assertEquals(4f, normalizedAccessibilityFontScale(4f), 0f)
        assertEquals(4f, normalizedAccessibilityFontScale(4.5f), 0f)
        assertEquals(4f, normalizedAccessibilityFontScale(Float.MAX_VALUE), 0f)
    }

    @Test
    fun toolDockLabelsUseCanonicalRegularAndSelectedTypography() {
        val regular = VyroCutToolDockTypography.LabelStyle
        val selected = VyroCutToolDockTypography.SelectedLabelStyle

        assertEquals(VyroCutPalette.TextMuted, regular.color)
        assertEquals(VyroCutTypography.ToolLabelSp.sp, regular.fontSize)
        assertEquals(VyroCutTypography.MediumWeight, regular.fontWeight)
        assertEquals(VyroCutPalette.AccentSoft, selected.color)
        assertEquals(regular.fontSize, selected.fontSize)
        assertEquals(VyroCutTypography.StrongWeight, selected.fontWeight)
    }

    @Test
    fun toolDockSelectedAndInactiveColorsUseCanonicalSemanticTokens() {
        assertEquals(VyroCutPalette.SurfaceSelected, VyroCutToolDockColors.SelectedItemBackground)
        assertEquals(Color.Transparent, VyroCutToolDockColors.InactiveItemBackground)
        assertEquals(VyroCutPalette.AccentSoft, VyroCutToolDockColors.SelectedIconTint)
        assertEquals(VyroCutPalette.TextMuted, VyroCutToolDockColors.InactiveIconTint)
        assertEquals(VyroCutPalette.AccentSoft, VyroCutToolDockColors.SelectedIndicatorTint)
        assertEquals(Color.Transparent, VyroCutToolDockColors.InactiveIndicatorTint)

        val selected = toolDockItemVisualStyle(isSelected = true)
        val inactive = toolDockItemVisualStyle(isSelected = false)
        assertEquals(VyroCutToolDockColors.SelectedItemBackground, selected.background)
        assertEquals(VyroCutToolDockColors.InactiveItemBackground, inactive.background)
        assertEquals(VyroCutPalette.AccentSoft, selected.iconTint)
        assertEquals(VyroCutPalette.TextMuted, inactive.iconTint)
        assertEquals(VyroCutPalette.AccentSoft, selected.indicatorTint)
        assertEquals(Color.Transparent, inactive.indicatorTint)
        assertEquals(VyroCutToolDockTypography.SelectedLabelStyle, selected.labelStyle)
        assertEquals(VyroCutToolDockTypography.LabelStyle, inactive.labelStyle)
    }

    @Test
    fun toolDockLabelsMeetNormalTextContrastInBothSelectionStates() {
        val inactiveLabel = toolDockItemVisualStyle(isSelected = false).labelStyle
        val selectedStyle = toolDockItemVisualStyle(isSelected = true)
        val selectedLabel = selectedStyle.labelStyle

        assertEquals(VyroCutPalette.TextMuted, inactiveLabel.color)
        assertEquals(VyroCutPalette.AccentSoft, selectedLabel.color)
        assertTrue(
            "Inactive tool label must meet 4.5:1 contrast on the toolbar",
            contrastRatio(inactiveLabel.color!!, VyroCutPalette.SurfaceToolbar) >= 4.5,
        )
        assertTrue(
            "Selected tool label must meet 4.5:1 contrast on its selected surface",
            contrastRatio(selectedLabel.color!!, selectedStyle.background) >= 4.5,
        )
    }

    @Test
    fun toolDockIconTintsMeetContrastOnTheirActualItemSurfaces() {
        val selected = toolDockItemVisualStyle(isSelected = true)
        val inactive = toolDockItemVisualStyle(isSelected = false)

        assertTrue(
            "Selected tool icon must meet 3:1 contrast on the selected item surface",
            contrastRatio(selected.iconTint, selected.background) >= 3.0,
        )
        assertTrue(
            "Inactive tool icon must meet 3:1 contrast on the toolbar surface",
            contrastRatio(inactive.iconTint, VyroCutPalette.SurfaceToolbar) >= 3.0,
        )
    }

    @Test
    fun editorHeaderBrandAndSaveIconsUseSemanticAccentTokens() {
        assertEquals(VyroCutPalette.Accent, VyroCutEditorHeaderIconColors.BrandIconTint)
        assertEquals(VyroCutPalette.Accent, VyroCutEditorHeaderIconColors.SaveActionIconTint)
        assertEquals(24, VyroCutEditorChromeMetrics.SaveActionIconSizeDp)
        assertEquals(48, VyroCutControlMetrics.MinimumTouchTargetDp)
    }

    @Test
    fun editorProjectNavigationButtonsUseOneCanonicalPaddingValue() {
        val padding = VyroCutEditorChromeMetrics.ProjectNavigationButtonContentPadding

        assertEquals(4.dp, padding.calculateLeftPadding(LayoutDirection.Ltr))
        assertEquals(4.dp, padding.calculateRightPadding(LayoutDirection.Ltr))
        assertEquals(0.dp, padding.calculateTopPadding())
        assertEquals(0.dp, padding.calculateBottomPadding())
        assertEquals(
            VyroCutSpacing.XSmallDp,
            VyroCutEditorChromeMetrics.ProjectNavigationButtonHorizontalPaddingDp,
        )
        assertEquals(
            VyroCutSpacing.NoneDp,
            VyroCutEditorChromeMetrics.ProjectNavigationButtonVerticalPaddingDp,
        )
    }

    @Test
    fun editorHeaderAccentTextUsesCanonicalStyles() {
        val navigation = VyroCutEditorHeaderTypography.NavigationStyle
        val projectName = VyroCutEditorHeaderTypography.ProjectNameStyle

        assertEquals(VyroCutPalette.Accent, navigation.color)
        assertEquals(VyroCutTypography.SmallBodySp.sp, navigation.fontSize)
        assertEquals(VyroCutPalette.Accent, projectName.color)
        assertEquals(androidx.compose.ui.unit.TextUnit.Unspecified, projectName.fontSize)
    }

    @Test
    fun playbackSpeedLabelUsesCanonicalTransportTypography() {
        val style = VyroCutEditorTransportTypography.PlaybackSpeedLabelStyle

        assertEquals(VyroCutPalette.Accent, style.color)
        assertEquals(VyroCutTypography.LabelSp.sp, style.fontSize)
    }

    @Test
    fun disabledTransportIconsUseReadableMutedTint() {
        assertEquals(VyroCutPalette.Accent, editorTransportIconTint(enabled = true))
        assertEquals(VyroCutPalette.TextMuted, editorTransportIconTint(enabled = false))
        assertTrue(
            contrastRatio(VyroCutEditorTransportColors.DisabledIconTint, VyroCutPalette.Surface) >= 3.0,
        )
    }

    @Test
    fun stickerAndExportMutedStrongLabelsShareOneCanonicalStyle() {
        val shared = VyroCutPanelTypography.MutedStrongLabelStyle

        assertEquals(shared, VyroCutStickerPanelTypography.MutedSectionLabelStyle)
        assertEquals(shared, VyroCutExportPanelMetrics.SettingsSectionLabelStyle)
        assertEquals(VyroCutPalette.TextMuted, shared.color)
        assertEquals(VyroCutTypography.ToolLabelSp.sp, shared.fontSize)
        assertEquals(VyroCutTypography.StrongWeight, shared.fontWeight)
    }


    @Test
    fun timelineVideoClipLabelsUseCanonicalSelectedAndUnselectedStyles() {
        val regular = VyroCutTimelineClipTypography.VideoLabelStyle
        val selected = VyroCutTimelineClipTypography.SelectedVideoLabelStyle

        assertEquals(VyroCutPalette.TextPrimary, regular.color)
        assertEquals(VyroCutTimelineVisualMetrics.ClipLabelFontSp.sp, regular.fontSize)
        assertEquals(VyroCutTypography.RegularWeight, regular.fontWeight)
        assertEquals(
            regular.copy(
                color = VyroCutPalette.Accent,
                fontWeight = VyroCutTypography.StrongWeight,
            ),
            selected,
        )
    }

    @Test
    fun selectedVideoClipLabelUsesSemanticSurfaceWithReadableContrast() {
        val selectedSurface = VyroCutPalette.TimelineSelectedVideoClipSurface
        val selectedLabel = VyroCutTimelineClipTypography.SelectedVideoLabelStyle

        assertEquals(VyroCutPalette.SurfaceSelectedTimeline, selectedSurface)
        assertEquals(VyroCutPalette.Accent, selectedLabel.color)
        assertTrue(
            "Selected video clip label must meet 4.5:1 contrast on its selected surface",
            contrastRatio(selectedLabel.color!!, selectedSurface) >= 4.5,
        )
        assertTrue(
            "Regular video clip label must meet 4.5:1 contrast on its track surface",
            contrastRatio(
                VyroCutTimelineClipTypography.VideoLabelStyle.color!!,
                VyroCutPalette.SurfaceTimeline,
            ) >= 4.5,
        )
    }

    @Test
    fun editorHelperCaptionStyleUsesCanonicalMutedCaptionTokens() {
        val style = VyroCutEditorHelperTypography.MutedCaptionStyle
        assertEquals(VyroCutPalette.TextMuted, style.color)
        assertEquals(VyroCutTypography.CaptionSp.sp, style.fontSize)
        assertEquals(VyroCutTypography.RegularWeight, style.fontWeight)
    }

    @Test
    fun mutedToolLabelStylePreservesColorAndSizeWithoutForcingWeight() {
        val style = VyroCutEditorHelperTypography.MutedToolLabelStyle
        assertEquals(VyroCutPalette.TextMuted, style.color)
        assertEquals(VyroCutTypography.ToolLabelSp.sp, style.fontSize)
        assertEquals(null, style.fontWeight)
    }


    @Test
    fun effectsAndVisualAdjustmentParametersUseCanonicalLabelAndValueStyles() {
        val label = VyroCutPanelParameterTypography.MutedLabelStyle
        val value = VyroCutPanelParameterTypography.AccentValueStyle

        assertEquals(VyroCutPalette.TextMuted, label.color)
        assertEquals(VyroCutTypography.LabelSp.sp, label.fontSize)
        assertEquals(VyroCutPalette.Accent, value.color)
        assertEquals(VyroCutTypography.LabelSp.sp, value.fontSize)
        assertEquals(null, label.fontWeight)
        assertEquals(null, value.fontWeight)
    }

    @Test
    fun parameterResetActionsUseCanonicalCaptionSizeAndInheritColorAndWeight() {
        val style = VyroCutPanelParameterTypography.ResetActionLabelStyle

        assertEquals(VyroCutTypography.CaptionSp.sp, style.fontSize)
        assertEquals(Color.Unspecified, style.color)
        assertEquals(null, style.fontWeight)
    }

    @Test
    fun selectedTimedEffectActionsUseCanonicalCaptionTypography() {
        val style = VyroCutEffectsPanelMetrics.SelectedEffectActionLabelStyle

        assertEquals(VyroCutTypography.CaptionSp.sp, style.fontSize)
        assertEquals(androidx.compose.ui.graphics.Color.Unspecified, style.color)
        assertEquals(null, style.fontWeight)
    }

    @Test
    fun effectsPresetDescriptionsUseCanonicalMutedCaptionStyle() {
        val style = VyroCutEffectsPanelMetrics.PresetDescriptionStyle
        assertEquals(VyroCutPalette.TextMuted, style.color)
        assertEquals(VyroCutEffectsPanelMetrics.PresetDescriptionFontSizeSp.sp, style.fontSize)
        assertEquals(null, style.fontWeight)
        assertEquals(androidx.compose.ui.unit.TextUnit.Unspecified, style.letterSpacing)
        assertEquals(null, style.fontFamily)
    }

    @Test
    fun exportCompletionSectionLabelsUseCanonicalMutedEmphasizedCaption() {
        val style = VyroCutExportPanelMetrics.CompletionSectionLabelStyle

        assertEquals(VyroCutPalette.TextMuted, style.color)
        assertEquals(VyroCutTypography.CaptionSp.sp, style.fontSize)
        assertEquals(VyroCutTypography.StrongWeight, style.fontWeight)
    }

    @Test
    fun audioActionLabelsUseCanonicalCaptionAndDangerStyles() {
        val actionStyle = VyroCutAudioPanelMetrics.ActionLabelStyle
        assertEquals(VyroCutTypography.CaptionSp.sp, actionStyle.fontSize)
        assertEquals(Color.Unspecified, actionStyle.color)
        assertEquals(null, actionStyle.fontWeight)

        val dangerStyle = VyroCutAudioPanelMetrics.DangerActionLabelStyle
        assertEquals(VyroCutPalette.Danger, dangerStyle.color)
        assertEquals(actionStyle.fontSize, dangerStyle.fontSize)
        assertEquals(null, dangerStyle.fontWeight)
    }

    @Test
    fun audioParameterValuesUseCanonicalCaptionAccentStyle() {
        val style = VyroCutAudioPanelMetrics.ValueTextStyle

        assertEquals(VyroCutPalette.Accent, style.color)
        assertEquals(VyroCutTypography.CaptionSp.sp, style.fontSize)
        assertEquals(null, style.fontWeight)
    }

    @Test
    fun audioParameterLabelsUseCanonicalStrongPrimaryStyle() {
        val style = VyroCutAudioPanelMetrics.ParameterLabelStyle

        assertEquals(VyroCutPalette.TextPrimary, style.color)
        assertEquals(VyroCutTypography.ToolLabelSp.sp, style.fontSize)
        assertEquals(VyroCutTypography.StrongWeight, style.fontWeight)
    }

    @Test
    fun textOverlayParameterLabelsUseCanonicalStrongMutedStyle() {
        val style = VyroCutTextPanelTypography.ParameterLabelStyle

        assertEquals(VyroCutPalette.TextMuted, style.color)
        assertEquals(VyroCutTextPanelMetrics.CaptionFontSizeSp.sp, style.fontSize)
        assertEquals(VyroCutTypography.StrongWeight, style.fontWeight)
    }


    @Test
    fun editorSectionHeadingsUseCanonicalAppearanceWithoutExtraTracking() {
        val style = VyroCutEditorSectionHeaderTypography.Style

        assertEquals(VyroCutPalette.TextPrimary, style.color)
        assertEquals(VyroCutTypography.LabelSp.sp, style.fontSize)
        assertEquals(VyroCutTypography.StrongWeight, style.fontWeight)
        assertTrue(
            style.letterSpacing == androidx.compose.ui.unit.TextUnit.Unspecified ||
                style.letterSpacing == 0.sp,
        )
    }

    @Test
    fun stickerPanelHeaderUsesCanonicalEditorSectionHeaderTypography() {
        val style = VyroCutEditorSectionHeaderTypography.Style

        assertEquals(VyroCutPalette.TextPrimary, style.color)
        assertEquals(VyroCutTypography.LabelSp.sp, style.fontSize)
        assertEquals(VyroCutTypography.StrongWeight, style.fontWeight)
        assertTrue(
            style.letterSpacing == androidx.compose.ui.unit.TextUnit.Unspecified ||
                style.letterSpacing == 0.sp,
        )
    }

    @Test
    fun toolDockVisualStateResolvesAllSelectedAndInactiveTokensTogether() {
        val selected = toolDockItemVisualStyle(isSelected = true)
        val inactive = toolDockItemVisualStyle(isSelected = false)

        assertEquals(VyroCutToolDockColors.SelectedItemBackground, selected.background)
        assertEquals(VyroCutToolDockColors.SelectedIconTint, selected.iconTint)
        assertEquals(VyroCutToolDockTypography.SelectedLabelStyle, selected.labelStyle)
        assertEquals(VyroCutToolDockColors.SelectedIndicatorTint, selected.indicatorTint)

        assertEquals(Color.Transparent, inactive.background)
        assertEquals(VyroCutToolDockColors.InactiveIconTint, inactive.iconTint)
        assertEquals(VyroCutToolDockTypography.LabelStyle, inactive.labelStyle)
        assertEquals(VyroCutToolDockColors.InactiveIndicatorTint, inactive.indicatorTint)
    }


    @Test
    fun stickerLayerSelectionSurfacesUseSemanticPaletteTokensWithoutChangingAppearance() {
        assertEquals(VyroCutPalette.SurfaceSelected, VyroCutStickerPanelColors.SelectedLayerBackground)
        assertEquals(VyroCutPalette.Background, VyroCutStickerPanelColors.UnselectedLayerBackground)
    }

    @Test
    fun stickerLayerActionContentPaddingUsesCanonicalCompactInsets() {
        val padding = VyroCutStickerPanelMetrics.CompactActionButtonContentPadding

        assertEquals(VyroCutStickerPanelMetrics.CompactActionButtonHorizontalPaddingDp.dp, padding.calculateLeftPadding(LayoutDirection.Ltr))
        assertEquals(VyroCutStickerPanelMetrics.CompactActionButtonHorizontalPaddingDp.dp, padding.calculateRightPadding(LayoutDirection.Ltr))
        assertEquals(0.dp, padding.calculateTopPadding())
        assertEquals(0.dp, padding.calculateBottomPadding())
    }

    @Test
    fun timelineReadabilityGeometryUsesCanonicalDesignTokens() {
        assertEquals(1.4f, VyroCutTimelineVisualMetrics.RulerLabelHeightScaleFactor, 0f)
        assertEquals(1.35f, VyroCutTimelineVisualMetrics.TimelineLabelHeightScaleFactor, 0f)
        assertEquals(12, VyroCutTimelineVisualMetrics.RulerExtraVerticalPaddingDp)
        assertEquals(12, VyroCutTimelineVisualMetrics.VideoTrackExtraVerticalPaddingDp)
        assertEquals(8, VyroCutTimelineVisualMetrics.TextRowExtraVerticalPaddingDp)
        assertEquals(8, VyroCutTimelineVisualMetrics.StickerRowExtraVerticalPaddingDp)
        assertEquals(8, VyroCutTimelineVisualMetrics.SourceTrackExtraVerticalPaddingDp)
        assertEquals(6, VyroCutTimelineVisualMetrics.AudioLaneExtraVerticalPaddingDp)
    }
    @Test
    fun playbackSpeedButtonUsesCanonicalCompactContentPadding() {
        val metrics = VyroCutEditorChromeMetrics

        assertEquals(
            metrics.PlaybackSpeedButtonHorizontalPaddingDp.dp,
            metrics.PlaybackSpeedButtonContentPadding.calculateLeftPadding(LayoutDirection.Ltr),
        )
        assertEquals(
            metrics.PlaybackSpeedButtonHorizontalPaddingDp.dp,
            metrics.PlaybackSpeedButtonContentPadding.calculateRightPadding(LayoutDirection.Rtl),
        )
        assertEquals(0.dp, metrics.PlaybackSpeedButtonContentPadding.calculateTopPadding())
        assertEquals(0.dp, metrics.PlaybackSpeedButtonContentPadding.calculateBottomPadding())
    }


    @Test
    fun previewCanvasCornerUsesCanonicalSmallShapeToken() {
        assertEquals(VyroCutShapes.SmallCornerDp, VyroCutEditorChromeMetrics.PreviewCanvasCornerDp)
        assertEquals(8, VyroCutEditorChromeMetrics.PreviewCanvasCornerDp)
    }

    @Test
    fun stickerPanelSectionAndLayerGapsUseCanonicalSpacingTokens() {
        assertEquals(VyroCutSpacing.SmallDp, VyroCutStickerPanelMetrics.SectionItemGapDp)
        assertEquals(8, VyroCutStickerPanelMetrics.SectionItemGapDp)
        assertEquals(VyroCutSpacing.XSmallDp, VyroCutStickerPanelMetrics.PickerGroupGapDp)
        assertEquals(4, VyroCutStickerPanelMetrics.PickerGroupGapDp)

        assertEquals(3, VyroCutSpacing.TightItemGapDp)
        assertEquals(VyroCutSpacing.TightItemGapDp, VyroCutEditorLayoutMetrics.TightSectionSpacingDp)
        assertEquals(VyroCutSpacing.SmallDp, VyroCutStickerPanelMetrics.LayerContentHorizontalPaddingDp)
        assertEquals(8, VyroCutStickerPanelMetrics.LayerContentHorizontalPaddingDp)
        assertEquals(VyroCutSpacing.SmallDp, VyroCutStickerPanelMetrics.LayerTitleIconGapDp)
        assertEquals(8, VyroCutStickerPanelMetrics.LayerTitleIconGapDp)
        assertEquals(VyroCutSpacing.TightItemGapDp, VyroCutStickerPanelMetrics.LayerItemGapDp)
    }

}
