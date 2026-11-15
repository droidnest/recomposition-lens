package io.droidnest.recompositionlens

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/** No-op: returns this modifier unchanged. */
@Suppress("ModifierFactoryExtensionFunction", "ComposableModifierFactory", "UnusedParameter")
@Composable
public fun Modifier.recompositionLens(
    tag: String,
    group: String? = null,
    key: Any? = null,
): Modifier = this

/** No-op: just calls [content]. */
@Suppress("UnusedParameter")
@Composable
public fun TrackRecompositions(
    tag: String,
    group: String? = null,
    key: Any? = null,
    content: @Composable () -> Unit,
) {
    content()
}
