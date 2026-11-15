package io.droidnest.recompositionlens.internal

import io.droidnest.recompositionlens.HeatThresholds
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class HeatColorTest {

    private val thresholds = HeatThresholds(warmPerSecond = 2f, hotPerSecond = 10f)

    @Test
    fun `below warm is green`() {
        assertEquals(HeatGreen, heatColor(1.9f, thresholds))
    }

    @Test
    fun `at warm is yellow`() {
        assertEquals(HeatYellow, heatColor(2f, thresholds))
    }

    @Test
    fun `between warm and hot is neither yellow nor red`() {
        val color = heatColor(6f, thresholds)
        assertNotEquals(HeatYellow, color)
        assertNotEquals(HeatRed, color)
    }

    @Test
    fun `at or above hot is red`() {
        assertEquals(HeatRed, heatColor(10f, thresholds))
        assertEquals(HeatRed, heatColor(60f, thresholds))
    }

    @Test(expected = IllegalArgumentException::class)
    fun `hot must be above warm`() {
        HeatThresholds(warmPerSecond = 5f, hotPerSecond = 5f)
    }
}
