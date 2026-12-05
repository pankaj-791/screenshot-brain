package com.screenshotbrain.domain

import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class QueryParserTest {

    // A Friday, so "last week" is Monday 16 Nov to Sunday 22 Nov.
    private val today = LocalDate.of(2026, 11, 27)

    @Test
    fun priceBelowIsReadAndRemovedFromTheWords() {
        val q = QueryParser.parse("find products below ₹1,000", today)
        assertEquals(1000.0, q.maxPrice!!, 0.001)
        assertNull(q.minPrice)
        assertEquals(listOf("product"), q.terms)
    }

    @Test
    fun priceAboveIsRead() {
        val q = QueryParser.parse("shoes above 2000", today)
        assertEquals(2000.0, q.minPrice!!, 0.001)
        assertEquals(listOf("shoe"), q.terms)
    }

    @Test
    fun yesterdayBecomesOneDay() {
        val q = QueryParser.parse("payment from yesterday", today)
        val range = q.dateRange!!
        assertEquals(LocalDate.of(2026, 11, 26), range.start)
        assertEquals(LocalDate.of(2026, 11, 26), range.end)
        assertEquals(listOf("payment"), q.terms)
    }

    @Test
    fun lastWeekIsMondayToSunday() {
        val q = QueryParser.parse("screenshots from last week", today)
        val range = q.dateRange!!
        assertEquals(LocalDate.of(2026, 11, 16), range.start)
        assertEquals(LocalDate.of(2026, 11, 22), range.end)
        assertTrue(q.terms.isEmpty())
    }

    @Test
    fun monthNameMeansThatWholeMonth() {
        val q = QueryParser.parse("screenshots from october", today)
        val range = q.dateRange!!
        assertEquals(LocalDate.of(2026, 10, 1), range.start)
        assertEquals(LocalDate.of(2026, 10, 31), range.end)
    }

    @Test
    fun aMonthStillInTheFutureMeansLastYear() {
        val q = QueryParser.parse("screenshots from december", today)
        val range = q.dateRange!!
        assertEquals(LocalDate.of(2025, 12, 1), range.start)
        assertEquals(LocalDate.of(2025, 12, 31), range.end)
    }

    @Test
    fun aQuestionWithNothingUsefulIsEmpty() {
        assertTrue(QueryParser.parse("find my screenshots", today).isEmpty)
    }

    @Test
    fun wordsKeepTheirMeaning() {
        assertEquals(listOf("python"), QueryParser.parse("Show screenshots containing Python", today).terms)
    }

    @Test
    fun describeExplainsWhatWasUnderstood() {
        val q = QueryParser.parse("shoes below 1000", today)
        assertEquals("words: shoe · price under ₹1,000", q.describe())
    }
}
