package io.droidnest.recompositionlens.internal

import org.junit.Assert.assertEquals
import org.junit.Test

class RateWindowTest {

    private val second = 1_000_000_000L
    private val window = 2 * second

    @Test
    fun `given no events, rate is zero`() {
        assertEquals(0f, RateWindow().ratePerSecond(nowNanos = 10 * second, windowNanos = window), 0f)
    }

    @Test
    fun `given events inside the window, rate is events per second`() {
        val rateWindow = RateWindow()
        repeat(10) { rateWindow.record(5 * second + it * 100_000_000L) }

        assertEquals(5f, rateWindow.ratePerSecond(nowNanos = 6 * second, windowNanos = window), 0.001f)
    }

    @Test
    fun `given events older than the window, they are not counted`() {
        val rateWindow = RateWindow()
        rateWindow.record(1 * second)
        rateWindow.record(2 * second)
        rateWindow.record(9 * second)

        assertEquals(0.5f, rateWindow.ratePerSecond(nowNanos = 10 * second, windowNanos = window), 0.001f)
    }

    @Test
    fun `given more events than capacity, rate saturates at capacity`() {
        val rateWindow = RateWindow(capacity = 8)
        repeat(20) { rateWindow.record(second + it) }

        assertEquals(4f, rateWindow.ratePerSecond(nowNanos = second + 20, windowNanos = window), 0.001f)
    }

    @Test
    fun `given clear, rate is zero`() {
        val rateWindow = RateWindow()
        repeat(5) { rateWindow.record(second) }

        rateWindow.clear()

        assertEquals(0f, rateWindow.ratePerSecond(nowNanos = second, windowNanos = window), 0f)
    }
}
