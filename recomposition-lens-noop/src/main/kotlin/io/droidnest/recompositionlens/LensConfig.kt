package io.droidnest.recompositionlens

import androidx.compose.runtime.Immutable

/**
 * Configuration for [RecompositionLens].
 *
 * @property enabled when `false`, nothing is counted and no overlay is shown.
 * @property showOverlayOnStart show the heatmap as soon as the lens is composed.
 * @property thresholds rates at which an outline turns yellow and red.
 * @property fadeOutMillis how long an outline stays visible after its last recomposition.
 * @property rateWindowMillis rolling window used to compute recompositions per second.
 * @property resetOnNavigation clear all counters when a new navigation destination is resumed.
 * @property badgePosition initial corner of the floating badge.
 * @property logToLogcat log every recomposition as `Lens: Tag x42` under the `Lens` tag.
 */
@Immutable
public data class LensConfig(
    val enabled: Boolean = true,
    val showOverlayOnStart: Boolean = false,
    val thresholds: HeatThresholds = HeatThresholds(),
    val fadeOutMillis: Int = 1_000,
    val rateWindowMillis: Int = 2_000,
    val resetOnNavigation: Boolean = true,
    val badgePosition: BadgePosition = BadgePosition.BottomEnd,
    val logToLogcat: Boolean = false,
) {
    init {
        require(fadeOutMillis > 0) { "fadeOutMillis must be > 0, was $fadeOutMillis" }
        require(rateWindowMillis > 0) { "rateWindowMillis must be > 0, was $rateWindowMillis" }
    }
}

/**
 * Heat thresholds in recompositions per second. Below [warmPerSecond] an outline is green,
 * between the two it shifts from yellow to orange, at or above [hotPerSecond] it is red.
 */
@Immutable
public data class HeatThresholds(
    val warmPerSecond: Float = 2f,
    val hotPerSecond: Float = 10f,
) {
    init {
        require(warmPerSecond > 0f) { "warmPerSecond must be > 0, was $warmPerSecond" }
        require(hotPerSecond > warmPerSecond) {
            "hotPerSecond ($hotPerSecond) must be greater than warmPerSecond ($warmPerSecond)"
        }
    }
}

/** Corner where the floating badge starts. It can be dragged anywhere afterwards. */
public enum class BadgePosition { TopStart, TopEnd, BottomStart, BottomEnd }
