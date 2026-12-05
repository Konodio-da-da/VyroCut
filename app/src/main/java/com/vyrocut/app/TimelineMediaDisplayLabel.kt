package com.vyrocut.app

import java.text.BreakIterator
import java.util.Locale

/**
 * Removes common media-container extensions from timeline labels so the
 * limited clip width is spent on the clip name rather than redundant suffixes.
 *
 * The original name remains available to Compose accessibility semantics at
 * the call site. Unknown extensions and dotfiles are left untouched.
 */
internal fun timelineMediaDisplayLabel(
    name: String,
    maxCharacters: Int = Int.MAX_VALUE,
): String {
    val safeName = name.trim()
    if (safeName.isEmpty()) return ""

    val extensionStart = safeName.lastIndexOf('.')
    val withoutKnownExtension = if (extensionStart <= 0 || extensionStart == safeName.lastIndex) {
        safeName
    } else {
        val extension = safeName.substring(extensionStart + 1).lowercase()
        if (extension in TIMELINE_MEDIA_EXTENSIONS) {
            safeName.substring(0, extensionStart).trimEnd().ifEmpty { safeName }
        } else {
            safeName
        }
    }

    return elideTimelineMediaLabelMiddle(withoutKnownExtension, maxCharacters)
}

/**
 * Estimates a safe character budget for a video clip label from its actual
 * timeline width and system font scale. The result is bounded so malformed
 * geometry cannot create an unbounded label or a zero-character budget.
 */
internal fun timelineVideoClipLabelMaxCharacters(
    clipWidthDp: Float,
    fontScale: Float,
): Int {
    if (clipWidthDp == 0f) return 0
    val safeWidth = clipWidthDp.takeIf { it.isFinite() && it > 0f }
        ?: return VyroCutTimelineVisualMetrics.VideoClipLabelMinimumCharacters
    val safeScale = fontScale
        .takeIf { it.isFinite() && it > 0f }
        ?.coerceIn(1f, VyroCutAccessibilityMetrics.MaxSupportedFontScale)
        ?: 1f
    val horizontalInsetDp = VyroCutTimelinePanelMetrics.VideoClipContentPaddingDp * 2f
    val availableWidthDp = (safeWidth - horizontalInsetDp).coerceAtLeast(0f)
    val estimatedGlyphWidthDp =
        VyroCutTimelineVisualMetrics.ClipLabelFontSp *
            VyroCutTimelineVisualMetrics.VideoClipLabelGlyphWidthFactor *
            safeScale
    val estimatedCharacters = (availableWidthDp / estimatedGlyphWidthDp).toInt()

    // Valid narrow geometry may have room for no glyph; do not force a
    // minimum label length that can overflow the clip's measured width.
    return estimatedCharacters.coerceIn(
        0,
        VyroCutTimelineVisualMetrics.VideoClipLabelMaximumCharacters,
    )
}

/** Middle elision keeps both the start and the distinguishing end of long names visible. */
private fun elideTimelineMediaLabelMiddle(value: String, maxCharacters: Int): String {
    val safeLimit = maxCharacters.coerceAtLeast(0)
    if (safeLimit == 0) return ""

    val boundaries = mutableListOf<Int>()
    val iterator = BreakIterator.getCharacterInstance(Locale.ROOT)
    iterator.setText(value)
    var boundary = iterator.first()
    while (boundary != BreakIterator.DONE) {
        boundaries += boundary
        boundary = iterator.next()
    }

    // Character boundaries keep combining marks attached to their base glyph.
    // Count display characters rather than UTF-16 units or Unicode code points.
    val characterCount = boundaries.size - 1
    if (characterCount <= safeLimit) return value

    val visibleCharacterBudget = safeLimit - 1
    val prefixCount = (visibleCharacterBudget + 1) / 2
    val suffixCount = visibleCharacterBudget - prefixCount
    val prefixEnd = boundaries[prefixCount]
    val suffixStart = boundaries[characterCount - suffixCount]

    return value.substring(0, prefixEnd) + "…" + value.substring(suffixStart)
}

private val TIMELINE_MEDIA_EXTENSIONS = setOf(
    "3gp",
    "aac",
    "aif",
    "aiff",
    "avi",
    "bmp",
    "flac",
    "flv",
    "gif",
    "heic",
    "heif",
    "jpeg",
    "jpg",
    "m2ts",
    "m4a",
    "m4v",
    "mkv",
    "mov",
    "mp3",
    "mp4",
    "mpeg",
    "mpg",
    "mts",
    "oga",
    "ogg",
    "opus",
    "png",
    "ts",
    "wav",
    "webm",
    "webp",
    "wmv",
)
