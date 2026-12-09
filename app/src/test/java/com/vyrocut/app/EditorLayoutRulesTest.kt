package com.vyrocut.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class EditorLayoutRulesTest {
    @Test
    fun safeDrawingInsetsReduceTheViewportBeforeCompactBreakpointsAreChosen() {
        // A 640 dp window with 24 dp top and 48 dp bottom safe areas leaves
        // a 568 dp content viewport for editor sizing.
        val contentHeightAfterSafeInsets = 640 - 24 - 48
        val metrics = editorLayoutMetrics(
            windowHeightDp = contentHeightAfterSafeInsets,
            windowWidthDp = 360,
        )

        // Preview sizing uses integer dp division (568 / 5 = 113).
        assertEquals(113, metrics.previewHeightDp)
        assertEquals(COMPACT_EDITOR_SECTION_SPACING_DP, metrics.sectionSpacingDp)
        assertTrue(metrics.stackPreviewMetadataAboveTransportControls)
    }

    @Test
    fun tightWindowReducesPreviewAndSectionSpacing() {
        val metrics = editorLayoutMetrics(480)

        assertEquals(96, metrics.previewHeightDp)
        assertEquals(TIGHT_EDITOR_SECTION_SPACING_DP, metrics.sectionSpacingDp)
        assertEquals(TIGHT_EDITOR_CONTENT_PADDING_VERTICAL_DP, metrics.contentPaddingVerticalDp)
    }

    @Test
    fun compactWindowOutsideTightRangeKeepsCompactSpacing() {
        val metrics = editorLayoutMetrics(EDITOR_TIGHT_WINDOW_HEIGHT_DP)

        assertEquals(COMPACT_EDITOR_SECTION_SPACING_DP, metrics.sectionSpacingDp)
        assertEquals(COMPACT_EDITOR_SECTION_SPACING_DP, metrics.contentPaddingVerticalDp)
    }

    @Test
    fun veryShortWindowKeepsPreviewAboveUsableMinimum() {
        assertEquals(
            MIN_COMPACT_EDITOR_PREVIEW_HEIGHT_DP,
            editorLayoutMetrics(320).previewHeightDp,
        )
    }

    @Test
    fun mediumAndTallWindowsKeepExistingPreviewScaling() {
        assertEquals(112, editorLayoutMetrics(560).previewHeightDp)
        assertEquals(148, editorLayoutMetrics(740).previewHeightDp)
        assertEquals(MAX_EDITOR_PREVIEW_HEIGHT_DP, editorLayoutMetrics(1_000).previewHeightDp)
    }

    @Test
    fun regularWindowKeepsStandardEditorSpacing() {
        val metrics = editorLayoutMetrics(600)

        assertEquals(DEFAULT_EDITOR_SECTION_SPACING_DP, metrics.sectionSpacingDp)
        assertEquals(DEFAULT_EDITOR_SECTION_SPACING_DP, metrics.contentPaddingVerticalDp)
    }

    @Test
    fun compactWidthStacksPreviewMetadataAboveTransportControls() {
        assertEquals(
            true,
            editorLayoutMetrics(640, EDITOR_COMPACT_WINDOW_WIDTH_DP - 1)
                .stackPreviewMetadataAboveTransportControls,
        )
        assertEquals(
            true,
            editorLayoutMetrics(640, EDITOR_COMPACT_WINDOW_WIDTH_DP)
                .stackPreviewMetadataAboveTransportControls,
        )
        val inlineWindowWidth = EDITOR_COMPACT_WINDOW_WIDTH_DP +
            2 * VyroCutInsets.StandardHorizontalDp
        assertEquals(
            false,
            editorLayoutMetrics(640, inlineWindowWidth)
                .stackPreviewMetadataAboveTransportControls,
        )
        assertEquals(
            false,
            editorLayoutMetrics(640, 600)
                .stackPreviewMetadataAboveTransportControls,
        )
    }

    @Test
    fun missingSourceRelinkActionReservesAdditionalInlineWidth() {
        val relinkThreshold = EDITOR_COMPACT_WINDOW_WIDTH_DP +
            EDITOR_RELINK_ACTION_EXTRA_WIDTH_DP +
            2 * VyroCutInsets.StandardHorizontalDp

        assertEquals(
            true,
            editorLayoutMetrics(
                windowHeightDp = 640,
                windowWidthDp = EDITOR_COMPACT_WINDOW_WIDTH_DP,
                hasPreviewRelinkAction = true,
            ).stackPreviewMetadataAboveTransportControls,
        )
        assertEquals(
            true,
            editorLayoutMetrics(640, relinkThreshold - 1, hasPreviewRelinkAction = true)
                .stackPreviewMetadataAboveTransportControls,
        )
        assertEquals(
            false,
            editorLayoutMetrics(640, relinkThreshold, hasPreviewRelinkAction = true)
                .stackPreviewMetadataAboveTransportControls,
        )
        assertEquals(
            true,
            editorLayoutMetrics(640, EDITOR_COMPACT_WINDOW_WIDTH_DP)
                .stackPreviewMetadataAboveTransportControls,
        )
    }

    @Test
    fun previewSubtitleLineBudgetMatchesStackedMetadataLayout() {
        val inline = editorLayoutMetrics(640, 600)
        assertEquals(false, inline.stackPreviewMetadataAboveTransportControls)
        assertEquals(EDITOR_PREVIEW_INLINE_SUBTITLE_MAX_LINES, inline.previewMetadataSubtitleMaxLines)

        val compact = editorLayoutMetrics(640, EDITOR_COMPACT_WINDOW_WIDTH_DP - 1)
        assertEquals(true, compact.stackPreviewMetadataAboveTransportControls)
        assertEquals(EDITOR_PREVIEW_STACKED_SUBTITLE_MAX_LINES, compact.previewMetadataSubtitleMaxLines)

        val relinkCompact = editorLayoutMetrics(
            640,
            EDITOR_COMPACT_WINDOW_WIDTH_DP + EDITOR_RELINK_ACTION_EXTRA_WIDTH_DP +
                2 * VyroCutInsets.StandardHorizontalDp - 1,
            hasPreviewRelinkAction = true,
        )
        assertEquals(true, relinkCompact.stackPreviewMetadataAboveTransportControls)
        assertEquals(EDITOR_PREVIEW_STACKED_SUBTITLE_MAX_LINES, relinkCompact.previewMetadataSubtitleMaxLines)

        val relinkInline = editorLayoutMetrics(
            640,
            EDITOR_COMPACT_WINDOW_WIDTH_DP + EDITOR_RELINK_ACTION_EXTRA_WIDTH_DP +
                2 * VyroCutInsets.StandardHorizontalDp,
            hasPreviewRelinkAction = true,
        )
        assertEquals(false, relinkInline.stackPreviewMetadataAboveTransportControls)
        assertEquals(EDITOR_PREVIEW_INLINE_SUBTITLE_MAX_LINES, relinkInline.previewMetadataSubtitleMaxLines)

        val accessible = editorLayoutMetrics(640, 600, fontScale = 1.3f)
        assertEquals(true, accessible.stackPreviewMetadataAboveTransportControls)
        assertEquals(EDITOR_PREVIEW_STACKED_SUBTITLE_MAX_LINES, accessible.previewMetadataSubtitleMaxLines)
    }

    @Test
    fun tightWindowStacksPreviewMetadataWithoutSpendingTwoSubtitleLines() {
        val tightWithRelink = editorLayoutMetrics(
            windowHeightDp = EDITOR_TIGHT_WINDOW_HEIGHT_DP - 1,
            windowWidthDp = 360,
            hasPreviewRelinkAction = true,
        )
        val atTightBoundary = editorLayoutMetrics(
            windowHeightDp = EDITOR_TIGHT_WINDOW_HEIGHT_DP,
            windowWidthDp = 360,
            hasPreviewRelinkAction = true,
        )

        assertTrue(tightWithRelink.stackPreviewMetadataAboveTransportControls)
        assertEquals(
            EDITOR_PREVIEW_INLINE_SUBTITLE_MAX_LINES,
            tightWithRelink.previewMetadataSubtitleMaxLines,
        )
        assertTrue(atTightBoundary.stackPreviewMetadataAboveTransportControls)
        assertEquals(
            EDITOR_PREVIEW_STACKED_SUBTITLE_MAX_LINES,
            atTightBoundary.previewMetadataSubtitleMaxLines,
        )
    }

    @Test
    fun clipActionLabelsCompactBeforeTheSplitControlLosesReadableWidth() {
        val standardHorizontalInsets = 2 * VyroCutEditorChromeMetrics.HorizontalContentPaddingDp
        val minimumWindowWidth =
            EDITOR_CLIP_ACTION_STANDARD_LABEL_MIN_WIDTH_DP + standardHorizontalInsets

        assertTrue(editorLayoutMetrics(640, minimumWindowWidth - 1).useCompactClipActionLabels)
        assertFalse(editorLayoutMetrics(640, minimumWindowWidth).useCompactClipActionLabels)
        // The outer window can meet the 680dp threshold while its padded
        // toolbar content is still too narrow for the standard labels.
        assertTrue(editorLayoutMetrics(640, EDITOR_CLIP_ACTION_STANDARD_LABEL_MIN_WIDTH_DP).useCompactClipActionLabels)
        assertTrue(editorLayoutMetrics(640, 900, fontScale = EDITOR_LARGE_FONT_SCALE_THRESHOLD).useCompactClipActionLabels)
        assertFalse(editorLayoutMetrics(640, 900, fontScale = EDITOR_LARGE_FONT_SCALE_THRESHOLD - 0.001f).useCompactClipActionLabels)
        assertTrue(editorLayoutMetrics(640, 0).useCompactClipActionLabels)
    }

    @Test
    fun clipActionTrimAndDeleteMoveIntoOverflowBelowTheFullToolbarWidth() {
        val minimumWindowWidth =
            VyroCutEditorLayoutMetrics.ClipActionControlsMinimumContentWidthDp +
                2 * VyroCutEditorLayoutMetrics.NarrowWindowHorizontalContentPaddingDp

        val atMinimum = editorLayoutMetrics(640, minimumWindowWidth)
        val belowMinimum = editorLayoutMetrics(640, minimumWindowWidth - 1)

        assertEquals(
            VyroCutEditorLayoutMetrics.ClipActionControlsMinimumContentWidthDp,
            atMinimum.clipActionControlsMinimumContentWidthDp,
        )
        assertFalse(atMinimum.useClipActionOverflowMenu)
        assertTrue(belowMinimum.useClipActionOverflowMenu)
        assertFalse(atMinimum.useClipActionIconOnlyButtons)
        assertFalse(belowMinimum.useClipActionIconOnlyButtons)
    }

    @Test
    fun narrowWindowsUseTighterHorizontalInsetsWithoutShrinkingControls() {
        val narrow = editorLayoutMetrics(640, 359)
        val atBreakpoint = editorLayoutMetrics(640, 360)

        assertEquals(VyroCutEditorLayoutMetrics.NarrowWindowHorizontalContentPaddingDp, narrow.contentPaddingHorizontalDp)
        assertEquals(VyroCutEditorChromeMetrics.HorizontalContentPaddingDp, atBreakpoint.contentPaddingHorizontalDp)
        assertEquals(
            VyroCutEditorLayoutMetrics.ClipActionControlsMinimumContentWidthDp,
            narrow.clipActionControlsMinimumContentWidthDp,
        )

        val minimumWindowWidth = narrow.clipActionControlsMinimumContentWidthDp +
            2 * narrow.contentPaddingHorizontalDp
        assertFalse(editorLayoutMetrics(640, minimumWindowWidth).useClipActionOverflowMenu)
        assertTrue(editorLayoutMetrics(640, minimumWindowWidth - 1).useClipActionOverflowMenu)
    }

    @Test
    fun clipActionMinimumWidthGrowsWithFontScaleAndCapsAtFourTimes() {
        val base = VyroCutEditorLayoutMetrics.ClipActionControlsMinimumContentWidthDp
        val insets = 2 * VyroCutEditorChromeMetrics.HorizontalContentPaddingDp

        assertEquals(base, editorLayoutMetrics(640, 640, fontScale = 1f).clipActionControlsMinimumContentWidthDp)
        assertEquals(base + 24, editorLayoutMetrics(640, 640, fontScale = 1.5f).clipActionControlsMinimumContentWidthDp)
        assertEquals(base + 48, editorLayoutMetrics(640, 640, fontScale = 2f).clipActionControlsMinimumContentWidthDp)
        assertEquals(base + 72, editorLayoutMetrics(640, 640, fontScale = 2.5f).clipActionControlsMinimumContentWidthDp)
        assertEquals(base + 144, editorLayoutMetrics(640, 640, fontScale = 4f).clipActionControlsMinimumContentWidthDp)
        assertEquals(
            editorLayoutMetrics(640, 640, fontScale = 4f).clipActionControlsMinimumContentWidthDp,
            editorLayoutMetrics(640, 640, fontScale = 4.5f).clipActionControlsMinimumContentWidthDp,
        )
        assertTrue(editorLayoutMetrics(640, base + insets + 23, fontScale = 1.5f).useClipActionOverflowMenu)
        assertFalse(editorLayoutMetrics(640, base + insets + 24, fontScale = 1.5f).useClipActionOverflowMenu)
        assertTrue(editorLayoutMetrics(640, base + insets + 143, fontScale = 4f).useClipActionOverflowMenu)
        assertFalse(editorLayoutMetrics(640, base + insets + 144, fontScale = 4f).useClipActionOverflowMenu)
        assertEquals(
            editorLayoutMetrics(640, 640, fontScale = 1f).clipActionControlsMinimumContentWidthDp,
            editorLayoutMetrics(640, 640, fontScale = Float.NaN).clipActionControlsMinimumContentWidthDp,
        )
    }

    @Test
    fun narrowClipActionsUseIconOnlyButtonsAtLargeFontScales() {
        assertFalse(editorLayoutMetrics(640, 400, fontScale = 1.5f).useClipActionIconOnlyButtons)
        assertTrue(editorLayoutMetrics(640, 400, fontScale = 2f).useClipActionIconOnlyButtons)
        assertTrue(editorLayoutMetrics(640, 400, fontScale = 4f).useClipActionIconOnlyButtons)
        assertFalse(editorLayoutMetrics(640, 600, fontScale = 4f).useClipActionIconOnlyButtons)
        assertFalse(editorLayoutMetrics(640, 400, fontScale = Float.NaN).useClipActionIconOnlyButtons)
        assertEquals(
            editorLayoutMetrics(640, 400, fontScale = 4f),
            editorLayoutMetrics(640, 400, fontScale = 4.5f),
        )
    }

    @Test
    fun timelineHistoryActionsMoveIntoOverflowBeforeHeaderRunsOutOfRoom() {
        assertFalse(editorTimelineHistoryActionsUseOverflowMenu(400, 1f))
        assertFalse(editorTimelineHistoryActionsUseOverflowMenu(400, 0.5f))
        assertTrue(editorTimelineHistoryActionsUseOverflowMenu(399, 1f))
        assertTrue(editorTimelineHistoryActionsUseOverflowMenu(447, 2f))
        assertFalse(editorTimelineHistoryActionsUseOverflowMenu(448, 2f))
        assertTrue(editorTimelineHistoryActionsUseOverflowMenu(360, 4f))
        assertFalse(editorTimelineHistoryActionsUseOverflowMenu(544, 4f))
        assertTrue(editorTimelineHistoryActionsUseOverflowMenu(0, 1f))
        assertTrue(editorTimelineHistoryActionsUseOverflowMenu(360, Float.NaN))
        assertTrue(editorTimelineHistoryActionsUseOverflowMenu(360, Float.POSITIVE_INFINITY))
        assertFalse(editorTimelineHistoryActionsUseOverflowMenu(-1, 1f))
    }

    @Test
    fun transportControlMinimumWidthUsesBoundedFontScale() {
        assertEquals(340, editorTransportControlsMinimumWindowWidthDp(1f))
        assertEquals(360, editorTransportControlsMinimumWindowWidthDp(1.5f))
        assertEquals(380, editorTransportControlsMinimumWindowWidthDp(2f))
        assertEquals(460, editorTransportControlsMinimumWindowWidthDp(4f))
        assertEquals(460, editorTransportControlsMinimumWindowWidthDp(4.5f))
        assertEquals(340, editorTransportControlsMinimumWindowWidthDp(Float.NaN))
        assertEquals(340, editorTransportControlsMinimumWindowWidthDp(0f))
    }

    @Test
    fun narrowWindowsMoveSeekActionsIntoOverflowInsteadOfScrollingTransportControls() {
        assertTrue(editorLayoutMetrics(640, 339).useTransportSeekOverflowMenu)
        assertFalse(editorLayoutMetrics(640, 340).useTransportSeekOverflowMenu)
        assertFalse(editorLayoutMetrics(640, 360).useTransportSeekOverflowMenu)
        assertTrue(
            VyroCutEditorChromeMetrics.TransportSeekButtonSizeDp >=
                VyroCutControlMetrics.MinimumTouchTargetDp,
        )
    }

    @Test
    fun transportSeekOverflowThresholdGrowsThroughFourTimesFontScale() {
        assertTrue(editorLayoutMetrics(640, 359, fontScale = 1.5f).useTransportSeekOverflowMenu)
        assertFalse(editorLayoutMetrics(640, 360, fontScale = 1.5f).useTransportSeekOverflowMenu)
        assertTrue(editorLayoutMetrics(640, 379, fontScale = 2f).useTransportSeekOverflowMenu)
        assertFalse(editorLayoutMetrics(640, 380, fontScale = 2f).useTransportSeekOverflowMenu)
        assertTrue(editorLayoutMetrics(640, 399, fontScale = 2.5f).useTransportSeekOverflowMenu)
        assertFalse(editorLayoutMetrics(640, 400, fontScale = 2.5f).useTransportSeekOverflowMenu)
        assertTrue(editorLayoutMetrics(640, 459, fontScale = 4f).useTransportSeekOverflowMenu)
        assertFalse(editorLayoutMetrics(640, 460, fontScale = 4f).useTransportSeekOverflowMenu)
        assertEquals(
            editorLayoutMetrics(640, 460, fontScale = 4f),
            editorLayoutMetrics(640, 460, fontScale = 4.5f),
        )
    }

    @Test
    fun zeroWidthWindowCompactsEditorControlsInsteadOfUsingNormalWidthFallback() {
        val metrics = editorLayoutMetrics(640, 0)

        // At zero measured width the safe inset is zero; applying even the
        // compact preset would leave no non-negative content viewport.
        assertEquals(0, metrics.contentPaddingHorizontalDp)
        assertTrue(metrics.stackPreviewMetadataAboveTransportControls)
        assertTrue(metrics.useCompactClipActionLabels)
        assertTrue(metrics.useClipActionOverflowMenu)
        assertTrue(metrics.useTransportSeekOverflowMenu)
        assertFalse(metrics.useClipActionIconOnlyButtons)
    }

    @Test
    fun verticalContentPaddingNeverConsumesMoreThanHalfMeasuredHeight() {
        listOf(0, 1, 2, 3, 4, 7, 8, 9, 15, 16, 17, 319, 320, 480, 520, 600).forEach { heightDp ->
            val metrics = editorLayoutMetrics(windowHeightDp = heightDp)
            assertTrue(
                "Vertical content padding exceeded half of ${heightDp}dp",
                metrics.contentPaddingVerticalDp in 0..(heightDp / 2),
            )
        }

        // The cap only affects windows shorter than twice the preferred inset.
        assertEquals(TIGHT_EDITOR_CONTENT_PADDING_VERTICAL_DP, editorLayoutMetrics(8).contentPaddingVerticalDp)
        assertEquals(TIGHT_EDITOR_CONTENT_PADDING_VERTICAL_DP, editorLayoutMetrics(480).contentPaddingVerticalDp)
        assertEquals(COMPACT_EDITOR_SECTION_SPACING_DP, editorLayoutMetrics(520).contentPaddingVerticalDp)
        assertEquals(DEFAULT_EDITOR_SECTION_SPACING_DP, editorLayoutMetrics(600).contentPaddingVerticalDp)
    }

    @Test
    fun negativeWindowWidthUsesSafeCompactFallback() {
        val expected = editorLayoutMetrics(640, EDITOR_LAYOUT_FALLBACK_WINDOW_WIDTH_DP)

        assertEquals(true, expected.stackPreviewMetadataAboveTransportControls)
        assertEquals(expected, editorLayoutMetrics(640, -1))
    }

    @Test
    fun missingWindowWidthDefaultsToCompactMetadataLayout() {
        assertEquals(
            true,
            editorLayoutMetrics(640).stackPreviewMetadataAboveTransportControls,
        )
    }

    @Test
    fun availableWindowHeightUsesExactTightAndCompactBoundaries() {
        val justBelowTight = editorLayoutMetrics(519)
        val atTightBoundary = editorLayoutMetrics(520)
        val justBelowCompact = editorLayoutMetrics(599)
        val atCompactBoundary = editorLayoutMetrics(600)

        assertEquals(103, justBelowTight.previewHeightDp)
        assertEquals(TIGHT_EDITOR_SECTION_SPACING_DP, justBelowTight.sectionSpacingDp)

        assertEquals(104, atTightBoundary.previewHeightDp)
        assertEquals(COMPACT_EDITOR_SECTION_SPACING_DP, atTightBoundary.sectionSpacingDp)

        assertEquals(119, justBelowCompact.previewHeightDp)
        assertEquals(COMPACT_EDITOR_SECTION_SPACING_DP, justBelowCompact.sectionSpacingDp)

        assertEquals(120, atCompactBoundary.previewHeightDp)
        assertEquals(DEFAULT_EDITOR_SECTION_SPACING_DP, atCompactBoundary.sectionSpacingDp)
    }

    @Test
    fun largeFontScaleStacksPreviewMetadataEvenOnWideWindows() {
        assertEquals(
            true,
            editorLayoutMetrics(
                windowHeightDp = 640,
                windowWidthDp = 600,
                fontScale = EDITOR_LARGE_FONT_SCALE_THRESHOLD,
            ).stackPreviewMetadataAboveTransportControls,
        )
        assertEquals(
            true,
            editorLayoutMetrics(640, 600, fontScale = 1.3f)
                .stackPreviewMetadataAboveTransportControls,
        )
    }

    @Test
    fun fontScaleBelowThresholdKeepsWidePreviewMetadataInline() {
        assertEquals(
            false,
            editorLayoutMetrics(
                windowHeightDp = 640,
                windowWidthDp = 600,
                fontScale = EDITOR_LARGE_FONT_SCALE_THRESHOLD - 0.001f,
            ).stackPreviewMetadataAboveTransportControls,
        )
    }

    @Test
    fun largeFontScaleReducesPreviewGraduallyAndCapsTheReduction() {
        assertEquals(128, editorLayoutMetrics(640, 600, fontScale = 1.15f).previewHeightDp)
        assertEquals(122, editorLayoutMetrics(640, 600, fontScale = 1.3f).previewHeightDp)
        assertEquals(115, editorLayoutMetrics(640, 600, fontScale = 1.5f).previewHeightDp)
        assertEquals(113, editorLayoutMetrics(640, 600, fontScale = 1.8f).previewHeightDp)
        assertEquals(113, editorLayoutMetrics(640, 600, fontScale = 2.5f).previewHeightDp)
    }

    @Test
    fun fontScalePreviewReductionNeverCrossesWindowClassMinimums() {
        assertEquals(
            MIN_COMPACT_EDITOR_PREVIEW_HEIGHT_DP,
            editorLayoutMetrics(480, 600, fontScale = 2f).previewHeightDp,
        )
        assertEquals(
            MIN_TIGHT_EDITOR_PREVIEW_HEIGHT_DP,
            editorLayoutMetrics(560, 600, fontScale = 2f).previewHeightDp,
        )
        assertEquals(
            MIN_EDITOR_PREVIEW_HEIGHT_DP,
            editorLayoutMetrics(600, 600, fontScale = 2f).previewHeightDp,
        )
        assertEquals(
            MIN_COMPACT_EDITOR_PREVIEW_HEIGHT_DP,
            editorLayoutMetrics(320, 600, fontScale = 2f).previewHeightDp,
        )
    }

    @Test
    fun fontScaleBelowThresholdKeepsExistingPreviewHeight() {
        assertEquals(128, editorLayoutMetrics(640, 600, fontScale = 1.149f).previewHeightDp)
    }

    @Test
    fun invalidFontScaleFallsBackWithoutChangingWidthRules() {
        val expected = editorLayoutMetrics(640, 600, fontScale = 1f)

        assertEquals(expected, editorLayoutMetrics(640, 600, fontScale = 0f))
        assertEquals(expected, editorLayoutMetrics(640, 600, fontScale = -1f))
        assertEquals(expected, editorLayoutMetrics(640, 600, fontScale = Float.NaN))
        assertEquals(expected, editorLayoutMetrics(640, 600, fontScale = Float.POSITIVE_INFINITY))
    }

    @Test
    fun editorLayoutFontScaleUsesTheSharedFourTimesUpperBound() {
        val fourTimes = editorLayoutMetrics(640, 600, fontScale = 4f)
        assertEquals(fourTimes, editorLayoutMetrics(640, 600, fontScale = 4.5f))
        assertEquals(fourTimes, editorLayoutMetrics(640, 600, fontScale = Float.MAX_VALUE))
    }

    @Test
    fun invalidWindowHeightUsesSafeFallback() {
        val expected = editorLayoutMetrics(EDITOR_LAYOUT_FALLBACK_WINDOW_HEIGHT_DP)

        assertEquals(expected, editorLayoutMetrics(-1))
        assertEquals(expected.previewHeightDp, editorPreviewHeightDp(-1))
        assertEquals(
            editorWorkspaceVerticalMetrics(
                EDITOR_LAYOUT_FALLBACK_WINDOW_HEIGHT_DP,
                hasExpandedToolPanel = false,
            ),
            editorWorkspaceVerticalMetrics(-1, hasExpandedToolPanel = false),
        )
    }

    @Test
    fun zeroMeasuredWindowHeightProducesZeroPreviewAndWorkspaceViewports() {
        assertEquals(0, editorLayoutMetrics(0).previewHeightDp)
        assertEquals(0, editorLayoutMetrics(0).contentPaddingVerticalDp)
        assertEquals(0, editorPreviewHeightDp(0))

        listOf(false, true).forEach { hasExpandedToolPanel ->
            val metrics = editorWorkspaceVerticalMetrics(
                windowHeightDp = 0,
                hasExpandedToolPanel = hasExpandedToolPanel,
                fontScale = 4f,
            )
            assertEquals(0, metrics.timelineViewportMaxHeightDp)
            assertEquals(0, metrics.toolPanelMaxHeightDp)
        }

        val expanded = editorWorkspaceVerticalMetrics(0, hasExpandedToolPanel = true)
        assertEquals(0, expanded.previewHeightReductionDp)
        assertEquals(
            0,
            editorWorkspacePreviewHeightDp(
                basePreviewHeightDp = 0,
                previewHeightReductionDp = expanded.previewHeightReductionDp,
                hasExpandedToolPanel = true,
            ),
        )
    }

    @Test
    fun zeroWidthEditorHeaderPreservesMeasuredWidthAndCompactsActions() {
        assertEquals(0, editorHeaderAvailableWidthDp(0, 0))
        assertEquals(0, editorHeaderAvailableWidthDp(0, 12))
        assertFalse(editorHeaderShowsProjectNavigationLabel(editorHeaderAvailableWidthDp(0, 0)))
        assertFalse(editorHeaderShowsBrandTitle(editorHeaderAvailableWidthDp(0, 0)))

        val fallbackContentWidth = EDITOR_LAYOUT_FALLBACK_WINDOW_WIDTH_DP -
            2 * VyroCutEditorChromeMetrics.HorizontalContentPaddingDp
        assertEquals(
            fallbackContentWidth,
            editorHeaderAvailableWidthDp(
                windowWidthDp = -1,
                horizontalContentPaddingDp = VyroCutEditorChromeMetrics.HorizontalContentPaddingDp,
            ),
        )
    }

    @Test
    fun editorHeaderBreakpointsUseWidthAfterHorizontalContentInsets() {
        val standardInsetDp = VyroCutEditorChromeMetrics.HorizontalContentPaddingDp
        val narrowInsetDp = VyroCutEditorLayoutMetrics.NarrowWindowHorizontalContentPaddingDp

        // The project-navigation label needs 360dp of actual row width.
        assertEquals(
            360,
            editorHeaderAvailableWidthDp(
                windowWidthDp = 360 + 2 * standardInsetDp,
                horizontalContentPaddingDp = standardInsetDp,
            ),
        )
        assertTrue(
            editorHeaderShowsProjectNavigationLabel(
                editorHeaderAvailableWidthDp(380, standardInsetDp),
            ),
        )
        assertFalse(
            editorHeaderShowsProjectNavigationLabel(
                editorHeaderAvailableWidthDp(379, standardInsetDp),
            ),
        )

        // At a 360dp outer width the 10dp parent insets leave only 340dp,
        // so the long back label must collapse instead of crowding the title.
        assertFalse(
            editorHeaderShowsProjectNavigationLabel(
                editorHeaderAvailableWidthDp(360, standardInsetDp),
            ),
        )

        // The brand wordmark also yields at its actual content-width boundary.
        assertTrue(
            editorHeaderShowsBrandTitle(
                editorHeaderAvailableWidthDp(340, standardInsetDp),
            ),
        )
        assertFalse(
            editorHeaderShowsBrandTitle(
                editorHeaderAvailableWidthDp(339, standardInsetDp),
            ),
        )

        // Narrow windows use the smaller inset; padding is never allowed to
        // consume more than half the width on either side.
        assertEquals(
            308,
            editorHeaderAvailableWidthDp(320, narrowInsetDp),
        )
        assertEquals(0, editorHeaderAvailableWidthDp(24, Int.MAX_VALUE))
    }

    @Test
    fun editorHeaderCompactsBackLabelBeforeProjectNameLosesRoom() {
        assertFalse(editorHeaderShowsProjectNavigationLabel(359))
        assertTrue(editorHeaderShowsProjectNavigationLabel(360))
        assertFalse(editorHeaderShowsProjectNavigationLabel(375, fontScale = 1.5f))
        assertTrue(editorHeaderShowsProjectNavigationLabel(376, fontScale = 1.5f))
        assertFalse(editorHeaderShowsProjectNavigationLabel(391, fontScale = 2f))
        assertTrue(editorHeaderShowsProjectNavigationLabel(392, fontScale = 2f))
    }

    @Test
    fun editorHeaderBackLabelUsesSafeWidthAndFontScaleBounds() {
        val fallback = editorHeaderShowsProjectNavigationLabel(EDITOR_LAYOUT_FALLBACK_WINDOW_WIDTH_DP)
        assertFalse(editorHeaderShowsProjectNavigationLabel(0))
        assertEquals(fallback, editorHeaderShowsProjectNavigationLabel(-1))
        assertEquals(editorHeaderShowsProjectNavigationLabel(360), editorHeaderShowsProjectNavigationLabel(360, Float.NaN))
        assertEquals(editorHeaderShowsProjectNavigationLabel(456, 4f), editorHeaderShowsProjectNavigationLabel(456, 4.5f))
    }

    @Test
    fun editorHeaderYieldsBrandWordmarkBeforeProjectActionGetsTooNarrow() {
        assertFalse(editorHeaderShowsBrandTitle(319))
        assertTrue(editorHeaderShowsBrandTitle(320))
        assertFalse(editorHeaderShowsBrandTitle(367, fontScale = 1.5f))
        assertTrue(editorHeaderShowsBrandTitle(368, fontScale = 1.5f))
        assertFalse(editorHeaderShowsBrandTitle(415, fontScale = 2f))
        assertTrue(editorHeaderShowsBrandTitle(416, fontScale = 2f))
        assertFalse(editorHeaderShowsBrandTitle(463, fontScale = 2.5f))
        assertTrue(editorHeaderShowsBrandTitle(464, fontScale = 2.5f))
        assertFalse(editorHeaderShowsBrandTitle(607, fontScale = 4f))
        assertTrue(editorHeaderShowsBrandTitle(608, fontScale = 4f))
    }

    @Test
    fun editorHeaderUsesSafeWidthAndFontScaleBounds() {
        assertFalse(editorHeaderShowsBrandTitle(0))
        assertEquals(
            editorHeaderShowsBrandTitle(EDITOR_LAYOUT_FALLBACK_WINDOW_WIDTH_DP),
            editorHeaderShowsBrandTitle(-1),
        )
        assertEquals(editorHeaderShowsBrandTitle(320), editorHeaderShowsBrandTitle(320, Float.NaN))
        assertEquals(editorHeaderShowsBrandTitle(608, 4f), editorHeaderShowsBrandTitle(608, 4.5f))
        assertTrue(editorHeaderShowsBrandTitle(416, Float.POSITIVE_INFINITY))
    }
    @Test
    fun fixedWorkspaceKeepsTimelineAndToolPanelsInsideBoundedViewports() {
        val closed = editorWorkspaceVerticalMetrics(800, hasExpandedToolPanel = false)
        val open = editorWorkspaceVerticalMetrics(800, hasExpandedToolPanel = true)

        assertEquals(160, closed.timelineViewportMaxHeightDp)
        assertEquals(112, open.timelineViewportMaxHeightDp)
        assertEquals(160, closed.toolPanelMaxHeightDp)
        assertEquals(160, open.toolPanelMaxHeightDp)
        assertEquals(0, closed.previewHeightReductionDp)
        assertEquals(32, open.previewHeightReductionDp)
        assertEquals(EditorWorkspacePrimaryScrollableRegion.TIMELINE, closed.primaryScrollableRegion)
        assertEquals(EditorWorkspacePrimaryScrollableRegion.TOOL_PANEL, open.primaryScrollableRegion)
    }

    @Test
    fun activeToolPanelViewportGrowsWithWindowHeightAndStopsAtSharedCap() {
        val compact = editorWorkspaceVerticalMetrics(480, hasExpandedToolPanel = true)
        val medium = editorWorkspaceVerticalMetrics(560, hasExpandedToolPanel = true)
        val tall = editorWorkspaceVerticalMetrics(800, hasExpandedToolPanel = true)
        val atCap = editorWorkspaceVerticalMetrics(880, hasExpandedToolPanel = true)
        val beyondCap = editorWorkspaceVerticalMetrics(1200, hasExpandedToolPanel = true)

        assertEquals(96, compact.toolPanelMaxHeightDp)
        assertEquals(112, medium.toolPanelMaxHeightDp)
        assertEquals(160, tall.toolPanelMaxHeightDp)
        assertEquals(176, atCap.toolPanelMaxHeightDp)
        assertEquals(176, beyondCap.toolPanelMaxHeightDp)
        assertEquals(112, tall.timelineViewportMaxHeightDp)
        assertEquals(32, tall.previewHeightReductionDp)
        assertEquals(EditorWorkspacePrimaryScrollableRegion.TOOL_PANEL, tall.primaryScrollableRegion)
    }

    @Test
    fun activeToolPanelViewportExpandsForLargeAccessibilityTextWithinWindowBounds() {
        val standard = editorWorkspaceVerticalMetrics(800, hasExpandedToolPanel = true)
        val mediumText = editorWorkspaceVerticalMetrics(
            800,
            hasExpandedToolPanel = true,
            fontScale = 2f,
        )
        val largeText = editorWorkspaceVerticalMetrics(
            800,
            hasExpandedToolPanel = true,
            fontScale = 4f,
        )
        val cappedWindow = editorWorkspaceVerticalMetrics(
            1200,
            hasExpandedToolPanel = true,
            fontScale = 4f,
        )

        assertEquals(160, standard.toolPanelMaxHeightDp)
        assertEquals(172, mediumText.toolPanelMaxHeightDp)
        assertEquals(196, largeText.toolPanelMaxHeightDp)
        assertEquals(208, cappedWindow.toolPanelMaxHeightDp)
        assertEquals(largeText, editorWorkspaceVerticalMetrics(800, true, fontScale = 4.5f))
        assertEquals(standard, editorWorkspaceVerticalMetrics(800, true, fontScale = Float.NaN))

        // The accessibility allowance belongs to the active panel; it does not
        // change the timeline cap, preview reduction, or primary scroll owner.
        assertEquals(standard.timelineViewportMaxHeightDp, mediumText.timelineViewportMaxHeightDp)
        assertEquals(standard.timelineViewportMaxHeightDp, largeText.timelineViewportMaxHeightDp)
        assertEquals(standard.previewHeightReductionDp, largeText.previewHeightReductionDp)
        assertEquals(standard.primaryScrollableRegion, largeText.primaryScrollableRegion)
    }

    @Test
    fun workspaceViewportMinimumsScaleDownBelowTheTightWindowBreakpoint() {
        val expandedAt320 = editorWorkspaceVerticalMetrics(320, hasExpandedToolPanel = true)
        val defaultAt320 = editorWorkspaceVerticalMetrics(320, hasExpandedToolPanel = false)
        val ultraShort = editorWorkspaceVerticalMetrics(200, hasExpandedToolPanel = true)
        val justBelowBreakpoint = editorWorkspaceVerticalMetrics(519, hasExpandedToolPanel = true)
        val atBreakpoint = editorWorkspaceVerticalMetrics(520, hasExpandedToolPanel = true)

        assertEquals(54, expandedAt320.timelineViewportMaxHeightDp)
        assertEquals(64, expandedAt320.toolPanelMaxHeightDp)
        assertEquals(69, defaultAt320.timelineViewportMaxHeightDp)
        assertEquals(48, ultraShort.timelineViewportMaxHeightDp)
        assertEquals(48, ultraShort.toolPanelMaxHeightDp)

        // Existing minimums are fully restored at the tight-window boundary.
        assertEquals(88, justBelowBreakpoint.timelineViewportMaxHeightDp)
        assertEquals(104, justBelowBreakpoint.toolPanelMaxHeightDp)
        assertEquals(atBreakpoint.timelineViewportMaxHeightDp, justBelowBreakpoint.timelineViewportMaxHeightDp)
        assertEquals(atBreakpoint.toolPanelMaxHeightDp, justBelowBreakpoint.toolPanelMaxHeightDp)
    }

    @Test
    fun fixedWorkspaceUsesSafeBoundsForShortAndInvalidWindows() {
        val short = editorWorkspaceVerticalMetrics(480, hasExpandedToolPanel = true)
        val invalid = editorWorkspaceVerticalMetrics(-1, hasExpandedToolPanel = false)

        assertEquals(81, short.timelineViewportMaxHeightDp)
        assertEquals(96, short.toolPanelMaxHeightDp)
        assertEquals(19, short.previewHeightReductionDp)

        val fallback = editorWorkspaceVerticalMetrics(
            EDITOR_LAYOUT_FALLBACK_WINDOW_HEIGHT_DP,
            hasExpandedToolPanel = false,
        )
        assertEquals(fallback, invalid)
        assertEquals(112, invalid.timelineViewportMaxHeightDp)
        assertEquals(112, invalid.toolPanelMaxHeightDp)
    }


    @Test
    fun workspaceViewportCapsNeverExceedExtremelyShortWindowHeight() {
        listOf(1, 24, 32, 47, 63).forEach { windowHeightDp ->
            listOf(false, true).forEach { hasExpandedToolPanel ->
                val metrics = editorWorkspaceVerticalMetrics(
                    windowHeightDp = windowHeightDp,
                    hasExpandedToolPanel = hasExpandedToolPanel,
                )
                assertTrue(
                    "Timeline viewport exceeded ${windowHeightDp}dp",
                    metrics.timelineViewportMaxHeightDp in 0..windowHeightDp,
                )
                assertTrue(
                    "Tool viewport exceeded ${windowHeightDp}dp",
                    metrics.toolPanelMaxHeightDp in 0..windowHeightDp,
                )
            }
        }
    }

    @Test
    fun expandedToolPreviewReductionIsNotCancelledByCompactHeightFloor() {
        val compactBasePreviewDp = editorLayoutMetrics(320).previewHeightDp
        val compactWorkspace = editorWorkspaceVerticalMetrics(
            320,
            hasExpandedToolPanel = true,
        )
        val compactExpandedPreviewDp = editorWorkspacePreviewHeightDp(
            basePreviewHeightDp = compactBasePreviewDp,
            previewHeightReductionDp = compactWorkspace.previewHeightReductionDp,
            hasExpandedToolPanel = true,
        )

        assertEquals(MIN_COMPACT_EDITOR_PREVIEW_HEIGHT_DP, compactBasePreviewDp)
        assertEquals(13, compactWorkspace.previewHeightReductionDp)
        assertEquals(75, compactExpandedPreviewDp)
        assertTrue(compactExpandedPreviewDp < compactBasePreviewDp)
        assertTrue(
            compactExpandedPreviewDp >=
                VyroCutEditorWorkspaceMetrics.ExpandedToolPreviewMinimumHeightDp,
        )

        // Normal-height windows retain the previously applied reduction.
        val normalBasePreviewDp = editorLayoutMetrics(800).previewHeightDp
        val normalWorkspace = editorWorkspaceVerticalMetrics(800, hasExpandedToolPanel = true)
        assertEquals(
            normalBasePreviewDp - normalWorkspace.previewHeightReductionDp,
            editorWorkspacePreviewHeightDp(
                normalBasePreviewDp,
                normalWorkspace.previewHeightReductionDp,
                hasExpandedToolPanel = true,
            ),
        )
    }

    @Test
    fun expandedPreviewReductionNeverExceedsHeightAvailableAboveItsMinimum() {
        val windowHeights = listOf(
            0, 1, 24, 32, 47, 63, 64, 71, 72, 88, 200, 320, 480, 519, 520, 800, 1_200,
        )
        val fontScales = listOf(1f, 1.3f, 2f, 4f, 4.5f, Float.NaN)

        windowHeights.forEach { heightDp ->
            fontScales.forEach { fontScale ->
                val basePreviewHeightDp = editorLayoutMetrics(
                    windowHeightDp = heightDp,
                    fontScale = fontScale,
                ).previewHeightDp

                listOf(false, true).forEach { expanded ->
                    val workspace = editorWorkspaceVerticalMetrics(
                        windowHeightDp = heightDp,
                        hasExpandedToolPanel = expanded,
                        fontScale = fontScale,
                    )
                    val requestedMinimumDp = if (expanded) {
                        VyroCutEditorWorkspaceMetrics.ExpandedToolPreviewMinimumHeightDp
                    } else {
                        MIN_COMPACT_EDITOR_PREVIEW_HEIGHT_DP
                    }
                    val previewMinimumDp = requestedMinimumDp.coerceAtMost(basePreviewHeightDp)
                    val maximumReductionDp =
                        (basePreviewHeightDp - previewMinimumDp).coerceAtLeast(0)
                    val previewHeightDp = editorWorkspacePreviewHeightDp(
                        basePreviewHeightDp = basePreviewHeightDp,
                        previewHeightReductionDp = workspace.previewHeightReductionDp,
                        hasExpandedToolPanel = expanded,
                    )

                    assertTrue(
                        "Preview reduction exceeded available height at ${heightDp}dp, fontScale=$fontScale, expanded=$expanded",
                        workspace.previewHeightReductionDp in 0..maximumReductionDp,
                    )
                    assertTrue(
                        "Preview height escaped its bounds at ${heightDp}dp, fontScale=$fontScale, expanded=$expanded",
                        previewHeightDp in previewMinimumDp..basePreviewHeightDp,
                    )
                    assertTrue(workspace.timelineViewportMaxHeightDp in 0..heightDp)
                    assertTrue(workspace.toolPanelMaxHeightDp in 0..heightDp)
                }
            }
        }
    }

    @Test
    fun previewReductionOnlyAppliesToExpandedToolPanelsAndHonorsSafeBounds() {
        assertEquals(
            88,
            editorWorkspacePreviewHeightDp(88, previewHeightReductionDp = 40, hasExpandedToolPanel = false),
        )
        assertEquals(
            64,
            editorWorkspacePreviewHeightDp(100, previewHeightReductionDp = 500, hasExpandedToolPanel = true),
        )
        assertEquals(
            100,
            editorWorkspacePreviewHeightDp(100, previewHeightReductionDp = -10, hasExpandedToolPanel = true),
        )
        assertEquals(
            20,
            editorWorkspacePreviewHeightDp(20, previewHeightReductionDp = 20, hasExpandedToolPanel = true),
        )
    }

    @Test
    fun workspaceMetricsStayWithinWindowBoundsAcrossHeightAndFontScale() {
        val fontScales = listOf(
            1f,
            1.15f,
            1.5f,
            2f,
            3f,
            4f,
            4.5f,
            Float.NaN,
            Float.POSITIVE_INFINITY,
            Float.NEGATIVE_INFINITY,
        )

        for (windowHeightDp in 1..1_600) {
            for (hasExpandedToolPanel in listOf(false, true)) {
                for (fontScale in fontScales) {
                    val workspace = editorWorkspaceVerticalMetrics(
                        windowHeightDp = windowHeightDp,
                        hasExpandedToolPanel = hasExpandedToolPanel,
                        fontScale = fontScale,
                    )
                    assertTrue(
                        "Timeline viewport exceeded ${windowHeightDp}dp at font scale ${fontScale}",
                        workspace.timelineViewportMaxHeightDp in 0..windowHeightDp,
                    )
                    assertTrue(
                        "Tool viewport exceeded ${windowHeightDp}dp at font scale ${fontScale}",
                        workspace.toolPanelMaxHeightDp in 0..windowHeightDp,
                    )

                    val basePreview = editorLayoutMetrics(
                        windowHeightDp = windowHeightDp,
                        fontScale = fontScale,
                    ).previewHeightDp
                    val preview = editorWorkspacePreviewHeightDp(
                        basePreviewHeightDp = basePreview,
                        previewHeightReductionDp = workspace.previewHeightReductionDp,
                        hasExpandedToolPanel = hasExpandedToolPanel,
                    )
                    val expectedPreviewMinimum = (if (hasExpandedToolPanel) {
                        VyroCutEditorWorkspaceMetrics.ExpandedToolPreviewMinimumHeightDp
                    } else {
                        MIN_COMPACT_EDITOR_PREVIEW_HEIGHT_DP
                    }).coerceAtMost(windowHeightDp)
                    assertTrue(
                        "Preview fell below its feasible minimum at ${windowHeightDp}dp",
                        preview >= expectedPreviewMinimum,
                    )
                    assertTrue(
                        "Preview exceeded the measured window height at ${windowHeightDp}dp",
                        preview <= windowHeightDp,
                    )
                    assertTrue(
                        "Preview exceeded its base height at ${windowHeightDp}dp",
                        preview <= basePreview,
                    )
                    if (!hasExpandedToolPanel) {
                        assertEquals(basePreview, preview)
                    }
                }
            }
        }
    }


    @Test
    fun editorToolbarAndTransportOverflowStayAtExactWidthThresholdsAcrossFontScales() {
        val fontScales = listOf(1f, 1.15f, 1.5f, 2f, 3f, 4f)

        for (fontScale in fontScales) {
            for (windowWidthDp in 1..1_000) {
                val hasRelinkAction = windowWidthDp % 2 == 0
                val metrics = editorLayoutMetrics(
                    windowHeightDp = 640,
                    windowWidthDp = windowWidthDp,
                    fontScale = fontScale,
                    hasPreviewRelinkAction = hasRelinkAction,
                )
                val inlineMetadataMinimumWidth = EDITOR_COMPACT_WINDOW_WIDTH_DP +
                    (if (hasRelinkAction) EDITOR_RELINK_ACTION_EXTRA_WIDTH_DP else 0) +
                    2 * metrics.contentPaddingHorizontalDp
                val clipActionMinimumWindowWidth =
                    metrics.clipActionControlsMinimumContentWidthDp +
                        2 * metrics.contentPaddingHorizontalDp

                assertEquals(
                    "Transport overflow mismatch at width=${windowWidthDp}, fontScale=${fontScale}",
                    windowWidthDp < editorTransportControlsMinimumWindowWidthDp(fontScale),
                    metrics.useTransportSeekOverflowMenu,
                )
                assertEquals(
                    "Clip-action overflow mismatch at width=${windowWidthDp}, fontScale=${fontScale}",
                    windowWidthDp < clipActionMinimumWindowWidth,
                    metrics.useClipActionOverflowMenu,
                )
                assertEquals(
                    "Icon-only mode must require overflow and large text at width=${windowWidthDp}, fontScale=${fontScale}",
                    metrics.useClipActionOverflowMenu &&
                        fontScale >= VyroCutEditorLayoutMetrics.ClipActionIconOnlyFontScaleThreshold,
                    metrics.useClipActionIconOnlyButtons,
                )
                assertEquals(
                    "Compact labels mismatch at width=${windowWidthDp}, fontScale=${fontScale}",
                    windowWidthDp - 2 * metrics.contentPaddingHorizontalDp <
                        EDITOR_CLIP_ACTION_STANDARD_LABEL_MIN_WIDTH_DP ||
                        fontScale >= EDITOR_LARGE_FONT_SCALE_THRESHOLD,
                    metrics.useCompactClipActionLabels,
                )
                assertEquals(
                    "Preview metadata stacking mismatch at width=${windowWidthDp}, fontScale=${fontScale}",
                    windowWidthDp < inlineMetadataMinimumWidth ||
                        fontScale >= EDITOR_LARGE_FONT_SCALE_THRESHOLD,
                    metrics.stackPreviewMetadataAboveTransportControls,
                )
                assertEquals(
                    if (metrics.stackPreviewMetadataAboveTransportControls) {
                        EDITOR_PREVIEW_STACKED_SUBTITLE_MAX_LINES
                    } else {
                        EDITOR_PREVIEW_INLINE_SUBTITLE_MAX_LINES
                    },
                    metrics.previewMetadataSubtitleMaxLines,
                )
            }
        }
    }


    @Test
    fun workspaceViewportsNeverExceedPositiveWindowHeight() {
        val heights = listOf(1, 2, 24, 47, 48, 87, 88, 112, 519, 520, 600, 1_200, Int.MAX_VALUE)
        val fontScales = listOf(1f, 1.5f, 4f, Float.NaN)

        for (height in heights) {
            for (fontScale in fontScales) {
                val expandedTool = editorWorkspaceVerticalMetrics(
                    windowHeightDp = height,
                    hasExpandedToolPanel = true,
                    fontScale = fontScale,
                )
                val defaultTimeline = editorWorkspaceVerticalMetrics(
                    windowHeightDp = height,
                    hasExpandedToolPanel = false,
                    fontScale = fontScale,
                )

                assertTrue(expandedTool.timelineViewportMaxHeightDp in 0..height)
                assertTrue(expandedTool.toolPanelMaxHeightDp in 0..height)
                assertTrue(defaultTimeline.timelineViewportMaxHeightDp in 0..height)
                assertTrue(defaultTimeline.toolPanelMaxHeightDp in 0..height)
                assertEquals(
                    EditorWorkspacePrimaryScrollableRegion.TOOL_PANEL,
                    expandedTool.primaryScrollableRegion,
                )
                assertEquals(
                    EditorWorkspacePrimaryScrollableRegion.TIMELINE,
                    defaultTimeline.primaryScrollableRegion,
                )
                val basePreviewHeightDp = editorLayoutMetrics(
                    windowHeightDp = height,
                    fontScale = fontScale,
                ).previewHeightDp
                val minimumExpandedPreviewHeightDp =
                    VyroCutEditorWorkspaceMetrics.ExpandedToolPreviewMinimumHeightDp
                        .coerceAtMost(basePreviewHeightDp)
                val maximumPreviewReductionDp =
                    (basePreviewHeightDp - minimumExpandedPreviewHeightDp).coerceAtLeast(0)
                assertTrue(
                    "Expanded preview reduction exceeded available height=$height, fontScale=$fontScale",
                    expandedTool.previewHeightReductionDp in 0..maximumPreviewReductionDp,
                )
                if (maximumPreviewReductionDp >=
                    VyroCutEditorWorkspaceMetrics.ExpandedToolPreviewReductionMinDp
                ) {
                    assertTrue(
                        expandedTool.previewHeightReductionDp >=
                            VyroCutEditorWorkspaceMetrics.ExpandedToolPreviewReductionMinDp,
                    )
                }
                assertEquals(0, defaultTimeline.previewHeightReductionDp)
            }
        }
    }

    @Test
    fun workspaceViewportAndPreviewBudgetsStayWithinMeasuredWindowAcrossResizes() {
        val windowHeights = listOf(0, 1, 24, 120, 320, 480, 640, 900, 1_080, 2_000)
        val windowWidths = listOf(0, 160, 320, 600, 1_200)
        val fontScales = listOf(
            0.5f,
            1f,
            1.5f,
            2f,
            4f,
            Float.NaN,
            Float.POSITIVE_INFINITY,
            Float.MAX_VALUE,
        )

        for (height in windowHeights) {
            for (width in windowWidths) {
                for (fontScale in fontScales) {
                    for (expandedToolPanel in listOf(false, true)) {
                        val layout = editorLayoutMetrics(
                            windowHeightDp = height,
                            windowWidthDp = width,
                            fontScale = fontScale,
                        )
                        val workspace = editorWorkspaceVerticalMetrics(
                            windowHeightDp = height,
                            hasExpandedToolPanel = expandedToolPanel,
                            fontScale = fontScale,
                        )
                        val previewAfterToolPanel = editorWorkspacePreviewHeightDp(
                            basePreviewHeightDp = layout.previewHeightDp,
                            previewHeightReductionDp = workspace.previewHeightReductionDp,
                            hasExpandedToolPanel = expandedToolPanel,
                        )

                        assertTrue("Preview exceeds measured height=$height", layout.previewHeightDp in 0..height)
                        assertTrue(
                            "Timeline viewport exceeds measured height=$height",
                            workspace.timelineViewportMaxHeightDp in 0..height,
                        )
                        assertTrue(
                            "Tool viewport exceeds measured height=$height",
                            workspace.toolPanelMaxHeightDp in 0..height,
                        )
                        assertTrue(
                            "Reduced preview exceeds its base height=$height",
                            previewAfterToolPanel in 0..layout.previewHeightDp,
                        )
                        assertEquals(
                            if (expandedToolPanel) {
                                EditorWorkspacePrimaryScrollableRegion.TOOL_PANEL
                            } else {
                                EditorWorkspacePrimaryScrollableRegion.TIMELINE
                            },
                            workspace.primaryScrollableRegion,
                        )
                    }
                }
            }
        }
    }

    @Test
    fun editorHorizontalInsetsNeverConsumeMoreThanMeasuredWindowWidth() {
        for (width in 0..24) {
            val metrics = editorLayoutMetrics(windowHeightDp = 640, windowWidthDp = width)
            assertTrue(
                "Horizontal insets exceed measured width=$width",
                2 * metrics.contentPaddingHorizontalDp <= width,
            )
        }

        assertEquals(
            VyroCutEditorLayoutMetrics.NarrowWindowHorizontalContentPaddingDp,
            editorLayoutMetrics(640, 359).contentPaddingHorizontalDp,
        )
        assertEquals(
            VyroCutEditorChromeMetrics.HorizontalContentPaddingDp,
            editorLayoutMetrics(640, 360).contentPaddingHorizontalDp,
        )
    }
    @Test
    fun boundedSymmetricInsetHandlesInvalidAndCollapsedDimensions() {
        assertEquals(0, boundedSymmetricInsetDp(0, 6))
        assertEquals(0, boundedSymmetricInsetDp(-10, 6))
        assertEquals(0, boundedSymmetricInsetDp(24, -4))
        assertEquals(2, boundedSymmetricInsetDp(5, 6))
        assertEquals(3, boundedSymmetricInsetDp(6, 6))
        assertEquals(6, boundedSymmetricInsetDp(24, 6))
        assertEquals(8, boundedSymmetricInsetDp(360, 8))
    }

    @Test
    fun workspaceViewportAndPreviewCapsNeverExceedMeasuredWindow() {
        val windowHeightsDp = listOf(0, 1, 24, 48, 120, 240, 320, 480, 520, 600, 840)
        val fontScales = listOf(1f, 1.5f, 2f, 4f, Float.NaN, Float.POSITIVE_INFINITY)

        for (heightDp in windowHeightsDp) {
            for (fontScale in fontScales) {
                for (hasExpandedToolPanel in listOf(false, true)) {
                    val workspace = editorWorkspaceVerticalMetrics(
                        windowHeightDp = heightDp,
                        hasExpandedToolPanel = hasExpandedToolPanel,
                        fontScale = fontScale,
                    )
                    assertTrue(
                        "timeline viewport exceeds $heightDp dp at fontScale=$fontScale",
                        workspace.timelineViewportMaxHeightDp in 0..heightDp,
                    )
                    assertTrue(
                        "tool panel viewport exceeds $heightDp dp at fontScale=$fontScale",
                        workspace.toolPanelMaxHeightDp in 0..heightDp,
                    )

                    val basePreview = editorLayoutMetrics(
                        windowHeightDp = heightDp,
                        windowWidthDp = 360,
                        fontScale = fontScale,
                    ).previewHeightDp
                    val previewHeight = editorWorkspacePreviewHeightDp(
                        basePreviewHeightDp = basePreview,
                        previewHeightReductionDp = workspace.previewHeightReductionDp,
                        hasExpandedToolPanel = hasExpandedToolPanel,
                    )
                    assertTrue(
                        "preview exceeds $heightDp dp at fontScale=$fontScale",
                        previewHeight in 0..heightDp,
                    )
                }
            }
        }
    }

}
