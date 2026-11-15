package io.droidnest.recompositionlens.sample

import android.util.Log
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.droidnest.recompositionlens.LensController

@Composable
fun HomeScreen(padding: PaddingValues, onOpen: (Demo) -> Unit) {
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(padding)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            "Tap the RL badge to toggle the heatmap, long-press it for the leaderboard, " +
                "double-tap to reset, drag to move it.",
            style = MaterialTheme.typography.bodyMedium,
        )
        Demo.entries.forEach { demo ->
            Card(onClick = { onOpen(demo) }, modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    Text(demo.title, style = MaterialTheme.typography.titleMedium)
                    Text(demo.description, style = MaterialTheme.typography.bodySmall)
                }
            }
        }
        Text("LensController (for a debug drawer)", style = MaterialTheme.typography.titleSmall)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = LensController::toggleOverlay) { Text("Heatmap") }
            OutlinedButton(onClick = { LensController.setPanelVisible(true) }) { Text("Panel") }
            OutlinedButton(onClick = LensController::reset) { Text("Reset") }
        }
        OutlinedButton(onClick = { Log.i("LensSample", LensController.snapshot().toString()) }) {
            Text("Log snapshot for a bug report")
        }
    }
}
