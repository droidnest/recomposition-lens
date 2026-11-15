package io.droidnest.recompositionlens.internal

import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import org.junit.Assert.assertEquals
import org.junit.Test

class NavigationDetectorTest {

    private var navigations = 0
    private val detector = NavigationDetector(onNavigate = { navigations++ })

    @Test
    fun `first resumed destination is not a navigation`() {
        val home = FakeOwner()
        detector.watch(home)

        home.resume()

        assertEquals(0, navigations)
    }

    @Test
    fun `resuming a different destination is a navigation, re-resuming the same one is not`() {
        val home = FakeOwner()
        val details = FakeOwner()
        detector.watch(home)
        detector.watch(details)
        home.resume()

        details.resume()
        details.pause()
        details.resume()

        assertEquals(1, navigations)
    }

    @Test
    fun `going back to a previous destination is a navigation`() {
        val home = FakeOwner()
        val details = FakeOwner()
        detector.watch(home)
        detector.watch(details)
        home.resume()
        home.pause()
        details.resume()
        details.pause()

        home.resume()

        assertEquals(2, navigations)
    }

    @Test
    fun `root owner is ignored`() {
        val root = FakeOwner()
        val home = FakeOwner()
        detector.rootOwner = root
        detector.watch(root)
        detector.watch(home)
        home.resume()

        root.pause()
        root.resume()

        assertEquals(0, navigations)
    }

    @Test
    fun `unwatched owners are no longer observed`() {
        val home = FakeOwner()
        val details = FakeOwner()
        detector.watch(home)
        detector.watch(details)
        home.resume()
        detector.unwatch(details)

        details.resume()

        assertEquals(0, navigations)
    }

    private class FakeOwner : LifecycleOwner {
        private val registry = LifecycleRegistry.createUnsafe(this)
        override val lifecycle: Lifecycle get() = registry

        fun resume() {
            registry.currentState = Lifecycle.State.RESUMED
        }

        fun pause() {
            registry.currentState = Lifecycle.State.STARTED
        }
    }
}
