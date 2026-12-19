package com.example.myapplication.ui.program

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.example.myapplication.domain.catalog.Exercise
import com.example.myapplication.ui.theme.MyApplicationTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class ExercisePickerScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val exercises = listOf(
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
    )

    private fun setContent(
        onExerciseClick: (Long) -> Unit = {},
        onAddExercise: (Long) -> Unit = {},
        onCreateNew: () -> Unit = {},
    ) {
        composeRule.setContent {
            MyApplicationTheme {
                ExercisePickerScreen(
                    exercises = exercises,
                    message = null,
                    onMessageShown = {},
                    onBack = {},
                    onExerciseClick = onExerciseClick,
                    onAddExercise = onAddExercise,
                    onCreateNew = onCreateNew,
                )
            }
        }
    }

    @Test
    fun showsExerciseLabelsAndCreateNew() {
        setContent()

        composeRule.onNodeWithText("Выбрать упражнение").assertIsDisplayed()
        composeRule.onNodeWithText("Жим лёжа").assertIsDisplayed()
        composeRule.onNodeWithText("Тренажёр: Жим Смита").assertIsDisplayed()
        composeRule.onNodeWithText("Правило: Базовое").assertIsDisplayed()
        composeRule.onNodeWithText("Правило: без правила").assertIsDisplayed()
        composeRule.onNodeWithText("Создать упражнение").assertIsDisplayed()
    }

    @Test
    fun addButtonAddsAndRowOpensExercise() {
        var addedId = 0L
        var openedId = 0L
        setContent(
            onExerciseClick = { openedId = it },
            onAddExercise = { addedId = it },
        )

        composeRule.onNodeWithContentDescription("Добавить упражнение «Жим лёжа»")
            .performClick()
        assertEquals(1L, addedId)
        assertEquals(0L, openedId)

        composeRule.onNodeWithTag("exercise_picker_row_1").performClick()
        assertEquals(1L, addedId)
        assertEquals(1L, openedId)
    }
}
