package com.vyrocut.app

import java.util.Locale
import kotlin.math.roundToInt

/** Human-readable live values announced with the sticker editor's slider labels. */
internal fun clipStickerAccessibilityScaleState(scale: Float): String =
    if (!scale.isFinite()) "Unavailable" else "${String.format(Locale.US, "%.1f", scale)} times"

internal fun clipStickerAccessibilityDegreesState(degrees: Int): String =
    "$degrees degrees"

internal fun clipStickerAccessibilityPercentState(opacity: Float): String =
    if (!opacity.isFinite()) "Unavailable" else "${(opacity.coerceIn(0f, 1f) * 100f).roundToInt()} percent"

internal fun clipStickerAccessibilitySecondsState(durationMs: Long): String =
    "${String.format(Locale.US, "%.1f", durationMs.coerceAtLeast(0L) / 1_000f)} seconds"
