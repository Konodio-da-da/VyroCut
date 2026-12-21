package com.vyrocut.app

import kotlin.math.ceil

/**
 * Compatibility names keep the pure timeline layout API stable while visual
 * values are owned by the semantic metric groups in the shared design system.
 */
internal const val TIMELINE_RULER_HEIGHT_DP = VyroCutTimelineRulerMetrics.HeightDp
internal const val TIMELINE_VIDEO_TRACK_HEIGHT_DP = VyroCutTimelineVisualMetrics.VideoTrackHeightDp
internal const val TIMELINE_VIDEO_THUMBNAIL_HEIGHT_DP = VyroCutTimelineVisualMetrics.VideoThumbnailHeightDp
internal const val TIMELINE_TEXT_ROW_HEIGHT_DP = VyroCutTimelineVisualMetrics.TextRowHeightDp
internal const val TIMELINE_STICKER_ROW_HEIGHT_DP = VyroCutTimelineVisualMetrics.StickerRowHeightDp
internal const val TIMELINE_SOURCE_TRACK_HEIGHT_DP = VyroCutTimelineVisualMetrics.SourceTrackHeightDp
internal const val TIMELINE_SOURCE_WAVEFORM_HEIGHT_DP = VyroCutTimelineVisualMetrics.SourceWaveformHeightDp
internal const val TIMELINE_AUDIO_LANE_HEIGHT_DP = VyroCutTimelineVisualMetrics.AudioLaneHeightDp
internal const val TIMELINE_AUDIO_WAVEFORM_HEIGHT_DP = VyroCutTimelineVisualMetrics.AudioWaveformHeightDp

internal const val TIMELINE_TRACK_LABEL_FONT_SP = VyroCutTimelineVisualMetrics.TrackLabelFontSp
internal const val TIMELINE_TRACK_DETAIL_FONT_SP = VyroCutTimelineVisualMetrics.TrackDetailFontSp
internal const val TIMELINE_LANE_GUTTER_MIN_WIDTH_DP = VyroCutTimelineVisualMetrics.LaneGutterMinimumWidthDp
internal const val TIMELINE_LANE_GUTTER_BASE_WIDTH_DP = VyroCutTimelineVisualMetrics.LaneGutterBaseWidthDp
internal const val TIMELINE_LANE_GUTTER_MAX_WIDTH_DP = VyroCutTimelineVisualMetrics.LaneGutterMaximumWidthDp
internal const val TIMELINE_LANE_GUTTER_VIEWPORT_FRACTION = VyroCutTimelineVisualMetrics.LaneGutterViewportWidthFraction
internal const val TIMELINE_LANE_LABEL_FONT_SP = VyroCutTimelineVisualMetrics.LaneLabelFontSp
internal const val TIMELINE_LANE_LABEL_HORIZONTAL_PADDING_DP = VyroCutTimelineVisualMetrics.LaneLabelHorizontalPaddingDp
internal const val TIMELINE_LANE_LABEL_DOT_SIZE_DP = VyroCutTimelineVisualMetrics.LaneLabelDotSizeDp
internal const val TIMELINE_LANE_LABEL_DOT_GAP_DP = VyroCutTimelineVisualMetrics.LaneLabelDotGapDp
internal const val TIMELINE_TRACK_HEADER_BADGE_HORIZONTAL_PADDING_DP = VyroCutTimelineVisualMetrics.TrackHeaderBadgeHorizontalPaddingDp
internal const val TIMELINE_TRACK_SEGMENT_CORNER_RADIUS_DP = VyroCutTimelineVisualMetrics.TrackSegmentCornerRadiusDp
internal const val TIMELINE_TRACK_HEADER_CORNER_RADIUS_DP = VyroCutTimelineVisualMetrics.TrackHeaderCornerRadiusDp
internal const val TIMELINE_VIDEO_CLIP_CORNER_RADIUS_DP = VyroCutTimelineVisualMetrics.VideoClipCornerRadiusDp
internal const val TIMELINE_VIDEO_CLIP_BOUNDARY_BORDER_WIDTH_DP = VyroCutTimelineVisualMetrics.VideoClipBoundaryBorderWidthDp
internal const val TIMELINE_PLAYHEAD_CAP_OUTER_CORNER_RADIUS_DP = VyroCutTimelineVisualMetrics.PlayheadCapOuterCornerRadiusDp
internal const val TIMELINE_PLAYHEAD_CAP_INNER_CORNER_RADIUS_DP = VyroCutTimelineVisualMetrics.PlayheadCapInnerCornerRadiusDp
internal const val TIMELINE_MEDIA_BADGE_CORNER_RADIUS_DP = VyroCutTimelineVisualMetrics.MediaBadgeCornerRadiusDp
internal const val TIMELINE_RULER_TICK_CORNER_RADIUS_DP = VyroCutTimelineRulerMetrics.TickCornerRadiusDp
internal const val TIMELINE_TRACK_HEADER_DOT_SIZE_DP = VyroCutTimelineVisualMetrics.TrackHeaderDotSizeDp
internal const val TIMELINE_TRACK_HEADER_DOT_GAP_DP = VyroCutTimelineVisualMetrics.TrackHeaderDotGapDp
internal const val TIMELINE_TRACK_HEADER_DETAIL_GAP_DP = VyroCutTimelineVisualMetrics.TrackHeaderDetailGapDp
internal const val TIMELINE_TRACK_HEADER_INLINE_MINIMUM_WIDTH_DP = VyroCutTimelineVisualMetrics.TrackHeaderInlineMinimumWidthDp
internal const val TIMELINE_TRACK_HEADER_TRAILING_DETAIL_MIN_WIDTH_DP = VyroCutTimelineVisualMetrics.TrackHeaderTrailingDetailMinWidthDp
internal const val TIMED_EFFECT_TRIM_HANDLE_WIDTH_DP = VyroCutTimelineVisualMetrics.TimedEffectTrimHandleWidthDp
internal const val TIMED_EFFECT_TRIM_HANDLE_HEIGHT_FRACTION = VyroCutTimelineVisualMetrics.TimedEffectTrimHandleHeightFraction
internal const val TIMED_EFFECT_TRIM_HANDLE_CORNER_RADIUS_DP = VyroCutTimelineVisualMetrics.TimedEffectTrimHandleCornerRadiusDp
internal const val TIMED_EFFECT_TRIM_HANDLE_OUTLINE_WIDTH_DP = VyroCutTimelineVisualMetrics.TrimHandleOutlineWidthDp
internal const val TIMELINE_TRIM_HANDLE_GRIP_MARK_COUNT = VyroCutTimelineVisualMetrics.TrimHandleGripMarkCount
internal const val TIMELINE_TRIM_HANDLE_GRIP_MARK_WIDTH_DP = VyroCutTimelineVisualMetrics.TrimHandleGripMarkWidthDp
internal const val TIMELINE_TRIM_HANDLE_GRIP_MARK_HEIGHT_DP = VyroCutTimelineVisualMetrics.TrimHandleGripMarkHeightDp
internal const val TIMELINE_TRIM_HANDLE_GRIP_MARK_SPACING_DP = VyroCutTimelineVisualMetrics.TrimHandleGripMarkSpacingDp
internal const val TIMED_EFFECT_SELECTED_BORDER_WIDTH_DP = VyroCutTimelineVisualMetrics.TimedEffectSelectedBorderWidthDp

internal const val TIMELINE_RULER_LABEL_FONT_SP = VyroCutTimelineRulerMetrics.LabelFontSp
internal const val TIMELINE_CLIP_LABEL_FONT_SP = VyroCutTimelineVisualMetrics.ClipLabelFontSp
internal const val TIMELINE_CLIP_META_FONT_SP = VyroCutTimelineVisualMetrics.ClipMetaFontSp
internal const val TIMELINE_STICKER_SYMBOL_FONT_SP = VyroCutTimelineVisualMetrics.StickerSymbolFontSp
internal const val TIMELINE_SELECTED_STICKER_SYMBOL_FONT_SP = VyroCutTimelineVisualMetrics.SelectedStickerSymbolFontSp

internal const val TIMELINE_PLAYHEAD_LINE_WIDTH_DP = VyroCutTimelineVisualMetrics.PlayheadLineWidthDp
internal const val TIMELINE_PLAYHEAD_OUTLINE_WIDTH_DP = VyroCutTimelineVisualMetrics.PlayheadOutlineWidthDp
internal const val TIMELINE_PLAYHEAD_CAP_WIDTH_DP = VyroCutTimelineVisualMetrics.PlayheadCapWidthDp
internal const val TIMELINE_PLAYHEAD_CAP_HEIGHT_DP = VyroCutTimelineVisualMetrics.PlayheadCapHeightDp
internal const val TIMELINE_SELECTED_CLIP_BORDER_WIDTH_DP = VyroCutTimelineVisualMetrics.SelectedClipBorderWidthDp

internal const val TIMELINE_RULER_MAJOR_TICK_WIDTH_DP = VyroCutTimelineRulerMetrics.MajorTickWidthDp
internal const val TIMELINE_RULER_MINOR_TICK_WIDTH_DP = VyroCutTimelineRulerMetrics.MinorTickWidthDp
internal const val TIMELINE_RULER_MAJOR_TICK_HEIGHT_DP = VyroCutTimelineRulerMetrics.MajorTickHeightDp
internal const val TIMELINE_RULER_MINOR_TICK_HEIGHT_DP = VyroCutTimelineRulerMetrics.MinorTickHeightDp
internal const val TIMELINE_RULER_LABEL_HORIZONTAL_PADDING_DP = VyroCutTimelineRulerMetrics.LabelHorizontalPaddingDp
internal const val TIMELINE_RULER_LABEL_VERTICAL_PADDING_DP = VyroCutTimelineRulerMetrics.LabelVerticalPaddingDp
internal const val TIMELINE_RULER_LABEL_VERTICAL_OFFSET_DP = VyroCutTimelineRulerMetrics.LabelVerticalOffsetDp
internal const val TIMELINE_RULER_LABEL_CORNER_RADIUS_DP = VyroCutTimelineRulerMetrics.LabelCornerRadiusDp
internal const val TIMELINE_RULER_LABEL_INTER_LABEL_GAP_DP = VyroCutTimelineRulerMetrics.LabelInterLabelGapDp
internal const val TIMELINE_RULER_MIN_TICK_SPACING_DP = VyroCutTimelineRulerMetrics.MinimumTickSpacingDp

private const val TIMED_EFFECT_SELECTED_LABEL_GLYPH_WIDTH_FACTOR = VyroCutTimelineVisualMetrics.TimedEffectSelectedLabelGlyphWidthFactor

/** Keeps timeline geometry in step with the shared accessibility text-scale policy. */

internal data class TimelineRulerTickVisualMetrics(
    val widthDp: Int,
    val heightDp: Int,
)

internal fun timelineRulerTickVisualMetrics(isMajor: Boolean) = TimelineRulerTickVisualMetrics(
    widthDp = if (isMajor) VyroCutTimelineRulerMetrics.MajorTickWidthDp else VyroCutTimelineRulerMetrics.MinorTickWidthDp,
    heightDp = if (isMajor) VyroCutTimelineRulerMetrics.MajorTickHeightDp else VyroCutTimelineRulerMetrics.MinorTickHeightDp,
)

/**
 * Increases ruler tick separation with accessibility text so the time axis
 * does not become visually crowded as its labels grow. Tick positions remain
 * in project-time coordinates; this only thins rendered marks.
 */
internal fun timelineRulerMinimumTickSpacingDp(fontScale: Float): Float =
    VyroCutTimelineRulerMetrics.MinimumTickSpacingDp * normalizedAccessibilityFontScale(fontScale)

internal enum class TimelineRulerLabelAlignment {
    START,
    CENTER,
    END,
}

internal data class TimelineRulerLabelPlacement(
    val offsetDp: Float,
    val alignment: TimelineRulerLabelAlignment,
)

internal data class TimelinePlayheadVisualMetrics(
    val lineWidthDp: Int,
    val outlineWidthDp: Int,
    val capWidthDp: Int,
    val capHeightDp: Int,
)

internal fun timelinePlayheadVisualMetrics() = TimelinePlayheadVisualMetrics(
    lineWidthDp = TIMELINE_PLAYHEAD_LINE_WIDTH_DP,
    outlineWidthDp = TIMELINE_PLAYHEAD_OUTLINE_WIDTH_DP,
    capWidthDp = TIMELINE_PLAYHEAD_CAP_WIDTH_DP,
    capHeightDp = TIMELINE_PLAYHEAD_CAP_HEIGHT_DP,
)

internal data class TimelinePlayheadGeometry(
    val lineLeftDp: Float,
    val outlineLeftDp: Float,
    val capLeftDp: Float,
)

/** Keeps the dark outline and top cap centered on the accent playhead line. */
internal fun timelinePlayheadGeometry(lineLeftDp: Float): TimelinePlayheadGeometry {
    val safeLineLeft = lineLeftDp.takeIf { it.isFinite() } ?: 0f
    val metrics = timelinePlayheadVisualMetrics()
    return TimelinePlayheadGeometry(
        lineLeftDp = safeLineLeft,
        outlineLeftDp = safeLineLeft + (metrics.lineWidthDp - metrics.outlineWidthDp) / 2f,
        capLeftDp = safeLineLeft + (metrics.lineWidthDp - metrics.capWidthDp) / 2f,
    )
}

internal fun timelineClipSelectionBorderWidthDp(isSelected: Boolean): Int =
    if (isSelected) TIMELINE_SELECTED_CLIP_BORDER_WIDTH_DP else 0

/** Keeps unselected video clip edges visible without competing with the active selection. */
internal fun timelineVideoClipBorderWidthDp(isSelected: Boolean): Int =
    if (isSelected) TIMELINE_SELECTED_CLIP_BORDER_WIDTH_DP else TIMELINE_VIDEO_CLIP_BOUNDARY_BORDER_WIDTH_DP

/** Uses semantic type weights to make the active video clip label easier to scan. */
internal fun timelineVideoClipLabelWeight(isSelected: Boolean) =
    if (isSelected) VyroCutTypography.StrongWeight else VyroCutTypography.RegularWeight

/**
 * Keeps the full clip name available to accessibility services and announces
 * selection without relying on the shortened visual label.
 */
/**
 * Collapses Unicode whitespace, including separator characters not matched by
 * Java's default regex \s, without changing non-whitespace text.
 */
internal fun normalizeTimelineAccessibilityText(
    value: String,
    fallback: String,
): String {
    val normalized = StringBuilder(value.length)
    var pendingSpace = false
    value.forEach { character ->
        val isWhitespace = Character.isWhitespace(character) ||
            Character.isSpaceChar(character) ||
            character == '\u0085'
        if (isWhitespace) {
            if (normalized.isNotEmpty()) pendingSpace = true
        } else {
            if (pendingSpace) normalized.append(' ')
            normalized.append(character)
            pendingSpace = false
        }
    }
    return normalized.toString().ifEmpty { fallback }
}

internal fun timelineClipAccessibilityLabel(
    clipName: String,
    isSelected: Boolean,
): String {
    val safeName = normalizeTimelineAccessibilityText(clipName, "Untitled clip")
    return if (isSelected) "$safeName, selected" else safeName
}

/** Announces the complete text-overlay content and its selection state. */
internal fun timelineTextOverlayAccessibilityLabel(
    text: String,
    isSelected: Boolean,
): String {
    val safeText = normalizeTimelineAccessibilityText(text, "Untitled text overlay")
    val label = "Text overlay: $safeText"
    return if (isSelected) "$label, selected" else label
}

/** Uses the bundled sticker's human-readable name when available. */
internal fun timelineStickerOverlayAccessibilityLabel(
    stickerName: String,
    isSelected: Boolean,
): String {
    val safeName = normalizeTimelineAccessibilityText(stickerName, "Unnamed sticker")
    val label = "Sticker: $safeName"
    return if (isSelected) "$label, selected" else label
}

/** Keeps selected text overlay labels distinct from neighboring inactive layers. */
internal fun timelineTextOverlayLabelWeight(isSelected: Boolean) =
    if (isSelected) VyroCutTypography.StrongWeight else VyroCutTypography.RegularWeight

/** Keeps the active timed-effect label distinct from neighboring effect segments. */
internal fun timelineTimedEffectLabelWeight(isSelected: Boolean) =
    if (isSelected) VyroCutTypography.StrongWeight else VyroCutTypography.RegularWeight

/** Gives the active sticker a little more visual prominence without changing its track geometry. */
internal fun timelineStickerSymbolFontSizeSp(isSelected: Boolean): Int =
    if (isSelected) TIMELINE_SELECTED_STICKER_SYMBOL_FONT_SP else TIMELINE_STICKER_SYMBOL_FONT_SP

/**
 * Returns the shared selection outline width for an audio clip only when its
 * stable ID matches the currently selected audio clip.
 */
internal fun timelineAudioClipSelectionBorderWidthDp(
    clipId: String,
    selectedAudioTrackId: String?,
): Int = timelineClipSelectionBorderWidthDp(
    isSelected = clipId.isNotBlank() && selectedAudioTrackId == clipId,
)

/**
 * Returns a selection outline only for the active text/sticker layer on the
 * selected video clip. Negative indices represent no active layer.
 */
internal fun timelineOverlaySelectionBorderWidthDp(
    clipIndex: Int,
    layerIndex: Int,
    selectedClipIndex: Int,
    selectedLayerIndex: Int,
): Int = timelineClipSelectionBorderWidthDp(
    isSelected = clipIndex >= 0 &&
        layerIndex >= 0 &&
        selectedClipIndex >= 0 &&
        selectedLayerIndex >= 0 &&
        clipIndex == selectedClipIndex &&
        layerIndex == selectedLayerIndex,
)

/** Uses the shared selected-segment outline so effects match other timeline layers. */
internal fun timelineTimedEffectSelectionBorderWidthDp(isSelected: Boolean): Int =
    if (isSelected) TIMED_EFFECT_SELECTED_BORDER_WIDTH_DP else 0

/**
 * Keeps the two edge hit regions inside their segment so they do not overlap.
 * Each edge receives the full 48 dp target whenever the segment is at least
 * 96 dp wide; narrower segments divide their available width evenly.
 */
internal fun timelineTrimHandleHitWidthDp(segmentWidthDp: Float): Float {
    val safeWidth = segmentWidthDp.takeIf { it.isFinite() && it > 0f } ?: return 0f
    // Keep both edge targets inside the segment even below the 2dp range
    // where a 1dp minimum would force them to overlap or overflow.
    return minOf(
        VyroCutTimelineVisualMetrics.TrimHandleHitWidthDp.toFloat(),
        safeWidth / 2f,
    )
}

/**
 * Trim handles cover the label's edge area only while the effect is selected.
 * Unselected segments have no handles, so their labels can use the full width.
 */
internal fun timelineTimedEffectLabelHorizontalInsetDp(
    isSelected: Boolean,
    handleHitWidthDp: Float,
): Float {
    if (!isSelected) return 0f
    return handleHitWidthDp.takeIf { it.isFinite() && it > 0f } ?: 0f
}

/**
 * Chooses the most useful effect label that fits the visible segment after
 * selected trim handles and safety padding are reserved. Narrow segments keep
 * either the preset or intensity instead of rendering an unreadable ellipsis.
 */
internal fun timelineTimedEffectDisplayLabel(
    presetLabel: String,
    intensity: Int,
    segmentWidthDp: Float,
    isSelected: Boolean,
    handleHitWidthDp: Float,
    fontScale: Float,
): String? {
    val cleanPresetLabel = normalizeTimelineAccessibilityText(presetLabel, "")
    val safeWidth = segmentWidthDp.takeIf { it.isFinite() && it > 0f } ?: return null
    if (cleanPresetLabel.isEmpty() || intensity !in 0..100) return null

    val safeScale = normalizedAccessibilityFontScale(fontScale)
    val handleInset = timelineTimedEffectLabelHorizontalInsetDp(isSelected, handleHitWidthDp)
    val safetyPadding = VyroCutTimelineVisualMetrics.TimedEffectLabelHorizontalPaddingDp.toFloat()
    val availableWidth = safeWidth - (handleInset * 2f) - (safetyPadding * 2f)
    if (!availableWidth.isFinite() || availableWidth <= 0f) return null

    val glyphWidthFactor = if (isSelected) {
        TIMED_EFFECT_SELECTED_LABEL_GLYPH_WIDTH_FACTOR
    } else {
        VyroCutTimelineVisualMetrics.TimedEffectLabelGlyphWidthFactor
    }
    val estimatedCharacterWidth =
        VyroCutTimelineVisualMetrics.ClipMetaFontSp.toFloat() * glyphWidthFactor * safeScale
    fun fits(value: String): Boolean =
        timelineMediaGraphemeCount(value).toFloat() * estimatedCharacterWidth <= availableWidth + 0.01f

    // Zero is the supported disabled state. Do not present it as a visible
    // "0%" strength badge; retain only the preset identity when it fits.
    if (intensity == 0) return cleanPresetLabel.takeIf(::fits)

    val fullLabel = cleanPresetLabel + " " + intensity + "%"
    val intensityLabel = intensity.toString() + "%"
    return when {
        fits(fullLabel) -> fullLabel
        fits(cleanPresetLabel) -> cleanPresetLabel
        fits(intensityLabel) -> intensityLabel
        else -> null
    }
}

/**
 * Describes whether the selected timed-effect strength contributes to preview/export.
 * Invalid values fail closed so the panel never advertises an invalid setting as enabled.
 */
internal enum class TimelineTimedEffectStrengthState(val label: String) {
    ENABLED("Enabled"),
    DISABLED("Disabled"),
}

internal fun timelineTimedEffectStrengthState(intensity: Int): TimelineTimedEffectStrengthState =
    if (intensity in 1..100) {
        TimelineTimedEffectStrengthState.ENABLED
    } else {
        TimelineTimedEffectStrengthState.DISABLED
    }

/** Keeps the complete effect identity and strength available to screen readers. */
internal fun timelineTimedEffectAccessibilityLabel(
    presetLabel: String,
    intensity: Int,
    isSelected: Boolean,
): String {
    val cleanPresetLabel = normalizeTimelineAccessibilityText(presetLabel, "")
    val effectName = when {
        cleanPresetLabel.isNotEmpty() -> "$cleanPresetLabel effect"
        isSelected -> "timed effect"
        else -> "Timed effect"
    }
    val selectionPrefix = if (isSelected) "Selected " else ""
    // Zero is the supported disabled state; only values outside 0..100 are invalid.
    val intensityDescription = when (intensity) {
        0 -> "disabled, 0 percent intensity"
        in 1..100 -> "$intensity percent intensity"
        else -> "disabled, invalid intensity"
    }
    return selectionPrefix + effectName + ", " + intensityDescription
}


/**
 * Estimates the horizontal room needed by a ruler timecode, including a small
 * gap before the next label. Compose scales the label's sp size automatically,
 * so the same bounded font scale is applied to this dp estimate.
 */
internal fun timelineRulerLabelMinimumSpacingDp(
    maxLabelCharacters: Int,
    fontScale: Float,
): Int {
    val safeScale = normalizedAccessibilityFontScale(fontScale)
    val safeCharacters = maxLabelCharacters.coerceIn(1, VyroCutTimelineRulerMetrics.MaximumLabelCharacters)
    return ceil(
        safeCharacters * VyroCutTimelineRulerMetrics.LabelFontSp *
            VyroCutTimelineRulerMetrics.LabelGlyphWidthFactor * safeScale +
            2f * VyroCutTimelineRulerMetrics.LabelHorizontalPaddingDp +
            VyroCutTimelineRulerMetrics.LabelInterLabelGapDp,
    ).toInt().coerceAtLeast(1)
}

/**
 * Fixed timeline rows grow with the user's system font scale so labels and
 * waveforms do not get clipped inside dp-sized tracks.
 *
 * Compose scales sp text automatically; these values scale the surrounding dp
 * geometry to preserve enough vertical room. The scale is bounded to avoid an
 * accidental malformed configuration producing unbounded timeline height.
 */
/**
 * Includes the label's horizontal pill padding while leaving a small gap
 * between adjacent labels at the minimum spacing selected for the ruler.
 */
internal fun timelineRulerLabelWidthDp(
    maxLabelCharacters: Int,
    fontScale: Float,
): Int = (
    timelineRulerLabelMinimumSpacingDp(maxLabelCharacters, fontScale) -
        VyroCutTimelineRulerMetrics.LabelInterLabelGapDp
    ).coerceAtLeast(1)

/**
 * Centers a ruler label on its tick unless that would push the label outside
 * the scroll-content bounds. Edge labels are aligned inward instead.
 */
internal fun timelineRulerLabelPlacement(
    tickOffsetDp: Float,
    labelWidthDp: Int,
    contentWidthDp: Float,
): TimelineRulerLabelPlacement {
    val safeWidth = labelWidthDp.coerceAtLeast(1).toFloat()
    val safeContentWidth = contentWidthDp
        .takeIf { it.isFinite() && it > 0f }
        ?: safeWidth
    if (safeContentWidth <= safeWidth) {
        return TimelineRulerLabelPlacement(0f, TimelineRulerLabelAlignment.START)
    }

    val safeTickOffset = tickOffsetDp.takeIf { it.isFinite() } ?: 0f
    val centeredLeft = safeTickOffset - safeWidth / 2f
    return when {
        centeredLeft < 0f ->
            TimelineRulerLabelPlacement(0f, TimelineRulerLabelAlignment.START)
        centeredLeft + safeWidth > safeContentWidth ->
            TimelineRulerLabelPlacement(
                offsetDp = safeContentWidth - safeWidth,
                alignment = TimelineRulerLabelAlignment.END,
            )
        else ->
            TimelineRulerLabelPlacement(centeredLeft, TimelineRulerLabelAlignment.CENTER)
    }
}

/**
 * The optional trailing track hint is hidden on short timelines so it cannot
 * consume the width needed by the track's descriptive label. The budget grows
 * with system font scale because Compose scales the hint text in sp.
 */
/**
 * Narrow timeline headers give the track name and its description separate
 * lines instead of squeezing the description into an unusably small inline
 * slot. The threshold scales with accessibility text and is bounded by the
 * same font-scale policy used by the other timeline metrics.
 */
internal fun timelineTrackHeaderStacksDetail(
    availableWidthDp: Float,
    fontScale: Float,
): Boolean {
    val safeWidth = availableWidthDp
        .takeIf { it.isFinite() && it > 0f }
        ?: 0f
    val safeFontScale = normalizedAccessibilityFontScale(fontScale)
    val requiredInlineWidth = ceil(
        TIMELINE_TRACK_HEADER_INLINE_MINIMUM_WIDTH_DP * safeFontScale,
    )
    return safeWidth < requiredInlineWidth
}

internal fun timelineTrackHeaderShowsTrailingDetail(
    availableWidthDp: Float,
    fontScale: Float,
): Boolean {
    val safeWidth = availableWidthDp
        .takeIf { it.isFinite() && it > 0f }
        ?: 0f
    val safeFontScale = normalizedAccessibilityFontScale(fontScale)
    val requiredWidth = ceil(
        TIMELINE_TRACK_HEADER_TRAILING_DETAIL_MIN_WIDTH_DP * safeFontScale,
    )
    return safeWidth >= requiredWidth
}

internal data class TimelineReadabilityMetrics(
    val rulerHeightDp: Int,
    val videoTrackHeightDp: Int,
    val textRowHeightDp: Int,
    val stickerRowHeightDp: Int,
    val sourceTrackHeightDp: Int,
    val sourceWaveformHeightDp: Int,
    val audioLaneHeightDp: Int,
    val audioWaveformHeightDp: Int,
)

internal fun timelineReadabilityMetrics(fontScale: Float): TimelineReadabilityMetrics {
    val safeScale = normalizedAccessibilityFontScale(fontScale)

    fun scaledHeight(baseHeightDp: Int, contentHeightDp: Float, extraPaddingDp: Int): Int =
        maxOf(baseHeightDp, ceil(contentHeightDp * safeScale).toInt() + extraPaddingDp)

    fun scaledHeightWithFixedContent(
        baseHeightDp: Int,
        fixedContentHeightDp: Int,
        scalableContentHeightDp: Float,
        extraPaddingDp: Int,
    ): Int = maxOf(
        baseHeightDp,
        fixedContentHeightDp + ceil(scalableContentHeightDp * safeScale).toInt() + extraPaddingDp,
    )

    return TimelineReadabilityMetrics(
        rulerHeightDp = scaledHeight(
            TIMELINE_RULER_HEIGHT_DP,
            TIMELINE_RULER_LABEL_FONT_SP * VyroCutTimelineVisualMetrics.RulerLabelHeightScaleFactor,
            VyroCutTimelineVisualMetrics.RulerExtraVerticalPaddingDp,
        ),
        // The thumbnail stays at its fixed dp height; only the sp label grows.
        videoTrackHeightDp = scaledHeightWithFixedContent(
            baseHeightDp = TIMELINE_VIDEO_TRACK_HEIGHT_DP,
            fixedContentHeightDp = TIMELINE_VIDEO_THUMBNAIL_HEIGHT_DP,
            scalableContentHeightDp = TIMELINE_CLIP_LABEL_FONT_SP * VyroCutTimelineVisualMetrics.TimelineLabelHeightScaleFactor,
            extraPaddingDp = VyroCutTimelineVisualMetrics.VideoTrackExtraVerticalPaddingDp,
        ),
        textRowHeightDp = scaledHeight(
            TIMELINE_TEXT_ROW_HEIGHT_DP,
            TIMELINE_CLIP_LABEL_FONT_SP * VyroCutTimelineVisualMetrics.TimelineLabelHeightScaleFactor,
            VyroCutTimelineVisualMetrics.TextRowExtraVerticalPaddingDp,
        ),
        stickerRowHeightDp = scaledHeight(
            TIMELINE_STICKER_ROW_HEIGHT_DP,
            TIMELINE_STICKER_SYMBOL_FONT_SP * VyroCutTimelineVisualMetrics.TimelineLabelHeightScaleFactor,
            VyroCutTimelineVisualMetrics.StickerRowExtraVerticalPaddingDp,
        ),
        sourceTrackHeightDp = scaledHeight(
            TIMELINE_SOURCE_TRACK_HEIGHT_DP,
            TIMELINE_SOURCE_WAVEFORM_HEIGHT_DP.toFloat(),
            VyroCutTimelineVisualMetrics.SourceTrackExtraVerticalPaddingDp,
        ),
        sourceWaveformHeightDp = ceil(TIMELINE_SOURCE_WAVEFORM_HEIGHT_DP * safeScale).toInt(),
        audioLaneHeightDp = scaledHeight(
            TIMELINE_AUDIO_LANE_HEIGHT_DP,
            TIMELINE_CLIP_LABEL_FONT_SP * VyroCutTimelineVisualMetrics.TimelineLabelHeightScaleFactor + TIMELINE_AUDIO_WAVEFORM_HEIGHT_DP,
            VyroCutTimelineVisualMetrics.AudioLaneExtraVerticalPaddingDp,
        ),
        audioWaveformHeightDp = ceil(TIMELINE_AUDIO_WAVEFORM_HEIGHT_DP * safeScale).toInt(),
    )
}

private fun boundedTimelineTrackHeight(layerCount: Int, rowHeightDp: Int, maximumLayers: Int): Int {
    val rows = layerCount.coerceIn(1, maximumLayers)
    val safeRowHeight = rowHeightDp.coerceAtLeast(1)
    return (rows.toLong() * safeRowHeight.toLong())
        .coerceAtMost(Int.MAX_VALUE.toLong())
        .toInt()
}

/**
 * Returns the vertical space needed by the visible text-overlay rows.
 * Keep the calculation bounded by the same overlay limit used by editing.
 */
internal fun timelineTextTrackHeightDp(
    layerCount: Int,
    rowHeightDp: Int = TIMELINE_TEXT_ROW_HEIGHT_DP,
): Int = boundedTimelineTrackHeight(layerCount, rowHeightDp, MAX_CLIP_TEXT_OVERLAYS)

/**
 * Returns the vertical space needed by the visible sticker-overlay rows.
 * Keep the calculation bounded by the same overlay limit used by editing.
 */
internal fun timelineStickerTrackHeightDp(
    layerCount: Int,
    rowHeightDp: Int = TIMELINE_STICKER_ROW_HEIGHT_DP,
): Int = boundedTimelineTrackHeight(layerCount, rowHeightDp, MAX_CLIP_STICKER_OVERLAYS)

/**
 * Counter-translates non-interactive track metadata against the shared
 * horizontal scroll offset. Negative offsets are treated as the origin.
 */
internal fun timelineTrackHeaderPinnedTranslationPx(scrollOffsetPx: Int): Float =
    scrollOffsetPx.coerceAtLeast(0).toFloat()

/**
 * Resolves a compact fixed lane-label gutter that grows modestly with system
 * font scale while preserving at least three quarters of the viewport for
 * the time axis. On very narrow split-screen windows, the preferred minimum
 * yields to that viewport budget so the time axis remains usable.
 * Invalid geometry falls back to the default 360 dp viewport.
 */
internal fun timelineLaneGutterWidthDp(viewportWidthDp: Float, fontScale: Float): Int {
    // A measured zero-width viewport is valid during collapse/resizing; it
    // must not reserve the default 72 dp gutter outside the visible content.
    if (viewportWidthDp == 0f) return 0

    val safeViewportWidth = viewportWidthDp
        .takeIf { it.isFinite() && it > 0f }
        ?: 360f
    val safeFontScale = normalizedAccessibilityFontScale(fontScale)
    val scaledWidth = ceil(
        TIMELINE_LANE_GUTTER_BASE_WIDTH_DP * safeFontScale.coerceAtMost(1.25f),
    ).toInt()
    val viewportMaximum = (safeViewportWidth * TIMELINE_LANE_GUTTER_VIEWPORT_FRACTION)
        .toInt()
        .coerceAtLeast(0)
    // Below 4 dp, even a 1 dp gutter would exceed the 25% viewport budget.
    // Yield the gutter entirely until a pixel-equivalent dp budget is available.
    if (viewportMaximum == 0) return 0

    val minimumWidth = minOf(TIMELINE_LANE_GUTTER_MIN_WIDTH_DP, viewportMaximum)
    val maximumWidth = minOf(TIMELINE_LANE_GUTTER_MAX_WIDTH_DP, viewportMaximum)
        .coerceAtLeast(minimumWidth)
    return scaledWidth.coerceIn(minimumWidth, maximumWidth)
}

/**
 * Shortens only lane labels that exceed the fixed gutter's estimated text
 * budget. The caller keeps the original label in accessibility semantics.
 */
internal fun timelineLaneDisplayLabel(
    label: String,
    gutterWidthDp: Int,
    fontScale: Float,
): String {
    // Match the lane's accessibility name normalization so Unicode separators
    // cannot leave invisible gaps or waste the compact gutter's text budget.
    val safeLabel = normalizeTimelineAccessibilityText(label, "")
    if (safeLabel.isEmpty()) return ""

    // The viewport may force the gutter below its preferred 64 dp minimum.
    // Estimate against the actual width so the visible abbreviation matches the
    // space Compose really has, rather than assuming the preferred width.
    if (gutterWidthDp <= 0) return ""
    val safeGutterWidth = gutterWidthDp
    val safeFontScale = normalizedAccessibilityFontScale(fontScale)
    val availableTextWidthDp = (
        safeGutterWidth -
            2 * TIMELINE_LANE_LABEL_HORIZONTAL_PADDING_DP -
            TIMELINE_LANE_LABEL_DOT_SIZE_DP -
            TIMELINE_LANE_LABEL_DOT_GAP_DP
        ).coerceAtLeast(0)

    fun estimatedTextWidthDp(value: String): Double =
        timelineMediaGraphemeCount(value).toDouble() *
            TIMELINE_LANE_LABEL_FONT_SP *
            VyroCutTimelineVisualMetrics.LaneLabelGlyphWidthFactor *
            safeFontScale.toDouble()

    if (estimatedTextWidthDp(safeLabel) <= availableTextWidthDp) return safeLabel

    val compactLabel = when (safeLabel.uppercase()) {
        "STICKER" -> "STKR"
        "EFFECT" -> "FX"
        "SOURCE" -> "SRC"
        "VOICE" -> "VO"
        "VIDEO" -> "VID"
        "MUSIC" -> "MUS"
        "TEXT" -> "TXT"
        "SFX" -> "SFX"
        else -> timelineMediaGraphemePrefix(safeLabel, 3)
    }
    if (estimatedTextWidthDp(compactLabel) <= availableTextWidthDp) return compactLabel

    // Use every character that fits the real gutter. At high font scales this
    // can be one character; the lane's Compose contentDescription retains the
    // complete label for accessibility services.
    val estimatedGlyphWidthDp = estimatedTextWidthDp("M").coerceAtLeast(1.0)
    val maximumCharacters = (availableTextWidthDp / estimatedGlyphWidthDp).toInt()
    if (maximumCharacters <= 0) return ""
    return timelineMediaGraphemePrefix(compactLabel, maximumCharacters)
}

/**
 * Source IN/OUT metadata is shown only for the selected clip and only when its
 * timeline segment can fit the label at the current accessibility font scale.
 */
internal fun shouldShowAudioSourceRangeLabel(
    isSelected: Boolean,
    clipWidthDp: Float,
    fontScale: Float,
): Boolean {
    if (!isSelected || !clipWidthDp.isFinite() || clipWidthDp <= 0f) return false
    val minimumWidthDp = VyroCutTimelineVisualMetrics.AudioSourceRangeLabelMinimumWidthDp *
        normalizedAccessibilityFontScale(fontScale)
    return clipWidthDp >= minimumWidthDp
}

/**
 * Give the selected audio clip a stronger title weight while keeping the
 * remaining lane labels visually quiet. This affects display only.
 */
internal fun timelineAudioClipLabelWeight(isSelected: Boolean) =
    if (isSelected) {
        VyroCutTypography.TimelineSelectedAudioClipLabelWeight
    } else {
        VyroCutTypography.TimelineAudioClipLabelWeight
    }

/**
 * Visual and accessibility emphasis for the currently active audio lane.
 * Inactive lanes keep the existing compact header dimensions and semantics.
 */
internal data class TimelineLaneHeaderEmphasis(
    val tintAlpha: Float,
    val dotSizeDp: Int,
    val accessibilityLabel: String,
)

internal fun timelineLaneHeaderEmphasis(
    label: String,
    isActive: Boolean,
): TimelineLaneHeaderEmphasis {
    val safeLabel = normalizeTimelineAccessibilityText(label, "")
    return TimelineLaneHeaderEmphasis(
        tintAlpha = if (isActive) {
            VyroCutTimelineVisualMetrics.SelectedAudioLaneHeaderTintAlpha
        } else {
            0f
        },
        dotSizeDp = if (isActive) {
            VyroCutTimelineVisualMetrics.SelectedAudioLaneDotSizeDp
        } else {
            TIMELINE_LANE_LABEL_DOT_SIZE_DP
        },
        accessibilityLabel = when {
            safeLabel.isEmpty() -> ""
            isActive -> "$safeLabel, selected audio lane"
            else -> safeLabel
        },
    )
}
