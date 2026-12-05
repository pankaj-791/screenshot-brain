package com.screenshotbrain.domain

import com.screenshotbrain.database.CleanupCandidate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

private const val DAY = 86_400_000L
private const val NOW = 1_000L * DAY

class CleanupFinderTest {

    private fun cand(
        id: Long,
        daysAgo: Int = 1,
        fav: Boolean = false,
        note: String? = null,
        text: String? = null,
        hash: String? = "h$id",
        visual: Long? = null,
        sharp: Double? = 100.0,
        status: Int = 1,
        collections: Int = 0,
        reminders: Int = 0
    ) = CleanupCandidate(
        id = id,
        uri = "content://x/$id",
        title = null,
        fileName = "s$id.png",
        importedAt = NOW - daysAgo * DAY,
        takenAt = null,
        isFavourite = fav,
        note = note,
        ocrText = text,
        contentHash = hash,
        visualHash = visual,
        sharpness = sharp,
        cleanupStatus = status,
        collectionCount = collections,
        reminderCount = reminders
    )

    private fun find(vararg items: CleanupCandidate) = CleanupFinder.find(items.toList(), NOW)

    private fun ids(list: List<CleanupCandidate>) = list.map { it.id }

    @Test
    fun identicalFilesAreGroupedWithTheMostOrganizedCopyFirst() {
        val result = find(
            cand(1, daysAgo = 5, hash = "same"),
            cand(2, daysAgo = 3, hash = "same", fav = true),
            cand(3)
        )
        assertEquals(1, result.duplicateGroups.size)
        assertEquals(listOf(2L, 1L), ids(result.duplicateGroups[0]))
    }

    @Test
    fun differentFilesAreNotDuplicates() {
        assertTrue(find(cand(1), cand(2)).duplicateGroups.isEmpty())
    }

    @Test
    fun lookAlikesWithTheSameWordsAreSimilar() {
        val text = "payment successful paid today"
        val result = find(cand(1, text = text, visual = 0L), cand(2, text = text, visual = 3L))
        assertEquals(1, result.similarGroups.size)
        assertEquals(setOf(1L, 2L), ids(result.similarGroups[0]).toSet())
    }

    @Test
    fun lookAlikesWithDifferentWordsAreNotSimilar() {
        val result = find(
            cand(1, text = "payment successful", visual = 0L),
            cand(2, text = "flight booking confirmed", visual = 0L)
        )
        assertTrue(result.similarGroups.isEmpty())
    }

    @Test
    fun twoImagesWithNoTextNeedAVeryCloseLook() {
        val close = find(cand(1, visual = 0L), cand(2, visual = 1L))
        assertEquals(1, close.similarGroups.size)
        val far = find(cand(1, visual = 0L), cand(2, visual = 31L))
        assertTrue(far.similarGroups.isEmpty())
    }

    @Test
    fun blurryOnesAreListedSharpestLastAndOrganizedOnesAreSkipped() {
        val result = find(
            cand(1, sharp = 8.0),
            cand(2, sharp = 2.0),
            cand(3, sharp = 5.0, fav = true),
            cand(4, sharp = 50.0)
        )
        assertEquals(listOf(2L, 1L), ids(result.blurry))
    }

    @Test
    fun oldAndUnusedSkipAnythingOrganized() {
        val result = find(
            cand(1, daysAgo = 200),
            cand(2, daysAgo = 200, collections = 1),
            cand(3, daysAgo = 100),
            cand(4, daysAgo = 10)
        )
        assertEquals(listOf(1L), ids(result.old))
        assertEquals(listOf(3L), ids(result.unused))
    }

    @Test
    fun unavailableImagesAreListedSeparately() {
        val result = find(cand(1, daysAgo = 200, hash = null, sharp = null, status = 2))
        assertEquals(listOf(1L), ids(result.unavailable))
        assertTrue(result.old.isEmpty())
        assertTrue(result.blurry.isEmpty())
    }

    @Test
    fun aFreshTidyLibraryHasNothingToClean() {
        assertTrue(find(cand(1)).isEmpty)
    }
}
