package io.droidnest.recompositionlens.sample

import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import io.droidnest.recompositionlens.test.RecompositionLensRule
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class RecompositionBudgetTest {

    @get:Rule
    val composeRule = createComposeRule()

    @get:Rule
    val lens = RecompositionLensRule()

    @Test
    fun typingAmount_withStateReadLow_doesNotRecomposeAccountHeader() {
        composeRule.setContent { SampleTheme { TransferScreen(readStateHigh = false) } }

        lens.reset()
        composeRule.onNodeWithTag("amount").performTextInput("1250")
        composeRule.waitForIdle()

        lens.assertRecompositions("AccountHeader", atMost = 0)
        lens.assertRecompositions("AmountField", atMost = 4)
    }

    @Test
    fun typingAmount_withStateReadHigh_recomposesAccountHeader() {
        composeRule.setContent { SampleTheme { TransferScreen(readStateHigh = true) } }

        lens.reset()
        composeRule.onNodeWithTag("amount").performTextInput("1250")
        composeRule.waitForIdle()

        assertTrue("header should recompose", lens.countOf("AccountHeader") > 0)
        val failure = runCatching { lens.assertRecompositions("AccountHeader", atMost = 0) }.exceptionOrNull()
        assertTrue(failure is AssertionError)
    }

    @Test
    fun ticker_withStableItems_recomposesOnlyTheChangedRow() {
        composeRule.mainClock.autoAdvance = false
        composeRule.setContent { SampleTheme { TransactionsList(unstable = false) } }
        composeRule.mainClock.advanceTimeBy(500)

        lens.reset()
        composeRule.mainClock.advanceTimeBy(1_000)

        val rows = lens.snapshot().getValue("TransactionRow")
        val hotCount = rows.byKey.getValue(HOT_ROW_ID.toString()).count
        assertTrue("hot row should recompose", hotCount > 0)
        assertEquals("only the hot row recomposes", hotCount, rows.count)
    }

    @Test
    fun ticker_withUnstableItems_recomposesEveryVisibleRow() {
        composeRule.mainClock.autoAdvance = false
        composeRule.setContent { SampleTheme { TransactionsList(unstable = true) } }
        composeRule.mainClock.advanceTimeBy(500)

        lens.reset()
        composeRule.mainClock.advanceTimeBy(1_000)

        val rows = lens.snapshot().getValue("UnstableTransactionRow")
        assertTrue("several rows recompose", rows.byKey.values.count { it.count > 0 } > 1)
    }
}
