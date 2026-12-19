package com.example.myapplication.ui.components

import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertWidthIsAtLeast
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import com.example.myapplication.domain.catalog.Exercise
import com.example.myapplication.ui.theme.MyApplicationTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class ExercisePickerRowTest {
    @get:Rule
    val composeRule = createComposeRule()

    private fun exercise(ruleName: String? = "Базовое") = Exercise(
        id = 1,
        machineId = 1,
        machineName = "Жим Смита",
        name = "Жим лёжа",
        technique = null,
        restSeconds = 90,
        progressionRuleId = ruleName?.let { 1 },
        progressionRuleName = ruleName,
    )

    private fun setContent(
        exercise: Exercise = exercise(),
        onAddClick: () -> Unit = {},
        onClick: () -> Unit = {},
    ) {
        composeRule.setContent {
            MyApplicationTheme {
                ExercisePickerRow(
                    exercise = exercise,
                    onAddClick = onAddClick,
                    onClick = onClick,
                )
            }
        }
    }

    @Test
    fun showsNameMachineRuleAndRoundAddAction() {
        setContent()

        composeRule.onNodeWithText("Жим лёжа").assertIsDisplayed()
        composeRule.onNodeWithText("Тренажёр: Жим Смита").assertIsDisplayed()
        composeRule.onNodeWithText("Правило: Базовое").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Добавить упражнение «Жим лёжа»")
            .assertIsDisplayed()
            .assertWidthIsAtLeast(48.dp)
            .assertHeightIsAtLeast(48.dp)
    }

    @Test
    fun rowWithoutRuleShowsPlaceholder() {
        setContent(exercise = exercise(ruleName = null))

        composeRule.onNodeWithText("Правило: без правила").assertIsDisplayed()
    }

    @Test
    fun addButtonCallsOnlyAdd() {
        var added = 0
        var opened = 0
        setContent(onAddClick = { added += 1 }, onClick = { opened += 1 })

        composeRule.onNodeWithContentDescription("Добавить упражнение «Жим лёжа»")
            .performClick()

        assertEquals(1, added)
        assertEquals(0, opened)
    }

    @Test
    fun rowClickCallsOnlyOpen() {
        var added = 0
        var opened = 0
        setContent(onAddClick = { added += 1 }, onClick = { opened += 1 })

        composeRule.onNodeWithTag("exercise_picker_row_1").performClick()

        assertEquals(0, added)
        assertEquals(1, opened)
    }
}
