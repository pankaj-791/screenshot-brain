package com.screenshotbrain.domain

import com.screenshotbrain.database.ScreenshotEntity
import java.time.LocalDate
import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SearchEngineTest {

    private fun shot(
        id: Long,
        title: String? = null,
        text: String? = null,
        category: String? = null,
        price: String? = null,
        takenAt: Long? = null
    ) = ScreenshotEntity(
        id = id,
        uri = "content://x/$id",
        fileName = "s$id.png",
        importedAt = 0L,
        takenAt = takenAt,
        ocrText = text,
        title = title,
        category = category,
        price = price,
        ocrStatus = 1
    )

    private fun noon(date: LocalDate): Long =
        date.atTime(12, 0).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()

    private fun words(vararg terms: String) = ParsedQuery(terms.toList(), null, null, null)

    private fun ids(results: List<SearchResult>) = results.map { it.screenshot.id }

    @Test
    fun aTitleMatchRanksAboveATextMatch() {
        val byTitle = shot(1, title = "Running shoes")
        val byText = shot(2, title = "Misc", text = "great shoes sale")
        val results = SearchEngine.search(listOf(byText, byTitle), words("shoe"))
        assertEquals(listOf(1L, 2L), ids(results))
        assertTrue(results[0].reasons.contains("Title contains \"shoe\""))
        assertTrue(results[1].reasons.contains("Text says: \"great shoes sale\""))
    }

    @Test
    fun nothingMatchingGivesNoResults() {
        val results = SearchEngine.search(listOf(shot(1, title = "Shoes")), words("zebra"))
        assertTrue(results.isEmpty())
    }

    @Test
    fun anEmptyQueryGivesNoResults() {
        val empty = ParsedQuery(emptyList(), null, null, null)
        assertTrue(SearchEngine.search(listOf(shot(1, title = "Shoes")), empty).isEmpty())
    }

    @Test
    fun shortWordsOnlyMatchWholeWords() {
        val inEmail = shot(1, text = "send email today")
        val whole = shot(2, text = "AI tools for work")
        assertEquals(listOf(2L), ids(SearchEngine.search(listOf(inEmail, whole), words("ai"))))
    }

    @Test
    fun theDateRangeIsRespected() {
        val range = DateRange(LocalDate.of(2026, 11, 1), LocalDate.of(2026, 11, 30), "November 2026")
        val query = ParsedQuery(listOf("sale"), range, null, null)
        val inRange = shot(1, text = "big sale", takenAt = noon(LocalDate.of(2026, 11, 15)))
        val outOfRange = shot(2, text = "big sale", takenAt = noon(LocalDate.of(2026, 10, 15)))
        val results = SearchEngine.search(listOf(inRange, outOfRange), query)
        assertEquals(listOf(1L), ids(results))
        assertTrue(results[0].reasons.contains("Date matches November 2026"))
    }

    @Test
    fun aMaximumPriceKeepsOnlyCheaperRupeePrices() {
        val query = ParsedQuery(listOf("shoe"), null, 1000.0, null)
        val cheap = shot(1, text = "shoe", price = "₹799")
        val pricey = shot(2, text = "shoe", price = "₹2,159")
        val dollars = shot(3, text = "shoe", price = "$20")
        val none = shot(4, text = "shoe")
        val results = SearchEngine.search(listOf(cheap, pricey, dollars, none), query)
        assertEquals(listOf(1L), ids(results))
        assertTrue(results[0].reasons.contains("Price ₹799 is under ₹1,000"))
    }

    @Test
    fun aMinimumPriceKeepsOnlyDearerRupeePrices() {
        val query = ParsedQuery(listOf("shoe"), null, null, 2000.0)
        val cheap = shot(1, text = "shoe", price = "₹799")
        val pricey = shot(2, text = "shoe", price = "₹2,159")
        val results = SearchEngine.search(listOf(cheap, pricey), query)
        assertEquals(listOf(2L), ids(results))
        assertTrue(results[0].reasons.contains("Price ₹2,159 is over ₹2,000"))
    }

    @Test
    fun aPriceOnlyQuestionStillWorks() {
        val query = ParsedQuery(emptyList(), null, 1000.0, null)
        val cheap = shot(1, price = "₹799")
        val pricey = shot(2, price = "₹2,159")
        assertEquals(listOf(1L), ids(SearchEngine.search(listOf(cheap, pricey), query)))
    }

    @Test
    fun theWordProductPointsToShoppingScreenshots() {
        val shopping = shot(1, category = "Shopping")
        val results = SearchEngine.search(listOf(shopping), words("product"))
        assertEquals(listOf(1L), ids(results))
        assertTrue(results[0].reasons.contains("Category Shopping fits \"product\""))
    }
}
