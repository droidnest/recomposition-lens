package io.droidnest.recompositionlens.test

import io.droidnest.recompositionlens.LensController
import io.droidnest.recompositionlens.LensStats
import org.junit.rules.TestRule
import org.junit.runner.Description
import org.junit.runners.model.Statement

/**
 * Puts recomposition budgets on UI tests. Counters are cleared before each test.
 *
 * ```
 * @get:Rule val composeRule = createComposeRule()
 * @get:Rule val lens = RecompositionLensRule()
 *
 * @Test fun typing_doesNotRecomposeHeader() {
 *     composeRule.setContent { TransferScreen() }
 *     lens.reset()
 *     composeRule.onNodeWithTag("amount").performTextInput("1250")
 *     lens.assertRecompositions("AccountHeader", atMost = 0)
 * }
 * ```
 *
 * Counts are read as they are, so make sure the UI is idle first. Compose test actions such as
 * `performClick` already wait for idle; call `composeRule.waitForIdle()` after anything else.
 */
public class RecompositionLensRule : TestRule {

    override fun apply(base: Statement, description: Description): Statement = object : Statement() {
        override fun evaluate() {
            LensController.reset()
            try {
                base.evaluate()
            } finally {
                LensController.reset()
            }
        }
    }

    /** Clears all counters. */
    public fun reset() {
        LensController.reset()
    }

    /** Recompositions recorded for [tag] since the last reset, all keys included. */
    public fun countOf(tag: String): Int = LensController.countOf(tag)

    /** All counters, keyed by tag. */
    public fun snapshot(): Map<String, LensStats> = LensController.snapshot()

    /**
     * Fails if [tag] recomposed more than [atMost] times since the last reset.
     *
     * @throws AssertionError with the actual count and, for keyed tags, the per-key breakdown.
     */
    public fun assertRecompositions(tag: String, atMost: Int) {
        require(atMost >= 0) { "atMost must be >= 0, was $atMost" }
        val stats = snapshot()[tag]
        val actual = stats?.count ?: 0
        if (actual <= atMost) return
        throw AssertionError(budgetMessage(tag, atMost, actual, stats))
    }

    internal companion object {
        internal fun budgetMessage(tag: String, atMost: Int, actual: Int, stats: LensStats?): String = buildString {
            append("Recomposition budget exceeded for \"").append(tag).append("\": ")
            append("expected at most ").append(atMost).append(", was ").append(actual).append('.')
            val keys = stats?.byKey?.values?.filter { it.count > 0 }.orEmpty()
            if (keys.isNotEmpty()) {
                append("\nBy key:")
                keys.sortedByDescending { it.count }.forEach { append("\n  ").append(it.key).append(": ").append(it.count) }
            }
        }
    }
}
