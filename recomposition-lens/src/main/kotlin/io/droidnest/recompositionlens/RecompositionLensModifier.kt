package io.droidnest.recompositionlens

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import io.droidnest.recompositionlens.internal.TrackedSection
import io.droidnest.recompositionlens.internal.lensTracking

/**
 * Counts the recompositions of the composable that applies this modifier and reports its
 * bounds so the overlay can outline it.
 *
 * @param tag name shown in the panel and on the overlay.
 * @param group optional screen or feature, shown in the panel.
 * @param key optional item key (for example a lazy list item key) so each item is counted
 * separately and aggregated under [tag].
 */
@Suppress("ModifierFactoryExtensionFunction", "ComposableModifierFactory")
@Composable
public fun Modifier.recompositionLens(
    tag: String,
    group: String? = null,
    key: Any? = null,
): Modifier = lensTracking(tag, group, key)

/**
 * Tracks a whole section, for composables that don't take a [Modifier]. Counts each time this
 * section is recomposed with new inputs, and outlines the area it occupies.
 */
@Composable
public fun TrackRecompositions(
    tag: String,
    group: String? = null,
    key: Any? = null,
    content: @Composable () -> Unit,
) {
    TrackedSection(tag, group, key, content)
}
