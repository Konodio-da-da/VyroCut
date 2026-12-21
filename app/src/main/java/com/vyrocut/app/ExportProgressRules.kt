package com.vyrocut.app

import kotlin.math.roundToLong

/**
 * Gives assistive technology a phase-specific label for the progress indicator.
 * The indicator's native range semantics continue to announce its numeric value.
 */
internal fun exportProgressAccessibilityLabel(stage: ExportUiStage): String = when (stage) {
    ExportUiStage.IDLE -> "Export is ready to start"
    ExportUiStage.PREPARING -> "Export preparation in progress"
    ExportUiStage.RENDERING -> "MP4 rendering in progress"
    ExportUiStage.VERIFYING -> "Verifying the rendered MP4"
    ExportUiStage.PUBLISHING -> "Saving the verified MP4 to Movies"
    ExportUiStage.COMPLETE -> "Export complete. The verified MP4 was saved to Movies/VyroCut."
    ExportUiStage.FAILED -> "Export failed. No verified MP4 was saved."
    ExportUiStage.CANCELLED -> "Export cancelled. The stage and temporary-file cleanup status are shown in the export message."
}

internal enum class ExportUiStage(val label: String) {
    IDLE("Ready"),
    PREPARING("Preparing export"),
    RENDERING("Rendering MP4"),
    VERIFYING("Verifying MP4"),
    PUBLISHING("Saving to Movies"),
    COMPLETE("Export complete"),
    FAILED("Export failed"),
    CANCELLED("Export cancelled"),
}

/** A compact, truthful stepper for the active export pipeline. */
internal enum class ExportProgressPhaseState {
    COMPLETE,
    ACTIVE,
    UPCOMING,
}

internal data class ExportProgressPhase(
    val label: String,
    val state: ExportProgressPhaseState,
)

private val EXPORT_PROGRESS_PHASE_LABELS = listOf("Prepare", "Render", "Verify", "Save")

/**
 * Shows only phases whose ordering is known. Failed/cancelled states deliberately
 * omit the stepper because the terminal stage does not retain which phase failed.
 */
internal fun exportProgressPhases(stage: ExportUiStage): List<ExportProgressPhase> {
    val activeIndex = when (stage) {
        ExportUiStage.PREPARING -> 0
        ExportUiStage.RENDERING -> 1
        ExportUiStage.VERIFYING -> 2
        ExportUiStage.PUBLISHING -> 3
        ExportUiStage.COMPLETE -> EXPORT_PROGRESS_PHASE_LABELS.size
        ExportUiStage.IDLE,
        ExportUiStage.FAILED,
        ExportUiStage.CANCELLED -> return emptyList()
    }
    return EXPORT_PROGRESS_PHASE_LABELS.mapIndexed { index, label ->
        val state = when {
            index < activeIndex -> ExportProgressPhaseState.COMPLETE
            index == activeIndex -> ExportProgressPhaseState.ACTIVE
            else -> ExportProgressPhaseState.UPCOMING
        }
        ExportProgressPhase(label, state)
    }
}

internal fun exportProgressPhaseAccessibilityLabel(phase: ExportProgressPhase): String {
    val status = when (phase.state) {
        ExportProgressPhaseState.COMPLETE -> "complete"
        ExportProgressPhaseState.ACTIVE -> "in progress"
        ExportProgressPhaseState.UPCOMING -> "not started"
    }
    return "${phase.label}: $status"
}

internal fun exportProgressPhaseColor(state: ExportProgressPhaseState) = when (state) {
    ExportProgressPhaseState.COMPLETE -> VyroCutPalette.AccentSoft
    ExportProgressPhaseState.ACTIVE -> VyroCutPalette.ExportStatusActive
    ExportProgressPhaseState.UPCOMING -> VyroCutPalette.Outline
}

/** Uses semantic palette roles so terminal export states cannot look successful. */
internal fun exportProgressStatusColor(stage: ExportUiStage) = when (stage) {
    ExportUiStage.IDLE -> VyroCutPalette.TextMuted
    ExportUiStage.PREPARING,
    ExportUiStage.RENDERING,
    ExportUiStage.VERIFYING,
    ExportUiStage.PUBLISHING,
    ExportUiStage.COMPLETE -> VyroCutPalette.ExportStatusActive
    ExportUiStage.FAILED -> VyroCutPalette.ExportStatusFailed
    ExportUiStage.CANCELLED -> VyroCutPalette.ExportStatusCancelled
}

/**
 * Accepts only valid Media3 percentage values and prevents a delayed callback
 * from making the visible progress move backwards.
 */
internal fun nextExportProgressPercent(current: Int?, reported: Int): Int? {
    val lastValid = current?.takeIf { it in 0..100 }
    if (reported !in 0..100) return lastValid
    return maxOf(lastValid ?: 0, reported)
}

/**
 * Returns false once the user cancels an export or a newer export supersedes it.
 * Call after every suspending preparation step before continuing or mutating UI state.
 */
internal fun isExportSessionCurrent(activeSessionId: String?, expectedSessionId: String): Boolean =
    expectedSessionId.isNotBlank() && activeSessionId == expectedSessionId

/**
 * Describes what the export UI may truthfully show for the current stage.
 * Rendering is capped at 99% until verification and MediaStore publication
 * have completed; preparation, verification and publication remain indeterminate.
 */
internal data class ExportProgressPresentation(
    val percent: Int?,
    val isIndeterminate: Boolean,
    /** Short phase text shown beside the percentage when progress is indeterminate. */
    val progressLabel: String,
    /** Explains the work currently happening without implying a later phase is complete. */
    val detailText: String,
)

internal fun exportProgressPresentation(
    stage: ExportUiStage,
    reportedPercent: Int?,
): ExportProgressPresentation = when (stage) {
    ExportUiStage.PREPARING -> ExportProgressPresentation(
        percent = null,
        isIndeterminate = true,
        progressLabel = "Preparing…",
        detailText = "Checking source videos, audio lanes and available storage before rendering.",
    )
    ExportUiStage.VERIFYING -> ExportProgressPresentation(
        percent = null,
        isIndeterminate = true,
        progressLabel = "Verifying…",
        detailText = "Checking the rendered video and audio before the MP4 is published to Movies.",
    )
    ExportUiStage.PUBLISHING -> ExportProgressPresentation(
        percent = null,
        isIndeterminate = true,
        progressLabel = "Saving…",
        detailText = "The rendered MP4 passed verification. Saving the verified copy to Movies/VyroCut.",
    )
    ExportUiStage.RENDERING -> {
        val visiblePercent = reportedPercent?.takeIf { it in 0..100 }?.coerceAtMost(99)
        ExportProgressPresentation(
            percent = visiblePercent,
            isIndeterminate = visiblePercent == null,
            progressLabel = "Rendering…",
            detailText = "Rendering stays on this device. Cancel discards this temporary export.",
        )
    }
    ExportUiStage.COMPLETE -> ExportProgressPresentation(
        percent = 100,
        isIndeterminate = false,
        progressLabel = "Complete",
        detailText = "The MP4 passed verification and was saved to Movies/VyroCut.",
    )
    ExportUiStage.IDLE -> ExportProgressPresentation(
        percent = null,
        isIndeterminate = false,
        progressLabel = "Ready",
        detailText = "Start an export to render a video on this device.",
    )
    ExportUiStage.FAILED -> ExportProgressPresentation(
        percent = null,
        isIndeterminate = false,
        progressLabel = "Failed",
        detailText = "The export stopped before a verified MP4 was saved. Review the export message below before retrying.",
    )
    ExportUiStage.CANCELLED -> ExportProgressPresentation(
        percent = null,
        isIndeterminate = false,
        progressLabel = "Cancelled",
        detailText = "The export was cancelled. Temporary-file cleanup status is shown below.",
    )
}

/**
 * Keeps terminal failure and cancellation feedback visible after the active
 * progress indicator has stopped. IDLE and COMPLETE use their own UI sections.
 */
internal fun shouldShowExportStatusCard(stage: ExportUiStage, isExporting: Boolean): Boolean =
    isExporting || stage == ExportUiStage.FAILED || stage == ExportUiStage.CANCELLED

/**
 * Makes a failed export's existing, fully revalidated action explicit.
 * The retry uses the same export callback and therefore reruns preflight.
 */
internal fun exportActionButtonLabel(stage: ExportUiStage, isExporting: Boolean): String = when {
    isExporting -> "Exporting…"
    stage == ExportUiStage.FAILED -> "Retry export"
    else -> "Export MP4"
}

/** The result of removing the app-private temporary output when an export is cancelled. */
internal enum class ExportTemporaryCleanupStatus {
    NOT_CREATED,
    DELETED,
    DELETION_FAILED,
}

/**
 * Reports cancellation without claiming cleanup succeeded when File.delete() failed.
 * A failed immediate delete remains in app-private storage and is eligible for the
 * existing stale-export cleanup after its retention window.
 */
private fun exportCancellationStageDescription(stage: ExportUiStage): String? = when (stage) {
    ExportUiStage.PREPARING -> "during preparation"
    ExportUiStage.RENDERING -> "during rendering"
    ExportUiStage.VERIFYING -> "during verification"
    ExportUiStage.PUBLISHING -> "while saving to Movies"
    ExportUiStage.IDLE,
    ExportUiStage.COMPLETE,
    ExportUiStage.FAILED,
    ExportUiStage.CANCELLED -> null
}

/**
 * Identifies the phase interrupted by cancellation while keeping temporary-file
 * cleanup outcomes explicit. Terminal or idle stages use a neutral fallback.
 */
internal fun exportCancellationMessage(
    stage: ExportUiStage,
    status: ExportTemporaryCleanupStatus,
): String {
    val stageDescription = exportCancellationStageDescription(stage)?.let { " $it" }.orEmpty()
    val prefix = "Export cancelled$stageDescription."
    return when (status) {
        ExportTemporaryCleanupStatus.NOT_CREATED ->
            "$prefix No temporary file was available for cleanup."
        ExportTemporaryCleanupStatus.DELETED ->
            "$prefix Temporary file removed."
        ExportTemporaryCleanupStatus.DELETION_FAILED -> {
            val retentionHours = DEFAULT_STALE_EXPORT_RETENTION_MS / (60L * 60L * 1_000L)
            "$prefix The temporary file remains in app-private storage and may be removed by automatic cleanup after $retentionHours hours."
        }
    }
}

/**
 * Keeps facts measured from the published MP4 separate from the settings
 * selected before rendering, so the completion card cannot imply they are
 * the same kind of metadata.
 */
internal data class ExportCompletionSummary(
    val verifiedOutput: String?,
    val exportSettings: List<String>,
    val publishedFileName: String? = null,
)

internal fun buildExportCompletionSummary(
    verifiedOutput: String?,
    exportSettings: List<String>,
    publishedFileName: String? = null,
): ExportCompletionSummary? {
    val cleanOutput = verifiedOutput?.trim()?.takeIf { it.isNotEmpty() }
    val cleanSettings = exportSettings.map { it.trim() }.filter { it.isNotEmpty() }
    val cleanFileName = normalizePublishedExportFileName(publishedFileName)
    if (cleanOutput == null && cleanSettings.isEmpty() && cleanFileName == null) return null
    return ExportCompletionSummary(
        verifiedOutput = cleanOutput,
        exportSettings = cleanSettings,
        publishedFileName = cleanFileName,
    )
}

/**
 * Accepts a single MP4 display name, never a path or control-character payload.
 * MediaStore DISPLAY_NAME is the same source filename used by the publisher.
 */
internal fun normalizePublishedExportFileName(fileName: String?): String? {
    val candidate = fileName?.trim()?.takeIf { it.isNotEmpty() } ?: return null
    if (candidate == "." || candidate == "..") return null
    if (candidate.any { character ->
        character == '/' || character == '\\' ||
            character.code in 0..31 || character.code in 127..159
    }) return null
    if (candidate.substringBeforeLast('.', "").isBlank()) return null
    return candidate.takeIf { it.endsWith(".mp4", ignoreCase = true) }
}

/** Reasons the Android Sharesheet could not be opened for a verified export. */
internal enum class ExportShareFailureReason {
    NO_COMPATIBLE_APP,
    URI_ACCESS_DENIED,
}

/** Gives the user a recovery action without claiming that a share was completed. */
internal fun exportShareFailureMessage(reason: ExportShareFailureReason): String = when (reason) {
    ExportShareFailureReason.NO_COMPATIBLE_APP ->
        "Android couldn't find an app to share this MP4. Install or enable a sharing app, then try again."
    ExportShareFailureReason.URI_ACCESS_DENIED ->
        "Android denied access to the saved MP4. Export again, then retry sharing."
}

/** Reasons Android could not hand a verified export to a video viewer. */
internal enum class ExportOpenFailureReason {
    NO_COMPATIBLE_APP,
    URI_ACCESS_DENIED,
}

/** Offers a specific recovery action without implying that playback started. */
internal fun exportOpenFailureMessage(reason: ExportOpenFailureReason): String = when (reason) {
    ExportOpenFailureReason.NO_COMPATIBLE_APP ->
        "Android couldn't find a video player for this MP4. Install or enable a compatible app, then try again."
    ExportOpenFailureReason.URI_ACCESS_DENIED ->
        "Android denied access to the saved MP4. Export again, then retry opening it."
}


/**
 * Estimates remaining render time from the current Media3 percentage and time
 * spent in the rendering phase. Preparation and verification are excluded.
 * The estimate is hidden until progress and elapsed-time samples are meaningful,
 * and while fewer than five seconds remain, avoiding a misleading "00:00" countdown.
 */
internal const val MIN_EXPORT_ETA_PROGRESS_PERCENT = 5
internal const val MIN_EXPORT_ETA_ELAPSED_RENDER_MS = 10_000L
internal const val MIN_EXPORT_ETA_DISPLAY_MS = 5_000L

internal fun estimateExportRemainingTimeMs(
    reportedPercent: Int?,
    elapsedRenderMs: Long,
): Long? {
    val percent = reportedPercent?.takeIf {
        it in MIN_EXPORT_ETA_PROGRESS_PERCENT..98
    } ?: return null
    val elapsed = elapsedRenderMs.takeIf {
        it >= MIN_EXPORT_ETA_ELAPSED_RENDER_MS
    } ?: return null

    val estimate = elapsed.toDouble() * (100 - percent).toDouble() / percent.toDouble()
    val remainingMs = if (!estimate.isFinite() || estimate >= Long.MAX_VALUE.toDouble()) {
        Long.MAX_VALUE
    } else {
        estimate.roundToLong().coerceAtLeast(0L)
    }
    return remainingMs.takeIf { it >= MIN_EXPORT_ETA_DISPLAY_MS }
}

/**
 * Formats monotonic elapsed export time without implying a completion estimate.
 * Negative values are treated as zero; hours are shown only after one hour.
 */
internal fun formatExportElapsedTime(elapsedMs: Long): String {
    val totalSeconds = elapsedMs.coerceAtLeast(0L) / 1_000L
    val seconds = totalSeconds % 60L
    val totalMinutes = totalSeconds / 60L
    fun twoDigits(value: Long): String = value.toString().padStart(2, '0')

    return if (totalMinutes >= 60L) {
        val hours = totalMinutes / 60L
        val minutes = totalMinutes % 60L
        "$hours:${twoDigits(minutes)}:${twoDigits(seconds)}"
    } else {
        "${twoDigits(totalMinutes)}:${twoDigits(seconds)}"
    }
}
