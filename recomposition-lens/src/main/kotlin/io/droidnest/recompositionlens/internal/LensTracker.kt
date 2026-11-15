package io.droidnest.recompositionlens.internal

import android.util.Log
import io.droidnest.recompositionlens.LensConfig
import io.droidnest.recompositionlens.LensStats
import java.util.concurrent.ConcurrentHashMap

/**
 * Process-wide store of counters, rates and the probes currently attached to the UI.
 * Recording happens on the main thread (composition side effects); reads may come from any thread.
 */
internal object LensTracker {

    @Volatile var config: LensConfig = LensConfig()

    /** Monotonic time source in nanoseconds. Swappable for tests. */
    @Volatile var clock: () -> Long = System::nanoTime

    /** Time of the most recent recomposition of any probe. */
    @Volatile var lastRecordNanos: Long = LensProbe.NEVER
        private set

    private val tags = ConcurrentHashMap<String, TagEntry>()

    /** Probes whose node is attached. Main thread only. */
    val attachedProbes: MutableSet<LensProbe> = LinkedHashSet()

    val navigation = NavigationDetector(onNavigate = { if (config.resetOnNavigation) reset() })

    val windowNanos: Long get() = config.rateWindowMillis * NANOS_PER_MILLI

    fun probe(tag: String, group: String?, key: Any?): LensProbe {
        val tagEntry = tags.getOrPut(tag) { TagEntry(tag, group) }
        if (tagEntry.group == null && group != null) tagEntry.group = group
        val keyEntry = key?.let { tagEntry.keyEntry(it.toString()) }
        return LensProbe(tagEntry, keyEntry)
    }

    fun record(probe: LensProbe) {
        val config = config
        if (!config.enabled) return
        val now = clock()
        val window = config.rateWindowMillis * NANOS_PER_MILLI
        probe.record(now)
        val count = probe.tagEntry.record(now, window)
        probe.keyEntry?.record(now, window)
        lastRecordNanos = now
        if (config.logToLogcat) Log.d(LOG_TAG, "Lens: ${probe.label} x$count")
    }

    fun countOf(tag: String): Int = tags[tag]?.count() ?: 0

    fun snapshot(): Map<String, LensStats> {
        val now = clock()
        val window = windowNanos
        return tags.mapValues { (_, entry) -> entry.stats(now, window) }
    }

    fun reset() {
        tags.values.forEach { it.reset() }
    }

    /** Test hook: forget every tag and restore defaults. */
    fun clearForTest() {
        tags.clear()
        attachedProbes.clear()
        config = LensConfig()
        clock = System::nanoTime
        lastRecordNanos = LensProbe.NEVER
    }

    private const val LOG_TAG = "Lens"
    const val NANOS_PER_MILLI = 1_000_000L
}
