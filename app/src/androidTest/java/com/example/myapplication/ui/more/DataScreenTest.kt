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

    @Test
    fun showsLocalStorageTextsWithoutExportButtons() {
        composeRule.setContent {
            MyApplicationTheme {
                DataScreen(onBack = {})
            }
        }

        composeRule.onNodeWithText("Данные").assertIsDisplayed()
        composeRule.onNodeWithText("Все данные хранятся на устройстве.").assertIsDisplayed()
        composeRule.onNodeWithText("Экспорт и импорт появятся после MVP.").assertIsDisplayed()
        composeRule.onNodeWithText("Экспорт").assertDoesNotExist()
        composeRule.onNodeWithText("Импорт").assertDoesNotExist()
    }

    @Test
    fun backInvokesCallback() {
        var backCalls = 0
        composeRule.setContent {
            MyApplicationTheme {
                DataScreen(onBack = { backCalls += 1 })
            }
        }

        composeRule.onNodeWithContentDescription("Назад").performClick()

        assertEquals(1, backCalls)
    }
}
