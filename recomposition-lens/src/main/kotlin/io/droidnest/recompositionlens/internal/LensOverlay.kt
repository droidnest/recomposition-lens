package io.droidnest.recompositionlens.internal

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.LocalLifecycleOwner
import io.droidnest.recompositionlens.LensConfig
import kotlinx.coroutines.delay

/** Drawing state that must not trigger recomposition. */
internal class HeatmapState {
    /** Bumped at most once per frame while the heatmap is animating; read only in draw. */
    var frame by mutableLongStateOf(0L)

    /** Window position of the content box, to map probe bounds into local coordinates. */
    var origin: Offset = Offset.Zero

    var containerSize: IntSize = IntSize.Zero
}

@Composable
internal fun LensOverlay(config: LensConfig, content: @Composable () -> Unit) {
    SideEffect { LensTracker.config = config }

    val rootOwner = LocalLifecycleOwner.current
    DisposableEffect(rootOwner) {
        LensTracker.navigation.rootOwner = rootOwner
        onDispose {
            if (LensTracker.navigation.rootOwner === rootOwner) LensTracker.navigation.rootOwner = null
        }
    }
    LaunchedEffect(Unit) {
        if (config.showOverlayOnStart) LensUiState.overlayVisible = true
    }

    val heatmap = remember { HeatmapState() }
    val textMeasurer = rememberTextMeasurer()

    Box(
        Modifier
            .fillMaxSize()
            .onSizeChanged { heatmap.containerSize = it },
    ) {
        Box(
            Modifier
                .fillMaxSize()
                .onGloballyPositioned { heatmap.origin = it.positionInWindow() }
                .drawWithContent {
                    drawContent()
                    if (config.enabled && LensUiState.overlayVisible) {
                        drawHeatmap(heatmap, config, textMeasurer)
                    }
                },
            propagateMinConstraints = true,
        ) {
            content()
        }
        if (config.enabled) {
            HeatmapTicker(heatmap, config.fadeOutMillis)
            LensPanel(config)
            LensBadge(config.badgePosition, containerSize = { heatmap.containerSize })
        }
    }
}

/**
 * Drives redraws while the heatmap is visible: one frame tick per frame while outlines are
 * fading, and a slow poll once everything is idle. Only the draw phase reads the tick.
 */
@Composable
private fun HeatmapTicker(heatmap: HeatmapState, fadeOutMillis: Int) {
    val visible = LensUiState.overlayVisible
    LaunchedEffect(visible, fadeOutMillis) {
        if (!visible) return@LaunchedEffect
        val fadeNanos = fadeOutMillis * LensTracker.NANOS_PER_MILLI
        while (true) {
            withFrameNanos { heatmap.frame = it }
            val idleNanos = LensTracker.clock() - LensTracker.lastRecordNanos
            if (idleNanos > fadeNanos) delay(IDLE_POLL_MILLIS)
        }
    }
}

private const val IDLE_POLL_MILLIS = 200L
private const val FILL_ALPHA = 0.12f
private val LabelStyle = TextStyle(color = Color.Black, fontSize = 10.sp, fontWeight = FontWeight.Medium)

private fun DrawScope.drawHeatmap(state: HeatmapState, config: LensConfig, textMeasurer: TextMeasurer) {
    @Suppress("UNUSED_VARIABLE")
    val subscribe = state.frame
    val now = LensTracker.clock()
    val fadeNanos = config.fadeOutMillis * LensTracker.NANOS_PER_MILLI
    val windowNanos = config.rateWindowMillis * LensTracker.NANOS_PER_MILLI
    val stroke = Stroke(width = 2.dp.toPx())
    val labelPadding = 3.dp.toPx()

    for (probe in LensTracker.attachedProbes) {
        val idle = now - probe.lastRecordNanos
        if (idle >= fadeNanos) continue
        val rect = probe.bounds.translate(-state.origin)
        if (rect.isEmpty) continue

        val alpha = 1f - idle.toFloat() / fadeNanos
        val color = heatColor(probe.ratePerSecond(now, windowNanos), config.thresholds)
        drawRect(color, rect.topLeft, rect.size, alpha = alpha * FILL_ALPHA)
        drawRect(color, rect.topLeft, rect.size, alpha = alpha, style = stroke)

        val label = textMeasurer.measure(probe.label, LabelStyle)
        drawRect(
            color = color,
            topLeft = rect.topLeft,
            size = Size(label.size.width + labelPadding * 2, label.size.height.toFloat()),
            alpha = alpha,
        )
        drawText(label, topLeft = rect.topLeft + Offset(labelPadding, 0f), alpha = alpha)
    }
}
