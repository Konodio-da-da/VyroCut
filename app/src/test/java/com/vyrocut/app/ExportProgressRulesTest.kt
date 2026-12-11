package com.vyrocut.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ExportProgressRulesTest {
    @Test
    fun onlyTheCurrentNonBlankSessionMayContinue() {
        assertTrue(isExportSessionCurrent("session-1", "session-1"))
        assertFalse(isExportSessionCurrent(null, "session-1"))
        assertFalse(isExportSessionCurrent("session-2", "session-1"))
        assertFalse(isExportSessionCurrent("", ""))
        assertFalse(isExportSessionCurrent("session-1", ""))
    }

    @Test
    fun acceptsAvailableProgressAtBothBoundaries() {
        assertEquals(0, nextExportProgressPercent(null, 0))
        assertEquals(100, nextExportProgressPercent(99, 100))
    }

    @Test
    fun ignoresOutOfRangeProgressWithoutLosingTheLastValidValue() {
        assertNull(nextExportProgressPercent(null, -1))
        assertEquals(42, nextExportProgressPercent(42, 101))
    }

    @Test
    fun progressNeverMovesBackwards() {
        assertEquals(64, nextExportProgressPercent(64, 31))
        assertEquals(64, nextExportProgressPercent(64, 64))
        assertEquals(72, nextExportProgressPercent(64, 72))
    }

    @Test
    fun invalidStoredProgressCannotEscapeThePercentageRange() {
        assertEquals(20, nextExportProgressPercent(150, 20))
        assertEquals(20, nextExportProgressPercent(-5, 20))
        assertNull(nextExportProgressPercent(150, 101))
        assertNull(nextExportProgressPercent(-5, -1))
    }

    @Test
    fun exportProgressAccessibilityLabelsDescribeEachPhaseWithoutOverstatingCompletion() {
        assertEquals("Export is ready to start", exportProgressAccessibilityLabel(ExportUiStage.IDLE))
        assertEquals("Export preparation in progress", exportProgressAccessibilityLabel(ExportUiStage.PREPARING))
        assertEquals("MP4 rendering in progress", exportProgressAccessibilityLabel(ExportUiStage.RENDERING))
        assertEquals("Verifying the rendered MP4", exportProgressAccessibilityLabel(ExportUiStage.VERIFYING))
        assertEquals("Saving the verified MP4 to Movies", exportProgressAccessibilityLabel(ExportUiStage.PUBLISHING))
        assertEquals(
            "Export complete. The verified MP4 was saved to Movies/VyroCut.",
            exportProgressAccessibilityLabel(ExportUiStage.COMPLETE),
        )
        assertEquals(
            "Export failed. No verified MP4 was saved.",
            exportProgressAccessibilityLabel(ExportUiStage.FAILED),
        )
        assertEquals(
            "Export cancelled. The stage and temporary-file cleanup status are shown in the export message.",
            exportProgressAccessibilityLabel(ExportUiStage.CANCELLED),
        )
    }

    @Test
    fun preparationVerificationAndPublicationStayIndeterminateWithAccuratePhaseCopy() {
        assertEquals(
            ExportProgressPresentation(
                percent = null,
                isIndeterminate = true,
                progressLabel = "Preparing…",
                detailText = "Checking source videos, audio lanes and available storage before rendering.",
            ),
            exportProgressPresentation(ExportUiStage.PREPARING, 84),
        )
        assertEquals(
            ExportProgressPresentation(
                percent = null,
                isIndeterminate = true,
                progressLabel = "Verifying…",
                detailText = "Checking the rendered video and audio before the MP4 is published to Movies.",
            ),
            exportProgressPresentation(ExportUiStage.VERIFYING, 100),
        )
        assertEquals(
            ExportProgressPresentation(
                percent = null,
                isIndeterminate = true,
                progressLabel = "Saving…",
                detailText = "The rendered MP4 passed verification. Saving the verified copy to Movies/VyroCut.",
            ),
            exportProgressPresentation(ExportUiStage.PUBLISHING, 100),
        )
    }

    @Test
    fun renderingUsesAvailableProgressButNeverClaimsCompletion() {
        val expectedDetail =
            "Rendering stays on this device. Cancel discards this temporary export."
        assertEquals(
            ExportProgressPresentation(
                percent = 64,
                isIndeterminate = false,
                progressLabel = "Rendering…",
                detailText = expectedDetail,
            ),
            exportProgressPresentation(ExportUiStage.RENDERING, 64),
        )
        assertEquals(
            ExportProgressPresentation(
                percent = 99,
                isIndeterminate = false,
                progressLabel = "Rendering…",
                detailText = expectedDetail,
            ),
            exportProgressPresentation(ExportUiStage.RENDERING, 100),
        )
        assertEquals(
            ExportProgressPresentation(
                percent = null,
                isIndeterminate = true,
                progressLabel = "Rendering…",
                detailText = expectedDetail,
            ),
            exportProgressPresentation(ExportUiStage.RENDERING, null),
        )
    }

    @Test
    fun renderingRejectsOutOfRangePercentInsteadOfClampingToFalseProgress() {
        val indeterminate = exportProgressPresentation(ExportUiStage.RENDERING, null)

        assertEquals(indeterminate, exportProgressPresentation(ExportUiStage.RENDERING, -1))
        assertEquals(indeterminate, exportProgressPresentation(ExportUiStage.RENDERING, 101))

        val completedRender = exportProgressPresentation(ExportUiStage.RENDERING, 100)
        assertEquals(99, completedRender.percent)
        assertFalse(completedRender.isIndeterminate)
    }

    @Test
    fun onlyCompletedStageMayDisplayOneHundredPercentAndVerifiedCopy() {
        assertEquals(
            ExportProgressPresentation(
                percent = 100,
                isIndeterminate = false,
                progressLabel = "Complete",
                detailText = "The MP4 passed verification and was saved to Movies/VyroCut.",
            ),
            exportProgressPresentation(ExportUiStage.COMPLETE, null),
        )
    }

    @Test
    fun idleFailureAndCancellationDoNotShowAnActiveProgressIndicator() {
        val expected = mapOf(
            ExportUiStage.IDLE to ("Ready" to "Start an export to render a video on this device."),
            ExportUiStage.FAILED to ("Failed" to "The export stopped before a verified MP4 was saved. Review the export message below before retrying."),
            ExportUiStage.CANCELLED to ("Cancelled" to "The export was cancelled. Temporary-file cleanup status is shown below."),
        )
        expected.forEach { (stage, copy) ->
            assertEquals(
                ExportProgressPresentation(
                    percent = null,
                    isIndeterminate = false,
                    progressLabel = copy.first,
                    detailText = copy.second,
                ),
                exportProgressPresentation(stage, 73),
            )
        }
    }

    @Test
    fun terminalFailureAndCancellationKeepStatusVisibleAfterExportStops() {
        assertTrue(shouldShowExportStatusCard(ExportUiStage.PREPARING, isExporting = true))
        assertTrue(shouldShowExportStatusCard(ExportUiStage.RENDERING, isExporting = true))
        assertTrue(shouldShowExportStatusCard(ExportUiStage.VERIFYING, isExporting = true))
        assertTrue(shouldShowExportStatusCard(ExportUiStage.PUBLISHING, isExporting = true))
        assertTrue(shouldShowExportStatusCard(ExportUiStage.FAILED, isExporting = false))
        assertTrue(shouldShowExportStatusCard(ExportUiStage.CANCELLED, isExporting = false))
        assertFalse(shouldShowExportStatusCard(ExportUiStage.IDLE, isExporting = false))
        assertFalse(shouldShowExportStatusCard(ExportUiStage.COMPLETE, isExporting = false))
    }

    @Test
    fun exportActionLabelOffersRetryOnlyAfterFailure() {
        assertEquals("Export MP4", exportActionButtonLabel(ExportUiStage.IDLE, isExporting = false))
        assertEquals("Retry export", exportActionButtonLabel(ExportUiStage.FAILED, isExporting = false))
        assertEquals("Export MP4", exportActionButtonLabel(ExportUiStage.CANCELLED, isExporting = false))
        assertEquals("Export MP4", exportActionButtonLabel(ExportUiStage.COMPLETE, isExporting = false))
    }

    @Test
    fun activeExportLabelTakesPrecedenceOverTerminalStage() {
        ExportUiStage.values().forEach { stage ->
            assertEquals("Exporting…", exportActionButtonLabel(stage, isExporting = true))
        }
    }

    @Test
    fun completionSummarySeparatesVerifiedMeasurementsFromSelectedSettings() {
        val verifiedOutput = "1920 × 1080 • 00:10 • 1.0 MiB actual • H.264 + AAC"
        val settings = listOf("1080p", "30 fps", "12 Mbps video", "256 kbps audio", "MP4")

        assertEquals(
            ExportCompletionSummary(
                verifiedOutput = verifiedOutput,
                exportSettings = settings,
            ),
            buildExportCompletionSummary(verifiedOutput, settings),
        )
    }

    @Test
    fun completionSummaryTrimsEmptyFieldsAndOmitsMissingSections() {
        assertEquals(
            ExportCompletionSummary(
                verifiedOutput = "1920 × 1080 • 00:10 • 1.0 MiB actual",
                exportSettings = listOf("MP4"),
            ),
            buildExportCompletionSummary(
                verifiedOutput = "  1920 × 1080 • 00:10 • 1.0 MiB actual  ",
                exportSettings = listOf("", " MP4 ", "  "),
            ),
        )
        assertEquals(null, buildExportCompletionSummary(null, listOf(" ", "")))
        assertEquals(
            ExportCompletionSummary(verifiedOutput = "verified", exportSettings = emptyList()),
            buildExportCompletionSummary("verified", emptyList()),
        )
    }

    @Test
    fun completionSummaryIncludesTheExactPublishedMediaStoreFileName() {
        val verifiedOutput = "1920 × 1080 • 00:10 • 1.0 MiB actual • H.264 + AAC"
        val fileName = "VyroCut_1764440000000.mp4"

        assertEquals(
            ExportCompletionSummary(
                verifiedOutput = verifiedOutput,
                exportSettings = listOf("1080p", "MP4"),
                publishedFileName = fileName,
            ),
            buildExportCompletionSummary(
                verifiedOutput = verifiedOutput,
                exportSettings = listOf("1080p", "MP4"),
                publishedFileName = "  $fileName  ",
            ),
        )
    }

    @Test
    fun publishedFileNameValidationRejectsPathsControlsAndNonMp4Names() {
        assertEquals(
            "VyroCut_1764440000000.MP4",
            normalizePublishedExportFileName(" VyroCut_1764440000000.MP4 "),
        )
        listOf(
            null,
            "",
            "   ",
            "../clip.mp4",
            "folder/clip.mp4",
            "folder\\clip.mp4",
            "clip\nname.mp4",
            "clip.mov",
            ".mp4",
        ).forEach { fileName ->
            assertNull(normalizePublishedExportFileName(fileName))
        }
    }

    @Test
    fun publishedFileNameCanStandAloneWhenOtherCompletionMetadataIsUnavailable() {
        assertEquals(
            ExportCompletionSummary(
                verifiedOutput = null,
                exportSettings = emptyList(),
                publishedFileName = "clip.mp4",
            ),
            buildExportCompletionSummary(null, emptyList(), "clip.mp4"),
        )
    }

    @Test
    fun shareFailureMessagesOfferSpecificRecoveryWithoutClaimingSuccess() {
        assertEquals(
            "Android couldn't find an app to share this MP4. Install or enable a sharing app, then try again.",
            exportShareFailureMessage(ExportShareFailureReason.NO_COMPATIBLE_APP),
        )
        assertEquals(
            "Android denied access to the saved MP4. Export again, then retry sharing.",
            exportShareFailureMessage(ExportShareFailureReason.URI_ACCESS_DENIED),
        )
    }
    @Test
    fun openFailureMessagesOfferSpecificRecoveryWithoutClaimingPlayback() {
        assertEquals(
            "Android couldn't find a video player for this MP4. Install or enable a compatible app, then try again.",
            exportOpenFailureMessage(ExportOpenFailureReason.NO_COMPATIBLE_APP),
        )
        assertEquals(
            "Android denied access to the saved MP4. Export again, then retry opening it.",
            exportOpenFailureMessage(ExportOpenFailureReason.URI_ACCESS_DENIED),
        )
    }

    @Test
    fun cancellationMessageDistinguishesMissingDeletedAndUndeletableTemporaryFiles() {
        assertEquals(
            "Export cancelled during preparation. No temporary file was available for cleanup.",
            exportCancellationMessage(
                ExportUiStage.PREPARING,
                ExportTemporaryCleanupStatus.NOT_CREATED,
            ),
        )
        assertEquals(
            "Export cancelled during rendering. Temporary file removed.",
            exportCancellationMessage(
                ExportUiStage.RENDERING,
                ExportTemporaryCleanupStatus.DELETED,
            ),
        )
        val retentionHours = DEFAULT_STALE_EXPORT_RETENTION_MS / (60L * 60L * 1_000L)
        assertEquals(
            "Export cancelled while saving to Movies. The temporary file remains in app-private storage and may be removed by automatic cleanup after $retentionHours hours.",
            exportCancellationMessage(
                ExportUiStage.PUBLISHING,
                ExportTemporaryCleanupStatus.DELETION_FAILED,
            ),
        )
    }

    @Test
    fun cancellationMessageIdentifiesEveryActiveExportPhase() {
        val expected = mapOf(
            ExportUiStage.PREPARING to "Export cancelled during preparation. Temporary file removed.",
            ExportUiStage.RENDERING to "Export cancelled during rendering. Temporary file removed.",
            ExportUiStage.VERIFYING to "Export cancelled during verification. Temporary file removed.",
            ExportUiStage.PUBLISHING to "Export cancelled while saving to Movies. Temporary file removed.",
        )
        expected.forEach { (stage, message) ->
            assertEquals(
                message,
                exportCancellationMessage(stage, ExportTemporaryCleanupStatus.DELETED),
            )
        }
        assertEquals(
            "Export cancelled. Temporary file removed.",
            exportCancellationMessage(ExportUiStage.COMPLETE, ExportTemporaryCleanupStatus.DELETED),
        )
    }

    @Test
    fun exportProgressStatusUsesSemanticPaletteColorsForEveryStage() {
        assertEquals(VyroCutPalette.TextMuted, exportProgressStatusColor(ExportUiStage.IDLE))
        listOf(
            ExportUiStage.PREPARING,
            ExportUiStage.RENDERING,
            ExportUiStage.VERIFYING,
            ExportUiStage.PUBLISHING,
            ExportUiStage.COMPLETE,
        ).forEach { stage ->
            assertEquals(stage.name, VyroCutPalette.ExportStatusActive, exportProgressStatusColor(stage))
        }
        assertEquals(VyroCutPalette.Danger, exportProgressStatusColor(ExportUiStage.FAILED))
        assertEquals(VyroCutPalette.TextMuted, exportProgressStatusColor(ExportUiStage.CANCELLED))
    }

    @Test
    fun remainingRenderEstimateUsesOnlyValidIntermediateProgress() {
        assertNull(estimateExportRemainingTimeMs(null, 30_000L))
        assertNull(estimateExportRemainingTimeMs(0, 30_000L))
        assertNull(estimateExportRemainingTimeMs(99, 30_000L))
        assertNull(estimateExportRemainingTimeMs(100, 30_000L))
        assertNull(estimateExportRemainingTimeMs(25, 0L))
        assertNull(estimateExportRemainingTimeMs(25, -1L))

        assertEquals(90_000L, estimateExportRemainingTimeMs(25, 30_000L))
        assertEquals(120_000L, estimateExportRemainingTimeMs(50, 120_000L))
        assertNull(estimateExportRemainingTimeMs(98, 10_000L))
    }

    @Test
    fun remainingRenderEstimateHidesCountdownsShorterThanFiveSeconds() {
        assertNull(estimateExportRemainingTimeMs(98, 196_000L))
        assertEquals(
            MIN_EXPORT_ETA_DISPLAY_MS,
            estimateExportRemainingTimeMs(98, 245_000L),
        )
    }

    @Test
    fun remainingRenderEstimateWaitsForMeaningfulProgressAndRenderTime() {
        assertNull(estimateExportRemainingTimeMs(1, 120_000L))
        assertNull(estimateExportRemainingTimeMs(4, 120_000L))
        assertNull(estimateExportRemainingTimeMs(5, MIN_EXPORT_ETA_ELAPSED_RENDER_MS - 1L))
        assertNull(estimateExportRemainingTimeMs(98, MIN_EXPORT_ETA_ELAPSED_RENDER_MS - 1L))
        assertNull(estimateExportRemainingTimeMs(99, MIN_EXPORT_ETA_ELAPSED_RENDER_MS))
        assertEquals(190_000L, estimateExportRemainingTimeMs(5, MIN_EXPORT_ETA_ELAPSED_RENDER_MS))
        assertEquals(90_000L, estimateExportRemainingTimeMs(10, MIN_EXPORT_ETA_ELAPSED_RENDER_MS))
    }

    @Test
    fun remainingRenderEstimateSaturatesInsteadOfOverflowing() {
        assertEquals(Long.MAX_VALUE, estimateExportRemainingTimeMs(5, Long.MAX_VALUE))
    }

    @Test
    fun elapsedTimeFormatsMinutesHoursAndClampsNegativeValues() {
        assertEquals("00:00", formatExportElapsedTime(-1L))
        assertEquals("00:00", formatExportElapsedTime(999L))
        assertEquals("00:01", formatExportElapsedTime(1_000L))
        assertEquals("01:01", formatExportElapsedTime(61_000L))
        assertEquals("59:59", formatExportElapsedTime(3_599_999L))
        assertEquals("1:00:00", formatExportElapsedTime(3_600_000L))
        assertEquals("27:03:04", formatExportElapsedTime(97_384_000L))
    }

    @Test
    fun progressPhaseStepperSeparatesVerificationFromMediaStorePublication() {
        val expectedLabels = listOf("Prepare", "Render", "Verify", "Save")
        val preparing = exportProgressPhases(ExportUiStage.PREPARING)
        assertEquals(expectedLabels, preparing.map { it.label })
        assertEquals(
            listOf(
                ExportProgressPhaseState.ACTIVE,
                ExportProgressPhaseState.UPCOMING,
                ExportProgressPhaseState.UPCOMING,
                ExportProgressPhaseState.UPCOMING,
            ),
            preparing.map { it.state },
        )

        val rendering = exportProgressPhases(ExportUiStage.RENDERING)
        assertEquals(
            listOf(
                ExportProgressPhaseState.COMPLETE,
                ExportProgressPhaseState.ACTIVE,
                ExportProgressPhaseState.UPCOMING,
                ExportProgressPhaseState.UPCOMING,
            ),
            rendering.map { it.state },
        )

        val verifying = exportProgressPhases(ExportUiStage.VERIFYING)
        assertEquals(
            listOf(
                ExportProgressPhaseState.COMPLETE,
                ExportProgressPhaseState.COMPLETE,
                ExportProgressPhaseState.ACTIVE,
                ExportProgressPhaseState.UPCOMING,
            ),
            verifying.map { it.state },
        )

        val publishing = exportProgressPhases(ExportUiStage.PUBLISHING)
        assertEquals(
            listOf(
                ExportProgressPhaseState.COMPLETE,
                ExportProgressPhaseState.COMPLETE,
                ExportProgressPhaseState.COMPLETE,
                ExportProgressPhaseState.ACTIVE,
            ),
            publishing.map { it.state },
        )
        assertEquals(
            List(4) { ExportProgressPhaseState.COMPLETE },
            exportProgressPhases(ExportUiStage.COMPLETE).map { it.state },
        )
    }

    @Test
    fun exportPhaseStepperAccessibilityLabelsTrackEveryPhaseState() {
        val expectedByStage = mapOf(
            ExportUiStage.PREPARING to listOf(
                "Prepare: in progress",
                "Render: not started",
                "Verify: not started",
                "Save: not started",
            ),
            ExportUiStage.RENDERING to listOf(
                "Prepare: complete",
                "Render: in progress",
                "Verify: not started",
                "Save: not started",
            ),
            ExportUiStage.VERIFYING to listOf(
                "Prepare: complete",
                "Render: complete",
                "Verify: in progress",
                "Save: not started",
            ),
            ExportUiStage.PUBLISHING to listOf(
                "Prepare: complete",
                "Render: complete",
                "Verify: complete",
                "Save: in progress",
            ),
            ExportUiStage.COMPLETE to listOf(
                "Prepare: complete",
                "Render: complete",
                "Verify: complete",
                "Save: complete",
            ),
        )

        expectedByStage.forEach { (stage, expectedLabels) ->
            assertEquals(
                stage.name,
                expectedLabels,
                exportProgressPhases(stage).map(::exportProgressPhaseAccessibilityLabel),
            )
        }
    }

    @Test
    fun terminalAndIdleExportStatesDoNotInventAnActivePhase() {
        listOf(
            ExportUiStage.IDLE,
            ExportUiStage.FAILED,
            ExportUiStage.CANCELLED,
        ).forEach { stage ->
            assertTrue(exportProgressPhases(stage).isEmpty())
        }
    }

    @Test
    fun exportProgressPhaseAccessibilityAndColorsReflectEachState() {
        val complete = ExportProgressPhase("Prepare", ExportProgressPhaseState.COMPLETE)
        val active = ExportProgressPhase("Render", ExportProgressPhaseState.ACTIVE)
        val upcoming = ExportProgressPhase("Save", ExportProgressPhaseState.UPCOMING)

        assertEquals("Prepare: complete", exportProgressPhaseAccessibilityLabel(complete))
        assertEquals("Render: in progress", exportProgressPhaseAccessibilityLabel(active))
        assertEquals("Save: not started", exportProgressPhaseAccessibilityLabel(upcoming))

        assertEquals(VyroCutPalette.AccentSoft, exportProgressPhaseColor(complete.state))
        assertEquals(VyroCutPalette.ExportStatusActive, exportProgressPhaseColor(active.state))
        assertEquals(VyroCutPalette.Outline, exportProgressPhaseColor(upcoming.state))
    }

}
