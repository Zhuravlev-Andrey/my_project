package com.example.myapplication.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import com.example.myapplication.support.TestAppContainer
import com.example.myapplication.ui.theme.MyApplicationTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class AppNavHostTest {
    @get:Rule
    val composeRule = createComposeRule()

    private lateinit var testContainer: TestAppContainer

    @Before
    fun setUp() {
        testContainer = TestAppContainer(ApplicationProvider.getApplicationContext())
    }

    @After
    fun tearDown() {
        testContainer.close()
    }

    private fun setContent() {
        composeRule.setContent {
            MyApplicationTheme { AppNavHost(container = testContainer.container) }
        }
    }

    private fun leftOf(tag: String): Float =
        composeRule.onNodeWithTag(tag).fetchSemanticsNode().boundsInRoot.left

    private fun textLayout(tag: String, label: String): TextLayoutResult {
        val node = composeRule.onNode(
            hasText(label) and hasAnyAncestor(hasTestTag(tag)),
            useUnmergedTree = true,
        ).fetchSemanticsNode()
        val results = mutableListOf<TextLayoutResult>()
        node.config[SemanticsActions.GetTextLayoutResult].action?.invoke(results)
        return results.first()
    }

    private fun assertTextFits(layout: TextLayoutResult, maxLines: Int, label: String) {
        assertTrue("$label: строк ${layout.lineCount}", layout.lineCount in 1..maxLines)
        assertFalse("$label: текст превысил maxLines", layout.didOverflowHeight)
        val maxWidth = layout.layoutInput.constraints.maxWidth.toFloat()
        for (line in 0 until layout.lineCount) {
            assertFalse("$label: строка $line обрезана", layout.isLineEllipsized(line))
            val lineWidth = layout.getLineRight(line) - layout.getLineLeft(line)
            assertTrue(
                "$label: строка $line шире $maxWidth ($lineWidth)",
                lineWidth <= maxWidth + 1f,
            )
        }
    }

    @Test
    fun bottomNavigationHasR81Order() {
        setContent()

        assertTrue(leftOf("nav_today") < leftOf("nav_exercises"))
        assertTrue(leftOf("nav_exercises") < leftOf("nav_machines"))
        assertTrue(leftOf("nav_machines") < leftOf("nav_rules"))
        assertTrue(leftOf("nav_rules") < leftOf("nav_more"))
    }

    @Test
    fun bottomNavigationShowsIconsInsteadOfLetterStubs() {
        setContent()

        listOf("Т", "У", "С", "П", "Е").forEach { letter ->
            composeRule.onNodeWithText(letter).assertDoesNotExist()
        }
    }

    @Test
    fun bottomNavigationLabelsStaySingleLineAt100PercentAnd360dp() {
        composeRule.setContent {
            MyApplicationTheme {
                Box(modifier = Modifier.requiredWidth(360.dp)) {
                    AppNavHost(container = testContainer.container)
                }
            }
        }

        listOf(
            "nav_today" to "Тренировки",
            "nav_exercises" to "Упражнения",
            "nav_machines" to "Тренажёры",
            "nav_rules" to "Правила",
            "nav_more" to "Ещё",
        ).forEach { (tag, label) ->
            val layout = textLayout(tag, label)
            assertEquals("$label: число строк", 1, layout.lineCount)
            assertTextFits(layout, maxLines = 1, label = label)
        }
    }

    @Test
    fun moreOpensCompletedWorkouts() {
        setContent()

        composeRule.onNodeWithTag("nav_more").performClick()
        composeRule.onNodeWithText("Завершённые тренировки").performClick()
        composeRule.onNodeWithText("Завершённых тренировок пока нет.").assertIsDisplayed()

        composeRule.onNodeWithContentDescription("Назад").performClick()
        composeRule.onNodeWithText("Завершённые тренировки").assertIsDisplayed()
    }

    @Test
    fun moreOpensProgress() {
        setContent()

        composeRule.onNodeWithTag("nav_more").performClick()
        composeRule.onNodeWithTag("more_progress").assertIsDisplayed().performClick()
        composeRule.onNodeWithText("Нужно хотя бы одно завершённое упражнение.")
            .assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Назад").performClick()
        composeRule.onNodeWithTag("more_completed").assertIsDisplayed()
        composeRule.onNodeWithTag("more_data").assertIsDisplayed()
    }

    @Test
    fun moreOpensDataAndNavigatesBack() {
        setContent()

        composeRule.onNodeWithTag("nav_more").performClick()
        composeRule.onNodeWithText("Данные").assertIsDisplayed().performClick()
        composeRule.onNodeWithText("Все данные хранятся на устройстве.").assertIsDisplayed()

        composeRule.onNodeWithContentDescription("Назад").performClick()
        composeRule.onNodeWithText("Прогресс").assertIsDisplayed()
    }
}
