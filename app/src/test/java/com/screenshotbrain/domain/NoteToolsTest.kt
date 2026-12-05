package com.screenshotbrain.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class NoteToolsTest {

    @Test
    fun bulletsAndNumbersBecomeChecklistItems() {
        val items = NoteTools.parseChecklist("- Milk\n* Eggs\n1. Bread\n2) Butter")
        assertEquals(listOf("Milk", "Eggs", "Bread", "Butter"), items.map { it.text })
        assertTrue(items.none { it.checked })
    }

    @Test
    fun ticksAreKept() {
        val items = NoteTools.parseChecklist("☑ Done thing\n☐ Open thing")
        assertEquals(listOf(ChecklistItem("Done thing", true), ChecklistItem("Open thing", false)), items)
    }

    @Test
    fun savingAndReadingBackGivesTheSameChecklist() {
        val items = listOf(ChecklistItem("A", true), ChecklistItem("B", false))
        val saved = NoteTools.formatChecklist(items)
        assertEquals("☑ A\n☐ B", saved)
        assertEquals(items, NoteTools.parseChecklist(saved))
    }

    @Test
    fun onlyTickBoxLinesCountAsAChecklist() {
        assertTrue(NoteTools.isChecklist("☐ one\n☑ two"))
        assertFalse(NoteTools.isChecklist("☐ one\nplain line"))
        assertFalse(NoteTools.isChecklist(""))
    }

    @Test
    fun shortTextIsNotShortened() {
        assertNull(NoteTools.summarize("Short text."))
        val three = "First sentence is here. Second sentence is here. Third sentence is here."
        assertNull(NoteTools.summarize(three))
    }

    @Test
    fun aSummaryUsesOriginalSentencesInOriginalOrder() {
        val text = "Python is great for data work. Python tools help with data analysis. " +
            "The weather was fine yesterday. Lunch was served at noon today. " +
            "Python libraries make data analysis easy. People walked in the park slowly."
        val lines = NoteTools.summarize(text)!!.lines()
        assertEquals(3, lines.size)
        assertTrue(lines.all { it.startsWith("• ") })
        val positions = lines.map { text.indexOf(it.removePrefix("• ")) }
        assertTrue(positions.all { it >= 0 })
        assertEquals(positions.sorted(), positions)
    }
}
