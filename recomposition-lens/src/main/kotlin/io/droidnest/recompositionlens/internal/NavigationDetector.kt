package io.droidnest.recompositionlens.internal

import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner
import java.lang.ref.WeakReference

/**
 * Detects navigation without depending on a navigation library: every navigation destination
 * (a Navigation Compose back stack entry, a Fragment, ...) provides its own [LifecycleOwner].
 * When a different destination than the last one is resumed, we treat it as a navigation.
 *
 * Owners are watched by the probes composed inside them, so only screens with tracked
 * composables are seen. The root owner (the Activity hosting [RecompositionLens]) is ignored.
 * Main thread only.
 */
internal class NavigationDetector(private val onNavigate: () -> Unit) {

    var rootOwner: LifecycleOwner? = null

    private val watches = HashMap<LifecycleOwner, Watch>()
    private var lastResumed: WeakReference<LifecycleOwner>? = null

    fun watch(owner: LifecycleOwner) {
        val watch = watches.getOrPut(owner) {
            Watch(owner).also { owner.lifecycle.addObserver(it) }
        }
        watch.refs++
    }

    fun unwatch(owner: LifecycleOwner) {
        val watch = watches[owner] ?: return
        if (--watch.refs == 0) {
            owner.lifecycle.removeObserver(watch)
            watches.remove(owner)
        }
    }

    internal fun onResumed(owner: LifecycleOwner) {
        if (owner === rootOwner) return
        val previous = lastResumed
        if (previous?.get() === owner) return
        lastResumed = WeakReference(owner)
        if (previous != null) onNavigate()
    }

    private inner class Watch(private val owner: LifecycleOwner) : LifecycleEventObserver {
        var refs = 0

        override fun onStateChanged(source: LifecycleOwner, event: Lifecycle.Event) {
            if (event == Lifecycle.Event.ON_RESUME) onResumed(owner)
        }
    }
}
