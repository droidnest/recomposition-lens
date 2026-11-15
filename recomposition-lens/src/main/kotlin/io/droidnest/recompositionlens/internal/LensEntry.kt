package io.droidnest.recompositionlens.internal

import io.droidnest.recompositionlens.LensStats
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicInteger

/** Count, rolling rate and peak for one tag or one key of a tag. */
internal open class LensEntry(
    val tag: String,
    val key: String?,
    @Volatile var group: String?,
) {
    private val count = AtomicInteger()
    private val window = RateWindow()
    private var peak = 0f

    fun record(nowNanos: Long, windowNanos: Long): Int {
        val newCount = count.incrementAndGet()
        synchronized(this) {
            window.record(nowNanos)
            val rate = window.ratePerSecond(nowNanos, windowNanos)
            if (rate > peak) peak = rate
        }
        return newCount
    }

    fun count(): Int = count.get()

    open fun reset() {
        synchronized(this) {
            count.set(0)
            window.clear()
            peak = 0f
        }
    }

    open fun stats(nowNanos: Long, windowNanos: Long): LensStats = synchronized(this) {
        val rate = window.ratePerSecond(nowNanos, windowNanos)
        LensStats(
            tag = tag,
            key = key,
            group = group,
            count = count.get(),
            ratePerSecond = rate,
            peakPerSecond = maxOf(peak, rate),
        )
    }
}

/** Aggregate entry for a tag, with an optional per-key breakdown. */
internal class TagEntry(tag: String, group: String?) : LensEntry(tag, key = null, group = group) {

    private val keys = ConcurrentHashMap<String, LensEntry>()

    fun keyEntry(key: String): LensEntry = keys.getOrPut(key) { LensEntry(tag, key, group) }

    override fun reset() {
        super.reset()
        keys.values.forEach { it.reset() }
    }

    override fun stats(nowNanos: Long, windowNanos: Long): LensStats {
        val byKey = keys.mapValues { (_, entry) -> entry.stats(nowNanos, windowNanos) }
        return super.stats(nowNanos, windowNanos).copy(byKey = byKey)
    }
}
