package io.droidnest.recompositionlens.internal

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.droidnest.recompositionlens.BadgePosition
import kotlin.math.roundToInt

internal const val BADGE_TEST_TAG = "RecompositionLensBadge"

private val BadgeBackground = Color(0xE6202124)
private val BadgeOff = Color(0xFF9AA0A6)

/** Tap: toggle heatmap. Long-press: open panel. Double-tap: reset. Drag: move. */
@Composable
internal fun BoxScope.LensBadge(position: BadgePosition, containerSize: () -> IntSize) {
    var dragOffset by remember { mutableStateOf(Offset.Zero) }
    val placement = remember { BadgePlacement() }
    val visible = LensUiState.overlayVisible

    Box(
        modifier = Modifier
            .align(position.alignment())
            .safeDrawingPadding()
            .padding(16.dp)
            .offset { IntOffset(dragOffset.x.roundToInt(), dragOffset.y.roundToInt()) }
            .size(48.dp)
            .testTag(BADGE_TEST_TAG)
            .onGloballyPositioned {
                placement.position = it.positionInParent()
                placement.size = it.size
            }
            .shadow(6.dp, CircleShape)
            .background(BadgeBackground, CircleShape)
            .border(2.dp, if (visible) HeatGreen else BadgeOff, CircleShape)
            .pointerInput(Unit) {
                var start = Offset.Zero
                var startDrag = Offset.Zero
                var moved = Offset.Zero
                detectDragGestures(
                    onDragStart = {
                        start = placement.position
                        startDrag = dragOffset
                        moved = Offset.Zero
                    },
                    onDrag = { change, amount ->
                        change.consume()
                        val container = containerSize()
                        val maxX = (container.width - placement.size.width).coerceAtLeast(0).toFloat()
                        val maxY = (container.height - placement.size.height).coerceAtLeast(0).toFloat()
                        val target = start + moved + amount
                        val clamped = Offset(target.x.coerceIn(0f, maxX), target.y.coerceIn(0f, maxY))
                        moved = clamped - start
                        dragOffset = startDrag + moved
                    },
                )
            }
            .pointerInput(Unit) {
                detectTapGestures(
                    onTap = { LensUiState.overlayVisible = !LensUiState.overlayVisible },
                    onDoubleTap = { LensTracker.reset() },
                    onLongPress = { LensUiState.panelVisible = true },
                )
            }
            .semantics {
                role = Role.Button
                contentDescription = "Recomposition Lens"
                stateDescription = if (visible) "Heatmap on" else "Heatmap off"
            },
        contentAlignment = Alignment.Center,
    ) {
        BasicText("RL", style = TextStyle(color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold))
    }
}

private class BadgePlacement {
    var position: Offset = Offset.Zero
    var size: IntSize = IntSize.Zero
}

private fun BadgePosition.alignment(): Alignment = when (this) {
    BadgePosition.TopStart -> Alignment.TopStart
    BadgePosition.TopEnd -> Alignment.TopEnd
    BadgePosition.BottomStart -> Alignment.BottomStart
    BadgePosition.BottomEnd -> Alignment.BottomEnd
}
