package com.example.myapplication.ui.catalog

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import com.example.myapplication.domain.catalog.Machine
import com.example.myapplication.domain.catalog.ProgressionRuleRow
import com.example.myapplication.domain.catalog.ProgressionRuleSummary
import com.example.myapplication.domain.model.SetKind
import com.example.myapplication.ui.theme.MyApplicationTheme
import org.junit.Rule
import org.junit.Test

class ExerciseDetailScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    private fun setContent(isNew: Boolean) {
        composeRule.setContent {
            MyApplicationTheme {
                ExerciseDetailScreen(
                    isNew = isNew,
                    form = ExerciseFormState(
                        name = "Жим лёжа",
                        restSeconds = "120",
                        machineId = 1,
                        progressionRuleId = null,
                    ),
                    machines = listOf(Machine(1, "Жим Смита", 7.0, null)),
                    rules = emptyList(),
                    message = null,
                    onMessageShown = {},
                    onBack = {},
                    onNameChange = {},
                    onTechniqueChange = {},
                    onRestSecondsChange = {},
                    onMachineChange = {},
                    onRuleChange = {},
                    onSave = {},
                    onDelete = {},
                )
            }
        }
    }

    @Test
    fun newExerciseShowsNoDeleteAction() {
        setContent(isNew = true)

        composeRule.onNodeWithText("Удалить").assertDoesNotExist()
    }

    @Test
    fun existingExerciseShowsDeleteAction() {
        setContent(isNew = false)

        composeRule.onNodeWithText("Удалить").assertIsDisplayed()
    }

    @Test
    fun ruleSummaryIsShownUnderSelector() {
        val rule = ProgressionRuleSummary(
            id = 1,
            name = "Базовое",
            successesRequired = 2,
            rows = listOf(
                ProgressionRuleRow(1, 70.0, 8, SetKind.REQUIRED),
                ProgressionRuleRow(2, 100.0, 6, SetKind.CALCULATED),
            ),
        )

        composeRule.setContent {
            MyApplicationTheme {
                ExerciseDetailScreen(
                    isNew = false,
                    form = ExerciseFormState(
                        name = "Жим лёжа",
                        restSeconds = "120",
                        machineId = 1,
                        progressionRuleId = 1,
                    ),
                    machines = listOf(Machine(1, "Жим Смита", 7.0, null)),
                    rules = listOf(rule),
                    message = null,
                    onMessageShown = {},
                    onBack = {},
                    onNameChange = {},
                    onTechniqueChange = {},
                    onRestSecondsChange = {},
                    onMachineChange = {},
                    onRuleChange = {},
                    onSave = {},
                    onDelete = {},
                )
            }
        }

        composeRule.onNodeWithText("Жим лёжа").assertIsDisplayed()
        composeRule.onNodeWithText("Жим Смита").assertIsDisplayed()
        composeRule.onNodeWithText("Подходов: 2, успехов: 2").assertIsDisplayed()
        composeRule.onNodeWithText("1. 70 % · 8 повторов · обязательный").assertIsDisplayed()
    }

    @Test
    fun warnsWhenRuleSelectedForMachineWithoutWeightGrid() {
        val rule = ProgressionRuleSummary(
            id = 1,
            name = "Базовое",
            successesRequired = 2,
            rows = listOf(
                ProgressionRuleRow(1, 70.0, 8, SetKind.REQUIRED),
                ProgressionRuleRow(2, 100.0, 6, SetKind.CALCULATED),
            ),
        )

        composeRule.setContent {
            MyApplicationTheme {
                ExerciseDetailScreen(
                    isNew = false,
                    form = ExerciseFormState(
                        name = "Жим лёжа",
                        restSeconds = "120",
                        machineId = 1,
                        progressionRuleId = 1,
                    ),
                    machines = listOf(Machine(1, "Жим Смита", 7.0, null)),
                    rules = listOf(rule),
                    weightOptions = emptyList(),
                    message = null,
                    onMessageShown = {},
                    onBack = {},
                    onNameChange = {},
                    onTechniqueChange = {},
                    onRestSecondsChange = {},
                    onMachineChange = {},
                    onRuleChange = {},
                    onSave = {},
                    onDelete = {},
                )
            }
        }

        composeRule.onNodeWithText(
            "У тренажёра нет сетки весов — расчёт весов и рекомендации недоступны",
        ).assertIsDisplayed()
    }
}
