package io.droidnest.recompositionlens

import io.droidnest.recompositionlens.internal.LensTracker
import io.droidnest.recompositionlens.internal.LensUiState

/**
 * Runtime control over the lens, for debug drawers, bug reports and tests.
 * All methods are safe to call from any thread.
 */
public object LensController {

    /** Whether the heatmap is currently drawn. */
    public val isOverlayVisible: Boolean get() = LensUiState.overlayVisible

    /** Shows or hides the heatmap. */
    public fun setOverlayVisible(visible: Boolean) {
        LensUiState.overlayVisible = visible
    }

    /** Flips the heatmap visibility. */
    public fun toggleOverlay() {
        LensUiState.overlayVisible = !LensUiState.overlayVisible
    }

    /** Opens or closes the leaderboard panel. */
    public fun setPanelVisible(visible: Boolean) {
        LensUiState.panelVisible = visible
    }

    /** Clears every counter, rate and peak. */
    public fun reset() {
        LensTracker.reset()
    }

    /** Recompositions recorded for [tag] since the last reset, all keys included. */
    public fun countOf(tag: String): Int = LensTracker.countOf(tag)

    /** All counters, keyed by tag. */
    public fun snapshot(): Map<String, LensStats> = LensTracker.snapshot()
}
