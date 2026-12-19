package com.example.myapplication.ui.progression

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import com.example.myapplication.ui.theme.MyApplicationTheme
import org.junit.Rule
import org.junit.Test

class RuleDetailScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    private fun setContent(isNew: Boolean) {
        composeRule.setContent {
            MyApplicationTheme {
                RuleDetailScreen(
                    isNew = isNew,
                    form = RuleFormState(name = "Базовое"),
                    message = null,
                    onMessageShown = {},
                    onBack = {},
                    onNameChange = {},
                    onSuccessesChange = {},
                    onRowChange = { _, _ -> },
                    onRowKindChange = { _, _ -> },
                    onAddRow = {},
                    onRemoveRow = {},
                    onSave = {},
                    onDelete = {},
                )
            }
        }
    }

    @Test
    fun newRuleShowsNoDeleteAction() {
        setContent(isNew = true)

        composeRule.onNodeWithText("Удалить").assertDoesNotExist()
    }

    @Test
    fun existingRuleShowsDeleteAction() {
        setContent(isNew = false)

        composeRule.onNodeWithText("Удалить").assertIsDisplayed()
    }

    @Test
    fun repsFieldShowsShortHint() {
        setContent(isNew = true)

        composeRule.onNodeWithText("Число повторов").assertIsDisplayed()
        composeRule.onNodeWithText(
            "Число повторов, которое нужно выполнить в подходе",
        ).assertDoesNotExist()
    }
}
