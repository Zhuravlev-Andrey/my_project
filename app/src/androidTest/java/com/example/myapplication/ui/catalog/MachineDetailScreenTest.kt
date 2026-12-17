package com.example.myapplication.ui.catalog

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performImeAction
import androidx.compose.ui.test.performTextReplacement
import com.example.myapplication.domain.catalog.WeightOption
import com.example.myapplication.ui.theme.MyApplicationTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class MachineDetailScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    private fun setContent(
        isNew: Boolean,
        weightOptions: List<WeightOption> = emptyList(),
        onUpdateWeight: (Long, String) -> Unit = { _, _ -> },
    ) {
        composeRule.setContent {
            MyApplicationTheme {
                MachineDetailScreen(
                    isNew = isNew,
                    form = MachineDetailFormState(name = "Жим Смита", baseWeight = "7"),
                    weightOptions = weightOptions,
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
                    onUpdateWeight = onUpdateWeight,
                    onDeleteWeight = {},
                    onDeleteMachine = {},
                )
            }
        }
    }

    @Test
    fun newMachineShowsNoDeleteAction() {
        setContent(isNew = true)

        composeRule.onNodeWithText("Удалить").assertDoesNotExist()
    }

    @Test
    fun existingMachineShowsDeleteAction() {
        setContent(isNew = false)

        composeRule.onNodeWithText("Удалить").assertIsDisplayed()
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

    @Test
    fun baseWeightIsOptionalInForm() {
        setContent(isNew = false)

        composeRule.onNodeWithText("Базовый вес, кг (необязательно)").assertIsDisplayed()
    }

    @Test
    fun stepHasNoOkAndNoManualReorderButtons() {
        setContent(
            isNew = false,
            weightOptions = listOf(WeightOption(id = 1, machineId = 1, valueKg = 20.0, position = 1)),
        )

        composeRule.onNodeWithText("OK").assertDoesNotExist()
        composeRule.onNodeWithText("Выше").assertDoesNotExist()
        composeRule.onNodeWithText("Ниже").assertDoesNotExist()
    }

    @Test
    fun stepValueSavesOnImeDone() {
        var updated: Pair<Long, String>? = null
        setContent(
            isNew = false,
            weightOptions = listOf(WeightOption(id = 1, machineId = 1, valueKg = 20.0, position = 1)),
            onUpdateWeight = { id, value -> updated = id to value },
        )
        composeRule.onNodeWithText("20").performClick()
        composeRule.onNodeWithText("20").performTextReplacement("22")
        composeRule.onNodeWithText("22").performImeAction()
        composeRule.waitForIdle()

        assertEquals(1L to "22", updated)
    }

    @Test
    fun stepValueSavesOnFocusLoss() {
        var updated: Pair<Long, String>? = null
        setContent(
            isNew = false,
            weightOptions = listOf(WeightOption(id = 1, machineId = 1, valueKg = 20.0, position = 1)),
            onUpdateWeight = { id, value -> updated = id to value },
        )
        val field = composeRule.onNodeWithText("20")
        field.performClick()
        field.performTextReplacement("22")
        composeRule.onNodeWithText("7").performClick()
        composeRule.waitForIdle()

        assertEquals(1L to "22", updated)
    }
}
