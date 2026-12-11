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
    isSelected: Boolean = false,
): Int {
    if (clipWidthDp == 0f) return 0
    val safeWidth = clipWidthDp.takeIf { it.isFinite() && it > 0f }
        ?: return VyroCutTimelineVisualMetrics.VideoClipLabelMinimumCharacters
    val safeScale = normalizedAccessibilityFontScale(fontScale)
    val horizontalInsetDp = VyroCutTimelinePanelMetrics.VideoClipContentPaddingDp * 2f
    val availableWidthDp = (safeWidth - horizontalInsetDp).coerceAtLeast(0f)
    val glyphWidthFactor = if (isSelected) {
        VyroCutTimelineVisualMetrics.SelectedVideoClipLabelGlyphWidthFactor
    } else {
        VyroCutTimelineVisualMetrics.VideoClipLabelGlyphWidthFactor
    }
    val estimatedGlyphWidthDp =
        VyroCutTimelineVisualMetrics.ClipLabelFontSp *
            glyphWidthFactor *
            safeScale
    val estimatedCharacters = (availableWidthDp / estimatedGlyphWidthDp).toInt()

    // Valid narrow geometry may have room for no glyph; do not force a
    // minimum label length that can overflow the clip's measured width.
    return estimatedCharacters.coerceIn(
        0,
        VyroCutTimelineVisualMetrics.VideoClipLabelMaximumCharacters,
    )
}

/**
 * Reserves a bounded portion of an audio clip's label row for selected source
 * IN/OUT metadata before estimating the remaining filename character budget.
 * The matching Compose source-range Text is capped to the same fraction, so a
 * long timecode cannot measure ahead of the weighted filename and starve it.
 */
internal fun timelineAudioClipLabelMaxCharacters(
    clipWidthDp: Float,
    fontScale: Float,
    sourceRangeLabel: String? = null,
    isSelected: Boolean = false,
): Int {
    if (clipWidthDp == 0f) return 0
    val safeWidth = clipWidthDp.takeIf { it.isFinite() && it > 0f } ?: return 0
    val safeScale = normalizedAccessibilityFontScale(fontScale)
    val horizontalInsets = VyroCutTimelinePanelMetrics.AudioSegmentHorizontalPaddingDp * 2f
    val rangeReserve = if (sourceRangeLabel.isNullOrEmpty()) {
        0f
    } else {
        safeWidth * VyroCutTimelineVisualMetrics.AudioClipSourceRangeMaximumWidthFraction +
            VyroCutSpacing.XXSmallDp
    }
    val availableWidth = (safeWidth - horizontalInsets - rangeReserve).coerceAtLeast(0f)
    val glyphFactor = if (isSelected) {
        VyroCutTimelineVisualMetrics.SelectedVideoClipLabelGlyphWidthFactor
    } else {
        VyroCutTimelineVisualMetrics.VideoClipLabelGlyphWidthFactor
    }
    val estimatedGlyphWidth = VyroCutTimelineVisualMetrics.ClipLabelFontSp * glyphFactor * safeScale
    return (availableWidth / estimatedGlyphWidth).toInt().coerceIn(
        0,
        VyroCutTimelineVisualMetrics.VideoClipLabelMaximumCharacters,
    )
}

/** Middle elision keeps both the start and the distinguishing end of long names visible. */
private fun elideTimelineMediaLabelMiddle(value: String, maxCharacters: Int): String {
    val safeLimit = maxCharacters.coerceAtLeast(0)
    if (safeLimit == 0) return ""

    val boundaries = timelineMediaGraphemeBoundaries(value)

    // Count extended grapheme clusters rather than UTF-16 units or code points.
    // This keeps multi-code-point emoji intact when the clip label is elided.
    val characterCount = boundaries.size - 1
    if (characterCount <= safeLimit) return value

    val visibleCharacterBudget = safeLimit - 1
    val prefixCount = (visibleCharacterBudget + 1) / 2
    val suffixCount = visibleCharacterBudget - prefixCount
    val prefixEnd = boundaries[prefixCount]
    val suffixStart = boundaries[characterCount - suffixCount]

    return value.substring(0, prefixEnd) + "…" + value.substring(suffixStart)
}

/**
 * Counts extended grapheme clusters for compact timeline text. This keeps
 * width estimates consistent with elision when a label contains joined emoji,
 * combining marks, or supplementary characters.
 */
internal fun timelineMediaGraphemeCount(value: String): Int =
    (timelineMediaGraphemeBoundaries(value).size - 1).coerceAtLeast(0)

/** Returns a prefix at a grapheme boundary, never splitting a visible symbol. */
internal fun timelineMediaGraphemePrefix(value: String, maxCharacters: Int): String {
    val boundaries = timelineMediaGraphemeBoundaries(value)
    val characterCount = (boundaries.size - 1).coerceAtLeast(0)
    val prefixCount = maxCharacters.coerceAtLeast(0).coerceAtMost(characterCount)
    return value.substring(0, boundaries[prefixCount])
}

/**
 * Uses the platform character iterator as the base UAX #29 segmentation, then
 * preserves emoji sequences that older JVM/Android ICU versions may split:
 * ZWJ families, skin-tone modifiers, variation selectors, tag flags, and
 * paired regional indicators. Returned offsets remain UTF-16 substring indices.
 */
private fun timelineMediaGraphemeBoundaries(value: String): List<Int> {
    val iterator = BreakIterator.getCharacterInstance(Locale.ROOT)
    iterator.setText(value)
    val platformBoundaries = mutableListOf<Int>()
    var boundary = iterator.first()
    while (boundary != BreakIterator.DONE) {
        platformBoundaries += boundary
        boundary = iterator.next()
    }

    return platformBoundaries.filterIndexed { index, offset ->
        index == 0 ||
            index == platformBoundaries.lastIndex ||
            !shouldMergeTimelineGraphemeAt(value, offset)
    }
}

private fun shouldMergeTimelineGraphemeAt(value: String, offset: Int): Boolean {
    if (offset <= 0 || offset >= value.length) return false
    val before = value.codePointBefore(offset)
    val after = value.codePointAt(offset)

    if (Character.isHighSurrogate(value[offset - 1]) &&
        Character.isLowSurrogate(value[offset])
    ) {
        return true
    }

    if (isTimelineGraphemeExtend(after) ||
        after == TIMELINE_ZERO_WIDTH_JOINER ||
        before == TIMELINE_ZERO_WIDTH_JOINER ||
        (before == 0x0D && after == 0x0A)
    ) {
        return true
    }

    if (before in TIMELINE_REGIONAL_INDICATOR_RANGE &&
        after in TIMELINE_REGIONAL_INDICATOR_RANGE
    ) {
        var cursor = offset
        var precedingRegionalIndicators = 0
        while (cursor > 0) {
            val codePoint = value.codePointBefore(cursor)
            if (codePoint !in TIMELINE_REGIONAL_INDICATOR_RANGE) break
            precedingRegionalIndicators++
            cursor -= Character.charCount(codePoint)
        }
        return precedingRegionalIndicators % 2 == 1
    }

    return false
}

private fun isTimelineGraphemeExtend(codePoint: Int): Boolean {
    val category = Character.getType(codePoint)
    return category == Character.NON_SPACING_MARK.toInt() ||
        category == Character.COMBINING_SPACING_MARK.toInt() ||
        category == Character.ENCLOSING_MARK.toInt() ||
        codePoint in TIMELINE_VARIATION_SELECTOR_RANGE ||
        codePoint in TIMELINE_EMOJI_MODIFIER_RANGE ||
        codePoint in TIMELINE_EMOJI_TAG_RANGE ||
        codePoint == TIMELINE_ZERO_WIDTH_NON_JOINER
}

private const val TIMELINE_ZERO_WIDTH_JOINER = 0x200D
private const val TIMELINE_ZERO_WIDTH_NON_JOINER = 0x200C
private val TIMELINE_REGIONAL_INDICATOR_RANGE = 0x1F1E6..0x1F1FF
private val TIMELINE_VARIATION_SELECTOR_RANGE = 0xFE00..0xFE0F
private val TIMELINE_EMOJI_MODIFIER_RANGE = 0x1F3FB..0x1F3FF
private val TIMELINE_EMOJI_TAG_RANGE = 0xE0020..0xE007F


private val TIMELINE_MEDIA_EXTENSIONS = setOf(
    "3gp",
    "3g2",
    "aac",
    "aif",
    "aiff",
    "amr",
    "ape",
    "arw",
    "asf",
    "avi",
    "bmp",
    "caf",
    "cr2",
    "dng",
    "dsf",
    "flac",
    "flv",
    "f4v",
    "gif",
    "heic",
    "heif",
    "jpeg",
    "jpg",
    "m2ts",
    "m4a",
    "m4v",
    "m2v",
    "mka",
    "mid",
    "midi",
    "mxf",
    "nef",
    "mkv",
    "mov",
    "mp3",
    "mp4",
    "mpeg",
    "mpg",
    "ogv",
    "orf",
    "mts",
    "oga",
    "ogg",
    "opus",
    "png",
    "raf",
    "raw",
    "srw",
    "ts",
    "vob",
    "wma",
    "wav",
    "webm",
    "webp",
    "wmv",
)
