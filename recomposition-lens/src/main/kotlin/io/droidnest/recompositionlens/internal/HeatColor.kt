package io.droidnest.recompositionlens.internal

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import io.droidnest.recompositionlens.HeatThresholds

internal val HeatGreen = Color(0xFF2ECC71)
internal val HeatYellow = Color(0xFFF1C40F)
internal val HeatOrange = Color(0xFFE67E22)
internal val HeatRed = Color(0xFFE74C3C)

/** Green below warm, yellow to orange between warm and hot, red at or above hot. */
internal fun heatColor(ratePerSecond: Float, thresholds: HeatThresholds): Color = when {
    ratePerSecond < thresholds.warmPerSecond -> HeatGreen
    ratePerSecond >= thresholds.hotPerSecond -> HeatRed
    else -> {
        val fraction = (ratePerSecond - thresholds.warmPerSecond) /
            (thresholds.hotPerSecond - thresholds.warmPerSecond)
        lerp(HeatYellow, HeatOrange, fraction)
    }
}
