package io.droidnest.recompositionlens.sample

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import io.droidnest.recompositionlens.LensConfig
import io.droidnest.recompositionlens.LensController
import io.droidnest.recompositionlens.RecompositionLens
import org.junit.After
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class LensOverlayTest {

    @get:Rule
    val composeRule = createComposeRule()

    @After
    fun tearDown() {
        LensController.setOverlayVisible(false)
        LensController.setPanelVisible(false)
    }

    @Test
    fun tappingBadge_togglesHeatmap() {
        composeRule.setContent { RecompositionLens(LensConfig()) { SampleTheme { HomeScreenForTest() } } }
        assertFalse(LensController.isOverlayVisible)

        composeRule.onNodeWithContentDescription("Recomposition Lens").performClick()
        composeRule.mainClock.advanceTimeBy(1_000)

        assertTrue(LensController.isOverlayVisible)
    }

    @Test
    fun longPressingBadge_opensLeaderboard() {
        composeRule.setContent {
            RecompositionLens(LensConfig()) { SampleTheme { TransferScreen(readStateHigh = true) } }
        }

        composeRule.onNodeWithContentDescription("Recomposition Lens").performTouchInput { longClick() }
        composeRule.mainClock.advanceTimeBy(1_000)

        composeRule.onNodeWithText("Recomposition Lens").assertIsDisplayed()
        composeRule.onNodeWithText("AccountHeader").assertIsDisplayed()
    }
}

@Composable
private fun HomeScreenForTest() {
    HomeScreen(padding = PaddingValues(), onOpen = {})
}
