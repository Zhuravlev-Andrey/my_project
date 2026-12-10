package com.example.myapplication.ui.catalog

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import com.example.myapplication.domain.catalog.Machine
import com.example.myapplication.ui.theme.MyApplicationTheme
import org.junit.Rule
import org.junit.Test

class MachineListScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    private fun setContent(uiState: MachineListUiState) {
        composeRule.setContent {
            MyApplicationTheme {
                MachineListScreen(
                    uiState = uiState,
                    formState = MachineFormState(),
                    showForm = false,
                    onAddClick = {},
                    onDismissForm = {},
                    onNameChange = {},
                    onBaseWeightChange = {},
                    onNoteChange = {},
                    onSave = {},
                )
            }
        }
    }

    @Test
    fun emptyStateShowsHint() {
        setContent(MachineListUiState.Empty)

        composeRule.onNodeWithText("Пока нет тренажёров. Добавьте первый.").assertIsDisplayed()
    }

    @Test
    fun contentStateShowsMachine() {
        setContent(
            MachineListUiState.Content(
                listOf(Machine(id = 1, name = "Жим Смита", baseWeightKg = 7.0, note = null)),
            ),
        )

        composeRule.onNodeWithText("Жим Смита").assertIsDisplayed()
        composeRule.onNodeWithText("база 7 кг").assertIsDisplayed()
    }

    @Test
    fun addButtonIsShown() {
        setContent(MachineListUiState.Empty)

        composeRule.onNodeWithText("Добавить").assertIsDisplayed()
    }
}
