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
                    message = null,
                    onMessageShown = {},
                    onMachineClick = {},
                    onAddClick = {},
                )
            }
        }
    }

    @Test
    fun emptyStateShowsHint() {
        setContent(MachineListUiState.Empty)

        composeRule
            .onNodeWithText(
                "Здесь хранятся тренажёры и их сетки весов. Добавьте первый тренажёр, чтобы " +
                    "создавать упражнения.",
            )
            .assertIsDisplayed()
    }

    @Test
    fun contentStateShowsMachineWithoutBaseWeight() {
        setContent(
            MachineListUiState.Content(
                listOf(
                    Machine(id = 1, name = "Жим Смита", baseWeightKg = 7.0, note = "настройка сиденья"),
                ),
            ),
        )

        composeRule.onNodeWithText("Жим Смита").assertIsDisplayed()
        composeRule.onNodeWithText("настройка сиденья").assertIsDisplayed()
        composeRule.onNodeWithText("база 7 кг").assertDoesNotExist()
    }

    @Test
    fun addButtonIsShown() {
        setContent(MachineListUiState.Empty)

        composeRule.onNodeWithText("Создать тренажёр").assertIsDisplayed()
    }

    @Test
    fun listHasNoInlineDelete() {
        setContent(
            MachineListUiState.Content(
                listOf(Machine(id = 1, name = "Жим Смита", baseWeightKg = 7.0, note = null)),
            ),
        )

        composeRule.onNodeWithText("Удалить").assertDoesNotExist()
    }
}
