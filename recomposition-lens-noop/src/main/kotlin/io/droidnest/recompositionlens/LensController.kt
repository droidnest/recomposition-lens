package io.droidnest.recompositionlens

/** No-op: every method does nothing and every query returns an empty result. */
public object LensController {

    public val isOverlayVisible: Boolean get() = false

    public fun setOverlayVisible(visible: Boolean) {}

    public fun toggleOverlay() {}

    public fun setPanelVisible(visible: Boolean) {}

    public fun reset() {}

    public fun countOf(tag: String): Int = 0

    public fun snapshot(): Map<String, LensStats> = emptyMap()
}
