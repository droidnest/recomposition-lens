package io.droidnest.recompositionlens.sample

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import io.droidnest.recompositionlens.recompositionLens

@Composable
fun AnimationScreen(padding: PaddingValues) {
    Column(
        Modifier
            .fillMaxSize()
            .padding(padding)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp),
    ) {
        Text("Both squares spin at the same speed.", style = MaterialTheme.typography.bodyMedium)
        Row(verticalAlignment = Alignment.CenterVertically) {
            BadSpinner()
            Spacer(Modifier.width(16.dp))
            Text("Reads the angle in composition: recomposes every frame (red).")
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            GoodSpinner()
            Spacer(Modifier.width(16.dp))
            Text("Reads the angle in graphicsLayer {}: never recomposes (goes quiet).")
        }
        ClickCounter()
    }
}

@Composable
private fun BadSpinner() {
    val angle by rememberInfiniteTransition(label = "bad").animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(1_500, easing = LinearEasing), RepeatMode.Restart),
        label = "angle",
    )
    Box(
        Modifier
            .recompositionLens("BadSpinner", group = "Animation")
            .size(72.dp)
            .rotate(angle)
            .background(MaterialTheme.colorScheme.error, RoundedCornerShape(12.dp)),
    )
}

@Composable
private fun GoodSpinner() {
    val angle by rememberInfiniteTransition(label = "good").animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(1_500, easing = LinearEasing), RepeatMode.Restart),
        label = "angle",
    )
    Box(
        Modifier
            .recompositionLens("GoodSpinner", group = "Animation")
            .size(72.dp)
            .graphicsLayer { rotationZ = angle }
            .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(12.dp)),
    )
}

@Composable
private fun ClickCounter() {
    var clicks by remember { mutableIntStateOf(0) }
    Button(
        onClick = { clicks++ },
        modifier = Modifier.recompositionLens("ClickCounter", group = "Animation"),
    ) {
        Text("Clicked $clicks times: recomposes only on real state changes")
    }
}
