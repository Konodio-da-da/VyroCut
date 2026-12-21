package com.vyrocut.app

import androidx.compose.ui.graphics.toArgb
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.media3.common.Effect
import androidx.media3.common.util.Size
import androidx.media3.common.util.UnstableApi
import androidx.media3.effect.BitmapOverlay
import androidx.media3.effect.OverlayEffect
import androidx.media3.effect.OverlaySettings
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.roundToLong

internal const val MAX_CLIP_STICKER_OVERLAYS = 5
internal const val MAX_CLIP_STICKER_SYMBOL_CODE_POINTS = 8
internal const val MIN_CLIP_STICKER_SCALE = 0.5f
internal const val MAX_CLIP_STICKER_SCALE = 2f
internal const val DEFAULT_CLIP_STICKER_SCALE = 1f
internal const val MIN_CLIP_STICKER_ROTATION_DEGREES = -180
internal const val MAX_CLIP_STICKER_ROTATION_DEGREES = 180
internal const val DEFAULT_CLIP_STICKER_ROTATION_DEGREES = 0
internal const val MIN_CLIP_STICKER_OPACITY = 0f
internal const val MAX_CLIP_STICKER_OPACITY = 1f
internal const val DEFAULT_CLIP_STICKER_OPACITY = 1f
internal const val MIN_CLIP_STICKER_FADE_DURATION_MS = 0L
internal const val DEFAULT_CLIP_STICKER_FADE_DURATION_MS = 0L
internal const val MAX_CLIP_STICKER_FADE_DURATION_MS = 3_000L
internal const val MAX_CLIP_STICKER_BITMAP_DIMENSION_PX = 1_920

/** Stable TalkBack labels for the sticker editor's independently adjustable sliders. */
internal object ClipStickerAccessibilityLabels {
    const val Size = "Sticker size"
    const val Rotation = "Sticker rotation"
    const val Opacity = "Sticker opacity"
    const val FadeIn = "Sticker fade-in duration"
    const val FadeOut = "Sticker fade-out duration"
    const val StartTime = "Sticker start time"
    const val EndTime = "Sticker end time"

    val all: List<String> = listOf(Size, Rotation, Opacity, FadeIn, FadeOut, StartTime, EndTime)
}

internal enum class ClipStickerPosition {
    TOP_LEFT,
    TOP_RIGHT,
    CENTER,
    BOTTOM_LEFT,
    BOTTOM_RIGHT,
}

internal enum class ClipStickerCategory(val label: String) {
    ALL("All"),
    CREATIVE("Creative"),
    VIDEO("Video"),
    REACTIONS("Reactions"),
    PLACES("Places"),
}

/** Small, bundled vector assets that work without network access. */
internal enum class ClipStickerAsset(
    val id: String,
    val label: String,
    val fallbackSymbol: String,
    val drawableResId: Int,
    val category: ClipStickerCategory,
) {
    STAR("star", "Star", "⭐", R.drawable.vyro_sticker_star, ClipStickerCategory.CREATIVE),
    HEART("heart", "Heart", "❤️", R.drawable.vyro_sticker_heart, ClipStickerCategory.REACTIONS),
    SPARKLE("sparkle", "Sparkle", "✨", R.drawable.vyro_sticker_sparkle, ClipStickerCategory.CREATIVE),
    BOLT("bolt", "Bolt", "⚡", R.drawable.vyro_sticker_bolt, ClipStickerCategory.REACTIONS),
    CROWN("crown", "Crown", "👑", R.drawable.vyro_sticker_crown, ClipStickerCategory.CREATIVE),
    FLOWER("flower", "Flower", "🌼", R.drawable.vyro_sticker_flower, ClipStickerCategory.CREATIVE),
    CLAPPER("clapper", "Clapper", "🎬", R.drawable.vyro_sticker_clapper, ClipStickerCategory.VIDEO),
    CAMERA("camera", "Camera", "📷", R.drawable.vyro_sticker_camera, ClipStickerCategory.VIDEO),
    MICROPHONE("microphone", "Microphone", "🎤", R.drawable.vyro_sticker_microphone, ClipStickerCategory.VIDEO),
    FIRE("fire", "Fire", "🔥", R.drawable.vyro_sticker_fire, ClipStickerCategory.REACTIONS),
    LIKE("like", "Like", "👍", R.drawable.vyro_sticker_like, ClipStickerCategory.REACTIONS),
    LOCATION("location", "Location", "📍", R.drawable.vyro_sticker_location, ClipStickerCategory.PLACES);

    companion object {
        fun fromId(id: String?): ClipStickerAsset? =
            id?.let { candidate -> values().firstOrNull { it.id == candidate } }
    }
}

internal fun clipStickerCategories(): List<ClipStickerCategory> =
    listOf(ClipStickerCategory.ALL) + ClipStickerCategory.values().filter { category ->
        category != ClipStickerCategory.ALL &&
            ClipStickerAsset.values().any { it.category == category }
    }

internal fun clipStickerAssetsForCategory(
    category: ClipStickerCategory,
): List<ClipStickerAsset> =
    if (category == ClipStickerCategory.ALL) {
        ClipStickerAsset.values().toList()
    } else {
        ClipStickerAsset.values().filter { it.category == category }
    }

/** Returns the number of bundled assets visible in a sticker-browser category. */
internal fun clipStickerAssetCountForCategory(category: ClipStickerCategory): Int =
    clipStickerAssetsForCategory(category).size

private val CLIP_STICKER_ASSET_ID_PATTERN = Regex("[a-z][a-z0-9-]{0,47}")

internal fun isValidClipStickerAssetId(assetId: String?): Boolean =
    assetId == null || CLIP_STICKER_ASSET_ID_PATTERN.matches(assetId)

internal data class ClipStickerOverlay(
    val symbol: String,
    val scale: Float = DEFAULT_CLIP_STICKER_SCALE,
    val position: ClipStickerPosition = ClipStickerPosition.BOTTOM_RIGHT,
    /** Clip-local start time in milliseconds, inclusive. */
    val startMs: Long = 0L,
    /** Clip-local end time in milliseconds, exclusive; null means clip end. */
    val endMs: Long? = null,
    /** Stable optional ID for a bundled vector asset; null keeps legacy Unicode stickers. */
    val assetId: String? = null,
    /** Clockwise rotation applied around the sticker's canvas position. */
    val rotationDegrees: Int = DEFAULT_CLIP_STICKER_ROTATION_DEGREES,
    /** Opacity from fully transparent (0) to fully opaque (1). */
    val opacity: Float = DEFAULT_CLIP_STICKER_OPACITY,
    /** Clip-local linear fade-in duration in milliseconds. */
    val fadeInMs: Long = DEFAULT_CLIP_STICKER_FADE_DURATION_MS,
    /** Clip-local linear fade-out duration in milliseconds. */
    val fadeOutMs: Long = DEFAULT_CLIP_STICKER_FADE_DURATION_MS,
) {
    init {
        require(isValidClipStickerOverlaySymbol(symbol)) {
            "Sticker must contain 1–8 printable Unicode code points"
        }
        require(isValidClipStickerOverlayScale(scale)) {
            "Sticker scale must be between 0.5 and 2"
        }
        require(isValidClipStickerOverlayTiming(startMs, endMs)) {
            "Sticker timing is invalid"
        }
        require(isValidClipStickerAssetId(assetId)) {
            "Sticker asset ID must be a lowercase stable identifier"
        }
        require(isValidClipStickerOverlayRotation(rotationDegrees)) {
            "Sticker rotation must be between -180 and 180 degrees"
        }
        require(isValidClipStickerOverlayOpacity(opacity)) {
            "Sticker opacity must be between 0 and 1"
        }
        require(isValidClipStickerOverlayFadeDurations(fadeInMs, fadeOutMs)) {
            "Sticker fade durations must be between 0 and $MAX_CLIP_STICKER_FADE_DURATION_MS milliseconds"
        }
    }
}

internal fun isValidClipStickerOverlaySymbol(symbol: String): Boolean {
    val normalized = symbol.trim()
    return normalized.isNotEmpty() &&
        normalized.codePointCount(0, normalized.length) in 1..MAX_CLIP_STICKER_SYMBOL_CODE_POINTS &&
        normalized.none { it.isISOControl() }
}

internal fun isValidClipStickerOverlayScale(scale: Float): Boolean =
    scale.isFinite() && scale in MIN_CLIP_STICKER_SCALE..MAX_CLIP_STICKER_SCALE

internal fun isValidClipStickerOverlayRotation(rotationDegrees: Int): Boolean =
    rotationDegrees in MIN_CLIP_STICKER_ROTATION_DEGREES..MAX_CLIP_STICKER_ROTATION_DEGREES

internal fun isValidClipStickerOverlayOpacity(opacity: Float): Boolean =
    opacity.isFinite() && opacity in MIN_CLIP_STICKER_OPACITY..MAX_CLIP_STICKER_OPACITY

internal fun isValidClipStickerOverlayFadeDuration(durationMs: Long): Boolean =
    durationMs in MIN_CLIP_STICKER_FADE_DURATION_MS..MAX_CLIP_STICKER_FADE_DURATION_MS

internal fun isValidClipStickerOverlayFadeDurations(fadeInMs: Long, fadeOutMs: Long): Boolean =
    isValidClipStickerOverlayFadeDuration(fadeInMs) &&
        isValidClipStickerOverlayFadeDuration(fadeOutMs)

internal fun clipStickerOpacityAlpha(opacity: Float): Int? =
    if (isValidClipStickerOverlayOpacity(opacity)) (opacity * 255f).roundToInt().coerceIn(0, 255) else null

private fun multiplyStickerArgbAlpha(color: Int, opacityAlpha: Int): Int {
    val originalAlpha = (color ushr 24) and 0xFF
    val nextAlpha = (originalAlpha * opacityAlpha + 127) / 255
    return (color and 0x00FFFFFF) or (nextAlpha shl 24)
}

/** Rejects stale layer taps after a sticker is removed or the clip changes. */
internal fun resolveClipStickerLayerSelection(
    requestedIndex: Int,
    overlayCount: Int,
): Int? =
    requestedIndex.takeIf {
        overlayCount in 1..MAX_CLIP_STICKER_OVERLAYS && it in 0 until overlayCount
    }

internal data class ClipStickerOverlayDuplicateResult(
    val overlays: List<ClipStickerOverlay>,
    val selectedIndex: Int,
)

/** Media3 OverlayEffect applies overlays FIFO; the final list item is visually on top. */
internal enum class ClipStickerLayerMoveDirection {
    BACKWARD,
    FORWARD,
}

internal data class ClipStickerOverlayLayerMoveResult(
    val overlays: List<ClipStickerOverlay>,
    val selectedIndex: Int,
)

/**
 * Reorders one sticker layer without changing the layer's data or clip-local timing.
 * Moving forward advances toward the end of the FIFO list (visually above other layers).
 * Invalid indices, oversized lists, and moves beyond either stack boundary fail closed.
 */
internal fun moveClipStickerOverlayLayer(
    overlays: List<ClipStickerOverlay>,
    selectedIndex: Int,
    direction: ClipStickerLayerMoveDirection,
): ClipStickerOverlayLayerMoveResult? {
    if (overlays.isEmpty() || overlays.size > MAX_CLIP_STICKER_OVERLAYS ||
        selectedIndex !in overlays.indices
    ) return null

    val targetIndex = when (direction) {
        ClipStickerLayerMoveDirection.BACKWARD -> selectedIndex - 1
        ClipStickerLayerMoveDirection.FORWARD -> selectedIndex + 1
    }
    if (targetIndex !in overlays.indices) return null

    val reordered = overlays.toMutableList()
    val selected = reordered.removeAt(selectedIndex)
    reordered.add(targetIndex, selected)
    return ClipStickerOverlayLayerMoveResult(
        overlays = reordered,
        selectedIndex = targetIndex,
    )
}

/**
 * Duplicates a layer without changing its source-time interval or visual settings.
 * The copy is placed at the first unused preset position so it remains visible
 * instead of being hidden exactly underneath the original layer.
 */
internal fun duplicateClipStickerOverlay(
    overlays: List<ClipStickerOverlay>,
    selectedIndex: Int,
): ClipStickerOverlayDuplicateResult? {
    if (overlays.size !in 1 until MAX_CLIP_STICKER_OVERLAYS ||
        selectedIndex !in overlays.indices
    ) return null

    val availablePosition = ClipStickerPosition.values().firstOrNull { candidate ->
        overlays.none { it.position == candidate }
    } ?: return null
    val duplicate = overlays[selectedIndex].copy(position = availablePosition)
    return ClipStickerOverlayDuplicateResult(
        overlays = overlays + duplicate,
        selectedIndex = overlays.size,
    )
}

/**
 * Updates one sticker's size without changing its timing, position, or symbol.
 * Finite values are clamped to the supported editor range; non-finite values
 * are rejected so malformed UI state cannot enter project history.
 */
internal fun updateClipStickerOverlayScale(
    overlay: ClipStickerOverlay,
    requestedScale: Float,
): ClipStickerOverlay? {
    if (!requestedScale.isFinite()) return null
    return overlay.copy(
        scale = requestedScale.coerceIn(MIN_CLIP_STICKER_SCALE, MAX_CLIP_STICKER_SCALE),
    )
}

/**
 * Updates one sticker's angle without changing its asset, size, position, or timing.
 * Non-finite UI values are rejected; finite values are rounded and clamped to a half turn.
 */
internal fun updateClipStickerOverlayRotation(
    overlay: ClipStickerOverlay,
    requestedDegrees: Float,
): ClipStickerOverlay? {
    if (!requestedDegrees.isFinite()) return null
    return overlay.copy(
        rotationDegrees = requestedDegrees.roundToInt().coerceIn(
            MIN_CLIP_STICKER_ROTATION_DEGREES,
            MAX_CLIP_STICKER_ROTATION_DEGREES,
        ),
    )
}

internal fun updateClipStickerOverlayOpacity(
    overlay: ClipStickerOverlay,
    requestedOpacity: Float,
): ClipStickerOverlay? {
    if (!requestedOpacity.isFinite()) return null
    return overlay.copy(
        opacity = requestedOpacity.coerceIn(MIN_CLIP_STICKER_OPACITY, MAX_CLIP_STICKER_OPACITY),
    )
}

/** True when size, rotation and opacity are already at their shared defaults. */
internal fun isClipStickerOverlayAppearanceDefault(overlay: ClipStickerOverlay): Boolean =
    overlay.scale == DEFAULT_CLIP_STICKER_SCALE &&
        overlay.rotationDegrees == DEFAULT_CLIP_STICKER_ROTATION_DEGREES &&
        overlay.opacity == DEFAULT_CLIP_STICKER_OPACITY

/**
 * Restores only a sticker's visual transform. Position, asset identity, source
 * interval and fade envelope remain untouched so this action cannot alter timing.
 */
internal fun resetClipStickerOverlayAppearance(overlay: ClipStickerOverlay): ClipStickerOverlay =
    overlay.copy(
        scale = DEFAULT_CLIP_STICKER_SCALE,
        rotationDegrees = DEFAULT_CLIP_STICKER_ROTATION_DEGREES,
        opacity = DEFAULT_CLIP_STICKER_OPACITY,
    )

/** True when both clip-local sticker fade ramps are at their zero-duration defaults. */
internal fun isClipStickerOverlayFadeDefault(overlay: ClipStickerOverlay): Boolean =
    overlay.fadeInMs == DEFAULT_CLIP_STICKER_FADE_DURATION_MS &&
        overlay.fadeOutMs == DEFAULT_CLIP_STICKER_FADE_DURATION_MS

/**
 * Clears only the sticker's fade envelope. Appearance, position, asset identity,
 * and clip-local IN/OUT timing remain unchanged.
 */
internal fun resetClipStickerOverlayFades(overlay: ClipStickerOverlay): ClipStickerOverlay =
    overlay.copy(
        fadeInMs = DEFAULT_CLIP_STICKER_FADE_DURATION_MS,
        fadeOutMs = DEFAULT_CLIP_STICKER_FADE_DURATION_MS,
    )

private fun clipStickerOverlayDurationMs(
    overlay: ClipStickerOverlay,
    clipDurationMs: Long,
): Long? {
    if (clipDurationMs <= 0L) return null
    val effectiveEndMs = (overlay.endMs ?: clipDurationMs).coerceAtMost(clipDurationMs)
    return (effectiveEndMs - overlay.startMs).takeIf { it > 0L }
}

internal fun updateClipStickerOverlayFadeIn(
    overlay: ClipStickerOverlay,
    clipDurationMs: Long,
    requestedFadeInMs: Long,
): ClipStickerOverlay? {
    val durationMs = clipStickerOverlayDurationMs(overlay, clipDurationMs) ?: return null
    return overlay.copy(
        fadeInMs = requestedFadeInMs.coerceIn(
            MIN_CLIP_STICKER_FADE_DURATION_MS,
            min(MAX_CLIP_STICKER_FADE_DURATION_MS, durationMs),
        ),
    )
}

internal fun updateClipStickerOverlayFadeOut(
    overlay: ClipStickerOverlay,
    clipDurationMs: Long,
    requestedFadeOutMs: Long,
): ClipStickerOverlay? {
    val durationMs = clipStickerOverlayDurationMs(overlay, clipDurationMs) ?: return null
    return overlay.copy(
        fadeOutMs = requestedFadeOutMs.coerceIn(
            MIN_CLIP_STICKER_FADE_DURATION_MS,
            min(MAX_CLIP_STICKER_FADE_DURATION_MS, durationMs),
        ),
    )
}

internal fun isValidClipStickerOverlayTiming(startMs: Long, endMs: Long?): Boolean =
    startMs >= 0L && (endMs == null || endMs > startMs)

/**
 * Places a newly added sticker at the current project playhead within its
 * owning clip. A playhead outside the selected clip is clamped to the nearest
 * valid clip-local millisecond; an empty clip or invalid timeline origin fails closed.
 */
internal fun clipStickerStartAtPlayheadMs(
    projectPlayheadMs: Long,
    clipTimelineStartMs: Long,
    clipDurationMs: Long,
): Long? = clipLocalStartAtProjectPlayheadMs(
    projectPlayheadMs = projectPlayheadMs,
    clipTimelineStartMs = clipTimelineStartMs,
    clipDurationMs = clipDurationMs,
)

/**
 * Normalized clip-local timing and the non-crossing ranges for the IN/OUT controls.
 * The IN handle can move only up to one millisecond before OUT; OUT can move
 * only from one millisecond after IN through the clip end.
 */
internal data class ClipStickerTimingSliderBounds(
    val startMs: Long,
    val endMs: Long,
    val startSliderMaxMs: Long,
    val endSliderMinMs: Long,
)

internal fun calculateClipStickerTimingSliderBounds(
    clipDurationMs: Long,
    requestedStartMs: Long,
    requestedEndMs: Long,
): ClipStickerTimingSliderBounds? {
    if (clipDurationMs <= 0L) return null
    val startMs = requestedStartMs.coerceIn(0L, clipDurationMs - 1L)
    val endMs = requestedEndMs.coerceIn(startMs + 1L, clipDurationMs)
    return ClipStickerTimingSliderBounds(
        startMs = startMs,
        endMs = endMs,
        startSliderMaxMs = endMs - 1L,
        endSliderMinMs = startMs + 1L,
    )
}

/**
 * Updates a sticker's clip-local interval without allowing it to escape the owning clip.
 * An end equal to the clip duration is stored as null, meaning "through clip end".
 */
internal fun updateClipStickerOverlayTiming(
    overlay: ClipStickerOverlay,
    clipDurationMs: Long,
    requestedStartMs: Long,
    requestedEndMs: Long,
): ClipStickerOverlay? {
    val bounds = calculateClipStickerTimingSliderBounds(
        clipDurationMs = clipDurationMs,
        requestedStartMs = requestedStartMs,
        requestedEndMs = requestedEndMs,
    ) ?: return null
    val intervalDurationMs = bounds.endMs - bounds.startMs
    return overlay.copy(
        startMs = bounds.startMs,
        endMs = bounds.endMs.takeIf { it < clipDurationMs },
        fadeInMs = overlay.fadeInMs.coerceAtMost(intervalDurationMs),
        fadeOutMs = overlay.fadeOutMs.coerceAtMost(intervalDurationMs),
    )
}

internal enum class ClipStickerOverlayEditMode {
    MOVE,
    TRIM_START,
    TRIM_END,
}

internal const val MIN_CLIP_STICKER_OVERLAY_EDIT_DURATION_MS = 100L

private fun addClipStickerOverlayEditDelta(
    value: Long,
    deltaMs: Long,
    minimum: Long,
    maximum: Long,
): Long {
    val candidate = when {
        deltaMs > 0L && value > Long.MAX_VALUE - deltaMs -> Long.MAX_VALUE
        deltaMs < 0L && value < Long.MIN_VALUE - deltaMs -> Long.MIN_VALUE
        else -> value + deltaMs
    }
    return candidate.coerceIn(minimum, maximum)
}

/**
 * Moves or trims one sticker interval directly from the timeline.
 * Bounded moves preserve duration; open-ended stickers remain attached to clip OUT.
 * Edge trims keep at least 100 ms so the selected segment remains editable.
 */
internal fun editClipStickerOverlayOnTimeline(
    overlays: List<ClipStickerOverlay>,
    overlayIndex: Int,
    clipDurationMs: Long,
    mode: ClipStickerOverlayEditMode,
    deltaMs: Long,
): List<ClipStickerOverlay>? {
    if (clipDurationMs <= 0L ||
        overlays.size > MAX_CLIP_STICKER_OVERLAYS ||
        overlayIndex !in overlays.indices ||
        overlays.any { overlay ->
            val endMs = overlay.endMs ?: clipDurationMs
            overlay.startMs < 0L || endMs <= overlay.startMs || endMs > clipDurationMs
        }
    ) return null
    if (deltaMs == 0L) return overlays

    val selected = overlays[overlayIndex]
    val effectiveEndMs = selected.endMs ?: clipDurationMs
    val currentDurationMs = effectiveEndMs - selected.startMs
    val updated = when (mode) {
        ClipStickerOverlayEditMode.MOVE -> {
            val maximumStartMs = if (selected.endMs == null) {
                clipDurationMs - 1L
            } else {
                clipDurationMs - currentDurationMs
            }
            val nextStartMs = addClipStickerOverlayEditDelta(
                value = selected.startMs,
                deltaMs = deltaMs,
                minimum = 0L,
                maximum = maximumStartMs,
            )
            selected.copy(
                startMs = nextStartMs,
                endMs = selected.endMs?.let { nextStartMs + currentDurationMs },
            )
        }
        ClipStickerOverlayEditMode.TRIM_START -> {
            if (currentDurationMs < MIN_CLIP_STICKER_OVERLAY_EDIT_DURATION_MS) return null
            val maximumStartMs = effectiveEndMs - MIN_CLIP_STICKER_OVERLAY_EDIT_DURATION_MS
            val nextStartMs = addClipStickerOverlayEditDelta(
                value = selected.startMs,
                deltaMs = deltaMs,
                minimum = 0L,
                maximum = maximumStartMs,
            )
            selected.copy(startMs = nextStartMs)
        }
        ClipStickerOverlayEditMode.TRIM_END -> {
            if (clipDurationMs - selected.startMs < MIN_CLIP_STICKER_OVERLAY_EDIT_DURATION_MS) return null
            val minimumEndMs = selected.startMs + MIN_CLIP_STICKER_OVERLAY_EDIT_DURATION_MS
            val nextEndMs = addClipStickerOverlayEditDelta(
                value = effectiveEndMs,
                deltaMs = deltaMs,
                minimum = minimumEndMs,
                maximum = clipDurationMs,
            )
            selected.copy(endMs = nextEndMs.takeIf { it < clipDurationMs })
        }
    }
    val nextDurationMs = (updated.endMs ?: clipDurationMs) - updated.startMs
    val normalized = updated.copy(
        fadeInMs = updated.fadeInMs.coerceAtMost(nextDurationMs),
        fadeOutMs = updated.fadeOutMs.coerceAtMost(nextDurationMs),
    )
    return overlays.toMutableList().apply { this[overlayIndex] = normalized }
}

/** Converts horizontal timeline movement into a bounded clip-local time delta. */
internal fun calculateClipStickerOverlayDragDeltaMs(
    deltaPx: Float,
    trackWidthPx: Float,
    clipDurationMs: Long,
): Long? {
    if (!deltaPx.isFinite() || !trackWidthPx.isFinite() ||
        trackWidthPx <= 0f || clipDurationMs <= 0L
    ) return null
    val fraction = (deltaPx.toDouble() / trackWidthPx.toDouble()).coerceIn(-1.0, 1.0)
    val scaledDeltaMs = fraction * clipDurationMs.toDouble()
    // Double cannot represent Long.MAX_VALUE exactly: converting -Long.MAX_VALUE
    // through Double can round to Long.MIN_VALUE. Keep sticker drag deltas symmetric.
    if (scaledDeltaMs >= Long.MAX_VALUE.toDouble()) return Long.MAX_VALUE
    if (scaledDeltaMs <= -Long.MAX_VALUE.toDouble()) return -Long.MAX_VALUE
    return scaledDeltaMs.roundToLong()
}

internal fun isClipStickerOverlayVisibleAtMs(overlay: ClipStickerOverlay, positionMs: Long): Boolean =
    positionMs >= overlay.startMs && (overlay.endMs == null || positionMs < overlay.endMs)

internal fun isClipStickerOverlayVisibleAtUs(overlay: ClipStickerOverlay, presentationTimeUs: Long): Boolean =
    presentationTimeUs >= 0L && isClipStickerOverlayVisibleAtMs(overlay, presentationTimeUs / 1_000L)

/**
 * Returns the clip-local alpha multiplier for a sticker's fade envelope.
 * Overlapping fades use the lower of their two linear ramps; a zero-duration
 * fade is fully opaque on that side. The clip duration resolves an open-ended
 * sticker OUT point without changing the persisted clip-local interval.
 */
internal fun clipStickerFadeAlphaScale(
    overlay: ClipStickerOverlay,
    positionMs: Long,
    clipDurationMs: Long,
): Float {
    if (clipDurationMs <= 0L || positionMs < 0L) return 0f
    val endMs = (overlay.endMs ?: clipDurationMs).coerceAtMost(clipDurationMs)
    if (endMs <= overlay.startMs || positionMs < overlay.startMs || positionMs >= endMs) return 0f

    val intervalDurationMs = endMs - overlay.startMs
    val fadeInMs = overlay.fadeInMs.coerceAtMost(intervalDurationMs)
    val fadeOutMs = overlay.fadeOutMs.coerceAtMost(intervalDurationMs)
    val fadeInScale = if (fadeInMs == 0L) {
        1f
    } else {
        ((positionMs - overlay.startMs).toDouble() / fadeInMs.toDouble()).toFloat().coerceIn(0f, 1f)
    }
    val fadeOutScale = if (fadeOutMs == 0L) {
        1f
    } else {
        ((endMs - positionMs).toDouble() / fadeOutMs.toDouble()).toFloat().coerceIn(0f, 1f)
    }
    return min(fadeInScale, fadeOutScale)
}

/** Splits one sticker interval at the same clip-local playhead used to split its video. */
internal fun splitClipStickerOverlayAt(
    overlay: ClipStickerOverlay?,
    splitPositionMs: Long,
    clipDurationMs: Long,
): Pair<ClipStickerOverlay?, ClipStickerOverlay?> {
    if (overlay == null || clipDurationMs <= 0L) return null to null
    val split = splitPositionMs.coerceIn(0L, clipDurationMs)
    val start = overlay.startMs
    val end = (overlay.endMs ?: clipDurationMs).coerceAtMost(clipDurationMs)
    if (end <= start) return null to null

    val leftEnd = minOf(end, split)
    val leftDurationMs = (leftEnd - start).coerceAtLeast(0L)
    val rightStart = maxOf(start, split)
    val rightDurationMs = (end - rightStart).coerceAtLeast(0L)
    // When the split is in the steady visible portion, each fade belongs to
    // only one half: fade-in stays with the original start and fade-out with
    // the original end. Replaying both ramps on both halves causes a visible
    // opacity dip immediately after an otherwise ordinary clip split.
    val fadeInDurationMs = overlay.fadeInMs.coerceAtMost(end - start)
    val fadeOutDurationMs = overlay.fadeOutMs.coerceAtMost(end - start)
    // Compare elapsed durations instead of adding to source timestamps: start +
    // fadeInDurationMs can overflow when a valid clip approaches Long.MAX_VALUE.
    val splitIsBetweenFadeRamps =
        split >= start &&
            split <= end &&
            split - start >= fadeInDurationMs &&
            end - split >= fadeOutDurationMs
    val left = if (leftDurationMs > 0L) {
        overlay.copy(
            endMs = leftEnd,
            fadeInMs = overlay.fadeInMs.coerceAtMost(leftDurationMs),
            fadeOutMs = if (splitIsBetweenFadeRamps) 0L else overlay.fadeOutMs.coerceAtMost(leftDurationMs),
        )
    } else {
        null
    }
    val right = if (rightDurationMs > 0L) {
        overlay.copy(
            startMs = rightStart - split,
            endMs = end - split,
            fadeInMs = if (splitIsBetweenFadeRamps) 0L else overlay.fadeInMs.coerceAtMost(rightDurationMs),
            fadeOutMs = overlay.fadeOutMs.coerceAtMost(rightDurationMs),
        )
    } else {
        null
    }
    return left to right
}

/** Splits every sticker independently while preserving each layer's clip-local timing. */
internal fun splitClipStickerOverlaysAt(
    overlays: List<ClipStickerOverlay>,
    splitPositionMs: Long,
    clipDurationMs: Long,
): Pair<List<ClipStickerOverlay>, List<ClipStickerOverlay>> {
    if (overlays.isEmpty() || clipDurationMs <= 0L) {
        return emptyList<ClipStickerOverlay>() to emptyList<ClipStickerOverlay>()
    }
    require(overlays.size <= MAX_CLIP_STICKER_OVERLAYS)
    val left = mutableListOf<ClipStickerOverlay>()
    val right = mutableListOf<ClipStickerOverlay>()
    overlays.forEach { overlay ->
        val (leftOverlay, rightOverlay) = splitClipStickerOverlayAt(overlay, splitPositionMs, clipDurationMs)
        leftOverlay?.let(left::add)
        rightOverlay?.let(right::add)
    }
    return left to right
}

/** Keeps sticker timing anchored to source time when a clip's in/out points change. */
internal fun rebaseClipStickerOverlayForTrim(
    overlay: ClipStickerOverlay?,
    oldSourceStartMs: Long,
    oldSourceEndMs: Long,
    newSourceStartMs: Long,
    newSourceEndMs: Long,
): ClipStickerOverlay? {
    if (overlay == null || oldSourceStartMs < 0L || newSourceStartMs < 0L ||
        oldSourceEndMs <= oldSourceStartMs || newSourceEndMs <= newSourceStartMs
    ) return null
    val oldDurationMs = oldSourceEndMs - oldSourceStartMs
    val overlayEndRelativeMs = (overlay.endMs ?: oldDurationMs).coerceAtMost(oldDurationMs)
    if (overlay.startMs >= overlayEndRelativeMs ||
        overlay.startMs > Long.MAX_VALUE - oldSourceStartMs ||
        overlayEndRelativeMs > Long.MAX_VALUE - oldSourceStartMs
    ) return null

    val absoluteStartMs = oldSourceStartMs + overlay.startMs
    val absoluteEndMs = oldSourceStartMs + overlayEndRelativeMs
    val intersectionStartMs = maxOf(absoluteStartMs, newSourceStartMs)
    val intersectionEndMs = minOf(absoluteEndMs, newSourceEndMs)
    if (intersectionEndMs <= intersectionStartMs) return null

    val retainedDurationMs = intersectionEndMs - intersectionStartMs
    return overlay.copy(
        startMs = intersectionStartMs - newSourceStartMs,
        endMs = intersectionEndMs - newSourceStartMs,
        fadeInMs = overlay.fadeInMs.coerceAtMost(retainedDurationMs),
        fadeOutMs = overlay.fadeOutMs.coerceAtMost(retainedDurationMs),
    )
}

/** Rebases every sticker independently after a non-destructive source trim. */
internal fun rebaseClipStickerOverlaysForTrim(
    overlays: List<ClipStickerOverlay>,
    oldSourceStartMs: Long,
    oldSourceEndMs: Long,
    newSourceStartMs: Long,
    newSourceEndMs: Long,
): List<ClipStickerOverlay> = overlays.mapNotNull { overlay ->
    rebaseClipStickerOverlayForTrim(
        overlay = overlay,
        oldSourceStartMs = oldSourceStartMs,
        oldSourceEndMs = oldSourceEndMs,
        newSourceStartMs = newSourceStartMs,
        newSourceEndMs = newSourceEndMs,
    )
}

internal fun decodeClipStickerOverlay(
    raw: String?,
    scale: Float = 1f,
    position: String? = null,
    startMs: Long = 0L,
    endMs: Long? = null,
    assetId: String? = null,
    rotationDegrees: Int = 0,
    opacity: Float = 1f,
    fadeInMs: Long = 0L,
    fadeOutMs: Long = 0L,
): ClipStickerOverlay? {
    val normalized = raw?.trim() ?: return null
    val normalizedAssetId = assetId?.trim()?.takeIf { it.isNotEmpty() }
    if (!isValidClipStickerOverlaySymbol(normalized) ||
        !isValidClipStickerOverlayScale(scale) ||
        !isValidClipStickerOverlayTiming(startMs, endMs) ||
        !isValidClipStickerAssetId(normalizedAssetId) ||
        !isValidClipStickerOverlayRotation(rotationDegrees) ||
        !isValidClipStickerOverlayOpacity(opacity) ||
        !isValidClipStickerOverlayFadeDurations(fadeInMs, fadeOutMs)
    ) return null
    val decodedPosition = if (position == null) {
        ClipStickerPosition.BOTTOM_RIGHT
    } else {
        runCatching { ClipStickerPosition.valueOf(position) }.getOrNull() ?: return null
    }
    return ClipStickerOverlay(
        symbol = normalized,
        scale = scale,
        position = decodedPosition,
        startMs = startMs,
        endMs = endMs,
        assetId = normalizedAssetId,
        rotationDegrees = rotationDegrees,
        opacity = opacity,
        fadeInMs = fadeInMs,
        fadeOutMs = fadeOutMs,
    )
}

internal data class ClipStickerOverlayTimelineBounds(
    val startOffsetPx: Float,
    val widthPx: Float,
)

/** Maps a clip-local sticker interval onto its row inside the owning video clip. */
internal fun calculateClipStickerOverlayTimelineBounds(
    trackWidthPx: Float,
    clipDurationMs: Long,
    overlay: ClipStickerOverlay,
): ClipStickerOverlayTimelineBounds? {
    if (!trackWidthPx.isFinite() || trackWidthPx <= 0f || clipDurationMs <= 0L) return null
    val startMs = overlay.startMs.coerceIn(0L, clipDurationMs)
    val endMs = (overlay.endMs ?: clipDurationMs).coerceIn(0L, clipDurationMs)
    if (endMs <= startMs) return null
    val start = trackWidthPx * (startMs.toDouble() / clipDurationMs.toDouble()).toFloat()
    val end = trackWidthPx * (endMs.toDouble() / clipDurationMs.toDouble()).toFloat()
    return ClipStickerOverlayTimelineBounds(
        startOffsetPx = start.coerceIn(0f, trackWidthPx),
        widthPx = (end - start).coerceIn(0f, trackWidthPx - start).coerceAtLeast(1f),
    )
}

/** Fade ramp widths in the sticker row, expressed in the same units as trackWidthPx. */
internal data class ClipStickerOverlayFadeTimelineMetrics(
    val fadeInWidthPx: Float,
    val fadeOutWidthPx: Float,
)

/**
 * Maps each clip-local fade duration to a portion of its visible sticker segment.
 * The two ramps may overlap; the renderer combines overlapping fades by taking
 * the lower alpha, so the timeline keeps both requested durations visible.
 */
internal fun calculateClipStickerOverlayFadeTimelineMetrics(
    trackWidthPx: Float,
    clipDurationMs: Long,
    overlay: ClipStickerOverlay,
): ClipStickerOverlayFadeTimelineMetrics? {
    val bounds = calculateClipStickerOverlayTimelineBounds(trackWidthPx, clipDurationMs, overlay)
        ?: return null
    val startMs = overlay.startMs.coerceIn(0L, clipDurationMs)
    val endMs = (overlay.endMs ?: clipDurationMs).coerceIn(0L, clipDurationMs)
    val intervalDurationMs = (endMs - startMs).takeIf { it > 0L } ?: return null

    fun rampWidth(durationMs: Long): Float =
        (bounds.widthPx * (
            durationMs.coerceAtMost(intervalDurationMs).toDouble() /
                intervalDurationMs.toDouble()
            ).toFloat()
        ).coerceIn(0f, bounds.widthPx)

    return ClipStickerOverlayFadeTimelineMetrics(
        fadeInWidthPx = rampWidth(overlay.fadeInMs),
        fadeOutWidthPx = rampWidth(overlay.fadeOutMs),
    )
}

internal data class ClipStickerOverlayBitmapSize(val widthPx: Int, val heightPx: Int)

internal fun calculateClipStickerOverlayBitmapSize(
    frameWidthPx: Int,
    frameHeightPx: Int,
    maxDimensionPx: Int = MAX_CLIP_STICKER_BITMAP_DIMENSION_PX,
): ClipStickerOverlayBitmapSize? {
    if (frameWidthPx <= 0 || frameHeightPx <= 0 || maxDimensionPx <= 0) return null
    val scale = min(
        1.0,
        maxDimensionPx.toDouble() / max(frameWidthPx, frameHeightPx).toDouble(),
    )
    return ClipStickerOverlayBitmapSize(
        widthPx = (frameWidthPx * scale).roundToInt().coerceAtLeast(1),
        heightPx = (frameHeightPx * scale).roundToInt().coerceAtLeast(1),
    )
}

internal data class ClipStickerOverlayLayout(
    val centerXPx: Float,
    val centerYPx: Float,
    val textSizePx: Float,
)

internal fun calculateClipStickerOverlayLayout(
    frameWidthPx: Int,
    frameHeightPx: Int,
    scale: Float = 1f,
    position: ClipStickerPosition = ClipStickerPosition.BOTTOM_RIGHT,
): ClipStickerOverlayLayout? {
    if (frameWidthPx <= 0 || frameHeightPx <= 0 || !isValidClipStickerOverlayScale(scale)) return null
    val horizontalFraction = when (position) {
        ClipStickerPosition.TOP_LEFT, ClipStickerPosition.BOTTOM_LEFT -> 0.18f
        ClipStickerPosition.TOP_RIGHT, ClipStickerPosition.BOTTOM_RIGHT -> 0.82f
        ClipStickerPosition.CENTER -> 0.5f
    }
    val verticalFraction = when (position) {
        ClipStickerPosition.TOP_LEFT, ClipStickerPosition.TOP_RIGHT -> 0.18f
        ClipStickerPosition.BOTTOM_LEFT, ClipStickerPosition.BOTTOM_RIGHT -> 0.82f
        ClipStickerPosition.CENTER -> 0.5f
    }
    return ClipStickerOverlayLayout(
        centerXPx = frameWidthPx * horizontalFraction,
        centerYPx = frameHeightPx * verticalFraction,
        textSizePx = (min(frameWidthPx, frameHeightPx) * 0.17f * scale).coerceIn(24f, 360f),
    )
}

/** Renders Unicode sticker glyphs as timed Media3 bitmap overlays. */
@OptIn(UnstableApi::class)
private class ClipStickerBitmapOverlay(
    private val overlay: ClipStickerOverlay,
    private val context: Context,
    private val clipDurationMs: Long,
) : BitmapOverlay() {
    private var bitmap: Bitmap? = null
    private var transparentBitmap: Bitmap? = null

    override fun configure(videoSize: Size) {
        val bitmapSize = checkNotNull(
            calculateClipStickerOverlayBitmapSize(videoSize.width, videoSize.height),
        )
        val width = bitmapSize.widthPx
        val height = bitmapSize.heightPx
        val nextBitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(nextBitmap)
        val geometry = checkNotNull(
            calculateClipStickerOverlayLayout(width, height, overlay.scale, overlay.position),
        )
        val stickerAsset = ClipStickerAsset.fromId(overlay.assetId)
        val drawable = stickerAsset?.let { context.getDrawable(it.drawableResId)?.mutate() }
        val opacityAlpha = checkNotNull(clipStickerOpacityAlpha(overlay.opacity))
        canvas.save()
        canvas.rotate(overlay.rotationDegrees.toFloat(), geometry.centerXPx, geometry.centerYPx)
        if (drawable != null) {
            val assetSizePx = geometry.textSizePx.roundToInt().coerceAtLeast(1)
            drawable.alpha = opacityAlpha
            drawable.setBounds(0, 0, assetSizePx, assetSizePx)
            canvas.translate(
                geometry.centerXPx - assetSizePx / 2f,
                geometry.centerYPx - assetSizePx / 2f,
            )
            drawable.draw(canvas)
        } else {
            // Unknown future asset IDs intentionally fall back to the persisted Unicode symbol.
            val textPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = VyroCutPalette.MediaOverlayText.toArgb()
                alpha = opacityAlpha
                textSize = geometry.textSizePx
                setShadowLayer(
                    (geometry.textSizePx * 0.06f).coerceAtLeast(2f),
                    0f,
                    (geometry.textSizePx * 0.025f).coerceAtLeast(1f),
                    multiplyStickerArgbAlpha(
                        VyroCutPalette.StickerFallbackTextShadow.toArgb(),
                        opacityAlpha,
                    ),
                )
            }
            val layoutWidth = (geometry.textSizePx * 2.4f).roundToInt().coerceAtLeast(1)
            val textLayout = StaticLayout.Builder
                .obtain(overlay.symbol, 0, overlay.symbol.length, textPaint, layoutWidth)
                .setAlignment(Layout.Alignment.ALIGN_CENTER)
                .setIncludePad(false)
                .setMaxLines(1)
                .build()
            canvas.translate(
                geometry.centerXPx - textLayout.width / 2f,
                geometry.centerYPx - textLayout.height / 2f,
            )
            textLayout.draw(canvas)
        }
        canvas.restore()

        val nextTransparentBitmap = Bitmap.createBitmap(1, 1, Bitmap.Config.ARGB_8888)
        bitmap?.takeIf { !it.isRecycled }?.recycle()
        transparentBitmap?.takeIf { !it.isRecycled }?.recycle()
        bitmap = nextBitmap
        transparentBitmap = nextTransparentBitmap
    }

    override fun getOverlaySettings(presentationTimeUs: Long): OverlaySettings =
        OverlaySettings.Builder()
            .setAlphaScale(
                clipStickerFadeAlphaScale(
                    overlay = overlay,
                    positionMs = presentationTimeUs / 1_000L,
                    clipDurationMs = clipDurationMs,
                ),
            )
            .build()

    override fun getBitmap(presentationTimeUs: Long): Bitmap =
        if (isClipStickerOverlayVisibleAtUs(overlay, presentationTimeUs)) {
            checkNotNull(bitmap) { "Sticker overlay must be configured with a video frame size before rendering" }
        } else {
            checkNotNull(transparentBitmap) { "Sticker overlay must be configured with a video frame size before rendering" }
        }

    override fun release() {
        super.release()
        bitmap?.takeIf { !it.isRecycled }?.recycle()
        transparentBitmap?.takeIf { !it.isRecycled }?.recycle()
        bitmap = null
        transparentBitmap = null
    }
}

@OptIn(UnstableApi::class)
internal fun createClipStickerOverlayEffects(
    overlays: List<ClipStickerOverlay>,
    context: Context,
    clipDurationMs: Long,
): List<Effect> {
    if (overlays.isEmpty()) return emptyList()
    require(overlays.size <= MAX_CLIP_STICKER_OVERLAYS)
    val applicationContext = context.applicationContext
    return listOf(
        OverlayEffect(overlays.map { overlay ->
            ClipStickerBitmapOverlay(overlay, applicationContext, clipDurationMs)
        }),
    )
}
