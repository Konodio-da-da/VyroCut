package com.vyrocut.app

import android.app.RecoverableSecurityException
import android.content.ContentUris
import android.content.Context
import android.content.IntentSender
import android.net.Uri
import android.os.Build
import android.database.Cursor
import android.os.Environment
import android.provider.MediaStore
import java.time.Instant
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Locale

internal const val DEFAULT_EXPORT_HISTORY_LIMIT = 5

/** A published VyroCut MP4 discovered in the device's Movies library. */
internal data class ExportHistoryItem(
    val contentUri: String,
    val displayName: String,
    val dateAddedSeconds: Long,
    val sizeBytes: Long,
    val durationMs: Long,
    val widthPx: Int,
    val heightPx: Int,
)

internal data class ExportHistoryPage(
    val items: List<ExportHistoryItem>,
    val hasMore: Boolean,
)

private const val VYROCUT_EXPORT_RELATIVE_PATH_LIKE = "Movies/VyroCut/%"
private const val VYROCUT_EXPORT_RELATIVE_PATH_PREFIX = "Movies/VyroCut/"
private const val VYROCUT_EXPORT_MIME_TYPE = "video/mp4"
private val MEDIASTORE_VIDEO_ITEM_URI_PATTERN =
    Regex("""^content://media/external/video/media/[1-9][0-9]*$""")

internal fun isSafeVyroCutExportUri(contentUri: String): Boolean =
    MEDIASTORE_VIDEO_ITEM_URI_PATTERN.matches(contentUri)

internal fun isSafeVyroCutExportForDeletion(item: ExportHistoryItem): Boolean =
    isSafeVyroCutExportUri(item.contentUri) &&
        normalizePublishedExportFileName(item.displayName) != null

internal fun isVyroCutExportRelativePath(relativePath: String?): Boolean =
    relativePath?.startsWith(VYROCUT_EXPORT_RELATIVE_PATH_PREFIX) == true

/**
 * Keeps only valid MediaStore content URIs and MP4 display names, then orders
 * entries newest-first. Ties are deterministic so the visible list is stable.
 */
internal fun recentExportHistoryPage(
    items: List<ExportHistoryItem>,
    limit: Int = DEFAULT_EXPORT_HISTORY_LIMIT,
): ExportHistoryPage {
    if (limit <= 0) return ExportHistoryPage(emptyList(), hasMore = false)
    val filtered = items.asSequence()
        .filter { item ->
            isSafeVyroCutExportUri(item.contentUri) &&
                normalizePublishedExportFileName(item.displayName) != null
        }
        .sortedWith(
            compareByDescending<ExportHistoryItem> { it.dateAddedSeconds }
                .thenBy { it.displayName.lowercase(Locale.ROOT) }
                .thenBy { it.contentUri },
        )
        .toList()
    return ExportHistoryPage(
        items = filtered.take(limit),
        hasMore = filtered.size > limit,
    )
}

internal fun recentExportHistory(
    items: List<ExportHistoryItem>,
    limit: Int = DEFAULT_EXPORT_HISTORY_LIMIT,
): List<ExportHistoryItem> = recentExportHistoryPage(items, limit).items

internal fun nextExportHistoryLimit(currentLimit: Int): Int {
    val current = currentLimit.coerceAtLeast(DEFAULT_EXPORT_HISTORY_LIMIT)
    return if (current > Int.MAX_VALUE - DEFAULT_EXPORT_HISTORY_LIMIT) {
        Int.MAX_VALUE
    } else {
        current + DEFAULT_EXPORT_HISTORY_LIMIT
    }
}

internal fun formatExportHistoryDuration(durationMs: Long): String {
    val totalSeconds = durationMs.coerceAtLeast(0L) / 1_000L
    val seconds = totalSeconds % 60L
    val totalMinutes = totalSeconds / 60L
    fun twoDigits(value: Long): String = value.toString().padStart(2, '0')
    return if (totalMinutes >= 60L) {
        val hours = totalMinutes / 60L
        val minutes = totalMinutes % 60L
        hours.toString() + ":" + twoDigits(minutes) + ":" + twoDigits(seconds)
    } else {
        twoDigits(totalMinutes) + ":" + twoDigits(seconds)
    }
}

internal fun formatExportHistorySize(sizeBytes: Long): String {
    val bytes = sizeBytes.coerceAtLeast(0L)
    if (bytes < 1_024L) return bytes.toString() + " B"
    val kibibytes = bytes.toDouble() / 1_024.0
    return if (kibibytes < 1_024.0) {
        String.format(Locale.US, "%.1f KiB", kibibytes)
    } else {
        String.format(Locale.US, "%.1f MiB", kibibytes / 1_024.0)
    }
}

internal fun formatExportHistoryResolution(widthPx: Int, heightPx: Int): String =
    if (widthPx > 0 && heightPx > 0) widthPx.toString() + " × " + heightPx.toString()
    else "Dimensions unavailable"

/**
 * Formats MediaStore's DATE_ADDED value in the device's local time zone.
 * Missing or out-of-range timestamps stay absent instead of inventing a date.
 */
internal fun formatExportHistoryDate(
    dateAddedSeconds: Long,
    zoneId: ZoneId = ZoneId.systemDefault(),
    locale: Locale = Locale.getDefault(),
): String? {
    if (dateAddedSeconds <= 0L) return null
    return runCatching {
        DateTimeFormatter.ofPattern("d MMM yyyy, HH:mm", locale)
            .withZone(zoneId)
            .format(Instant.ofEpochSecond(dateAddedSeconds))
    }.getOrNull()
}

/**
 * Queries only MP4s in the app's Movies/VyroCut folder. On minSdk 29+ the app
 * can read media it owns without requesting broad storage permissions.
 */
internal fun queryRecentVyroCutExports(
    context: Context,
    limit: Int = DEFAULT_EXPORT_HISTORY_LIMIT,
): ExportHistoryPage {
    if (limit <= 0) return ExportHistoryPage(emptyList(), hasMore = false)
    val projection = arrayOf(
        MediaStore.Video.Media._ID,
        MediaStore.Video.Media.DISPLAY_NAME,
        MediaStore.Video.Media.DATE_ADDED,
        MediaStore.Video.Media.SIZE,
        MediaStore.Video.Media.DURATION,
        MediaStore.Video.Media.WIDTH,
        MediaStore.Video.Media.HEIGHT,
    )
    val selection =
        MediaStore.MediaColumns.RELATIVE_PATH + " LIKE ? AND " + MediaStore.MediaColumns.MIME_TYPE + " = ? AND " + MediaStore.MediaColumns.IS_PENDING + " = 0"
    val selectionArgs = arrayOf(
        VYROCUT_EXPORT_RELATIVE_PATH_LIKE,
        VYROCUT_EXPORT_MIME_TYPE,
    )
    val sortOrder = MediaStore.Video.Media.DATE_ADDED + " DESC"
    val items = mutableListOf<ExportHistoryItem>()
    context.contentResolver.query(
        MediaStore.Video.Media.EXTERNAL_CONTENT_URI,
        projection,
        selection,
        selectionArgs,
        sortOrder,
    )?.use { cursor ->
        val idIndex = cursor.getColumnIndex(MediaStore.Video.Media._ID)
        val nameIndex = cursor.getColumnIndex(MediaStore.Video.Media.DISPLAY_NAME)
        val dateIndex = cursor.getColumnIndex(MediaStore.Video.Media.DATE_ADDED)
        val sizeIndex = cursor.getColumnIndex(MediaStore.Video.Media.SIZE)
        val durationIndex = cursor.getColumnIndex(MediaStore.Video.Media.DURATION)
        val widthIndex = cursor.getColumnIndex(MediaStore.Video.Media.WIDTH)
        val heightIndex = cursor.getColumnIndex(MediaStore.Video.Media.HEIGHT)
        if (idIndex >= 0 && nameIndex >= 0) {
            while (cursor.moveToNext()) {
                val id = cursor.getLong(idIndex)
                val displayName = cursor.getString(nameIndex) ?: continue
                if (id < 0L || normalizePublishedExportFileName(displayName) == null) continue
                items += ExportHistoryItem(
                    contentUri = ContentUris.withAppendedId(
                        MediaStore.Video.Media.EXTERNAL_CONTENT_URI,
                        id,
                    ).toString(),
                    displayName = displayName,
                    dateAddedSeconds = cursor.longOrZero(dateIndex),
                    sizeBytes = cursor.longOrZero(sizeIndex),
                    durationMs = cursor.longOrZero(durationIndex),
                    widthPx = cursor.intOrZero(widthIndex),
                    heightPx = cursor.intOrZero(heightIndex),
                )
            }
        }
    }
    return recentExportHistoryPage(items, limit)
}

internal sealed class ExportHistoryDeleteResult {
    object Deleted : ExportHistoryDeleteResult()
    object Missing : ExportHistoryDeleteResult()
    object InvalidItem : ExportHistoryDeleteResult()
    object PermissionDenied : ExportHistoryDeleteResult()
    object Failed : ExportHistoryDeleteResult()
    data class RequiresUserConfirmation(val intentSender: IntentSender) : ExportHistoryDeleteResult()
}

/**
 * Deletes only a still-published MP4 inside Movies/VyroCut.
 * Android 11+ receives the system delete-confirmation request; Android 10
 * deletes app-owned media directly and surfaces RecoverableSecurityException
 * consent for media the app does not own.
 */
internal fun deleteVyroCutExport(
    context: Context,
    export: ExportHistoryItem,
): ExportHistoryDeleteResult {
    if (!isSafeVyroCutExportForDeletion(export)) {
        return ExportHistoryDeleteResult.InvalidItem
    }

    val uri = Uri.parse(export.contentUri)
    val selection =
        MediaStore.MediaColumns.RELATIVE_PATH + " LIKE ? AND " +
            MediaStore.MediaColumns.MIME_TYPE + " = ? AND " +
            MediaStore.MediaColumns.IS_PENDING + " = 0 AND " +
            MediaStore.MediaColumns.DISPLAY_NAME + " = ?"
    val selectionArgs = arrayOf(
        VYROCUT_EXPORT_RELATIVE_PATH_LIKE,
        VYROCUT_EXPORT_MIME_TYPE,
        export.displayName,
    )
    val projection = arrayOf(
        MediaStore.MediaColumns.RELATIVE_PATH,
        MediaStore.MediaColumns.MIME_TYPE,
        MediaStore.MediaColumns.DISPLAY_NAME,
    )

    val rowMatches = try {
        context.contentResolver.query(uri, projection, selection, selectionArgs, null)?.use { cursor ->
            val pathIndex = cursor.getColumnIndex(MediaStore.MediaColumns.RELATIVE_PATH)
            val mimeIndex = cursor.getColumnIndex(MediaStore.MediaColumns.MIME_TYPE)
            val nameIndex = cursor.getColumnIndex(MediaStore.MediaColumns.DISPLAY_NAME)
            cursor.moveToFirst() &&
                pathIndex >= 0 && mimeIndex >= 0 && nameIndex >= 0 &&
                isVyroCutExportRelativePath(cursor.getString(pathIndex)) &&
                cursor.getString(mimeIndex) == VYROCUT_EXPORT_MIME_TYPE &&
                cursor.getString(nameIndex) == export.displayName
        } ?: false
    } catch (_: SecurityException) {
        return ExportHistoryDeleteResult.PermissionDenied
    } catch (_: Exception) {
        return ExportHistoryDeleteResult.Failed
    }

    if (!rowMatches) return ExportHistoryDeleteResult.Missing

    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
        try {
            val request = MediaStore.createDeleteRequest(context.contentResolver, listOf(uri))
            ExportHistoryDeleteResult.RequiresUserConfirmation(request.intentSender)
        } catch (_: SecurityException) {
            ExportHistoryDeleteResult.PermissionDenied
        } catch (_: Exception) {
            ExportHistoryDeleteResult.Failed
        }
    } else {
        try {
            val deleted = context.contentResolver.delete(uri, selection, selectionArgs)
            if (deleted > 0) ExportHistoryDeleteResult.Deleted else ExportHistoryDeleteResult.Missing
        } catch (recoverable: RecoverableSecurityException) {
            ExportHistoryDeleteResult.RequiresUserConfirmation(
                recoverable.userAction.actionIntent.intentSender,
            )
        } catch (_: SecurityException) {
            ExportHistoryDeleteResult.PermissionDenied
        } catch (_: Exception) {
            ExportHistoryDeleteResult.Failed
        }
    }
}

private fun Cursor.longOrZero(index: Int): Long =
    if (index >= 0 && !isNull(index)) getLong(index) else 0L

private fun Cursor.intOrZero(index: Int): Int =
    if (index >= 0 && !isNull(index)) getInt(index) else 0
