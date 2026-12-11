package com.example.myapplication.ui.catalog

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import com.example.myapplication.ui.theme.MyApplicationTheme
import org.junit.Rule
import org.junit.Test

class MachineDetailScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    private fun setContent(isNew: Boolean) {
        composeRule.setContent {
            MyApplicationTheme {
                MachineDetailScreen(
                    isNew = isNew,
                    form = MachineDetailFormState(name = "Жим Смита", baseWeight = "7"),
                    weightOptions = emptyList(),
                    newWeight = "",
                    weightError = null,
                    message = null,
                    onMessageShown = {},
                    onBack = {},
                    onNameChange = {},
                    onBaseWeightChange = {},
                    onNoteChange = {},
                    onSave = {},
                    onNewWeightChange = {},
                    onAddWeight = {},
                    onUpdateWeight = { _, _ -> },
                    onDeleteWeight = {},
                    onMoveWeight = { _, _ -> },
                    onDeleteMachine = {},
                )
            }
        }
    }

    @Test
    fun newMachineShowsGridHint() {
        setContent(isNew = true)

        composeRule.onNodeWithText("Название").assertIsDisplayed()
        composeRule.onNodeWithText("Сохраните тренажёр, чтобы добавить ступени.").assertIsDisplayed()
    }

    @Test
    fun savedMachineShowsEmptyGridHint() {
        setContent(isNew = false)

        composeRule
            .onNodeWithText("Сетка пуста. Добавьте ступень — без неё расчёт веса недоступен.")
            .assertIsDisplayed()
    }
}
