package com.vyrocut.app

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Shared visual tokens for the home screen, editor, and Material components.
 *
 * Keep UI colors here so the app can evolve without each screen drifting into
 * a separate palette. Track and canvas colors remain semantic and distinct.
 */
internal object VyroCutPalette {
    val Background = Color(0xFF131313)
    val Surface = Color(0xFF1C1B1B)
    val SurfaceElevated = Color(0xFF292929)
    val SurfaceToolbar = Color(0xFF1B201F)
    val SurfaceSelected = Color(0xFF16483D)
    val SurfaceSelectedTimeline = Color(0xFF1B4239)
    // Semantic background for the selected video clip and its label.
    val TimelineSelectedVideoClipSurface = SurfaceSelectedTimeline
    val SurfaceTimeline = Color(0xFF172C28)
    val SurfaceClip = Color(0xFF252A28)
    val SurfaceBadge = Color(0xFF29312E)
    val SurfaceTrack = Color(0xFF293330)

    // Declare source accent tokens before derived timeline tokens. Kotlin
    // initializes object properties in declaration order.
    val Accent = Color(0xFF0FE8B8)
    val AccentSecondary = Color(0xFF00E5FF)
    val AccentSoft = Color(0xFF8AFFD8)
    val AccentInk = Color(0xFF00382A)

    val TimelinePlayhead = Accent
    val TimelinePlayheadOutline = Background
    val TimelineSelectionOutline = AccentSoft
    // Brighter than the generic outline while remaining below active selection.
    val TimelineClipBoundary = Color(0xFF586E65)
    val TimelineFadeRamp = Accent.copy(alpha = 0.28f)
    // Timed-effect timeline colors stay semantic while preserving the current cyan treatment.
    val TimelineTimedEffectAccent = AccentSecondary
    val TimelineTimedEffectFill = TimelineTimedEffectAccent.copy(alpha = 0.22f)
    val TimelineTimedEffectTrimHandle = TimelineTimedEffectAccent
    val HeroGradientStart = Color(0xFF202725)
    val HeroGradientEnd = Color(0xFF171918)
    val ThumbnailGradientStart = Color(0xFF34443E)
    val CanvasDark = Color(0xFF202322)

    val TextPrimary = Color(0xFFE5EDEA)
    val TextMuted = Color(0xFFA0B0A9)
    // Neutral high-contrast foreground for audio lane headers; lane identity stays in the accent dot and tint.
    val TimelineLaneHeaderLabelText = TextMuted
    // Ruler hierarchy keeps its existing major/minor alpha while exposing semantic roles.
    val TimelineRulerMajorTick = AccentSoft.copy(alpha = 0.9f)
    // Keep non-text ruler marks at least 3:1 against the timeline surface.
    val TimelineRulerMinorTick = TextMuted.copy(alpha = 0.58f)
    val TimelineRulerLabelBackground = SurfaceBadge
    val TimelineRulerLabelText = TextPrimary
    val TimelineTimedEffectDisabledFill = SurfaceBadge
    val TimelineTimedEffectDisabledAccent = TextMuted
    // Badge labels stay readable while the lane-specific dot carries the accent.
    val TimelineTrackHeaderBadgeText = TextPrimary
    val TimelineTrackHeaderDetailText = TextMuted
    val TimedEffectStatusEnabled = Accent
    val TimedEffectStatusDisabled = TextMuted
    val TextSubtle = Color(0xFF71827B)
    val Danger = Color(0xFFFF8A80)
    val OnDanger = Color.Black
    val Outline = Color(0xFF39423F)

    // Export status labels distinguish active, failed, and cancelled work.
    val ExportStatusActive = Accent
    val ExportStatusFailed = Danger
    val ExportStatusCancelled = TextMuted

    // Semantic media/canvas colors: keep true black/white distinct from UI text.
    val CanvasBlack = Color.Black
    val CanvasWhite = Color.White
    val MediaOverlayText = Color.White
    val MediaOverlayTextShadow = Color(0x99000000)
    val MediaOverlayCaptionBackground = Color(0xB8000000)
    val StickerFallbackTextShadow = Color(0xAA000000)
    val MediaOverlayScrim = Color.Black.copy(alpha = 0.68f)
    val WaveformForeground = Color.White.copy(alpha = 0.9f)
    val WaveformSelectedForeground = AccentSoft
    // Audio-tool cards keep their existing muted/selected waveform treatment on card surfaces.
    val AudioPanelWaveformForeground = TextSubtle
    val AudioPanelWaveformSelectedForeground = Accent

    val MusicTrack = Color(0xFF185C48)
    val SfxTrack = Color(0xFF57452A)
    val VoiceoverTrack = Color(0xFF344A67)
}


/** Shared spacing scale. Values are dp units to keep token files platform-light. */
internal object VyroCutSpacing {
    const val NoneDp = 0
    const val XXSmallDp = 2
    const val XSmallDp = 4
    const val CompactGapDp = 6
    const val TightItemGapDp = 3
    const val CompactInsetMediumDp = 5
    const val CompactMediumDp = 7
    const val CompactPanelSectionGapDp = CompactMediumDp
    const val CompactDockPaddingDp = CompactMediumDp
    const val SmallDp = 8
    const val MediumSmallDp = 10
    const val ComfortableDp = 9
    const val MediumDp = 12
    const val LargeDp = 16
    const val XLargeDp = 24
}

/** Shared corner radii; the tool item keeps its existing 9 dp shape. */
internal object VyroCutShapes {
    const val SmallCornerDp = 8
    const val CompactPanelCornerDp = 10
    const val ToolItemCornerDp = 9
    const val MediumCornerDp = 12
    const val LargeCornerDp = 16
    const val CardCornerDp = 20
    const val PillCornerDp = 24
    const val CircularIndicatorCornerDp = 50
}

/** Shared horizontal inset used by editor chrome and tool panels. */
internal object VyroCutInsets {
    const val CompactInsetDp = VyroCutSpacing.CompactGapDp
    const val StandardHorizontalDp = VyroCutSpacing.MediumSmallDp
}

/** Panel-specific vertical padding and a semantic alias for the shared inset. */
internal object VyroCutPanelMetrics {
    const val StandardHorizontalPaddingDp = VyroCutInsets.StandardHorizontalDp
    const val StandardVerticalPaddingDp = VyroCutSpacing.SmallDp
    const val CompactVerticalPaddingDp = VyroCutSpacing.CompactMediumDp
    const val ComfortableVerticalPaddingDp = VyroCutSpacing.ComfortableDp
}

/** Canonical typography for uppercase section headings across editor tool panels. */
internal object VyroCutPanelHeaderMetrics {
    const val StandardFontSizeSp = VyroCutTypography.LabelSp
    const val CompactFontSizeSp = VyroCutTypography.CaptionSp
    const val LetterSpacingSp = 1f

    val Weight = FontWeight.Bold
    val StandardStyle = TextStyle(
        fontSize = StandardFontSizeSp.sp,
        fontWeight = Weight,
        letterSpacing = LetterSpacingSp.sp,
    )
    val CompactStyle = TextStyle(
        fontSize = CompactFontSizeSp.sp,
        fontWeight = Weight,
        letterSpacing = LetterSpacingSp.sp,
    )
}

/** Small, explicit type scale shared by the home, editor, and timeline. */
internal object VyroCutTypography {
    // Semantic weight roles shared by the home and editor surfaces.
    val RegularWeight = FontWeight.Normal
    val MediumWeight = FontWeight.Medium
    val EmphasisWeight = FontWeight.SemiBold
    val StrongWeight = FontWeight.Bold
    val ExtraStrongWeight = FontWeight.ExtraBold
    /** Shared monospace face for timeline timecodes and compact numeric labels. */
    val MonospaceFamily = FontFamily.Monospace
    // Audio clip selection uses weight, not color alone, to keep the active clip easy to scan.
    val TimelineAudioClipLabelWeight = MediumWeight
    val TimelineSelectedAudioClipLabelWeight = EmphasisWeight

    const val BadgeSp = 8
    const val ToolLabelSp = 9
    const val CaptionSp = 10
    const val LabelSp = 11
    const val SmallBodySp = 12
    const val BodySp = 14
    const val SectionTitleSp = 20
    const val BrandSp = 22
    const val HeroTitleSp = 23
    const val TimelineStickerSymbolSp = 14
    const val TimelineSectionLetterSpacingSp = 1.3f
    const val PanelHeaderLetterSpacingSp = VyroCutPanelHeaderMetrics.LetterSpacingSp
    const val PanelCategoryLetterSpacingSp = 0.8f
}

/**
 * Canonical typography for the timeline section heading beside its zoom controls.
 * Keep its compact size, tracking, and emphasis together so the heading cannot
 * drift from the shared timeline type scale.
 */
internal object VyroCutTimelineTrackHeaderMetrics {
    const val BadgeTintAlpha = 0.14f
    val BadgeTextStyle = TextStyle(
        color = VyroCutPalette.TimelineTrackHeaderBadgeText,
        fontSize = VyroCutTimelineVisualMetrics.TrackLabelFontSp.sp,
        fontWeight = VyroCutTypography.StrongWeight,
    )
    val DetailTextStyle = TextStyle(
        color = VyroCutPalette.TimelineTrackHeaderDetailText,
        fontSize = VyroCutTimelineVisualMetrics.TrackDetailFontSp.sp,
    )
}

/** Canonical label typography for the timeline's audio-lane gutter. */
internal object VyroCutTimelineLaneHeaderMetrics {
    val LabelStyle = TextStyle(
        color = VyroCutPalette.TimelineLaneHeaderLabelText,
        fontSize = VyroCutTimelineVisualMetrics.LaneLabelFontSp.sp,
        fontWeight = VyroCutTypography.StrongWeight,
    )
    val ActiveLabelStyle = LabelStyle.copy(fontWeight = VyroCutTypography.ExtraStrongWeight)
}

internal object VyroCutTimelineSectionHeaderMetrics {
    const val FontSizeSp = VyroCutTypography.CaptionSp
    const val LetterSpacingSp = VyroCutTypography.TimelineSectionLetterSpacingSp
    val Weight = VyroCutTypography.StrongWeight
    val Style = TextStyle(
        fontSize = FontSizeSp.sp,
        letterSpacing = LetterSpacingSp.sp,
        fontWeight = Weight,
    )
}

/** Exact, untracked editor panel section-heading style shared by compact tool panels. */
internal object VyroCutEditorSectionHeaderTypography {
    const val FontSizeSp = VyroCutTypography.LabelSp
    val Weight = VyroCutTypography.StrongWeight
    val Style = TextStyle(
        color = VyroCutPalette.TextPrimary,
        fontSize = FontSizeSp.sp,
        fontWeight = Weight,
    )
}

/** One bounded accessibility font-scale policy shared by responsive editor surfaces. */
internal object VyroCutAccessibilityMetrics {
    const val MaxSupportedFontScale = 4f
}

/**
 * Normalizes Android's font scale before it drives responsive editor geometry.
 * Sub-baseline, invalid, and non-finite values use the 1x layout baseline;
 * larger values remain supported through the shared 4x accessibility ceiling.
 */
internal fun normalizedAccessibilityFontScale(fontScale: Float): Float =
    fontScale
        .takeIf { it.isFinite() && it > 0f }
        ?.coerceIn(1f, VyroCutAccessibilityMetrics.MaxSupportedFontScale)
        ?: 1f

/** Control geometry tokens preserve the current dock's minimum hit dimensions. */
internal object VyroCutControlMetrics {
    const val MinimumTouchTargetDp = 48
    const val ToolButtonWidthDp = 52
    const val ToolButtonHeightDp = 48
    const val ToolIconSizeDp = 20
    const val ToolIndicatorWidthDp = 18
    const val ToolIndicatorHeightDp = 2
    const val ToolDockIndicatorTopGapDp = VyroCutSpacing.XXSmallDp
    const val ToolDockHorizontalPaddingDp = VyroCutSpacing.CompactDockPaddingDp
    const val ToolDockItemGapDp = VyroCutSpacing.XSmallDp
    // Semantic vertical rhythm inside each tool item.
    const val ToolDockItemVerticalPaddingDp = VyroCutSpacing.XSmallDp
    const val ToolDockIconLabelGapDp = VyroCutSpacing.XSmallDp
    // Keep the selected tool away from the horizontal scroll viewport edge.
    const val ToolDockSelectedItemEdgeInsetDp = VyroCutSpacing.SmallDp
    const val ToolDockVerticalPaddingDp = VyroCutSpacing.CompactDockPaddingDp
    /** TextButton inner padding is zero; the dock owns its complete hit-area geometry. */
    val ToolDockButtonContentPadding = PaddingValues(VyroCutSpacing.NoneDp.dp)
    const val ToolItemHorizontalPaddingDp = VyroCutSpacing.CompactDockPaddingDp
    const val ToolIndicatorCornerDp = 2
    const val CompactToolButtonWidthDp = MinimumTouchTargetDp
    const val CompactToolButtonHeightDp = ToolButtonHeightDp
    const val CompactToolIconSizeDp = 18
    const val CompactToolItemHorizontalPaddingDp = VyroCutSpacing.XSmallDp
    const val ToolDockCompactWidthThresholdDp = 480
    const val ToolDockLargeFontScaleThreshold = 1.3f
    const val ToolDockMaxFontScale = VyroCutAccessibilityMetrics.MaxSupportedFontScale
    const val ToolDockFontScaleWidthGrowthDp = 32
    const val ToolDockFontScaleHeightGrowthDp = 16
}


/** Canonical tool-dock label styles; selection changes emphasis, not geometry. */
internal object VyroCutToolDockTypography {
    val LabelStyle = TextStyle(
        color = VyroCutPalette.TextMuted,
        fontSize = VyroCutTypography.ToolLabelSp.sp,
        fontWeight = VyroCutTypography.MediumWeight,
    )
    val SelectedLabelStyle = LabelStyle.copy(
        color = VyroCutPalette.AccentSoft,
        fontWeight = VyroCutTypography.StrongWeight,
    )
}

/** Semantic tool-dock colors; selected and inactive states keep their existing appearance. */
internal object VyroCutToolDockColors {
    val SelectedItemBackground = VyroCutPalette.SurfaceSelected
    val InactiveItemBackground = Color.Transparent
    val SelectedIconTint = VyroCutPalette.AccentSoft
    val InactiveIconTint = VyroCutPalette.TextMuted
    val SelectedIndicatorTint = VyroCutPalette.AccentSoft
    val InactiveIndicatorTint = Color.Transparent
}

/**
 * Resolve the dock's complete visual state together so background, icon,
 * label and indicator cannot drift across separate selected-state helpers.
 */
internal data class ToolDockItemVisualStyle(
    val background: Color,
    val iconTint: Color,
    val labelStyle: TextStyle,
    val indicatorTint: Color,
)

internal fun toolDockItemVisualStyle(isSelected: Boolean): ToolDockItemVisualStyle =
    if (isSelected) {
        ToolDockItemVisualStyle(
            background = VyroCutToolDockColors.SelectedItemBackground,
            iconTint = VyroCutToolDockColors.SelectedIconTint,
            labelStyle = VyroCutToolDockTypography.SelectedLabelStyle,
            indicatorTint = VyroCutToolDockColors.SelectedIndicatorTint,
        )
    } else {
        ToolDockItemVisualStyle(
            background = VyroCutToolDockColors.InactiveItemBackground,
            iconTint = VyroCutToolDockColors.InactiveIconTint,
            labelStyle = VyroCutToolDockTypography.LabelStyle,
            indicatorTint = VyroCutToolDockColors.InactiveIndicatorTint,
        )
    }

/**
 * Editor header, preview, transport and timeline-control geometry.
 * Values intentionally preserve the current Compose layout while centralizing
 * repeated styling literals for safe future refinement.
 */
internal object VyroCutEditorChromeMetrics {
    const val HorizontalContentPaddingDp = VyroCutInsets.StandardHorizontalDp
    const val ProjectNavigationButtonHorizontalPaddingDp = VyroCutSpacing.XSmallDp
    const val ProjectNavigationButtonVerticalPaddingDp = VyroCutSpacing.NoneDp
    val ProjectNavigationButtonContentPadding = PaddingValues(
        horizontal = ProjectNavigationButtonHorizontalPaddingDp.dp,
        vertical = ProjectNavigationButtonVerticalPaddingDp.dp,
    )
    const val TimelineZoomButtonHorizontalPaddingDp = ProjectNavigationButtonHorizontalPaddingDp
    const val BrandIconSizeDp = 28
    const val SaveActionIconSizeDp = 24
    const val BrandTitleStartPaddingDp = VyroCutSpacing.ComfortableDp
    const val PreviewCanvasCornerDp = VyroCutShapes.SmallCornerDp
    const val EmptyPreviewIconSizeDp = 38
    const val EmptyPreviewIconGapDp = VyroCutSpacing.CompactGapDp
    const val CompactIconButtonSizeDp = 36
    const val TransportIconSizeDp = 18
    const val TransportSeekButtonSizeDp = 48
    const val TransportSeekIconSizeDp = 24
    const val PlaybackButtonIconSizeDp = 24
    const val PlaybackSpeedButtonHorizontalPaddingDp = VyroCutSpacing.CompactInsetMediumDp
    /** Shared compact hit-area padding for the playback-speed transport action. */
    val PlaybackSpeedButtonContentPadding = PaddingValues(
        horizontal = PlaybackSpeedButtonHorizontalPaddingDp.dp,
        vertical = VyroCutSpacing.NoneDp.dp,
    )
    const val ScrubberSectionGapDp = VyroCutSpacing.XXSmallDp
    const val TimelineActionButtonHorizontalPaddingDp = VyroCutSpacing.SmallDp
    const val RelinkButtonHorizontalPaddingDp = VyroCutInsets.CompactInsetDp
}

/** Semantic icon tints for the editor header's brand and save actions. */
internal object VyroCutEditorHeaderIconColors {
    val BrandIconTint = VyroCutPalette.Accent
    val SaveActionIconTint = VyroCutPalette.Accent
}

/** Accent text treatments used by editor project navigation and project selection. */
internal object VyroCutEditorHeaderTypography {
    val BrandTitleStyle = TextStyle(
        color = VyroCutPalette.TextPrimary,
        fontSize = VyroCutTypography.BrandSp.sp,
        fontWeight = VyroCutTypography.StrongWeight,
    )
    val NavigationStyle = TextStyle(
        color = VyroCutPalette.Accent,
        fontSize = VyroCutTypography.SmallBodySp.sp,
    )
    // Keep the project-name button on its Material default size; only its semantic accent is shared.
    val ProjectNameStyle = TextStyle(color = VyroCutPalette.Accent)
}

/** Enabled and disabled transport icon colors remain distinct and testable. */
internal object VyroCutEditorTransportColors {
    val EnabledIconTint = VyroCutPalette.Accent
    val DisabledIconTint = VyroCutPalette.TextMuted
}

internal fun editorTransportIconTint(enabled: Boolean): Color =
    if (enabled) VyroCutEditorTransportColors.EnabledIconTint
    else VyroCutEditorTransportColors.DisabledIconTint

/** Canonical label style for the transport playback-speed control. */
internal object VyroCutEditorTransportTypography {
    val PlaybackSpeedLabelStyle = TextStyle(
        color = VyroCutPalette.Accent,
        fontSize = VyroCutTypography.LabelSp.sp,
    )
}

/** Canonical position/duration styles for the editor's project scrubber. */
internal object VyroCutEditorScrubberTypography {
    val PositionStyle = TextStyle(
        color = VyroCutPalette.AccentSoft,
        fontSize = VyroCutTimelineRulerMetrics.LabelFontSp.sp,
        fontWeight = VyroCutTypography.StrongWeight,
        fontFamily = VyroCutTypography.MonospaceFamily,
    )
    val DurationStyle = TextStyle(
        color = VyroCutPalette.TextMuted,
        fontSize = VyroCutTimelineRulerMetrics.LabelFontSp.sp,
        fontWeight = VyroCutTypography.MediumWeight,
        fontFamily = VyroCutTypography.MonospaceFamily,
    )
}

/**
 * Responsive editor layout thresholds and sizing rules. Keep these values in
 * the shared design system so compact-window and accessibility behaviour can
 * be tuned without scattering breakpoints across screen logic.
 */
internal object VyroCutEditorLayoutMetrics {
    const val MinPreviewHeightDp = 112
    const val MinCompactPreviewHeightDp = 88
    const val MinTightPreviewHeightDp = 100
    const val MaxCompactPreviewHeightDp = 112
    const val MaxTightPreviewHeightDp = 144
    const val MaxPreviewHeightDp = 168

    const val TightWindowHeightDp = 520
    const val CompactWindowHeightDp = 600
    const val CompactWindowWidthDp = 440
    const val NarrowWindowHorizontalContentPaddingThresholdDp = 360
    const val NarrowWindowHorizontalContentPaddingDp = 6
    const val HeaderBrandTitleMinimumWindowWidthDp = 320
    const val HeaderBrandTitleFontScaleWidthGrowthDp = 96
    const val ProjectNavigationLabelMinimumWindowWidthDp = 360
    const val ProjectNavigationLabelFontScaleWidthGrowthDp = 32
    const val HeaderBrandTitleMaxFontScale = VyroCutAccessibilityMetrics.MaxSupportedFontScale
    // Below this width, move the two 5-second seek actions into an overflow menu.
    // This keeps the primary transport controls visible without horizontal scrolling.
    const val TransportControlsMinimumWindowWidthDp = 340
    const val TransportControlsFontScaleWidthGrowthDp = 40
    const val RelinkActionExtraWidthDp = 64
    const val ClipActionStandardLabelMinWidthDp = 680
    const val ClipActionControlsMinimumContentWidthDp = 336
    const val ClipActionControlsFontScaleWidthGrowthDp = 48
    const val ClipActionIconOnlyFontScaleThreshold = 2f
    // Move timeline history labels into the clip-action menu before the header row gets cramped.
    const val TimelineHistoryActionsInlineMinimumWindowWidthDp = 400
    const val TimelineHistoryActionsFontScaleWidthGrowthDp = 48
    const val PreviewInlineSubtitleMaxLines = 1
    const val PreviewStackedSubtitleMaxLines = 2
    const val LargeFontScaleThreshold = 1.15f
    const val PreviewReductionPerFontScale = 0.30f
    const val MaxFontScalePreviewReduction = 0.12f
    const val LayoutFallbackWindowHeightDp = 560
    const val LayoutFallbackWindowWidthDp = CompactWindowWidthDp - 1

    const val TightSectionSpacingDp = VyroCutSpacing.TightItemGapDp
    const val TightContentPaddingVerticalDp = 2
    const val CompactSectionSpacingDp = 4
    const val DefaultSectionSpacingDp = 6
}

/**
 * Vertical allocation for the fixed editor workspace.
 * These bounds preserve the current panel-open and panel-closed composition;
 * changing them should be paired with window-size regression coverage.
 */
internal object VyroCutEditorWorkspaceMetrics {
    const val ViewportMinimumScaleReferenceHeightDp = VyroCutEditorLayoutMetrics.TightWindowHeightDp
    const val ViewportAbsoluteMinimumHeightDp = 48
    const val ExpandedToolTimelineViewportFraction = 0.14f
    const val DefaultTimelineViewportFraction = 0.20f
    const val ExpandedToolTimelineViewportMinHeightDp = 88
    const val DefaultTimelineViewportMinHeightDp = 112
    const val ExpandedToolTimelineViewportMaxHeightDp = 144
    const val DefaultTimelineViewportMaxHeightDp = 240
    // Give the active contextual panel a larger bounded viewport; the
    // existing preview reduction funds this space without shrinking controls.
    const val ToolPanelViewportFraction = 0.20f
    // Larger accessibility text increases panel content height; grow its cap
    // only when the window can provide the additional viewport.
    const val ToolPanelViewportFontScaleFractionGrowth = 0.015f
    const val ToolPanelViewportMinHeightDp = 96
    const val ToolPanelViewportMaxHeightDp = 176
    const val ToolPanelViewportMaxFontScaleGrowthDp = 32
    const val ExpandedToolPreviewReductionFraction = 0.04f
    const val ExpandedToolPreviewReductionMinDp = 12
    // Allow the preview to yield space to an expanded tool panel on short windows.
    const val ExpandedToolPreviewMinimumHeightDp = 64
}

/**
 * Geometry for the video import/split/trim action row.
 * Values preserve the current button spacing and corner shape.
 */
internal object VyroCutClipActionMetrics {
    const val ButtonGapDp = VyroCutSpacing.CompactGapDp
    const val ButtonCornerDp = VyroCutShapes.CompactPanelCornerDp
    const val CompactButtonHorizontalPaddingDp = VyroCutInsets.CompactInsetDp
    const val StandardButtonHorizontalPaddingDp = 24
    const val ButtonVerticalPaddingDp = VyroCutSpacing.MediumSmallDp
    const val CompactIconSizeDp = 16
    const val StandardIconSizeDp = 24
}

/**
 * Home-screen-specific geometry retained as semantic tokens during styling
 * consolidation. Values intentionally match the existing Compose layout.
 */
internal object VyroCutHomeMetrics {
    const val ProjectListItemGapDp = 14
    const val SearchFieldHeightDp = 50
    const val SearchPlaceholderSp = VyroCutTypography.SmallBodySp
    const val SearchIconSizeDp = 18
    const val ImportButtonSizeDp = 42
    const val ImportIconSizeDp = 27
    const val OfflineBannerHorizontalPaddingDp = 13
    const val OfflineBannerVerticalPaddingDp = VyroCutSpacing.ComfortableDp
    const val OfflineIndicatorSizeDp = 7
    const val HeroCardHeightDp = 176
    const val HeroCardHorizontalPaddingDp = 18
    const val HeroIconCornerDp = 14
    const val HeroIconPaddingDp = 13
    const val HeroIconSizeDp = 34
    const val HeroTitleGapDp = VyroCutSpacing.MediumSmallDp
    const val SortIconSizeDp = 17
    const val SortLabelGapDp = VyroCutSpacing.CompactInsetMediumDp
    const val EmptyStateVerticalPaddingDp = 30
    const val EmptyStateIconSizeDp = 38
    const val ProjectCardCornerDp = 13
    const val ProjectCardPaddingDp = 11
    const val ProjectThumbnailWidthDp = 76
    const val ProjectThumbnailHeightDp = 68
    const val ProjectThumbnailIconSizeDp = 27
    const val ProjectBadgeCornerDp = 3
    const val ProjectBadgeHorizontalPaddingDp = VyroCutSpacing.CompactInsetMediumDp
    const val ProjectBadgeVerticalPaddingDp = VyroCutSpacing.XXSmallDp
}

/**
 * Effects-panel layout and tracking metrics. These values intentionally match
 * the existing editor panel so token adoption does not alter its geometry.
 */
internal object VyroCutEffectsPanelMetrics {
    const val HorizontalPaddingDp = VyroCutPanelMetrics.StandardHorizontalPaddingDp
    const val VerticalPaddingDp = VyroCutPanelMetrics.ComfortableVerticalPaddingDp
    const val SectionItemGapDp = VyroCutSpacing.SmallDp
    const val SectionGapDp = VyroCutSpacing.CompactGapDp
    const val AddActionIconSizeDp = 16
    const val ResetButtonHorizontalPaddingDp = VyroCutInsets.CompactInsetDp
    const val ResetButtonVerticalPaddingDp = VyroCutSpacing.NoneDp
    const val HeaderFontSizeSp = VyroCutPanelHeaderMetrics.StandardFontSizeSp
    const val HeaderLetterSpacingSp = VyroCutPanelHeaderMetrics.LetterSpacingSp
    const val CategoryLetterSpacingSp = VyroCutTypography.PanelCategoryLetterSpacingSp
    const val TimedPresetChipGapDp = VyroCutSpacing.SmallDp
    const val PresetDescriptionFontSizeSp = VyroCutTypography.CaptionSp
    /** Effect category chips retain the established compact caption scale. */
    val CategoryChipLabelStyle = TextStyle(fontSize = VyroCutTypography.CaptionSp.sp)
    /** Preset chips use the standard compact label scale. */
    val PresetChipLabelStyle = TextStyle(fontSize = VyroCutTypography.LabelSp.sp)
    /** Reset and bulk-apply actions share the compact caption scale. */
    val ActionLabelStyle = TextStyle(fontSize = VyroCutTypography.CaptionSp.sp)
    /** Reset/remove labels share the compact caption size while inheriting Material button color and weight. */
    val SelectedEffectActionLabelStyle = ActionLabelStyle
    /** Original/reset action uses the same compact caption treatment as other effect actions. */
    val OriginalActionLabelStyle = ActionLabelStyle
    /** Shared muted caption treatment for both creative-effect preset descriptions. */
    val PresetDescriptionStyle = TextStyle(
        color = VyroCutPalette.TextMuted,
        fontSize = PresetDescriptionFontSizeSp.sp,
    )
}

/**
 * Filters and Adjust panel geometry. Values preserve the current editor layout
 * while moving repeated styling literals into the shared design system.
 */
internal object VyroCutVisualPanelMetrics {
    const val HorizontalPaddingDp = VyroCutPanelMetrics.StandardHorizontalPaddingDp
    const val VerticalPaddingDp = VyroCutPanelMetrics.CompactVerticalPaddingDp
    const val SectionGapDp = VyroCutSpacing.MediumSmallDp
    const val HeaderFontSizeSp = VyroCutPanelHeaderMetrics.StandardFontSizeSp
    const val HeaderLetterSpacingSp = VyroCutPanelHeaderMetrics.LetterSpacingSp
    const val ResetButtonHorizontalPaddingDp = VyroCutInsets.CompactInsetDp
    const val ResetButtonVerticalPaddingDp = VyroCutSpacing.NoneDp
}

/**
 * Aspect-ratio and canvas-background panel geometry. These tokens preserve the
 * existing panel dimensions while keeping its spacing in the shared system.
 */
internal object VyroCutCanvasPanelMetrics {
    const val HorizontalPaddingDp = VyroCutPanelMetrics.StandardHorizontalPaddingDp
    const val VerticalPaddingDp = VyroCutPanelMetrics.CompactVerticalPaddingDp
    const val SectionGapDp = VyroCutSpacing.SmallDp
}

/**
 * Text-overlay panel geometry and typography. Values preserve the current
 * editor panel while moving repeated styling literals into shared tokens.
 */
internal object VyroCutTextPanelMetrics {
    const val HorizontalPaddingDp = VyroCutPanelMetrics.StandardHorizontalPaddingDp
    const val VerticalPaddingDp = VyroCutPanelMetrics.StandardVerticalPaddingDp
    const val SectionGapDp = VyroCutSpacing.CompactPanelSectionGapDp
    const val HeaderFontSizeSp = VyroCutPanelHeaderMetrics.CompactFontSizeSp
    const val HeaderLetterSpacingSp = VyroCutPanelHeaderMetrics.LetterSpacingSp
    const val HelperFontSizeSp = VyroCutTypography.CaptionSp
    const val CaptionFontSizeSp = VyroCutTypography.ToolLabelSp
    const val ChipGapDp = VyroCutSpacing.CompactGapDp
    const val ChipLabelFontSizeSp = VyroCutTypography.CaptionSp
}

/** Canonical strong labels for text-overlay size, position, and timing controls. */
internal object VyroCutTextPanelTypography {
    val ParameterLabelStyle = TextStyle(
        color = VyroCutPalette.TextMuted,
        fontSize = VyroCutTextPanelMetrics.CaptionFontSizeSp.sp,
        fontWeight = VyroCutTypography.StrongWeight,
    )
}

/**
 * Sticker-overlay panel metrics. Generic spacing, shapes, and typography reuse
 * the shared scales; these tokens cover only the panel's existing unique values.
 */
/** Semantic surfaces for sticker-layer selection; preserve the current card treatment. */
internal object VyroCutStickerPanelColors {
    val SelectedLayerBackground = VyroCutPalette.SurfaceSelected
    val UnselectedLayerBackground = VyroCutPalette.Background
}

internal object VyroCutStickerPanelMetrics {
    const val HorizontalPaddingDp = VyroCutPanelMetrics.StandardHorizontalPaddingDp
    const val VerticalPaddingDp = VyroCutPanelMetrics.ComfortableVerticalPaddingDp
    const val SectionItemGapDp = VyroCutSpacing.SmallDp
    const val PickerGroupGapDp = VyroCutSpacing.XSmallDp
    const val ChipGapDp = VyroCutSpacing.CompactGapDp
    const val LayerVerticalPaddingDp = VyroCutInsets.CompactInsetDp
    const val LayerContentHorizontalPaddingDp = VyroCutSpacing.SmallDp
    const val LayerTitleIconGapDp = VyroCutSpacing.SmallDp
    const val LayerItemGapDp = VyroCutSpacing.TightItemGapDp
    const val SymbolChipFontSizeSp = 19
    const val LayerSymbolFontSizeSp = 20
    const val AssetIconSizeDp = 18
    const val LayerAssetIconSizeDp = 24
    const val CompactActionButtonHorizontalPaddingDp = VyroCutInsets.CompactInsetDp
    /** Shared compact action hit-area inset for sticker-layer actions. */
    val CompactActionButtonContentPadding = PaddingValues(
        horizontal = CompactActionButtonHorizontalPaddingDp.dp,
        vertical = VyroCutSpacing.NoneDp.dp,
    )
    const val RemoveButtonHorizontalPaddingDp = CompactActionButtonHorizontalPaddingDp
}

/** Canonical muted, compact section labels used by the sticker layer panel. */
internal object VyroCutPanelTypography {
    /** Shared muted, compact, strong label style used across editor panels. */
    val MutedStrongLabelStyle = TextStyle(
        color = VyroCutPalette.TextMuted,
        fontSize = VyroCutTypography.ToolLabelSp.sp,
        fontWeight = VyroCutTypography.StrongWeight,
    )
}

/** Shared parameter label/value typography for effects and visual adjustments. */
internal object VyroCutPanelParameterTypography {
    /** Caption-size reset actions share a style while inheriting Material color and weight. */
    val ResetActionLabelStyle = TextStyle(fontSize = VyroCutTypography.CaptionSp.sp)

    val MutedLabelStyle = TextStyle(
        color = VyroCutPalette.TextMuted,
        fontSize = VyroCutTypography.LabelSp.sp,
    )
    val AccentValueStyle = TextStyle(
        color = VyroCutPalette.Accent,
        fontSize = VyroCutTypography.LabelSp.sp,
    )
}

/** Muted caption style for explanatory copy across editor surfaces. */
internal object VyroCutEditorHelperTypography {
    val MutedCaptionStyle = TextStyle(
        color = VyroCutPalette.TextMuted,
        fontSize = VyroCutTypography.CaptionSp.sp,
        fontWeight = VyroCutTypography.RegularWeight,
    )

    /** Compact muted helper text; weight remains inherited as before. */
    val MutedToolLabelStyle = TextStyle(
        color = VyroCutPalette.TextMuted,
        fontSize = VyroCutTypography.ToolLabelSp.sp,
    )
}

internal object VyroCutStickerPanelTypography {
    val MutedSectionLabelStyle = VyroCutPanelTypography.MutedStrongLabelStyle

    /** Compact label style shared by sticker category and asset chips. */
    val FilterChipLabelStyle = TextStyle(fontSize = VyroCutTypography.ToolLabelSp.sp)

    /** Primary caption style shared by sticker layer names and action labels. */
    val LayerLabelStyle = TextStyle(
        color = VyroCutPalette.TextPrimary,
        fontSize = VyroCutTypography.CaptionSp.sp,
    )

    /** Destructive sticker-layer action keeps danger color and compact caption size together. */
    val DangerActionLabelStyle = TextStyle(
        color = VyroCutPalette.Danger,
        fontSize = VyroCutTypography.CaptionSp.sp,
    )
}

/**
 * Audio tool panel metrics. Shared shape, spacing, and typography scales are
 * reused where possible; these values preserve the current Audio panel geometry.
 */
internal object VyroCutAudioPanelMetrics {
    const val PanelHorizontalPaddingDp = VyroCutPanelMetrics.StandardHorizontalPaddingDp
    const val LaneSectionGapDp = VyroCutSpacing.CompactPanelSectionGapDp
    const val LaneChipGapDp = VyroCutSpacing.CompactGapDp
    const val ClipCardCornerDp = 6
    const val ClipCardVerticalPaddingDp = VyroCutInsets.CompactInsetDp
    const val DeleteButtonSizeDp = 32
    const val DeleteIconSizeDp = 17
    const val ClipVolumePanelVerticalPaddingDp = VyroCutPanelMetrics.CompactVerticalPaddingDp
    const val ClipVolumeSectionGapDp = VyroCutSpacing.CompactInsetMediumDp
    const val MuteButtonHorizontalPaddingDp = VyroCutInsets.CompactInsetDp
    const val ActionButtonHorizontalPaddingDp = VyroCutSpacing.XSmallDp
    const val HeaderFontSizeSp = VyroCutPanelHeaderMetrics.CompactFontSizeSp
    const val HeaderLetterSpacingSp = VyroCutPanelHeaderMetrics.LetterSpacingSp

    /** Strong primary labels for Audio tool parameter rows. */
    val ParameterLabelStyle = TextStyle(
        color = VyroCutPalette.TextPrimary,
        fontSize = VyroCutTypography.ToolLabelSp.sp,
        fontWeight = VyroCutTypography.StrongWeight,
    )

    /** Numeric and time values shown beside Audio tool controls. */
    val ValueTextStyle = TextStyle(
        color = VyroCutPalette.Accent,
        fontSize = VyroCutTypography.CaptionSp.sp,
    )

    /** Clip volume and fade values retain the existing 11 sp accent treatment. */
    val ClipVolumeValueTextStyle = ValueTextStyle.copy(
        fontSize = VyroCutTypography.LabelSp.sp,
    )

    /** Compact action labels share the caption scale while inheriting Material's normal foreground. */
    val ActionLabelStyle = TextStyle(
        fontSize = VyroCutTypography.CaptionSp.sp,
    )

    /** Destructive audio actions retain the same compact scale with semantic danger color. */
    val DangerActionLabelStyle = ActionLabelStyle.copy(
        color = VyroCutPalette.Danger,
    )
}

/**
 * Export settings and progress-card geometry. Values preserve the current
 * export controls while keeping their repeated spacing and card dimensions
 * in the shared design system.
 */
internal object VyroCutExportPanelMetrics {
    // Section labels and the size-summary label share the same canonical style.
    val SettingsLabelColor = VyroCutPalette.TextMuted
    const val SettingsLabelFontSizeSp = VyroCutTypography.ToolLabelSp

    val SettingsSectionLabelStyle = VyroCutPanelTypography.MutedStrongLabelStyle
    val SizeSummaryLabelStyle = SettingsSectionLabelStyle

    /** Primary export summary text uses one compact, emphasized style. */
    val PrimarySummaryTextStyle = TextStyle(
        color = VyroCutPalette.TextPrimary,
        fontSize = VyroCutTypography.CaptionSp.sp,
        fontWeight = VyroCutTypography.EmphasisWeight,
    )

    val SizeSummaryValueStyle = TextStyle(
        color = VyroCutPalette.TextPrimary,
        fontSize = VyroCutTypography.CaptionSp.sp,
        fontWeight = VyroCutTypography.RegularWeight,
    )

    /** Muted explanatory copy inherits canonical label color and size, changing only weight. */
    val SettingsHelperTextStyle = SettingsSectionLabelStyle.copy(
        fontWeight = VyroCutTypography.RegularWeight,
    )

    const val SettingsRowGapDp = VyroCutSpacing.SmallDp
    const val SizeSummaryGapDp = VyroCutSpacing.XXSmallDp
    const val PresetChipGapDp = VyroCutSpacing.CompactGapDp
    /** Preset labels inherit Material colors/weight while sharing the compact caption size. */
    val PresetChipLabelStyle = TextStyle(fontSize = VyroCutTypography.CaptionSp.sp)
    /** Export status stage and value labels share size while retaining distinct emphasis. */
    val ProgressStageLabelStyle = TextStyle(
        fontSize = VyroCutTypography.LabelSp.sp,
        fontWeight = VyroCutTypography.EmphasisWeight,
    )
    val ProgressValueStyle = TextStyle(
        fontSize = VyroCutTypography.LabelSp.sp,
        fontWeight = VyroCutTypography.StrongWeight,
    )
    /** Phase labels retain distinct emphasis while sharing the canonical compact type scale. */
    val ProgressPhaseActiveLabelStyle = TextStyle(
        fontSize = VyroCutTypography.ToolLabelSp.sp,
        fontWeight = VyroCutTypography.StrongWeight,
    )
    val ProgressPhaseInactiveLabelStyle = TextStyle(
        fontSize = VyroCutTypography.ToolLabelSp.sp,
        fontWeight = VyroCutTypography.MediumWeight,
    )
    const val ProgressCardSectionGapDp = VyroCutSpacing.SmallDp
    const val ProgressPhaseGapDp = VyroCutSpacing.SmallDp
    const val ProgressPhaseLabelGapDp = 3
    const val ProgressPhaseIndicatorHeightDp = 3
    const val CompletionCardSectionGapDp = VyroCutSpacing.XSmallDp
    /** Repeated completion-card metadata headings share one muted emphasized caption style. */
    val CompletionSectionLabelStyle = TextStyle(
        color = VyroCutPalette.TextMuted,
        fontSize = VyroCutTypography.CaptionSp.sp,
        fontWeight = VyroCutTypography.StrongWeight,
    )
    const val CardCornerDp = VyroCutShapes.CompactPanelCornerDp
    const val CardPaddingDp = 12
}


/**
 * Timeline panel spacing and insets. These values preserve the existing
 * timeline composition while keeping its repeated geometry centrally editable.
 */
internal object VyroCutTimelinePanelMetrics {
    const val EmptyStateSectionGapDp = VyroCutSpacing.CompactGapDp
    const val EmptyStateVerticalPaddingDp = 18
    const val TrackVerticalGapDp = VyroCutSpacing.CompactGapDp
    const val VideoClipContentPaddingDp = 3
    const val ClipMetaBadgeHorizontalPaddingDp = VyroCutSpacing.XSmallDp
    const val ClipMetaBadgeVerticalPaddingDp = VyroCutSpacing.XXSmallDp
    const val TextOverlaySegmentHorizontalPaddingDp = VyroCutInsets.CompactInsetDp
    const val StickerAddLabelHorizontalPaddingDp = VyroCutInsets.CompactInsetDp
    const val StickerAddLabelVerticalPaddingDp = VyroCutInsets.CompactInsetDp
    const val StickerSegmentHorizontalPaddingDp = VyroCutSpacing.XSmallDp
    const val AudioSegmentHorizontalPaddingDp = VyroCutSpacing.CompactInsetMediumDp
}

/**
 * Canonical timeline zoom scale and clip geometry.
 * Values preserve the current editor's zoom behavior; keep scale policy and
 * sizing limits here so the zoom controls and timeline renderer stay aligned.
 */
internal object VyroCutTimelineZoomMetrics {
    const val BasePixelsPerSecondDp = 24f
    const val ClipGapDp = VyroCutSpacing.CompactGapDp
    const val MinimumClipWidthDp = 120f
    const val MaximumClipWidthDp = 320f

    const val MinimumScale = 0.75f
    const val DefaultScale = 1f
    const val MaximumScale = 2f
    val ScaleSteps = listOf(MinimumScale, DefaultScale, 1.25f, 1.5f, 1.75f, MaximumScale)

    /** Typography shared by the zoom buttons and their percentage readout. */
    val ZoomActionLabelStyle = TextStyle(
        fontSize = VyroCutTimelineVisualMetrics.TrackDetailFontSp.sp,
    )
    val ScaleLabelStyle = TextStyle(
        color = VyroCutPalette.TextMuted,
        fontSize = VyroCutTypography.LabelSp.sp,
    )
    /** Shared compact hit-area padding for both timeline zoom actions. */
    val ZoomButtonContentPadding = PaddingValues(
        horizontal = VyroCutEditorChromeMetrics.TimelineZoomButtonHorizontalPaddingDp.dp,
        vertical = VyroCutSpacing.NoneDp.dp,
    )
}

/**
 * Shared waveform renderer metrics. The strip is used by audio lanes and the
 * Audio tool; the compact clip waveform keeps its own proportions. Values
 * intentionally preserve the existing renderers' visual output.
 */

/**
 * Canonical geometry and typography for the timeline ruler.
 *
 * Keep ruler height, tick density, and timecode-pill styling together so the
 * ruler can be refined without scattering visual constants across the editor.
 * Values preserve the existing rendered dimensions.
 */
internal object VyroCutTimelineRulerMetrics {
    const val HeightDp = 28
    const val TickCornerRadiusDp = 1
    const val LabelFontSp = VyroCutTypography.CaptionSp
    val LabelTextStyle = TextStyle(
        color = VyroCutPalette.TimelineRulerLabelText,
        fontSize = LabelFontSp.sp,
        fontFamily = VyroCutTypography.MonospaceFamily,
        fontWeight = VyroCutTypography.MediumWeight,
    )

    // Footer timecodes keep the ruler's muted, non-monospace label treatment.
    val FooterTimeStyle = TextStyle(
        color = VyroCutPalette.TextMuted,
        fontSize = LabelFontSp.sp,
    )

    const val MajorTickWidthDp = 2
    const val MinorTickWidthDp = 1
    const val MajorTickHeightDp = 10
    const val MinorTickHeightDp = 5

    const val LabelHorizontalPaddingDp = 3
    const val LabelVerticalPaddingDp = 1
    const val LabelVerticalOffsetDp = 11
    const val LabelCornerRadiusDp = 3
    val LabelContainerColor = VyroCutPalette.TimelineRulerLabelBackground
    val LabelContainerShape = RoundedCornerShape(LabelCornerRadiusDp.dp)
    val LabelContentPadding = PaddingValues(
        horizontal = LabelHorizontalPaddingDp.dp,
        vertical = LabelVerticalPaddingDp.dp,
    )
    const val LabelInterLabelGapDp = 2
    const val MinimumTickSpacingDp = VyroCutSpacing.SmallDp

    // Increase ruler detail only as the timeline zooms in.
    const val LowZoomMaximumScale = 1f
    const val MediumZoomMaximumScale = 1.5f
    const val DefaultTickIntervalMs = 1_000L
    const val DefaultMajorIntervalMs = 5_000L
    const val MediumMajorIntervalMs = 3_000L
    const val HighZoomTickIntervalMs = 500L
    const val HighZoomMajorIntervalMs = 2_000L
    const val UltraHighZoomMinimumScale = 1.75f
    const val UltraHighZoomTickIntervalMs = 250L
    const val UltraHighZoomMajorIntervalMs = 1_000L

    const val LabelGlyphWidthFactor = 0.62f
    const val LabelGapDp = VyroCutSpacing.SmallDp.toFloat()
    const val MaximumLabelCharacters = 32
}

/**
 * Timeline visual tokens shared by track rows, clip segments, and the playhead.
 * Ruler-specific geometry is owned by VyroCutTimelineRulerMetrics; these
 * compatibility aliases keep existing timeline callers source-compatible.
 */
internal object VyroCutTimelineVisualMetrics {
    const val RulerHeightDp = VyroCutTimelineRulerMetrics.HeightDp
    const val VideoTrackHeightDp = 72
    const val VideoThumbnailHeightDp = 42
    const val TextRowHeightDp = 30
    const val StickerRowHeightDp = 30
    const val SourceTrackHeightDp = 32
    const val SourceWaveformHeightDp = 22
    const val AudioLaneHeightDp = 36
    const val AudioWaveformHeightDp = 14

    // Text-to-row geometry ratios and vertical breathing room used by the
    // accessibility-aware timeline row calculator. Keep these visual factors
    // centralized so readability tuning does not alter timeline time geometry.
    const val RulerLabelHeightScaleFactor = 1.4f
    const val TimelineLabelHeightScaleFactor = 1.35f
    const val RulerExtraVerticalPaddingDp = 12
    const val VideoTrackExtraVerticalPaddingDp = 12
    const val TextRowExtraVerticalPaddingDp = 8
    const val StickerRowExtraVerticalPaddingDp = 8
    const val SourceTrackExtraVerticalPaddingDp = 8
    const val AudioLaneExtraVerticalPaddingDp = 6
    const val AudioSourceRangeLabelMinimumWidthDp = 176
    const val SelectedAudioLaneHeaderTintAlpha = 0.22f
    const val SelectedAudioLaneDotSizeDp = 8

    const val TrackLabelFontSp = VyroCutTypography.LabelSp
    const val TrackDetailFontSp = VyroCutTypography.CaptionSp
    const val TrackHeaderBadgeHorizontalPaddingDp = VyroCutInsets.CompactInsetDp
    const val TrackSegmentCornerRadiusDp = 4
    const val TrackHeaderCornerRadiusDp = TrackSegmentCornerRadiusDp
    const val VideoClipCornerRadiusDp = 5
    const val VideoClipBoundaryBorderWidthDp = 1
    const val VideoThumbnailCornerRadiusDp = 6
    const val PlayheadCapOuterCornerRadiusDp = 3
    const val PlayheadCapInnerCornerRadiusDp = 2
    const val PlayheadContentDescription = "Timeline playhead marker"
    const val MediaBadgeCornerRadiusDp = 2
    const val RulerTickCornerRadiusDp = VyroCutTimelineRulerMetrics.TickCornerRadiusDp
    const val TrackHeaderDotSizeDp = 5
    const val TrackHeaderDotGapDp = 4
    const val TrackHeaderDetailGapDp = VyroCutSpacing.SmallDp
    const val TrackHeaderInlineMinimumWidthDp = 168
    const val TrackHeaderTrailingDetailMinWidthDp = 320
    const val LaneGutterMinimumWidthDp = 64
    const val LaneGutterBaseWidthDp = 72
    const val LaneGutterMaximumWidthDp = 88
    const val LaneGutterViewportWidthFraction = 0.25f
    const val LaneLabelFontSp = VyroCutTypography.ToolLabelSp
    const val LaneLabelGlyphWidthFactor = 0.62f
    const val LaneLabelHorizontalPaddingDp = VyroCutSpacing.CompactInsetMediumDp
    const val LaneLabelDotSizeDp = 5
    const val LaneLabelDotGapDp = 4
    const val SelectedClipBorderWidthDp = 2
    const val TimedEffectTrackHeightDp = 48
    const val TimedEffectLabelHorizontalPaddingDp = VyroCutSpacing.XSmallDp
    const val TimedEffectLabelGlyphWidthFactor = 0.58f
    const val TimedEffectSelectedLabelGlyphWidthFactor = 0.64f
    // Shared edge-handle geometry for sticker overlays and timed effects.
    const val TrimHandleHitWidthDp = 48
    const val TrimHandleVisualWidthDp = 6
    const val TrimHandleVisualHeightFraction = 0.82f
    const val TrimHandleCornerRadiusDp = 2
    const val TrimHandleOutlineWidthDp = 1
    const val TrimHandleGripMarkCount = 3
    const val TrimHandleGripMarkWidthDp = 3
    const val TrimHandleGripMarkHeightDp = 1.5f
    const val TrimHandleGripMarkSpacingDp = 2f
    const val TimedEffectTrimHandleHitWidthDp = TrimHandleHitWidthDp
    const val TimedEffectTrimHandleWidthDp = TrimHandleVisualWidthDp
    const val TimedEffectTrimHandleHeightFraction = TrimHandleVisualHeightFraction
    const val TimedEffectTrimHandleCornerRadiusDp = TrimHandleCornerRadiusDp
    const val TimedEffectSelectedBorderWidthDp = SelectedClipBorderWidthDp

    const val RulerLabelFontSp = VyroCutTimelineRulerMetrics.LabelFontSp
    const val ClipLabelFontSp = VyroCutTypography.LabelSp
    const val VideoClipLabelGlyphWidthFactor = 0.58f
    // Selected labels use the bold style; budget a little more glyph width to avoid premature clipping.
    const val SelectedVideoClipLabelGlyphWidthFactor = 0.64f
    // Audio labels currently share the same measured type scale as video labels.
    // Keep separate semantic tokens so audio sizing can evolve without coupling
    // the audio policy to video-specific names.
    const val AudioClipLabelGlyphWidthFactor = VideoClipLabelGlyphWidthFactor
    const val SelectedAudioClipLabelGlyphWidthFactor = SelectedVideoClipLabelGlyphWidthFactor
    // Keep selected audio source IN/OUT metadata from consuming the full filename row.
    const val AudioClipSourceRangeMaximumWidthFraction = 0.48f
    const val VideoClipLabelMinimumCharacters = 3
    const val VideoClipLabelMaximumCharacters = 48
    const val ClipMetaFontSp = VyroCutTypography.CaptionSp
    const val StickerSymbolFontSp = VyroCutTypography.TimelineStickerSymbolSp
    const val SelectedStickerSymbolFontSp = 16

    const val PlayheadLineWidthDp = 2
    const val PlayheadOutlineWidthDp = 4
    const val PlayheadCapWidthDp = 14
    const val PlayheadCapHeightDp = 9

    const val RulerMajorTickWidthDp = VyroCutTimelineRulerMetrics.MajorTickWidthDp
    const val RulerMinorTickWidthDp = VyroCutTimelineRulerMetrics.MinorTickWidthDp
    const val RulerMajorTickHeightDp = VyroCutTimelineRulerMetrics.MajorTickHeightDp
    const val RulerMinorTickHeightDp = VyroCutTimelineRulerMetrics.MinorTickHeightDp
    const val RulerLabelHorizontalPaddingDp = VyroCutTimelineRulerMetrics.LabelHorizontalPaddingDp
    const val RulerLabelVerticalPaddingDp = VyroCutTimelineRulerMetrics.LabelVerticalPaddingDp
    const val RulerLabelVerticalOffsetDp = VyroCutTimelineRulerMetrics.LabelVerticalOffsetDp
    const val RulerLabelCornerRadiusDp = VyroCutTimelineRulerMetrics.LabelCornerRadiusDp
    const val RulerLabelInterLabelGapDp = VyroCutTimelineRulerMetrics.LabelInterLabelGapDp
    const val RulerMinimumTickSpacingDp = VyroCutTimelineRulerMetrics.MinimumTickSpacingDp

    const val RulerLabelGlyphWidthFactor = VyroCutTimelineRulerMetrics.LabelGlyphWidthFactor
    const val RulerLabelGapDp = VyroCutTimelineRulerMetrics.LabelGapDp
    const val MaximumRulerLabelCharacters = VyroCutTimelineRulerMetrics.MaximumLabelCharacters
}

/**
 * Canonical video-clip label styles for the timeline.
 * Selection changes only the semantic accent and emphasis, not the type scale.
 */
internal object VyroCutTimelineClipTypography {
    val VideoLabelStyle = TextStyle(
        color = VyroCutPalette.TextPrimary,
        fontSize = VyroCutTimelineVisualMetrics.ClipLabelFontSp.sp,
        fontWeight = VyroCutTypography.RegularWeight,
    )
    val SelectedVideoLabelStyle = VideoLabelStyle.copy(
        color = VyroCutPalette.Accent,
        fontWeight = VyroCutTypography.StrongWeight,
    )

    // Audio clip labels share the established timeline type size while keeping
    // their own semantic emphasis states for independent future tuning.
    val AudioLabelStyle = TextStyle(
        fontSize = VyroCutTimelineVisualMetrics.ClipLabelFontSp.sp,
        fontWeight = VyroCutTypography.TimelineAudioClipLabelWeight,
    )
    val SelectedAudioLabelStyle = AudioLabelStyle.copy(
        fontWeight = VyroCutTypography.TimelineSelectedAudioClipLabelWeight,
    )
}

/** Resolve the audio clip label's selected typography and dynamic waveform tint together. */
internal fun timelineAudioClipLabelStyle(isSelected: Boolean, waveformColor: Color): TextStyle =
    (if (isSelected) {
        VyroCutTimelineClipTypography.SelectedAudioLabelStyle
    } else {
        VyroCutTimelineClipTypography.AudioLabelStyle
    }).copy(color = waveformColor)

internal object VyroCutWaveformMetrics {
    const val StripDefaultHeightDp = 24f
    const val StripBaselineAlpha = 0.28f
    const val StripBaselineStrokeWidthDp = 1f
    const val StripStrokeWidthRatio = 0.58f
    // Keep compact clips readable by leaving a small gap between visible bars.
    const val StripMinimumBucketWidthDp = 1.75f
    const val StripMinimumStrokeWidthDp = 1f
    const val StripMaximumStrokeWidthDp = 3f
    const val StripMinimumBarHalfHeightDp = 1f
    // Maximum waveform half-height as a fraction of the canvas height.
    const val StripAmplitudeHeightFraction = 0.46f
    const val StripAmplitudeExponent = 0.8f

    const val ClipBaselineAlpha = 0.45f
    const val ClipBaselineStrokeWidthDp = 1f
    const val ClipBarGapDp = 1.5f
    const val ClipBarMinimumWidthDp = 1f
    const val ClipBarMinimumHeightDp = 2f
    const val ClipAmplitudeFloor = 0.06f
    const val ClipBarBaseAlpha = 0.45f
    const val ClipBarPeakAlpha = 0.55f
}

internal fun vyroCutColorScheme(): ColorScheme = darkColorScheme(
    primary = VyroCutPalette.Accent,
    onPrimary = VyroCutPalette.AccentInk,
    primaryContainer = VyroCutPalette.SurfaceSelected,
    onPrimaryContainer = VyroCutPalette.AccentSoft,
    secondary = VyroCutPalette.AccentSecondary,
    onSecondary = VyroCutPalette.AccentInk,
    background = VyroCutPalette.Background,
    onBackground = VyroCutPalette.TextPrimary,
    surface = VyroCutPalette.Surface,
    onSurface = VyroCutPalette.TextPrimary,
    surfaceVariant = VyroCutPalette.SurfaceElevated,
    onSurfaceVariant = VyroCutPalette.TextMuted,
    error = VyroCutPalette.Danger,
    onError = VyroCutPalette.OnDanger,
    outline = VyroCutPalette.Outline,
)

@Composable
internal fun VyroCutTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = vyroCutColorScheme(),
        content = content,
    )
}