package io.droidnest.recompositionlens

import androidx.compose.runtime.Composable

/** No-op: just calls [content]. */
@Composable
public fun RecompositionLens(
    config: LensConfig = LensConfig(),
    content: @Composable () -> Unit,
) {
    content()
}
