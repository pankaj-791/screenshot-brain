package com.screenshotbrain.domain

import com.screenshotbrain.database.ScreenshotEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ComparisonBuilderTest {

    private fun shot(
        id: Long,
        price: String? = null,
        text: String? = null,
        status: Int = 1
    ) = ScreenshotEntity(
        id = id,
        uri = "content://x/$id",
        fileName = "s$id.png",
        importedAt = 0L,
        takenAt = null,
        ocrText = text,
        price = price,
        ocrStatus = status
    )

    @Test
    fun theLowestRupeePriceIsMarkedCheapest() {
        val result = ComparisonBuilder.build(
            listOf(shot(1, "₹2,159", "Loafers ₹2,159"), shot(2, "₹799"))
        )
        assertEquals(2L, result.cheapestId)
        assertNull(result.note)
        assertTrue(result.rows[0].warnings.isEmpty())
    }

    @Test
    fun aMissingPriceIsFlaggedAndNothingIsRankedWithOnlyOnePrice() {
        val result = ComparisonBuilder.build(listOf(shot(1, "₹500"), shot(2)))
        assertNull(result.cheapestId)
        assertEquals("Fewer than two prices were found, so nothing can be ranked.", result.note)
        assertTrue(result.rows[1].warnings.contains("No price found. Edit the screenshot to add one."))
    }

    @Test
    fun aTieForLowestMeansNoCheapest() {
        val result = ComparisonBuilder.build(listOf(shot(1, "₹500"), shot(2, "₹500")))
        assertNull(result.cheapestId)
        assertEquals("The lowest price is a tie, so no single cheapest is shown.", result.note)
    }

    @Test
    fun dollarPricesAreShownButNeverRanked() {
        val result = ComparisonBuilder.build(listOf(shot(1, "₹500"), shot(2, "$20")))
        assertNull(result.cheapestId)
        assertEquals("Some prices are not in rupees, so they are not ranked.", result.note)
        assertEquals("$20", result.rows[1].price)
        assertNull(result.rows[1].priceValue)
    }

    @Test
    fun otherAmountsAndTheDiscountAreListedWithAWarning() {
        val text = "4,999 ₹240 off ₹2,159 57%"
        val row = ComparisonBuilder.build(listOf(shot(1, "₹2,159", text), shot(2, "₹799"))).rows[0]
        assertEquals(listOf("₹240"), row.otherAmounts)
        assertEquals("57%", row.percentShown)
        assertTrue(
            row.warnings.contains("Other amounts appear in the text. Check which one is the real price.")
        )
    }

    @Test
    fun textStillBeingReadIsFlagged() {
        val row = ComparisonBuilder.build(listOf(shot(1, "₹100", status = 0), shot(2, "₹200"))).rows[0]
        assertTrue(row.warnings.contains("Text is still being read."))
    }
}
