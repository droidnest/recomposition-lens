package io.droidnest.recompositionlens.internal

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.node.GlobalPositionAwareModifierNode
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.platform.InspectorInfo
import androidx.lifecycle.compose.LocalLifecycleOwner

/**
 * Not restartable on its own (it returns a value), so it runs as part of the caller's restart
 * scope: the [SideEffect] fires once per successful recomposition of the enclosing composable.
 */
@Composable
@Suppress("ComposableModifierFactory")
internal fun Modifier.lensTracking(tag: String, group: String?, key: Any?): Modifier {
    val probe = remember(tag, group, key) { LensTracker.probe(tag, group, key) }
    SideEffect { LensTracker.record(probe) }

    val owner = LocalLifecycleOwner.current
    DisposableEffect(owner) {
        LensTracker.navigation.watch(owner)
        onDispose { LensTracker.navigation.unwatch(owner) }
    }

    return then(LensElement(probe))
}

@Composable
internal fun TrackedSection(tag: String, group: String?, key: Any?, content: @Composable () -> Unit) {
    Box(Modifier.lensTracking(tag, group, key), propagateMinConstraints = true) {
        content()
    }
}

private class LensElement(private val probe: LensProbe) : ModifierNodeElement<LensNode>() {

    override fun create(): LensNode = LensNode(probe)

    override fun update(node: LensNode) {
        node.updateProbe(probe)
    }

    override fun equals(other: Any?): Boolean = other is LensElement && other.probe === probe

    override fun hashCode(): Int = System.identityHashCode(probe)

    override fun InspectorInfo.inspectableProperties() {
        name = "recompositionLens"
        properties["tag"] = probe.label
    }
}

/** Registers its probe while attached and keeps the probe's bounds up to date. */
private class LensNode(private var probe: LensProbe) : Modifier.Node(), GlobalPositionAwareModifierNode {

    override fun onAttach() {
        LensTracker.attachedProbes += probe
    }

    override fun onDetach() {
        LensTracker.attachedProbes -= probe
    }

    fun updateProbe(newProbe: LensProbe) {
        if (isAttached) {
            LensTracker.attachedProbes -= probe
            LensTracker.attachedProbes += newProbe
        }
        probe = newProbe
    }

    override fun onGloballyPositioned(coordinates: LayoutCoordinates) {
        probe.bounds = coordinates.boundsInWindow()
    }
}
