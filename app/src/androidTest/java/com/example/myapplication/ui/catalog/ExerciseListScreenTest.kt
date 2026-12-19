package com.example.myapplication.ui.catalog

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import com.example.myapplication.domain.catalog.Exercise
import com.example.myapplication.ui.theme.MyApplicationTheme
import org.junit.Rule
import org.junit.Test

class ExerciseListScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    private fun setContent(uiState: ExerciseListUiState) {
        composeRule.setContent {
            MyApplicationTheme {
                ExerciseListScreen(
                    uiState = uiState,
                    message = null,
                    onMessageShown = {},
                    onExerciseClick = {},
                    onAddClick = {},
                )
            }
        }
    }

    @Test
    fun emptyStateShowsRewrittenHint() {
        setContent(ExerciseListUiState.Empty)

        composeRule
            .onNodeWithText(
                "Здесь хранятся ваши упражнения. Создайте первое упражнение и привяжите его " +
                    "к тренажёру.",
            )
            .assertIsDisplayed()
    }

    @Test
    fun addButtonIsShown() {
        setContent(ExerciseListUiState.Empty)

        composeRule.onNodeWithText("Создать упражнение").assertIsDisplayed()
    }

    @Test
    fun listShowsExerciseLabelsWithoutRestAndHasNoInlineDelete() {
        setContent(
            ExerciseListUiState.Content(
                listOf(
                    Exercise(
                        id = 1,
                        machineId = 1,
                        machineName = "Жим Смита",
                        name = "Жим лёжа",
                        technique = null,
                        restSeconds = 90,
                        progressionRuleId = 1,
                        progressionRuleName = "Базовое",
                    ),
                    Exercise(
                        id = 2,
                        machineId = 2,
                        machineName = "Коврик",
                        name = "Планка",
                        technique = null,
                        restSeconds = 60,
                        progressionRuleId = null,
                        progressionRuleName = null,
                    ),
                ),
            ),
        )

        composeRule.onNodeWithText("Жим лёжа").assertIsDisplayed()
        composeRule.onNodeWithText("Тренажёр: Жим Смита").assertIsDisplayed()
        composeRule.onNodeWithText("Правило: Базовое").assertIsDisplayed()
        composeRule.onNodeWithText("Правило: без правила").assertIsDisplayed()
        composeRule.onNodeWithText("отдых", substring = true).assertDoesNotExist()
        composeRule.onNodeWithText("Удалить").assertDoesNotExist()
    }
}
