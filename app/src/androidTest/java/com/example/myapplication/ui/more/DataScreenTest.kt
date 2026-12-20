package com.example.myapplication.ui.more

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.example.myapplication.ui.theme.MyApplicationTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class DataScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    private fun setContent(
        completedSessionsCount: Int = 2,
        onClearCompletedSessions: () -> Unit = {},
        onClearBodyWeights: () -> Unit = {},
        onResetProgress: () -> Unit = {},
        onBack: () -> Unit = {},
    ) {
        composeRule.setContent {
            MyApplicationTheme {
                DataScreen(
                    completedSessionsCount = completedSessionsCount,
                    message = null,
                    onMessageShown = {},
                    onClearCompletedSessions = onClearCompletedSessions,
                    onClearBodyWeights = onClearBodyWeights,
                    onResetProgress = onResetProgress,
                    onBack = onBack,
                )
            }
        }
    }

    @Test
    fun showsLocalStorageAndCleanupActionsWithoutExportButtons() {
        setContent()

        composeRule.onNodeWithText("Данные").assertIsDisplayed()
        composeRule.onNodeWithText("Все данные хранятся на устройстве.").assertIsDisplayed()
        composeRule.onNodeWithText("Экспорт и импорт появятся после MVP.").assertIsDisplayed()
        composeRule.onNodeWithText("Очистить завершённые тренировки").assertIsDisplayed()
        composeRule.onNodeWithText("Очистить вес тела").assertIsDisplayed()
        composeRule.onNodeWithText("Сбросить прогресс").assertIsDisplayed()
        composeRule.onNodeWithText("Экспорт").assertDoesNotExist()
        composeRule.onNodeWithText("Импорт").assertDoesNotExist()
    }

    @Test
    fun clearCompletedShowsWarningWithCountAndCanBeCancelled() {
        var calls = 0
        setContent(completedSessionsCount = 3, onClearCompletedSessions = { calls += 1 })

        composeRule.onNodeWithText("Очистить завершённые тренировки").performClick()

        composeRule.onNodeWithText("Очистить завершённые тренировки?").assertIsDisplayed()
        composeRule.onNodeWithText("количество: 3", substring = true).assertIsDisplayed()
        composeRule.onNodeWithText("Отмена").performClick()
        assertEquals(0, calls)
        composeRule.onNodeWithText("Очистить завершённые тренировки?").assertDoesNotExist()
    }

    @Test
    fun clearCompletedConfirmsWithSingleClick() {
        var calls = 0
        setContent(onClearCompletedSessions = { calls += 1 })

        composeRule.onNodeWithText("Очистить завершённые тренировки").performClick()
        composeRule.onNodeWithText("Очистить").performClick()

        assertEquals(1, calls)
    }

    @Test
    fun clearBodyWeightsAsksConfirmation() {
        var calls = 0
        setContent(onClearBodyWeights = { calls += 1 })

        composeRule.onNodeWithText("Очистить вес тела").performClick()
        composeRule.onNodeWithText("Очистить вес тела?").assertIsDisplayed()
        composeRule.onNodeWithText("Очистить").performClick()

        assertEquals(1, calls)
    }

    @Test
    fun resetProgressAsksConfirmation() {
        var calls = 0
        setContent(onResetProgress = { calls += 1 })

        composeRule.onNodeWithText("Сбросить прогресс").performClick()
        composeRule.onNodeWithText("Сбросить прогресс?").assertIsDisplayed()
        composeRule.onNodeWithText("Сбросить").performClick()

        assertEquals(1, calls)
    }

    @Test
    fun backInvokesCallback() {
        var backCalls = 0
        setContent(onBack = { backCalls += 1 })

        composeRule.onNodeWithContentDescription("Назад").performClick()

        assertEquals(1, backCalls)
    }
}
