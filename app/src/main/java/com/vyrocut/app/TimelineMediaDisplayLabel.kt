package com.vyrocut.app

/**
 * Removes common media-container extensions from timeline labels so the
 * limited clip width is spent on the clip name rather than redundant suffixes.
 *
 * The original name remains available to Compose accessibility semantics at
 * the call site. Unknown extensions and dotfiles are left untouched.
 */
internal fun timelineMediaDisplayLabel(name: String): String {
    val safeName = name.trim()
    if (safeName.isEmpty()) return ""

    val extensionStart = safeName.lastIndexOf('.')
    if (extensionStart <= 0 || extensionStart == safeName.lastIndex) return safeName

    val extension = safeName.substring(extensionStart + 1).lowercase()
    if (extension !in TIMELINE_MEDIA_EXTENSIONS) return safeName

    return safeName.substring(0, extensionStart).trimEnd().ifEmpty { safeName }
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
