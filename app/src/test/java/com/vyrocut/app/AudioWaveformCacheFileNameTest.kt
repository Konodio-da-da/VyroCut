package com.vyrocut.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class AudioWaveformCacheFileNameTest {
    @Test
    fun cacheFileNameChangesWhenProviderRevisionChanges() {
        val uri = "content://media/audio"
        val original = audioWaveformCacheFileName(
            uri = uri,
            sourceStartMs = 250L,
            sourceEndMs = 5_250L,
            bucketCount = 96,
            sourceRevision = "size=1024;modified=1000",
        )
        val replaced = audioWaveformCacheFileName(
            uri = uri,
            sourceStartMs = 250L,
            sourceEndMs = 5_250L,
            bucketCount = 96,
            sourceRevision = "size=2048;modified=2000",
        )

        assertNotEquals(original, replaced)
        assertEquals(true, original.endsWith(".bin"))
        assertEquals(true, replaced.endsWith(".bin"))
    }

    @Test
    fun unavailableAndBlankProviderRevisionUseStableFallback() {
        val uri = "content://media/audio"
        val withoutRevision = audioWaveformCacheFileName(
            uri = uri,
            sourceStartMs = 250L,
            sourceEndMs = 5_250L,
            bucketCount = 96,
        )
        val blankRevision = audioWaveformCacheFileName(
            uri = uri,
            sourceStartMs = 250L,
            sourceEndMs = 5_250L,
            bucketCount = 96,
            sourceRevision = "   ",
        )

        assertEquals(withoutRevision, blankRevision)
    }

    @Test
    fun cacheFileNameStillSeparatesBucketResolutionsForSameSourceRevision() {
        val uri = "content://media/audio"
        val revision = "size=1024;modified=1000"
        val compact = audioWaveformCacheFileName(
            uri = uri,
            sourceStartMs = 250L,
            sourceEndMs = 5_250L,
            bucketCount = 48,
            sourceRevision = revision,
        )
        val detailed = audioWaveformCacheFileName(
            uri = uri,
            sourceStartMs = 250L,
            sourceEndMs = 5_250L,
            bucketCount = 96,
            sourceRevision = revision,
        )

        assertNotEquals(compact, detailed)
    }
}
