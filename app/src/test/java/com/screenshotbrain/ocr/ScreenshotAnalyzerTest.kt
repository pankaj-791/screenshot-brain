package com.screenshotbrain.ocr

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ScreenshotAnalyzerTest {

    @Test
    fun emptyTextGivesOtherAndNothingInvented() {
        val result = ScreenshotAnalyzer.analyze("   ")
        assertEquals("Other", result.category)
        assertNull(result.title)
        assertNull(result.keywords)
        assertNull(result.price)
    }

    @Test
    fun aPaymentScreenshotIsRecognized() {
        val text = "Payment successful\nPaid ₹500 via UPI\nTransaction ID 12345"
        val result = ScreenshotAnalyzer.analyze(text)
        assertEquals("Payments", result.category)
        assertEquals("₹500", result.price)
        assertEquals("Payment successful", result.title)
        assertTrue(result.keywords!!.contains("payment"))
    }

    @Test
    fun aShoppingScreenshotIsRecognized() {
        val result = ScreenshotAnalyzer.analyze("Big sale! Discount 50% on shoes. Add to bag")
        assertEquals("Shopping", result.category)
        assertNull(result.price)
    }

    @Test
    fun textWithNoCluesIsOther() {
        val result = ScreenshotAnalyzer.analyze("Hello world today")
        assertEquals("Other", result.category)
        assertEquals("Hello world today", result.title)
    }

    @Test
    fun aDiscountAmountIsNotTheSellingPrice() {
        val text = "Casual Loafers\n₹240 off applied for you\n₹2,159"
        assertEquals("₹2,159", ScreenshotAnalyzer.extractPrice(text))
    }

    @Test
    fun noCurrencySymbolMeansNoPrice() {
        assertNull(ScreenshotAnalyzer.extractPrice("No numbers here, only 4,999 without a symbol"))
    }

    @Test
    fun aVeryLongFirstLineIsShortenedForTheTitle() {
        val line = "A very long first line that goes on and on forever and ever and ever"
        val title = ScreenshotAnalyzer.analyze(line).title!!
        assertTrue(title.endsWith("…"))
        assertTrue(title.length <= 41)
    }
}
