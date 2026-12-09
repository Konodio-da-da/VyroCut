package com.vyrocut.app

import kotlin.math.roundToInt

// Compatibility aliases keep the pure layout API stable while the shared
// design system owns the source values and responsive breakpoints.
internal const val MIN_EDITOR_PREVIEW_HEIGHT_DP = VyroCutEditorLayoutMetrics.MinPreviewHeightDp
internal const val MIN_COMPACT_EDITOR_PREVIEW_HEIGHT_DP = VyroCutEditorLayoutMetrics.MinCompactPreviewHeightDp
internal const val MIN_TIGHT_EDITOR_PREVIEW_HEIGHT_DP = VyroCutEditorLayoutMetrics.MinTightPreviewHeightDp
internal const val MAX_COMPACT_EDITOR_PREVIEW_HEIGHT_DP = VyroCutEditorLayoutMetrics.MaxCompactPreviewHeightDp
internal const val MAX_TIGHT_EDITOR_PREVIEW_HEIGHT_DP = VyroCutEditorLayoutMetrics.MaxTightPreviewHeightDp
internal const val MAX_EDITOR_PREVIEW_HEIGHT_DP = VyroCutEditorLayoutMetrics.MaxPreviewHeightDp

internal const val EDITOR_TIGHT_WINDOW_HEIGHT_DP = VyroCutEditorLayoutMetrics.TightWindowHeightDp
internal const val EDITOR_COMPACT_WINDOW_HEIGHT_DP = VyroCutEditorLayoutMetrics.CompactWindowHeightDp
internal const val EDITOR_COMPACT_WINDOW_WIDTH_DP = VyroCutEditorLayoutMetrics.CompactWindowWidthDp
internal const val EDITOR_HEADER_BRAND_TITLE_MINIMUM_WINDOW_WIDTH_DP = VyroCutEditorLayoutMetrics.HeaderBrandTitleMinimumWindowWidthDp
internal const val EDITOR_HEADER_BRAND_TITLE_FONT_SCALE_WIDTH_GROWTH_DP = VyroCutEditorLayoutMetrics.HeaderBrandTitleFontScaleWidthGrowthDp
internal const val EDITOR_TRANSPORT_CONTROLS_MINIMUM_WINDOW_WIDTH_DP = VyroCutEditorLayoutMetrics.TransportControlsMinimumWindowWidthDp
internal const val EDITOR_TRANSPORT_CONTROLS_FONT_SCALE_WIDTH_GROWTH_DP = VyroCutEditorLayoutMetrics.TransportControlsFontScaleWidthGrowthDp
internal const val EDITOR_RELINK_ACTION_EXTRA_WIDTH_DP = VyroCutEditorLayoutMetrics.RelinkActionExtraWidthDp
internal const val EDITOR_CLIP_ACTION_STANDARD_LABEL_MIN_WIDTH_DP = VyroCutEditorLayoutMetrics.ClipActionStandardLabelMinWidthDp
internal const val EDITOR_TIMELINE_HISTORY_ACTIONS_INLINE_MINIMUM_WINDOW_WIDTH_DP = VyroCutEditorLayoutMetrics.TimelineHistoryActionsInlineMinimumWindowWidthDp
internal const val EDITOR_TIMELINE_HISTORY_ACTIONS_FONT_SCALE_WIDTH_GROWTH_DP = VyroCutEditorLayoutMetrics.TimelineHistoryActionsFontScaleWidthGrowthDp
internal const val EDITOR_PREVIEW_INLINE_SUBTITLE_MAX_LINES = VyroCutEditorLayoutMetrics.PreviewInlineSubtitleMaxLines
internal const val EDITOR_PREVIEW_STACKED_SUBTITLE_MAX_LINES = VyroCutEditorLayoutMetrics.PreviewStackedSubtitleMaxLines
internal const val EDITOR_LARGE_FONT_SCALE_THRESHOLD = VyroCutEditorLayoutMetrics.LargeFontScaleThreshold
internal const val EDITOR_PREVIEW_REDUCTION_PER_FONT_SCALE = VyroCutEditorLayoutMetrics.PreviewReductionPerFontScale
internal const val MAX_EDITOR_FONT_SCALE_PREVIEW_REDUCTION = VyroCutEditorLayoutMetrics.MaxFontScalePreviewReduction
internal const val EDITOR_LAYOUT_FALLBACK_WINDOW_HEIGHT_DP = VyroCutEditorLayoutMetrics.LayoutFallbackWindowHeightDp
internal const val EDITOR_LAYOUT_FALLBACK_WINDOW_WIDTH_DP = VyroCutEditorLayoutMetrics.LayoutFallbackWindowWidthDp

internal const val TIGHT_EDITOR_SECTION_SPACING_DP = VyroCutEditorLayoutMetrics.TightSectionSpacingDp
internal const val TIGHT_EDITOR_CONTENT_PADDING_VERTICAL_DP = VyroCutEditorLayoutMetrics.TightContentPaddingVerticalDp
internal const val COMPACT_EDITOR_SECTION_SPACING_DP = VyroCutEditorLayoutMetrics.CompactSectionSpacingDp
internal const val DEFAULT_EDITOR_SECTION_SPACING_DP = VyroCutEditorLayoutMetrics.DefaultSectionSpacingDp

/**
 * Returns a non-negative symmetric inset that cannot consume more than half
 * of the measured dimension. Shared by editor horizontal/vertical padding
 * and header width calculations during transient window collapse.
 */
internal fun boundedSymmetricInsetDp(
    availableDimensionDp: Int,
    preferredInsetDp: Int,
): Int {
    val safeDimension = availableDimensionDp.coerceAtLeast(0)
    return preferredInsetDp.coerceAtLeast(0).coerceAtMost(safeDimension / 2)
}

/** Keeps editor width calculations aligned with the shared bounded accessibility policy. */
private fun safeEditorFontScale(fontScale: Float): Float =
    normalizedAccessibilityFontScale(fontScale)

/**
 * Small, pure layout values shared by the editor screen.
 *
 * The editor chrome stays fixed. The timeline and contextual tool panel use
 * separate bounded vertical viewports so only dense content scrolls; compact
 * windows reclaim space without reducing interactive touch targets.
 */
internal data class EditorLayoutMetrics(
    val previewHeightDp: Int,
    val contentPaddingHorizontalDp: Int,
    val sectionSpacingDp: Int,
    val contentPaddingVerticalDp: Int,
    val stackPreviewMetadataAboveTransportControls: Boolean,
    val previewMetadataSubtitleMaxLines: Int,
    val useCompactClipActionLabels: Boolean,
    val clipActionControlsMinimumContentWidthDp: Int,
    val useClipActionOverflowMenu: Boolean,
    val useClipActionIconOnlyButtons: Boolean,
    val useTransportSeekOverflowMenu: Boolean,
)

/**
 * Uses the app window bounds and current font scale (not physical-device
 * dimensions) so split-screen, resized windows, and larger accessibility text
 * receive the same compact treatment as short displays.
 */
internal fun editorLayoutMetrics(
    windowHeightDp: Int,
    windowWidthDp: Int = EDITOR_LAYOUT_FALLBACK_WINDOW_WIDTH_DP,
    fontScale: Float = 1f,
    hasPreviewRelinkAction: Boolean = false,
): EditorLayoutMetrics {
    // Zero is valid measured geometry during collapse or IME-driven resizing.
    // Only negative heights use the normal fallback.
    val safeHeight = windowHeightDp.takeIf { it >= 0 }
        ?: EDITOR_LAYOUT_FALLBACK_WINDOW_HEIGHT_DP
    // A zero-width window can occur briefly during collapse/resizing.
    // Treat it as real geometry so controls compact or move into overflow;
    // only negative widths use the normal fallback.
    val safeWidth = windowWidthDp.takeIf { it >= 0 }
        ?: EDITOR_LAYOUT_FALLBACK_WINDOW_WIDTH_DP
    val safeFontScale = safeEditorFontScale(fontScale)
    val preferredContentPaddingHorizontal = if (
        safeWidth < VyroCutEditorLayoutMetrics.NarrowWindowHorizontalContentPaddingThresholdDp
    ) {
        VyroCutEditorLayoutMetrics.NarrowWindowHorizontalContentPaddingDp
    } else {
        VyroCutEditorChromeMetrics.HorizontalContentPaddingDp
    }
    // During window collapse, even the compact inset must not consume more
    // than half the measured width; otherwise the padded content area goes
    // negative and can overflow the editor's viewport.
    val contentPaddingHorizontal = boundedSymmetricInsetDp(
        availableDimensionDp = safeWidth,
        preferredInsetDp = preferredContentPaddingHorizontal,
    )
    val tight = safeHeight < EDITOR_TIGHT_WINDOW_HEIGHT_DP
    val compact = safeHeight < EDITOR_COMPACT_WINDOW_HEIGHT_DP

    val (basePreviewHeight, minimumPreviewHeight) = when {
        tight -> (safeHeight / 5).coerceIn(
            MIN_COMPACT_EDITOR_PREVIEW_HEIGHT_DP,
            MAX_COMPACT_EDITOR_PREVIEW_HEIGHT_DP,
        ) to MIN_COMPACT_EDITOR_PREVIEW_HEIGHT_DP
        compact -> (safeHeight / 5).coerceIn(
            MIN_TIGHT_EDITOR_PREVIEW_HEIGHT_DP,
            MAX_TIGHT_EDITOR_PREVIEW_HEIGHT_DP,
        ) to MIN_TIGHT_EDITOR_PREVIEW_HEIGHT_DP
        else -> (safeHeight / 5).coerceIn(
            MIN_EDITOR_PREVIEW_HEIGHT_DP,
            MAX_EDITOR_PREVIEW_HEIGHT_DP,
        ) to MIN_EDITOR_PREVIEW_HEIGHT_DP
    }

    // Larger text already stacks preview metadata above transport controls.
    // Reclaim a small amount of preview height as font scale grows, but never
    // cross the existing minimum for the current window-height class.
    val fontScalePreviewReduction = (
        (safeFontScale - EDITOR_LARGE_FONT_SCALE_THRESHOLD).coerceAtLeast(0f) *
            EDITOR_PREVIEW_REDUCTION_PER_FONT_SCALE
        ).coerceAtMost(MAX_EDITOR_FONT_SCALE_PREVIEW_REDUCTION)
    val previewHeight = (basePreviewHeight * (1f - fontScalePreviewReduction))
        .roundToInt()
        .coerceAtLeast(minimumPreviewHeight)
        // A valid short/resized window may be shorter than the usual preview
        // floor. Never let the preview's minimum exceed the measured window.
        .coerceAtMost(safeHeight)

    val sectionSpacing = when {
        tight -> TIGHT_EDITOR_SECTION_SPACING_DP
        compact -> COMPACT_EDITOR_SECTION_SPACING_DP
        else -> DEFAULT_EDITOR_SECTION_SPACING_DP
    }
    val preferredContentPaddingVertical = if (tight) {
        TIGHT_EDITOR_CONTENT_PADDING_VERTICAL_DP
    } else {
        sectionSpacing
    }
    // During vertical collapse, symmetric content padding must not consume
    // more than half the measured height on either side of the editor.
    val contentPadding = boundedSymmetricInsetDp(
        availableDimensionDp = safeHeight,
        preferredInsetDp = preferredContentPaddingVertical,
    )

    val inlineMetadataMinimumWidth = EDITOR_COMPACT_WINDOW_WIDTH_DP +
        if (hasPreviewRelinkAction) EDITOR_RELINK_ACTION_EXTRA_WIDTH_DP else 0

    val clipActionAvailableContentWidth =
        (safeWidth - 2 * contentPaddingHorizontal).coerceAtLeast(0)

    // Compare the minimum against the width available inside the editor's
    // horizontal insets, not the outer window width. Otherwise metadata can
    // stay inline even though the padded preview row is already too narrow.
    val previewContentWidth = (safeWidth - 2 * contentPaddingHorizontal).coerceAtLeast(0)
    val stackPreviewMetadata = previewContentWidth < inlineMetadataMinimumWidth ||
        safeFontScale >= EDITOR_LARGE_FONT_SCALE_THRESHOLD

    val transportControlsMinimumWindowWidthDp =
        editorTransportControlsMinimumWindowWidthDp(safeFontScale)

    // Keep the three weighted clip actions and the fixed delete target usable.
    // The window threshold includes the editor's horizontal content insets.
    val clipActionFontScaleGrowthDp = (
        (safeFontScale - 1f).coerceAtLeast(0f) *
            VyroCutEditorLayoutMetrics.ClipActionControlsFontScaleWidthGrowthDp
        ).roundToInt().coerceAtLeast(0)
    val clipActionMinimumContentWidthDp =
        VyroCutEditorLayoutMetrics.ClipActionControlsMinimumContentWidthDp +
            clipActionFontScaleGrowthDp
    val clipActionMinimumWindowWidthDp =
        clipActionMinimumContentWidthDp + 2 * contentPaddingHorizontal

    return EditorLayoutMetrics(
        previewHeightDp = previewHeight,
        contentPaddingHorizontalDp = contentPaddingHorizontal,
        sectionSpacingDp = sectionSpacing,
        contentPaddingVerticalDp = contentPadding,
        stackPreviewMetadataAboveTransportControls = stackPreviewMetadata,
        previewMetadataSubtitleMaxLines = when {
            // On tight-height windows, keep the subtitle to one line so the
            // stacked metadata does not consume space needed by the editor.
            tight -> EDITOR_PREVIEW_INLINE_SUBTITLE_MAX_LINES
            stackPreviewMetadata -> EDITOR_PREVIEW_STACKED_SUBTITLE_MAX_LINES
            else -> EDITOR_PREVIEW_INLINE_SUBTITLE_MAX_LINES
        },
        useCompactClipActionLabels =
            clipActionAvailableContentWidth < EDITOR_CLIP_ACTION_STANDARD_LABEL_MIN_WIDTH_DP ||
                safeFontScale >= EDITOR_LARGE_FONT_SCALE_THRESHOLD,
        clipActionControlsMinimumContentWidthDp = clipActionMinimumContentWidthDp,
        useClipActionOverflowMenu = safeWidth < clipActionMinimumWindowWidthDp,
        useClipActionIconOnlyButtons = safeWidth < clipActionMinimumWindowWidthDp &&
            safeFontScale >= VyroCutEditorLayoutMetrics.ClipActionIconOnlyFontScaleThreshold,
        useTransportSeekOverflowMenu = safeWidth < transportControlsMinimumWindowWidthDp,
    )
}

/**
 * Returns the minimum window width for the transport row at the current
 * accessibility font scale. The same bounded scale is used by the editor
 * layout calculation and can be regression-tested without Compose rendering.
 */
internal fun editorTransportControlsMinimumWindowWidthDp(fontScale: Float): Int {
    val safeFontScale = safeEditorFontScale(fontScale)
    val fontScaleGrowthDp = (
        (safeFontScale - 1f).coerceAtLeast(0f) *
            EDITOR_TRANSPORT_CONTROLS_FONT_SCALE_WIDTH_GROWTH_DP
        ).roundToInt().coerceAtLeast(0)
    return EDITOR_TRANSPORT_CONTROLS_MINIMUM_WINDOW_WIDTH_DP + fontScaleGrowthDp
}

/**
 * Returns the width available to the editor header after its parent applies
 * symmetric horizontal content insets. Header breakpoints must use this inner
 * width so the project name does not lose space before the back label/wordmark
 * compact.
 */
internal fun editorHeaderAvailableWidthDp(
    windowWidthDp: Int,
    horizontalContentPaddingDp: Int,
): Int {
    // A measured zero-width header is valid during window collapse/resizing.
    // Keep it at zero so navigation and branding compact instead of using a
    // normal-width fallback; only negative widths indicate invalid input.
    val safeWidth = windowWidthDp.takeIf { it >= 0 }
        ?: EDITOR_LAYOUT_FALLBACK_WINDOW_WIDTH_DP
    val safePadding = boundedSymmetricInsetDp(
        availableDimensionDp = safeWidth,
        preferredInsetDp = horizontalContentPaddingDp,
    )
    return safeWidth - 2 * safePadding
}

/**
 * Keeps the project title readable in compact windows. The back button
 * collapses to its chevron before its text competes with the project action;
 * the Compose button retains a full semantic description. Font-scale growth
 * follows the shared 4x accessibility range.
 */
/**
 * Moves Undo/Redo into the timeline's existing overflow menu when the header
 * cannot comfortably retain its history labels. Uses the same bounded font
 * scale as the other editor breakpoints.
 */
internal fun editorTimelineHistoryActionsUseOverflowMenu(
    windowWidthDp: Int,
    fontScale: Float = 1f,
): Boolean {
    val safeWidth = windowWidthDp.takeIf { it >= 0 }
        ?: EDITOR_LAYOUT_FALLBACK_WINDOW_WIDTH_DP
    val safeFontScale = safeEditorFontScale(fontScale)
    val fontScaleGrowthDp = (
        (safeFontScale - 1f).coerceAtLeast(0f) *
            EDITOR_TIMELINE_HISTORY_ACTIONS_FONT_SCALE_WIDTH_GROWTH_DP
        ).roundToInt().coerceAtLeast(0)
    val requiredInlineWidthDp =
        EDITOR_TIMELINE_HISTORY_ACTIONS_INLINE_MINIMUM_WINDOW_WIDTH_DP + fontScaleGrowthDp
    return safeWidth < requiredInlineWidthDp
}

internal fun editorHeaderShowsProjectNavigationLabel(
    availableWidthDp: Int,
    fontScale: Float = 1f,
): Boolean {
    // Zero is a valid remaining width for an extremely narrow resized window.
    // Only negative values represent invalid input and use the safe fallback.
    val safeWidth = availableWidthDp.takeIf { it >= 0 }
        ?: EDITOR_LAYOUT_FALLBACK_WINDOW_WIDTH_DP
    val safeFontScale = safeEditorFontScale(fontScale)
    val fontScaleGrowth = (
        (safeFontScale - 1f) *
            VyroCutEditorLayoutMetrics.ProjectNavigationLabelFontScaleWidthGrowthDp
        ).roundToInt().coerceAtLeast(0)
    val requiredWidth =
        VyroCutEditorLayoutMetrics.ProjectNavigationLabelMinimumWindowWidthDp + fontScaleGrowth
    return safeWidth >= requiredWidth
}

/**
 * Keeps the project title action readable in compact windows. The brand
 * wordmark yields space before the project action is forced below its
 * minimum useful width. Font-scale growth follows the shared 4x
 * accessibility range.
 */
internal fun editorHeaderShowsBrandTitle(
    availableWidthDp: Int,
    fontScale: Float = 1f,
): Boolean {
    // Zero is a valid remaining width for an extremely narrow resized window.
    // Only negative values represent invalid input and use the safe fallback.
    val safeWidth = availableWidthDp.takeIf { it >= 0 }
        ?: EDITOR_LAYOUT_FALLBACK_WINDOW_WIDTH_DP
    val safeFontScale = safeEditorFontScale(fontScale)
    val fontScaleGrowth = (
        (safeFontScale - 1f) * EDITOR_HEADER_BRAND_TITLE_FONT_SCALE_WIDTH_GROWTH_DP
    ).roundToInt().coerceAtLeast(0)
    val requiredWidth = EDITOR_HEADER_BRAND_TITLE_MINIMUM_WINDOW_WIDTH_DP + fontScaleGrowth
    return safeWidth >= requiredWidth
}

/** Kept as a small compatibility helper for callers that only need the preview height. */
internal fun editorPreviewHeightDp(windowHeightDp: Int): Int =
    editorLayoutMetrics(windowHeightDp).previewHeightDp


/**
 * Bounded vertical regions keep the editor chrome fixed while only
 * timeline/tool content scrolls. Their minimum viewport floors scale down
 * below the tight-window breakpoint so short windows do not reserve the
 * normal-height minimum before the rest of the editor is measured.
 */
internal enum class EditorWorkspacePrimaryScrollableRegion {
    TIMELINE,
    TOOL_PANEL,
}

internal data class EditorWorkspaceVerticalMetrics(
    val timelineViewportMaxHeightDp: Int,
    val toolPanelMaxHeightDp: Int,
    val previewHeightReductionDp: Int,
    /** Gives the active editing surface the remaining bounded column height. */
    val primaryScrollableRegion: EditorWorkspacePrimaryScrollableRegion,
)

/**
 * Scales a viewport's preferred minimum with short window heights. The
 * absolute floor keeps the scroll region usable; at and above the reference
 * height the existing minimum is preserved exactly.
 */
private fun scaledWorkspaceViewportMinimumHeightDp(
    minimumHeightDp: Int,
    windowHeightDp: Int,
): Int {
    val scale = (
        windowHeightDp.toFloat() /
            VyroCutEditorWorkspaceMetrics.ViewportMinimumScaleReferenceHeightDp
        ).coerceIn(0f, 1f)
    return (minimumHeightDp * scale)
        .roundToInt()
        .coerceAtLeast(VyroCutEditorWorkspaceMetrics.ViewportAbsoluteMinimumHeightDp)
}

/** Returns the proportional viewport cap without forcing a full-size minimum onto short windows. */
private fun workspaceViewportMaxHeightDp(
    windowHeightDp: Int,
    fraction: Float,
    minimumHeightDp: Int,
    maximumHeightDp: Int,
): Int {
    // A viewport cannot be taller than the available window, even when the
    // absolute minimum would normally be 48dp. Keep the lower bound feasible
    // before calling coerceIn so extreme resized windows remain well-defined.
    val availableHeightDp = windowHeightDp.coerceAtLeast(0)
    val maximumAllowedHeightDp = minOf(
        maximumHeightDp.coerceAtLeast(0),
        availableHeightDp,
    )
    val scaledMinimum = scaledWorkspaceViewportMinimumHeightDp(
        minimumHeightDp = minimumHeightDp,
        windowHeightDp = availableHeightDp,
    ).coerceAtMost(maximumAllowedHeightDp)
    return (availableHeightDp * fraction)
        .roundToInt()
        .coerceIn(scaledMinimum, maximumAllowedHeightDp)
}

internal fun editorWorkspaceVerticalMetrics(
    windowHeightDp: Int,
    hasExpandedToolPanel: Boolean,
    fontScale: Float = 1f,
): EditorWorkspaceVerticalMetrics {
    // A measured zero-height window is valid during collapse/resizing; keep
    // both scroll viewport caps at zero until the window receives space.
    val safeHeight = windowHeightDp.takeIf { it >= 0 } ?: EDITOR_LAYOUT_FALLBACK_WINDOW_HEIGHT_DP
    val safeFontScale = safeEditorFontScale(fontScale)
    val timelineFraction = if (hasExpandedToolPanel) {
        VyroCutEditorWorkspaceMetrics.ExpandedToolTimelineViewportFraction
    } else {
        VyroCutEditorWorkspaceMetrics.DefaultTimelineViewportFraction
    }
    val timelineMinimum = if (hasExpandedToolPanel) {
        VyroCutEditorWorkspaceMetrics.ExpandedToolTimelineViewportMinHeightDp
    } else {
        VyroCutEditorWorkspaceMetrics.DefaultTimelineViewportMinHeightDp
    }
    val timelineMaximum = if (hasExpandedToolPanel) {
        VyroCutEditorWorkspaceMetrics.ExpandedToolTimelineViewportMaxHeightDp
    } else {
        VyroCutEditorWorkspaceMetrics.DefaultTimelineViewportMaxHeightDp
    }
    val toolPanelFontScaleProgress = (
        (safeFontScale - 1f) /
            (VyroCutAccessibilityMetrics.MaxSupportedFontScale - 1f)
        ).coerceIn(0f, 1f)
    val toolPanelViewportFraction =
        VyroCutEditorWorkspaceMetrics.ToolPanelViewportFraction +
            (safeFontScale - 1f).coerceAtLeast(0f) *
            VyroCutEditorWorkspaceMetrics.ToolPanelViewportFontScaleFractionGrowth
    val toolPanelViewportMaxHeightDp =
        VyroCutEditorWorkspaceMetrics.ToolPanelViewportMaxHeightDp +
            (toolPanelFontScaleProgress *
                VyroCutEditorWorkspaceMetrics.ToolPanelViewportMaxFontScaleGrowthDp).roundToInt()

    val basePreviewHeightDp = editorLayoutMetrics(
        windowHeightDp = safeHeight,
        fontScale = safeFontScale,
    ).previewHeightDp
    val minimumExpandedPreviewHeightDp =
        VyroCutEditorWorkspaceMetrics.ExpandedToolPreviewMinimumHeightDp
            .coerceAtMost(basePreviewHeightDp)
    val maximumPreviewReductionDp =
        (basePreviewHeightDp - minimumExpandedPreviewHeightDp).coerceAtLeast(0)
    val requestedPreviewReductionDp = if (hasExpandedToolPanel && safeHeight > 0) {
        (safeHeight * VyroCutEditorWorkspaceMetrics.ExpandedToolPreviewReductionFraction)
            .roundToInt()
            .coerceAtLeast(VyroCutEditorWorkspaceMetrics.ExpandedToolPreviewReductionMinDp)
    } else {
        0
    }

    return EditorWorkspaceVerticalMetrics(
        timelineViewportMaxHeightDp = workspaceViewportMaxHeightDp(
            windowHeightDp = safeHeight,
            fraction = timelineFraction,
            minimumHeightDp = timelineMinimum,
            maximumHeightDp = timelineMaximum,
        ),
        toolPanelMaxHeightDp = workspaceViewportMaxHeightDp(
            windowHeightDp = safeHeight,
            fraction = toolPanelViewportFraction,
            minimumHeightDp = VyroCutEditorWorkspaceMetrics.ToolPanelViewportMinHeightDp,
            maximumHeightDp = toolPanelViewportMaxHeightDp,
        ),
        // The reduction is an actual achievable amount, not merely a request:
        // never remove more preview height than exists above the active minimum.
        previewHeightReductionDp = if (hasExpandedToolPanel) {
            requestedPreviewReductionDp.coerceAtMost(maximumPreviewReductionDp)
        } else {
            0
        },
        primaryScrollableRegion = if (hasExpandedToolPanel) {
            EditorWorkspacePrimaryScrollableRegion.TOOL_PANEL
        } else {
            EditorWorkspacePrimaryScrollableRegion.TIMELINE
        },
    )
}

/**
 * Applies the active-tool preview reduction without re-clamping to the normal
 * compact preview floor. On short windows that floor previously cancelled the
 * entire reduction, leaving no vertical space for the expanded tool panel.
 */
internal fun editorWorkspacePreviewHeightDp(
    basePreviewHeightDp: Int,
    previewHeightReductionDp: Int,
    hasExpandedToolPanel: Boolean,
): Int {
    val requestedMinimumHeightDp = if (hasExpandedToolPanel) {
        VyroCutEditorWorkspaceMetrics.ExpandedToolPreviewMinimumHeightDp
    } else {
        MIN_COMPACT_EDITOR_PREVIEW_HEIGHT_DP
    }
    // The base preview has already been bounded to the measured window.
    // Scale the normal minimum down only when that window cannot provide it.
    val minimumHeightDp = requestedMinimumHeightDp.coerceAtMost(basePreviewHeightDp.coerceAtLeast(0))
    val baseHeightDp = basePreviewHeightDp.coerceAtLeast(minimumHeightDp)
    val reductionDp = if (hasExpandedToolPanel) {
        previewHeightReductionDp.coerceAtLeast(0)
    } else {
        0
    }
    return (baseHeightDp - reductionDp).coerceAtLeast(minimumHeightDp)
}
