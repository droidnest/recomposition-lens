package io.droidnest.recompositionlens.internal

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.droidnest.recompositionlens.BadgePosition
import io.droidnest.recompositionlens.HeatThresholds
import io.droidnest.recompositionlens.LensConfig
import io.droidnest.recompositionlens.LensStats
import kotlinx.coroutines.delay
import java.util.Locale

internal const val PANEL_TEST_TAG = "RecompositionLensPanel"

private const val REFRESH_MILLIS = 500L
private val PanelBackground = Color(0xFA202124)
private val Muted = Color(0xFF9AA0A6)
private val NumberWidth = 52.dp
private val GroupWidth = 72.dp
private val BodyStyle = TextStyle(color = Color.White, fontSize = 12.sp)
private val HeaderStyle = TextStyle(color = Muted, fontSize = 11.sp, fontWeight = FontWeight.Medium)

internal enum class LensSort(val label: String, val comparator: Comparator<LensStats>) {
    Count("Count", compareByDescending<LensStats> { it.count }.thenBy { it.tag }),
    Rate("Rate", compareByDescending<LensStats> { it.ratePerSecond }.thenByDescending { it.count }),
    Peak("Peak", compareByDescending<LensStats> { it.peakPerSecond }.thenByDescending { it.count }),
}

/** Leaderboard of the hottest tags, refreshed twice a second while open. */
@Composable
internal fun BoxScope.LensPanel(config: LensConfig) {
    if (!LensUiState.panelVisible) return

    val stats by produceState(emptyList<LensStats>()) {
        while (true) {
            value = LensTracker.snapshot().values.toList()
            delay(REFRESH_MILLIS)
        }
    }
    var sort by remember { mutableStateOf(LensSort.Rate) }
    var expanded by remember { mutableStateOf(emptySet<String>()) }
    val rows = remember(stats, sort) { stats.filter { it.count > 0 }.sortedWith(sort.comparator) }

    Column(
        Modifier
            .align(config.badgePosition.panelAlignment())
            .safeDrawingPadding()
            .padding(8.dp)
            .fillMaxWidth()
            .heightIn(max = 380.dp)
            .background(PanelBackground, RoundedCornerShape(12.dp))
            .testTag(PANEL_TEST_TAG)
            .padding(12.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            BasicText(
                "Recomposition Lens",
                Modifier.weight(1f),
                style = BodyStyle.copy(fontSize = 14.sp, fontWeight = FontWeight.Bold),
            )
            PanelButton("Reset") { LensTracker.reset() }
            Spacer(Modifier.width(8.dp))
            PanelButton("Close") { LensUiState.panelVisible = false }
        }
        Row(Modifier.padding(top = 10.dp, bottom = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            BasicText("Tag", Modifier.weight(1f), style = HeaderStyle)
            LensSort.entries.forEach { option ->
                SortHeader(option, selected = option == sort) { sort = option }
            }
            BasicText("Group", Modifier.width(GroupWidth).padding(start = 8.dp), style = HeaderStyle)
        }
        if (rows.isEmpty()) {
            BasicText(
                "No recompositions yet. Tag a composable with Modifier.recompositionLens(\"Tag\").",
                Modifier.padding(vertical = 12.dp),
                style = BodyStyle.copy(color = Muted),
            )
        }
        LazyColumn {
            items(rows, key = { it.tag }) { stat ->
                val isExpanded = stat.tag in expanded
                StatRow(
                    stat = stat,
                    label = if (stat.byKey.isEmpty()) stat.tag else "${if (isExpanded) "▾" else "▸"} ${stat.tag}",
                    thresholds = config.thresholds,
                    onClick = if (stat.byKey.isEmpty()) {
                        null
                    } else {
                        { expanded = if (isExpanded) expanded - stat.tag else expanded + stat.tag }
                    },
                )
                if (isExpanded) {
                    stat.byKey.values.filter { it.count > 0 }.sortedWith(sort.comparator).forEach { keyStat ->
                        StatRow(
                            stat = keyStat,
                            label = "key ${keyStat.key}",
                            thresholds = config.thresholds,
                            indent = 16.dp,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StatRow(
    stat: LensStats,
    label: String,
    thresholds: HeatThresholds,
    indent: Dp = 0.dp,
    onClick: (() -> Unit)? = null,
) {
    val rateColor = heatColor(stat.ratePerSecond, thresholds)
    Row(
        Modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable(role = Role.Button, onClick = onClick) else Modifier)
            .padding(start = indent, top = 4.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        BasicText(label, Modifier.weight(1f), style = BodyStyle, maxLines = 1, overflow = TextOverflow.Ellipsis)
        NumberCell(stat.count.toString(), BodyStyle)
        NumberCell(stat.ratePerSecond.format(), BodyStyle.copy(color = rateColor, fontWeight = FontWeight.Bold))
        NumberCell(stat.peakPerSecond.format(), BodyStyle.copy(color = heatColor(stat.peakPerSecond, thresholds)))
        BasicText(
            stat.group.orEmpty(),
            Modifier.width(GroupWidth).padding(start = 8.dp),
            style = BodyStyle.copy(color = Muted),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun RowScope.NumberCell(text: String, style: TextStyle) {
    BasicText(text, Modifier.width(NumberWidth), style = style.copy(textAlign = TextAlign.End))
}

@Composable
private fun SortHeader(option: LensSort, selected: Boolean, onClick: () -> Unit) {
    BasicText(
        if (selected) "${option.label} ▾" else option.label,
        Modifier
            .width(NumberWidth)
            .clickable(role = Role.Button, onClick = onClick),
        style = HeaderStyle.copy(
            color = if (selected) Color.White else Muted,
            textAlign = TextAlign.End,
        ),
    )
}

@Composable
private fun PanelButton(text: String, onClick: () -> Unit) {
    Box(
        Modifier
            .background(Color(0x33FFFFFF), RoundedCornerShape(6.dp))
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 6.dp),
    ) {
        BasicText(text, style = BodyStyle.copy(fontWeight = FontWeight.Medium))
    }
}

/** The panel opens on the edge opposite the badge so it doesn't hide it. */
private fun BadgePosition.panelAlignment(): Alignment = when (this) {
    BadgePosition.TopStart, BadgePosition.TopEnd -> Alignment.BottomCenter
    BadgePosition.BottomStart, BadgePosition.BottomEnd -> Alignment.TopCenter
}

private fun Float.format(): String = String.format(Locale.US, "%.1f", this)

