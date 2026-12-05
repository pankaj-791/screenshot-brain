package com.screenshotbrain.domain

import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DateSuggesterTest {

    // A Tuesday.
    private val today = LocalDate.of(2026, 11, 24)

    @Test
    fun readsADayMonthYearDate() {
        val found = DateSuggester.suggest("Sale ends 25 November 2026", today)
        assertEquals(1, found.size)
        assertEquals(LocalDate.of(2026, 11, 25), found[0].date)
    }

    @Test
    fun datesInThePastAreNeverSuggested() {
        assertTrue(DateSuggester.suggest("Sale ended 20 November 2026", today).isEmpty())
    }

    @Test
    fun numericDatesAreReadDayFirst() {
        val found = DateSuggester.suggest("valid till 05/11/2026", LocalDate.of(2026, 11, 1))
        assertEquals(1, found.size)
        assertEquals(LocalDate.of(2026, 11, 5), found[0].date)
    }

    @Test
    fun aWeekdayMeansTheNextOneAfterTheScreenshotDate() {
        val found = DateSuggester.suggest("sell ends Monday", today, reference = today)
        assertEquals(1, found.size)
        assertEquals(LocalDate.of(2026, 11, 30), found[0].date)
    }

    @Test
    fun anOldScreenshotsWeekdayInThePastIsNotSuggested() {
        val twoWeeksAgo = LocalDate.of(2026, 11, 10)
        assertTrue(DateSuggester.suggest("ends Monday", today, reference = twoWeeksAgo).isEmpty())
    }

    @Test
    fun atMostThreeSuggestionsSoonestFirst() {
        val text = "1 Dec 2026, 2 Dec 2026, 3 Dec 2026, 4 Dec 2026"
        val found = DateSuggester.suggest(text, today)
        assertEquals(3, found.size)
        assertEquals(LocalDate.of(2026, 12, 1), found[0].date)
    }

    @Test
    fun noTextMeansNoSuggestions() {
        assertTrue(DateSuggester.suggest(null, today).isEmpty())
        assertTrue(DateSuggester.suggest("   ", today).isEmpty())
    }
}
