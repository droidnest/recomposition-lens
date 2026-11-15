package io.droidnest.recompositionlens.internal

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/** Overlay visibility state, shared by the overlay and [LensController]. */
internal object LensUiState {
    var overlayVisible: Boolean by mutableStateOf(false)
    var panelVisible: Boolean by mutableStateOf(false)
}
