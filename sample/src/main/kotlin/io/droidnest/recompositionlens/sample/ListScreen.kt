package io.droidnest.recompositionlens.sample

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ListItem
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import io.droidnest.recompositionlens.recompositionLens
import kotlinx.coroutines.delay

/** Stable: unchanged rows are skipped when the list is rebuilt. */
@Immutable
data class Transaction(val id: Int, val label: String, val amount: Int)

/** Unstable: `List` is an interface, so every rebuilt instance looks new and every row recomposes. */
data class UnstableTransaction(val id: Int, val label: String, val amount: Int, val tags: List<String>)

const val HOT_ROW_ID = 2
private const val TICK_MILLIS = 150L

@Composable
fun ListScreen(padding: PaddingValues) {
    var unstable by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxSize().padding(padding)) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("Unstable item class", Modifier.weight(1f))
            Switch(checked = unstable, onCheckedChange = { unstable = it })
        }
        HorizontalDivider()
        TransactionsList(unstable = unstable, modifier = Modifier.weight(1f))
    }
}

/** Every tick, only row [HOT_ROW_ID] changes. With stable items, only that row lights up. */
@Composable
fun TransactionsList(unstable: Boolean, modifier: Modifier = Modifier, ticking: Boolean = true) {
    var transactions by remember {
        mutableStateOf(List(40) { Transaction(id = it, label = "Payment #$it", amount = 10 * it) })
    }
    LaunchedEffect(ticking) {
        while (ticking) {
            delay(TICK_MILLIS)
            transactions = transactions.map { if (it.id == HOT_ROW_ID) it.copy(amount = it.amount + 1) else it }
        }
    }
    LazyColumn(modifier.fillMaxWidth().testTag("transactions")) {
        if (unstable) {
            val rebuilt = transactions.map { UnstableTransaction(it.id, it.label, it.amount, tags = listOf("card")) }
            items(rebuilt, key = { it.id }) { tx -> UnstableTransactionRow(tx) }
        } else {
            items(transactions, key = { it.id }) { tx -> TransactionRow(tx) }
        }
    }
}

@Composable
fun TransactionRow(tx: Transaction, modifier: Modifier = Modifier) {
    ListItem(
        headlineContent = { Text(tx.label) },
        trailingContent = { Text("${tx.amount} TND") },
        modifier = modifier.recompositionLens("TransactionRow", group = "List", key = tx.id),
    )
}

@Composable
fun UnstableTransactionRow(tx: UnstableTransaction, modifier: Modifier = Modifier) {
    ListItem(
        headlineContent = { Text(tx.label) },
        supportingContent = { Text(tx.tags.joinToString()) },
        trailingContent = { Text("${tx.amount} TND") },
        modifier = modifier.recompositionLens("UnstableTransactionRow", group = "List", key = tx.id),
    )
}
