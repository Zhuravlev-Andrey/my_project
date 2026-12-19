package com.example.myapplication.ui.progression

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import com.example.myapplication.ui.theme.MyApplicationTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import kotlin.math.abs

class RuleListScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    private fun setContent() {
        composeRule.setContent {
            MyApplicationTheme {
                RuleListScreen(
                    rules = emptyList(),
                    onCreate = {},
                    onOpen = {},
                )
            }
        }
    }

    @Test
    fun rootListHasNoBackAndHasCreateFab() {
        setContent()

        composeRule.onNodeWithContentDescription("Назад").assertDoesNotExist()
        composeRule.onNodeWithText("Создать правило").assertIsDisplayed()
    }

    @Test
    fun emptyDescriptionIsCenteredAndRewritten() {
        setContent()

        val text = "Здесь настраиваются правила прогрессии. Создайте первое правило, чтобы " +
            "упражнения подсказывали, когда повышать вес."
        val node = composeRule.onNodeWithText(text)
        node.assertIsDisplayed()
        val root = composeRule.onRoot().fetchSemanticsNode().boundsInRoot
        val bounds = node.fetchSemanticsNode().boundsInRoot
        assertTrue(abs(bounds.center.x - root.center.x) < 80f)
        assertTrue(abs(bounds.center.y - root.center.y) < 200f)
        assertTrue(bounds.top > root.height * 0.25f)
    }
}
