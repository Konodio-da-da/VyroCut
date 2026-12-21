package com.vyrocut.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Property-style regression coverage for the pure workspace allocation rules.
 *
 * These checks protect arithmetic bounds used by Compose; they do not prove
 * visual fit, scroll behaviour, or device rendering.
 */
class EditorWorkspaceBoundsTest {
    @Test
    fun workspaceViewportsNeverExceedMeasuredWindowAcrossHeightAndFontScale() {
        val heights = (0..1200 step 7).toList() + listOf(1, 2, 3, 479, 519, 520, 599, 600, 840, 1200)
        val fontScales = listOf(
            Float.NaN,
            Float.POSITIVE_INFINITY,
            Float.NEGATIVE_INFINITY,
            -1f,
            0f,
            1f,
            1.3f,
            2f,
            4f,
            8f,
        )

        for (height in heights.distinct()) {
            for (fontScale in fontScales) {
                for (expanded in listOf(false, true)) {
                    val metrics = editorWorkspaceVerticalMetrics(
                        windowHeightDp = height,
                        hasExpandedToolPanel = expanded,
                        fontScale = fontScale,
                    )

                    assertTrue(
                        "timeline viewport exceeds height=$height fontScale=$fontScale expanded=$expanded",
                        metrics.timelineViewportMaxHeightDp in 0..height,
                    )
                    assertTrue(
                        "tool viewport exceeds height=$height fontScale=$fontScale expanded=$expanded",
                        metrics.toolPanelMaxHeightDp in 0..height,
                    )
                    assertEquals(
                        if (expanded) {
                            EditorWorkspacePrimaryScrollableRegion.TOOL_PANEL
                        } else {
                            EditorWorkspacePrimaryScrollableRegion.TIMELINE
                        },
                        metrics.primaryScrollableRegion,
                    )
                }
            }
        }
    }

    @Test
    fun workspacePreviewReductionNeverProducesHeightOutsideItsBaseBounds() {
        val heights = listOf(0, 1, 2, 24, 48, 88, 100, 112, 144, 240, 520, 600, 840)
        val baseHeights = listOf(0, 1, 48, 64, 88, 100, 112, 144, 168)

        for (height in heights) {
            val metrics = editorWorkspaceVerticalMetrics(
                windowHeightDp = height,
                hasExpandedToolPanel = true,
                fontScale = 4f,
            )
            for (baseHeight in baseHeights) {
                val feasibleBase = baseHeight.coerceAtMost(height)
                val result = editorWorkspacePreviewHeightDp(
                    basePreviewHeightDp = feasibleBase,
                    previewHeightReductionDp = metrics.previewHeightReductionDp,
                    hasExpandedToolPanel = true,
                )

                assertTrue(
                    "preview result $result outside base 0..$feasibleBase at height=$height",
                    result in 0..feasibleBase,
                )
                assertTrue(
                    "preview result $result fell below its feasible minimum at height=$height",
                    result >= minOf(64, feasibleBase),
                )
            }
        }
    }

    @Test
    fun nonExpandedWorkspaceDoesNotApplyToolPanelPreviewReduction() {
        for (height in listOf(0, 1, 48, 88, 112, 520, 840)) {
            val metrics = editorWorkspaceVerticalMetrics(
                windowHeightDp = height,
                hasExpandedToolPanel = false,
                fontScale = 1f,
            )
            val base = minOf(168, height)
            assertEquals(
                base,
                editorWorkspacePreviewHeightDp(
                    basePreviewHeightDp = base,
                    previewHeightReductionDp = metrics.previewHeightReductionDp,
                    hasExpandedToolPanel = false,
                ),
            )
            assertEquals(0, metrics.previewHeightReductionDp)
        }
    }

    @Test
    fun extremePositiveWindowHeightKeepsWorkspaceViewportsWithinDesignCaps() {
        for (expanded in listOf(false, true)) {
            val metrics = editorWorkspaceVerticalMetrics(
                windowHeightDp = Int.MAX_VALUE,
                hasExpandedToolPanel = expanded,
                fontScale = 4f,
            )

            assertTrue(
                "timeline viewport must stay within its design cap when expanded=$expanded",
                metrics.timelineViewportMaxHeightDp in 0..if (expanded) {
                    VyroCutEditorWorkspaceMetrics.ExpandedToolTimelineViewportMaxHeightDp
                } else {
                    VyroCutEditorWorkspaceMetrics.DefaultTimelineViewportMaxHeightDp
                },
            )
            assertTrue(
                "tool panel viewport must stay within its bounded accessibility cap",
                metrics.toolPanelMaxHeightDp in 0..(
                    VyroCutEditorWorkspaceMetrics.ToolPanelViewportMaxHeightDp +
                        VyroCutEditorWorkspaceMetrics.ToolPanelViewportMaxFontScaleGrowthDp
                    ),
            )
            assertTrue(
                "preview reduction must not exceed the available preview height",
                metrics.previewHeightReductionDp in 0..(
                    editorLayoutMetrics(Int.MAX_VALUE, fontScale = 4f).previewHeightDp -
                        VyroCutEditorWorkspaceMetrics.ExpandedToolPreviewMinimumHeightDp
                    ).coerceAtLeast(0),
            )
        }
    }

}
