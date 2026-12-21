package com.vyrocut.app

import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ToolDockLayoutRulesTest {
    @Test
    fun tappingTheActiveToolClosesItsPanelAndAnotherToolSwitchesPanels() {
        assertEquals("", nextEditorToolSelection("Audio", "Audio"))
        assertEquals("Export", nextEditorToolSelection("Audio", "Export"))
        assertEquals("Audio", nextEditorToolSelection("", "Audio"))
    }

    @Test
    fun toolDockItemGapUsesDedicatedDesignSystemMetric() {
        assertEquals(VyroCutSpacing.XSmallDp, VyroCutControlMetrics.ToolDockItemGapDp)
        assertTrue(VyroCutControlMetrics.ToolDockItemGapDp > 0)
    }

    @Test
    fun compactWindowReducesDockFootprintWithoutShrinkingTouchTargets() {
        val metrics = toolDockLayoutMetrics(479f, 1f)

        assertEquals(true, metrics.isCompact)
        assertEquals(VyroCutControlMetrics.CompactToolItemHorizontalPaddingDp, metrics.itemHorizontalPaddingDp)
        assertEquals(48, metrics.buttonWidthDp)
        assertEquals(48, metrics.buttonHeightDp)
        assertEquals(VyroCutControlMetrics.CompactToolIconSizeDp, metrics.iconSizeDp)
        assertTrue(metrics.buttonWidthDp >= VyroCutControlMetrics.MinimumTouchTargetDp)
        assertTrue(metrics.buttonHeightDp >= VyroCutControlMetrics.MinimumTouchTargetDp)
    }

    @Test
    fun compactDockUsesAnExactWidthBoundary() {
        assertEquals(true, toolDockLayoutMetrics(479.9f, 1f).isCompact)
        assertEquals(false, toolDockLayoutMetrics(480f, 1f).isCompact)
    }

    @Test
    fun largerFontScaleExpandsToolTargetsInsteadOfClippingLabels() {
        val metrics = toolDockLayoutMetrics(360f, 1.5f)

        assertEquals(false, metrics.isCompact)
        assertEquals(68, metrics.buttonWidthDp)
        assertEquals(56, metrics.buttonHeightDp)
        assertEquals(VyroCutControlMetrics.ToolIconSizeDp, metrics.iconSizeDp)
        assertTrue(metrics.buttonWidthDp >= VyroCutControlMetrics.MinimumTouchTargetDp)
        assertTrue(metrics.buttonHeightDp >= VyroCutControlMetrics.MinimumTouchTargetDp)
    }

    @Test
    fun largeFontScaleWinsOverCompactWidth() {
        assertEquals(
            false,
            toolDockLayoutMetrics(
                availableWidthDp = 360f,
                fontScale = VyroCutControlMetrics.ToolDockLargeFontScaleThreshold,
            ).isCompact,
        )
    }

    @Test
    fun fontScaleGrowthScalesThroughFourTimesAndCapsLargerValues() {
        assertEquals(4f, VyroCutControlMetrics.ToolDockMaxFontScale, 0f)

        val twice = toolDockLayoutMetrics(360f, 2f)
        assertEquals(84, twice.buttonWidthDp)
        assertEquals(64, twice.buttonHeightDp)

        val twoAndHalf = toolDockLayoutMetrics(360f, 2.5f)
        assertEquals(100, twoAndHalf.buttonWidthDp)
        assertEquals(72, twoAndHalf.buttonHeightDp)

        val fourTimes = toolDockLayoutMetrics(360f, 4f)
        assertEquals(148, fourTimes.buttonWidthDp)
        assertEquals(96, fourTimes.buttonHeightDp)
        assertEquals(fourTimes, toolDockLayoutMetrics(360f, 4.5f))
        assertEquals(fourTimes, toolDockLayoutMetrics(360f, Float.MAX_VALUE))
    }

    @Test
    fun invalidWindowWidthUsesTheSafeCompactFallback() {
        val expected = toolDockLayoutMetrics(0f, 1f)

        assertEquals(true, expected.isCompact)
        assertEquals(expected, toolDockLayoutMetrics(Float.NaN, 1f))
        assertEquals(expected, toolDockLayoutMetrics(Float.POSITIVE_INFINITY, 1f))
        assertEquals(expected, toolDockLayoutMetrics(-1f, 1f))
    }

    @Test
    fun invalidFontScaleUsesTheReadableBaseline() {
        val expected = toolDockLayoutMetrics(360f, 1f)

        assertEquals(expected, toolDockLayoutMetrics(360f, 0f))
        assertEquals(expected, toolDockLayoutMetrics(360f, Float.NaN))
        assertEquals(expected, toolDockLayoutMetrics(360f, Float.POSITIVE_INFINITY))
    }
    @Test
    fun selectedToolDockItemScrollsIntoViewWithoutUnnecessaryMovement() {
        assertEquals(
            150,
            toolDockSelectedItemScrollTargetPx(
                currentScrollPx = 200,
                viewportWidthPx = 300,
                itemStartPx = 150,
                itemWidthPx = 80,
            ),
        )
        assertEquals(
            200,
            toolDockSelectedItemScrollTargetPx(
                currentScrollPx = 100,
                viewportWidthPx = 300,
                itemStartPx = 420,
                itemWidthPx = 80,
            ),
        )
        assertEquals(
            100,
            toolDockSelectedItemScrollTargetPx(
                currentScrollPx = 100,
                viewportWidthPx = 300,
                itemStartPx = 250,
                itemWidthPx = 80,
            ),
        )
    }

    @Test
    fun selectedToolDockItemKeepsBreathingRoomFromViewportEdges() {
        assertEquals(
            142,
            toolDockSelectedItemScrollTargetPx(
                currentScrollPx = 200,
                viewportWidthPx = 300,
                itemStartPx = 150,
                itemWidthPx = 80,
                edgeInsetPx = 8,
            ),
        )
        assertEquals(
            208,
            toolDockSelectedItemScrollTargetPx(
                currentScrollPx = 100,
                viewportWidthPx = 300,
                itemStartPx = 420,
                itemWidthPx = 80,
                edgeInsetPx = 8,
            ),
        )
        assertEquals(
            100,
            toolDockSelectedItemScrollTargetPx(
                currentScrollPx = 100,
                viewportWidthPx = 300,
                itemStartPx = 250,
                itemWidthPx = 80,
                edgeInsetPx = 8,
            ),
        )
    }

    @Test
    fun selectedToolDockItemKeepsItsLeadingEdgeWhenWiderThanViewport() {
        assertEquals(
            500,
            toolDockSelectedItemScrollTargetPx(
                currentScrollPx = 0,
                viewportWidthPx = 300,
                itemStartPx = 500,
                itemWidthPx = 400,
            ),
        )
    }

    @Test
    fun selectedToolDockScrollTargetHandlesInvalidGeometrySafely() {
        assertEquals(
            0,
            toolDockSelectedItemScrollTargetPx(
                currentScrollPx = -10,
                viewportWidthPx = 300,
                itemStartPx = -5,
                itemWidthPx = 80,
            ),
        )
        assertEquals(
            42,
            toolDockSelectedItemScrollTargetPx(
                currentScrollPx = 42,
                viewportWidthPx = 0,
                itemStartPx = 100,
                itemWidthPx = 80,
            ),
        )
        assertEquals(
            Int.MAX_VALUE,
            toolDockSelectedItemScrollTargetPx(
                currentScrollPx = 0,
                viewportWidthPx = 100,
                itemStartPx = Int.MAX_VALUE,
                itemWidthPx = Int.MAX_VALUE,
            ),
        )
    }


    @Test
    fun selectedToolDockScrollInsetIsBoundedByHalfTheViewport() {
        assertEquals(
            100,
            toolDockSelectedItemScrollTargetPx(
                currentScrollPx = 0,
                viewportWidthPx = 100,
                itemStartPx = 150,
                itemWidthPx = 20,
                edgeInsetPx = Int.MAX_VALUE,
            ),
        )
    }

    @Test
    fun negativeSelectedToolDockScrollInsetFallsBackToZero() {
        assertEquals(
            70,
            toolDockSelectedItemScrollTargetPx(
                currentScrollPx = 0,
                viewportWidthPx = 100,
                itemStartPx = 150,
                itemWidthPx = 20,
                edgeInsetPx = -8,
            ),
        )
    }


    @Test
    fun toolDockButtonContentPaddingIsCanonicalAndZeroOnAllSides() {
        val padding = VyroCutControlMetrics.ToolDockButtonContentPadding

        assertEquals(0.dp, padding.calculateLeftPadding(androidx.compose.ui.unit.LayoutDirection.Ltr))
        assertEquals(0.dp, padding.calculateRightPadding(androidx.compose.ui.unit.LayoutDirection.Ltr))
        assertEquals(0.dp, padding.calculateTopPadding())
        assertEquals(0.dp, padding.calculateBottomPadding())
    }

    @Test
    fun toolDockIndicatorTopGapUsesCanonicalDesignSystemMetric() {
        assertEquals(
            VyroCutSpacing.XXSmallDp,
            VyroCutControlMetrics.ToolDockIndicatorTopGapDp,
        )
        assertTrue(VyroCutControlMetrics.ToolDockIndicatorTopGapDp >= 0)
    }

    @Test
    fun toolDockItemVerticalRhythmUsesSemanticTokens() {
        assertEquals(VyroCutSpacing.XSmallDp, VyroCutControlMetrics.ToolDockItemVerticalPaddingDp)
        assertEquals(VyroCutSpacing.XSmallDp, VyroCutControlMetrics.ToolDockIconLabelGapDp)
    }
}
