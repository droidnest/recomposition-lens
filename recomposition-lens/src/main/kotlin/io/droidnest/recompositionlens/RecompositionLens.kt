package io.droidnest.recompositionlens

import androidx.compose.runtime.Composable
import io.droidnest.recompositionlens.internal.LensOverlay

/**
 * Hosts the heatmap overlay, the floating badge and the leaderboard panel above [content].
 * Place it once, at the root of your UI. The overlay itself is never tracked.
 */
@Composable
public fun RecompositionLens(
    config: LensConfig = LensConfig(),
    content: @Composable () -> Unit,
) {
    LensOverlay(config, content)
}
