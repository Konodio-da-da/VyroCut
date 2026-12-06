package com.vyrocut.app

import kotlin.math.roundToInt

internal data class ToolDockLayoutMetrics(
    val isCompact: Boolean,
    val itemHorizontalPaddingDp: Int,
    val buttonWidthDp: Int,
    val buttonHeightDp: Int,
    val iconSizeDp: Int,
)

/**
 * Keeps the horizontally scrolling tool dock dense on narrow windows while
 * giving labels more room as system font scale grows. Button dimensions never
 * fall below the shared 48 dp touch-target baseline.
 */
internal fun toolDockLayoutMetrics(
    availableWidthDp: Float,
    fontScale: Float,
): ToolDockLayoutMetrics {
    val safeWidth = availableWidthDp.takeIf { it.isFinite() && it > 0f } ?: 0f
    val safeFontScale = normalizedAccessibilityFontScale(fontScale)

    val compact = safeWidth < VyroCutControlMetrics.ToolDockCompactWidthThresholdDp &&
        safeFontScale < VyroCutControlMetrics.ToolDockLargeFontScaleThreshold

    if (compact) {
        return ToolDockLayoutMetrics(
            isCompact = true,
            itemHorizontalPaddingDp = VyroCutControlMetrics.CompactToolItemHorizontalPaddingDp,
            buttonWidthDp = VyroCutControlMetrics.CompactToolButtonWidthDp,
            buttonHeightDp = VyroCutControlMetrics.CompactToolButtonHeightDp,
            iconSizeDp = VyroCutControlMetrics.CompactToolIconSizeDp,
        )
    }

    val fontScaleGrowth = (safeFontScale - 1f).coerceAtLeast(0f)
    val widthGrowth = (fontScaleGrowth * VyroCutControlMetrics.ToolDockFontScaleWidthGrowthDp)
        .roundToInt()
        .coerceAtLeast(0)
    val heightGrowth = (fontScaleGrowth * VyroCutControlMetrics.ToolDockFontScaleHeightGrowthDp)
        .roundToInt()
        .coerceAtLeast(0)

    return ToolDockLayoutMetrics(
        isCompact = false,
        itemHorizontalPaddingDp = VyroCutControlMetrics.ToolItemHorizontalPaddingDp,
        buttonWidthDp = VyroCutControlMetrics.ToolButtonWidthDp + widthGrowth,
        buttonHeightDp = VyroCutControlMetrics.ToolButtonHeightDp + heightGrowth,
        iconSizeDp = VyroCutControlMetrics.ToolIconSizeDp,
    )
}


/**
 * Returns the scroll offset that reveals a selected tool-dock item.
 * Coordinates are in pixels from the scroll content's leading edge.
 */
internal fun toolDockSelectedItemScrollTargetPx(
    currentScrollPx: Int,
    viewportWidthPx: Int,
    itemStartPx: Int,
    itemWidthPx: Int,
    edgeInsetPx: Int = 0,
): Int {
    val current = currentScrollPx.coerceAtLeast(0)
    val viewport = viewportWidthPx.coerceAtLeast(0)
    val start = itemStartPx.coerceAtLeast(0)
    val width = itemWidthPx.coerceAtLeast(0)
    if (viewport == 0 || width == 0) return current

    val inset = edgeInsetPx.coerceAtLeast(0).coerceAtMost(viewport / 2)
    val usableWidth = viewport - 2 * inset
    val itemEnd = start.toLong() + width
    val visibleStart = current.toLong() + inset
    val visibleEnd = current.toLong() + viewport - inset
    val target = when {
        width.toLong() + 2L * inset >= viewport -> start.toLong() - inset
        start.toLong() < visibleStart -> start.toLong() - inset
        itemEnd > visibleEnd -> itemEnd - (viewport - inset)
        else -> current.toLong()
    }
    return target.coerceAtLeast(0L).coerceAtMost(Int.MAX_VALUE.toLong()).toInt()
}

/** Tapping the open tool closes its contextual panel; tapping another tool switches panels. */
internal fun nextEditorToolSelection(currentTool: String, tappedTool: String): String =
    if (currentTool == tappedTool) "" else tappedTool
