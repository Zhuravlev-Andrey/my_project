package com.example.myapplication.ui.navigation

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import com.example.myapplication.support.TestAppContainer
import com.example.myapplication.ui.theme.MyApplicationTheme
import org.junit.After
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

    @Test
    fun bottomNavigationHasR81Order() {
        setContent()

        assertTrue(leftOf("nav_today") < leftOf("nav_exercises"))
        assertTrue(leftOf("nav_exercises") < leftOf("nav_machines"))
        assertTrue(leftOf("nav_machines") < leftOf("nav_rules"))
        assertTrue(leftOf("nav_rules") < leftOf("nav_more"))
    }

    @Test
    fun moreOpensCompletedWorkouts() {
        setContent()

        composeRule.onNodeWithTag("nav_more").performClick()
        composeRule.onNodeWithText("Завершённые тренировки").performClick()
        composeRule.onNodeWithText("Завершённых тренировок пока нет.").assertIsDisplayed()

        composeRule.onNodeWithText("Назад").performClick()
        composeRule.onNodeWithText("Завершённые тренировки").assertIsDisplayed()
    }

    @Test
    fun moreOpensDataAndNavigatesBack() {
        setContent()

        composeRule.onNodeWithTag("nav_more").performClick()
        composeRule.onNodeWithText("Данные").assertIsDisplayed().performClick()
        composeRule.onNodeWithText("Все данные хранятся на устройстве.").assertIsDisplayed()

        composeRule.onNodeWithText("Назад").performClick()
        composeRule.onNodeWithText("Прогресс").assertIsDisplayed()
    }
}
