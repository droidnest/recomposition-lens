package io.droidnest.recompositionlens.sample

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import io.droidnest.recompositionlens.recompositionLens

@Immutable
data class Account(val label: String, val balance: String)

private val SampleAccount = Account(label = "Checking ••• 4821", balance = "12,480.50 TND")

@Composable
fun TypingScreen(padding: PaddingValues) {
    var readStateHigh by remember { mutableStateOf(true) }
    Column(
        Modifier
            .fillMaxSize()
            .padding(padding)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Read amount at screen level", Modifier.weight(1f))
            Switch(checked = readStateHigh, onCheckedChange = { readStateHigh = it })
        }
        TransferScreen(readStateHigh = readStateHigh)
    }
}

/**
 * With [readStateHigh], the header receives the amount and recomposes on every keystroke.
 * Without it, only the field recomposes: the header's inputs never change.
 */
@Composable
fun TransferScreen(readStateHigh: Boolean, modifier: Modifier = Modifier) {
    var amount by remember { mutableStateOf("") }
    Column(modifier, verticalArrangement = Arrangement.spacedBy(16.dp)) {
        AccountHeader(
            account = SampleAccount,
            pendingAmount = if (readStateHigh) amount else null,
        )
        AmountField(amount = amount, onAmountChange = { amount = it })
    }
}

@Composable
fun AccountHeader(account: Account, pendingAmount: String?, modifier: Modifier = Modifier) {
    Card(modifier.recompositionLens("AccountHeader", group = "Transfer").fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Text(account.label, style = MaterialTheme.typography.titleMedium)
            Text(account.balance, style = MaterialTheme.typography.headlineSmall)
            if (pendingAmount != null) Text("Sending: $pendingAmount", style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
fun AmountField(amount: String, onAmountChange: (String) -> Unit, modifier: Modifier = Modifier) {
    OutlinedTextField(
        value = amount,
        onValueChange = onAmountChange,
        label = { Text("Amount") },
        singleLine = true,
        modifier = modifier
            .recompositionLens("AmountField", group = "Transfer")
            .testTag("amount")
            .fillMaxWidth(),
    )
}
