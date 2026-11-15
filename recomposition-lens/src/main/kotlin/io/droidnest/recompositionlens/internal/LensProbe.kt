package io.droidnest.recompositionlens.internal

import androidx.compose.ui.geometry.Rect

/**
 * One tracked call site. Counts go to the shared tag and key entries; the probe keeps its own
 * rate, last recomposition time and bounds so each instance is outlined with its own heat.
 */
internal class LensProbe(
    val tagEntry: TagEntry,
    val keyEntry: LensEntry?,
) {
    val label: String = if (keyEntry == null) tagEntry.tag else "${tagEntry.tag}[${keyEntry.key}]"

    private val window = RateWindow(capacity = PROBE_CAPACITY)

    /** Time of the last recomposition, in [LensTracker.clock] nanos. Written on the main thread. */
    @Volatile var lastRecordNanos: Long = NEVER

    /** Latest bounds in window coordinates. Main thread only. */
    var bounds: Rect = Rect.Zero

    fun record(nowNanos: Long) {
        window.record(nowNanos)
        lastRecordNanos = nowNanos
    }

    fun ratePerSecond(nowNanos: Long, windowNanos: Long): Float = window.ratePerSecond(nowNanos, windowNanos)

    companion object {
        const val NEVER = Long.MIN_VALUE / 2
        private const val PROBE_CAPACITY = 64
    }
}
