package io.droidnest.recompositionlens.test

import io.droidnest.recompositionlens.LensStats
import org.junit.Assert.assertEquals
import org.junit.Test

class BudgetMessageTest {

    @Test
    fun `message states budget and actual count`() {
        val message = RecompositionLensRule.budgetMessage("AccountHeader", atMost = 0, actual = 3, stats = null)

        assertEquals("Recomposition budget exceeded for \"AccountHeader\": expected at most 0, was 3.", message)
    }

    @Test
    fun `message lists keys by descending count`() {
        val stats = LensStats(
            tag = "Row",
            count = 5,
            byKey = mapOf(
                "1" to LensStats(tag = "Row", key = "1", count = 1),
                "2" to LensStats(tag = "Row", key = "2", count = 4),
                "3" to LensStats(tag = "Row", key = "3", count = 0),
            ),
        )

        val message = RecompositionLensRule.budgetMessage("Row", atMost = 2, actual = 5, stats = stats)

        assertEquals(
            "Recomposition budget exceeded for \"Row\": expected at most 2, was 5.\nBy key:\n  2: 4\n  1: 1",
            message,
        )
    }
}
