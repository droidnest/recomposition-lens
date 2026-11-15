package io.droidnest.recompositionlens.internal

/**
 * Fixed-size ring buffer of timestamps. Recording never allocates; the rate is the number of
 * timestamps that fall inside the window. Rates above `capacity / window` saturate.
 */
internal class RateWindow(private val capacity: Int = DEFAULT_CAPACITY) {

    private val stamps = LongArray(capacity)
    private var head = 0
    private var size = 0

    @Synchronized
    fun record(nowNanos: Long) {
        stamps[head] = nowNanos
        head = (head + 1) % capacity
        if (size < capacity) size++
    }

    @Synchronized
    fun ratePerSecond(nowNanos: Long, windowNanos: Long): Float {
        val threshold = nowNanos - windowNanos
        var inWindow = 0
        var index = head
        for (i in 0 until size) {
            index = if (index == 0) capacity - 1 else index - 1
            if (stamps[index] > threshold) inWindow++ else break
        }
        return inWindow * NANOS_PER_SECOND / windowNanos.toFloat()
    }

    @Synchronized
    fun clear() {
        head = 0
        size = 0
    }

    companion object {
        const val DEFAULT_CAPACITY = 128
        const val NANOS_PER_SECOND = 1_000_000_000f
    }
}
