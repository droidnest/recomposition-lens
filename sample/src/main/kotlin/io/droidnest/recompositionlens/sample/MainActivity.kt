package io.droidnest.recompositionlens.sample

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import io.droidnest.recompositionlens.LensConfig
import io.droidnest.recompositionlens.RecompositionLens

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            RecompositionLens(config = LensConfig(showOverlayOnStart = true, logToLogcat = false)) {
                SampleTheme { SampleNavHost() }
            }
        }
    }
}
