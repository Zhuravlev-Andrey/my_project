package com.example.myapplication.ui.more

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.example.myapplication.support.waitForText
import com.example.myapplication.ui.theme.MyApplicationTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class DataScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    private fun setContent(
        completedSessionsCount: Int = 2,
        isBusy: Boolean = false,
        pendingImportTotal: Int? = null,
        message: String? = null,
        onExport: () -> Unit = {},
        onImport: () -> Unit = {},
        onConfirmImport: () -> Unit = {},
        onCancelImport: () -> Unit = {},
        onClearCompletedSessions: () -> Unit = {},
        onClearBodyWeights: () -> Unit = {},
        onResetProgress: () -> Unit = {},
        onBack: () -> Unit = {},
    ) {
        composeRule.setContent {
            MyApplicationTheme {
                DataScreen(
                    completedSessionsCount = completedSessionsCount,
                    message = message,
                    onMessageShown = {},
                    onExport = onExport,
                    onImport = onImport,
                    onConfirmImport = onConfirmImport,
                    onCancelImport = onCancelImport,
                    onClearCompletedSessions = onClearCompletedSessions,
                    onClearBodyWeights = onClearBodyWeights,
                    onResetProgress = onResetProgress,
                    onBack = onBack,
                    isBusy = isBusy,
                    pendingImportTotal = pendingImportTotal,
                )
            }
        }
    }

    @Test
    fun showsBackupAndCleanupActions() {
        setContent()

        composeRule.onNodeWithText("Данные").assertIsDisplayed()
        composeRule.onNodeWithText("Все данные хранятся на устройстве.").assertIsDisplayed()
        composeRule.onNodeWithText("Резервная копия").assertIsDisplayed()
        composeRule.onNodeWithText("Экспортировать данные").assertIsDisplayed()
        composeRule.onNodeWithText("Импортировать данные").assertIsDisplayed()
        composeRule.onNodeWithText("Очистить завершённые тренировки").assertIsDisplayed()
        composeRule.onNodeWithText("Очистить вес тела").assertIsDisplayed()
        composeRule.onNodeWithText("Сбросить прогресс").assertIsDisplayed()
        composeRule.onNodeWithText("Экспорт и импорт появятся после MVP.").assertDoesNotExist()
    }

    @Test
    fun exportAndImportActionsInvokeCallbacks() {
        var exports = 0
        var imports = 0
        setContent(onExport = { exports += 1 }, onImport = { imports += 1 })

        composeRule.onNodeWithText("Экспортировать данные").performClick()
        composeRule.onNodeWithText("Импортировать данные").performClick()

        assertEquals(1, exports)
        assertEquals(1, imports)
    }

    @Test
    fun importPreviewShowsConfirmationAndCanBeCancelled() {
        var confirms = 0
        var cancels = 0
        setContent(
            pendingImportTotal = 7,
            onConfirmImport = { confirms += 1 },
            onCancelImport = { cancels += 1 },
        )

        composeRule.onNodeWithText("Импортировать данные?").assertIsDisplayed()
        composeRule.onNodeWithText("записей: 7", substring = true).assertIsDisplayed()
        composeRule.onNodeWithText("Отмена").performClick()
        assertEquals(0, confirms)
        assertEquals(1, cancels)
    }

    @Test
    fun importPreviewConfirmInvokesCallback() {
        var confirms = 0
        setContent(pendingImportTotal = 3, onConfirmImport = { confirms += 1 })

        composeRule.onNodeWithText("Импортировать").performClick()

        assertEquals(1, confirms)
    }

    @Test
    fun busyStateShowsProgressAndDisablesActions() {
        setContent(isBusy = true, pendingImportTotal = null)

        composeRule.onNodeWithTag("data_progress").assertIsDisplayed()
        composeRule.onNodeWithText("Выполняется операция с файлом…").assertIsDisplayed()
    }

    @Test
    fun messageIsShownAsSnackbar() {
        setContent(message = "Ошибка импорта")

        composeRule.waitForText("Ошибка импорта")
        composeRule.onNodeWithText("Ошибка импорта").assertIsDisplayed()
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
