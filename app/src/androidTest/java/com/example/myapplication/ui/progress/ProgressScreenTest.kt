package com.example.myapplication.ui.progress

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import com.example.myapplication.domain.progression.BodyWeightEntry
import com.example.myapplication.domain.progression.BodyWeightOverview
import com.example.myapplication.domain.progression.ChartPoint
import com.example.myapplication.domain.progression.ExerciseProgress
import com.example.myapplication.domain.progression.MaxEntry
import com.example.myapplication.domain.progression.ProgressionExercise
import org.junit.Rule
import org.junit.Test

class ProgressScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    private fun setContent(uiState: ProgressUiState) {
        composeRule.setContent {
            ProgressScreen(uiState = uiState, onBack = {}, onSelectExercise = {})
        }
    }

    @Test
    fun showsCurrentMaxAndHistory() {
        setContent(
            ProgressUiState(
                exercises = listOf(ProgressionExercise(id = 1, name = "Жим лёжа")),
                selectedExerciseId = 1,
                progress = ExerciseProgress(
                    exerciseId = 1,
                    exerciseName = "Жим лёжа",
                    currentMaxKg = 102.5,
                    maxHistory = listOf(
                        MaxEntry(id = 2, weightKg = 102.5, gridPosition = 2, setOn = 3000),
                        MaxEntry(id = 1, weightKg = 100.0, gridPosition = 1, setOn = 1000),
                    ),
                    chartPoints = listOf(
                        ChartPoint("2026-11-01", 100.0),
                        ChartPoint("2026-11-15", 102.5),
                    ),
                ),
            ),
        )

        composeRule.onNodeWithText("Текущий максимум: 102.5 кг").assertIsDisplayed()
        composeRule.onNodeWithText("История максимумов").assertIsDisplayed()
        composeRule.onNodeWithText("2026-11-01").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("График максимума", substring = true)
            .assertIsDisplayed()
    }

    @Test
    fun showsBodyWeightBlock() {
        setContent(
            ProgressUiState(
                bodyWeight = BodyWeightOverview(
                    last = BodyWeightEntry(weightKg = 80.0, localDate = "2026-12-12"),
                    history = listOf(BodyWeightEntry(weightKg = 80.0, localDate = "2026-12-12")),
                ),
            ),
        )

        composeRule.onNodeWithText("Вес тела").assertIsDisplayed()
        composeRule.onNodeWithText("Последний: 80 кг").assertIsDisplayed()
    }

    @Test
    fun emptyStateWhenNoExercises() {
        setContent(ProgressUiState(exercises = emptyList()))

        composeRule.onNodeWithText("Нужно хотя бы одно завершённое упражнение.")
            .assertIsDisplayed()
    }
}
