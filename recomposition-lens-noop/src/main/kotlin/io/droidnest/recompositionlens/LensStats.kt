package io.droidnest.recompositionlens

import androidx.compose.runtime.Immutable

/**
 * Recomposition statistics for one tag, or for one key of a tag.
 *
 * @property tag the tag passed to [recompositionLens] or [TrackRecompositions].
 * @property key the item key for a per-key entry, `null` for the tag aggregate.
 * @property group the optional screen or feature group.
 * @property count recompositions since the last reset.
 * @property ratePerSecond recompositions per second over the configured rate window.
 * @property peakPerSecond highest rate observed since the last reset.
 * @property byKey per-key breakdown when the tag is used with keys (lazy list items).
 */
@Immutable
public data class LensStats(
    val tag: String,
    val key: String? = null,
    val group: String? = null,
    val count: Int = 0,
    val ratePerSecond: Float = 0f,
    val peakPerSecond: Float = 0f,
    val byKey: Map<String, LensStats> = emptyMap(),
)
