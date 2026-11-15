package io.droidnest.recompositionlens.internal

import io.droidnest.recompositionlens.LensConfig
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class LensTrackerTest {

    private var now = 0L

    @Before
    fun setUp() {
        LensTracker.clearForTest()
        LensTracker.clock = { now }
    }

    @After
    fun tearDown() {
        LensTracker.clearForTest()
    }

    @Test
    fun `given recordings, count and rate are aggregated per tag`() {
        val probe = LensTracker.probe("AccountCard", group = "Home", key = null)

        repeat(4) {
            now += 250_000_000L
            LensTracker.record(probe)
        }

        val stats = LensTracker.snapshot().getValue("AccountCard")
        assertEquals(4, stats.count)
        assertEquals(2f, stats.ratePerSecond, 0.001f)
        assertEquals("Home", stats.group)
        assertTrue(stats.byKey.isEmpty())
    }

    @Test
    fun `given keyed probes, keys are broken down under the tag`() {
        val first = LensTracker.probe("Row", group = null, key = 1)
        val second = LensTracker.probe("Row", group = null, key = 2)

        LensTracker.record(first)
        LensTracker.record(second)
        LensTracker.record(second)

        val stats = LensTracker.snapshot().getValue("Row")
        assertEquals(3, stats.count)
        assertEquals(1, stats.byKey.getValue("1").count)
        assertEquals(2, stats.byKey.getValue("2").count)
        assertEquals("2", stats.byKey.getValue("2").key)
        assertNull(stats.key)
    }

    @Test
    fun `given disabled config, nothing is recorded`() {
        LensTracker.config = LensConfig(enabled = false)
        val probe = LensTracker.probe("Card", group = null, key = null)

        LensTracker.record(probe)

        assertEquals(0, LensTracker.countOf("Card"))
    }

    @Test
    fun `given reset, counts rates and peaks are cleared but probes keep working`() {
        val probe = LensTracker.probe("Card", group = null, key = "a")
        repeat(3) { LensTracker.record(probe) }

        LensTracker.reset()
        val cleared = LensTracker.snapshot().getValue("Card")
        LensTracker.record(probe)

        assertEquals(0, cleared.count)
        assertEquals(0f, cleared.peakPerSecond, 0f)
        assertEquals(0, cleared.byKey.getValue("a").count)
        assertEquals(1, LensTracker.countOf("Card"))
    }

    @Test
    fun `given a burst then idle, peak keeps the highest rate`() {
        val probe = LensTracker.probe("Card", group = null, key = null)
        repeat(20) {
            now += 100_000_000L
            LensTracker.record(probe)
        }

        now += 10_000_000_000L
        val stats = LensTracker.snapshot().getValue("Card")

        assertEquals(0f, stats.ratePerSecond, 0f)
        assertEquals(10f, stats.peakPerSecond, 0.001f)
    }

    @Test
    fun `given an unknown tag, count is zero`() {
        assertEquals(0, LensTracker.countOf("Missing"))
    }
}
