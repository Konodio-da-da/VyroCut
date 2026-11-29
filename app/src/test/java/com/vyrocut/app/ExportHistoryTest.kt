package com.vyrocut.app

import java.time.Instant
import java.time.ZoneOffset
import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExportHistoryTest {
    private fun item(
        name: String,
        dateAddedSeconds: Long,
        uri: String = "content://media/external/video/media/$dateAddedSeconds",
        sizeBytes: Long = 1_048_576L,
        durationMs: Long = 10_000L,
        widthPx: Int = 1920,
        heightPx: Int = 1080,
    ) = ExportHistoryItem(
        contentUri = uri,
        displayName = name,
        dateAddedSeconds = dateAddedSeconds,
        sizeBytes = sizeBytes,
        durationMs = durationMs,
        widthPx = widthPx,
        heightPx = heightPx,
    )

    @Test
    fun historyIsNewestFirstWithDeterministicNameOrderingForTies() {
        val result = recentExportHistory(
            listOf(
                item("older.mp4", 10),
                item("zulu.mp4", 20),
                item("alpha.mp4", 20),
                item("newest.mp4", 30),
            ),
        )
        assertEquals(
            listOf("newest.mp4", "alpha.mp4", "zulu.mp4", "older.mp4"),
            result.map { it.displayName },
        )
    }

    @Test
    fun historyRejectsNonContentUrisAndUnsafeOrNonMp4Names() {
        val result = recentExportHistory(
            listOf(
                item("valid.mp4", 5),
                item("escape.mp4", 4, uri = "file:///Movies/VyroCut/escape.mp4"),
                item("wrong-collection.mp4", 3, uri = "content://media/external/images/media/3"),
                item("wrong-authority.mp4", 2, uri = "content://other/external/video/media/2"),
                item("../outside.mp4", 3),
                item("not-video.mov", 2),
            ),
        )
        assertEquals(listOf("valid.mp4"), result.map { it.displayName })
    }

    @Test
    fun historyLimitIsAppliedAfterFilteringAndNeverReturnsNegativeCounts() {
        val items = listOf(
            item("../invalid.mp4", 40),
            item("first.mp4", 30),
            item("second.mp4", 20),
            item("third.mp4", 10),
        )
        assertEquals(
            listOf("first.mp4", "second.mp4"),
            recentExportHistory(items, limit = 2).map { it.displayName },
        )
        assertTrue(recentExportHistory(items, limit = 0).isEmpty())
        assertTrue(recentExportHistory(items, limit = -1).isEmpty())
    }

    @Test
    fun durationFormattingHandlesMinutesHoursAndNegativeValues() {
        assertEquals("00:00", formatExportHistoryDuration(-1L))
        assertEquals("00:01", formatExportHistoryDuration(1_000L))
        assertEquals("01:01", formatExportHistoryDuration(61_000L))
        assertEquals("1:02:03", formatExportHistoryDuration(3_723_000L))
    }

    @Test
    fun fileSizeFormattingUsesBinaryUnitsAndClampsNegativeValues() {
        assertEquals("0 B", formatExportHistorySize(-1L))
        assertEquals("512 B", formatExportHistorySize(512L))
        assertEquals("1.0 KiB", formatExportHistorySize(1_024L))
        assertEquals("1.5 MiB", formatExportHistorySize(1_572_864L))
    }

    @Test
    fun resolutionFormattingDoesNotInventMissingDimensions() {
        assertEquals("1920 × 1080", formatExportHistoryResolution(1920, 1080))
        assertEquals("Dimensions unavailable", formatExportHistoryResolution(0, 1080))
        assertEquals("Dimensions unavailable", formatExportHistoryResolution(1920, -1))
    }

    @Test
    fun historyPageReportsMoreOnlyForAdditionalValidExports() {
        val allItems = listOf(
            item("newest.mp4", 30),
            item("../unsafe.mp4", 25),
            item("middle.mp4", 20),
            item("oldest.mp4", 10),
        )
        val page = recentExportHistoryPage(allItems, limit = 2)
        assertEquals(listOf("newest.mp4", "middle.mp4"), page.items.map { it.displayName })
        assertTrue(page.hasMore)

        val completePage = recentExportHistoryPage(allItems, limit = 3)
        assertEquals(
            listOf("newest.mp4", "middle.mp4", "oldest.mp4"),
            completePage.items.map { it.displayName },
        )
        assertTrue(!completePage.hasMore)
        assertTrue(recentExportHistoryPage(emptyList(), limit = 2).items.isEmpty())
        assertTrue(!recentExportHistoryPage(emptyList(), limit = 2).hasMore)
        assertTrue(!recentExportHistoryPage(listOf(item("only.mp4", 1)), limit = 1).hasMore)
        assertTrue(!recentExportHistoryPage(listOf(item("only.mp4", 1)), limit = 0).hasMore)
    }

    @Test
    fun nextHistoryLimitAdvancesByFiveAndSaturatesSafely() {
        assertEquals(10, nextExportHistoryLimit(5))
        assertEquals(15, nextExportHistoryLimit(10))
        assertEquals(10, nextExportHistoryLimit(-1))
        assertEquals(Int.MAX_VALUE, nextExportHistoryLimit(Int.MAX_VALUE - 1))
        assertEquals(Int.MAX_VALUE, nextExportHistoryLimit(Int.MAX_VALUE))
    }
    @Test
    fun deletionRequiresAValidMediaStoreVideoUriAndSafeMp4Name() {
        assertTrue(isSafeVyroCutExportForDeletion(item("valid.mp4", 1)))
        assertTrue(!isSafeVyroCutExportForDeletion(
            item("file.mp4", 1, uri = "file:///Movies/VyroCut/file.mp4"),
        ))
        assertTrue(!isSafeVyroCutExportForDeletion(
            item("image.mp4", 1, uri = "content://media/external/images/media/1"),
        ))
        assertTrue(!isSafeVyroCutExportForDeletion(
            item("other.mp4", 1, uri = "content://other/external/video/media/1"),
        ))
        assertTrue(!isSafeVyroCutExportForDeletion(
            item("zero.mp4", 1, uri = "content://media/external/video/media/0"),
        ))
        assertTrue(!isSafeVyroCutExportForDeletion(item("../outside.mp4", 1)))
        assertTrue(!isSafeVyroCutExportForDeletion(
            item("query.mp4", 1, uri = "content://media/external/video/media/1?query=1"),
        ))
    }

    @Test
    fun deletionPathMustRemainInsideVyroCutMoviesFolder() {
        assertTrue(isVyroCutExportRelativePath("Movies/VyroCut/export.mp4"))
        assertTrue(isVyroCutExportRelativePath("Movies/VyroCut/archive/export.mp4"))
        assertTrue(!isVyroCutExportRelativePath("Movies/Other/export.mp4"))
        assertTrue(!isVyroCutExportRelativePath("Movies/VyroCut"))
        assertTrue(!isVyroCutExportRelativePath("../Movies/VyroCut/export.mp4"))
    }

    @Test
    fun savedDateUsesRequestedTimeZoneAndRejectsMissingOrOutOfRangeTimestamps() {
        val savedAt = Instant.parse("2026-11-29T21:23:00Z").epochSecond
        assertEquals(
            "29 Nov 2026, 21:23",
            formatExportHistoryDate(savedAt, ZoneOffset.UTC, Locale.US),
        )
        assertEquals(
            "29 Nov 2026, 22:23",
            formatExportHistoryDate(savedAt, ZoneOffset.ofHours(1), Locale.US),
        )
        assertEquals(null, formatExportHistoryDate(0L, ZoneOffset.UTC, Locale.US))
        assertEquals(null, formatExportHistoryDate(-1L, ZoneOffset.UTC, Locale.US))
        assertEquals(null, formatExportHistoryDate(Long.MAX_VALUE, ZoneOffset.UTC, Locale.US))
    }

}
