package com.example.myapplication.ui.catalog

import android.content.Context
import android.content.res.Configuration
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.example.myapplication.domain.catalog.Machine
import com.example.myapplication.domain.catalog.ProgressionRuleRow
import com.example.myapplication.domain.catalog.ProgressionRuleSummary
import com.example.myapplication.domain.history.ExerciseHistoryEntry
import com.example.myapplication.domain.history.HistorySet
import com.example.myapplication.domain.model.SetKind
import androidx.test.core.app.ApplicationProvider
import com.example.myapplication.ui.theme.MyApplicationTheme
import java.util.Locale
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class ExerciseDetailScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    private fun ruContext(): Context {
        val base = ApplicationProvider.getApplicationContext<Context>()
        val config = Configuration(base.resources.configuration).apply {
            setLocale(Locale.forLanguageTag("ru"))
        }
        return base.createConfigurationContext(config)
    }

    private fun setContentWithRu(content: @Composable () -> Unit) {
        val context = ruContext()
        composeRule.setContent {
            CompositionLocalProvider(LocalContext provides context) {
                MyApplicationTheme { content() }
            }
        }
    }

    private fun setContent(
        isNew: Boolean,
        history: List<ExerciseHistoryEntry> = emptyList(),
        onDelete: () -> Unit = {},
    ) {
        setContentWithRu {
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
                history = history,
                message = null,
                onMessageShown = {},
                onBack = {},
                onNameChange = {},
                onTechniqueChange = {},
                onRestSecondsChange = {},
                onMachineChange = {},
                onRuleChange = {},
                onSave = {},
                onDelete = onDelete,
            )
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
    fun deleteConfirmationExplainsHistoryIsKept() {
        var deleted = false
        setContent(isNew = false, onDelete = { deleted = true })

        composeRule.onNodeWithText("Удалить").performClick()

        composeRule.onNodeWithText("Удалить упражнение?").assertIsDisplayed()
        composeRule.onNodeWithText(
            "Упражнение будет удалено из справочника и тренировок. " +
                "История тренировок сохранится.",
        ).assertIsDisplayed()
        composeRule.onAllNodesWithText("Удалить")[1].performClick()
        assertTrue(deleted)
    }

    @Test
    fun existingExerciseShowsHistoryAtBottom() {
        setContent(
            isNew = false,
            history = listOf(
                ExerciseHistoryEntry(
                    sessionId = 3,
                    localDate = "2026-12-10",
                    startedAt = 1000,
                    status = null,
                    sets = listOf(
                        HistorySet(
                            setNumber = 1,
                            kind = SetKind.CALCULATED,
                            targetReps = 8,
                            plannedPercent = 70.0,
                            plannedWeightKg = 70.0,
                            weightKg = 70.0,
                            reps = 8,
                        ),
                    ),
                ),
            ),
        )

        composeRule.onNodeWithText("История подходов").assertIsDisplayed()
        composeRule.onNodeWithText("2026-12-10").assertIsDisplayed()
        composeRule.onNodeWithText("Подход 1: 70 кг × 8").assertIsDisplayed()
    }

    @Test
    fun newExerciseHasNoHistory() {
        setContent(isNew = true)

        composeRule.onNodeWithText("История подходов").assertDoesNotExist()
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

        setContentWithRu {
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

        composeRule.onNodeWithText("Жим лёжа").assertIsDisplayed()
        composeRule.onNodeWithText("Жим Смита").assertIsDisplayed()
        composeRule.onNodeWithText("2 подхода, успехов: 2").assertIsDisplayed()
        composeRule.onNodeWithText("1. 70 % · 8 повторов · обязательный").assertIsDisplayed()
    }

    @Test
    fun emptySelectorsLeadToMachinesAndRulesSections() {
        var machinesOpened = false
        var rulesOpened = false
        setContentWithRu {
            ExerciseDetailScreen(
                isNew = true,
                form = ExerciseFormState(
                    name = "Жим лёжа",
                    restSeconds = "120",
                    machineId = 0,
                    progressionRuleId = null,
                ),
                machines = emptyList(),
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
                onOpenMachines = { machinesOpened = true },
                onOpenRules = { rulesOpened = true },
            )
        }

        composeRule.onNodeWithTag("exercise_machine_selector").performClick()
        composeRule.onNodeWithText("Сначала создайте тренажёр").performClick()
        assertTrue(machinesOpened)

        composeRule.onNodeWithTag("exercise_rule_selector").performClick()
        composeRule.onNodeWithText("Правила ещё не созданы").performClick()
        assertTrue(rulesOpened)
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

        setContentWithRu {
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

        composeRule.onNodeWithText(
            "У тренажёра нет сетки весов — расчёт весов и рекомендации недоступны",
        ).assertIsDisplayed()
    }
}
