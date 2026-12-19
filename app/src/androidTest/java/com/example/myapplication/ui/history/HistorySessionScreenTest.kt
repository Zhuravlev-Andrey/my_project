package com.example.myapplication.ui.history

import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.unit.dp
import com.example.myapplication.domain.history.HistoryExercise
import com.example.myapplication.domain.history.HistorySession
import com.example.myapplication.domain.history.HistorySet
import com.example.myapplication.domain.model.ExerciseStatus
import com.example.myapplication.domain.model.SetKind
import com.example.myapplication.ui.theme.MyApplicationTheme
import org.junit.Rule
import org.junit.Test

class HistorySessionScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    private fun session() = HistorySession(
        id = 1,
        workoutName = "A",
        localDate = "2026-12-10",
        startedAt = 1000,
        finishedAt = 2000,
        exercises = listOf(
            HistoryExercise(
                id = 10,
                exerciseId = 5,
                name = "Жим лёжа",
                position = 1,
                description = "Тяжело",
                status = ExerciseStatus.NORMAL,
                skipped = false,
                sets = listOf(
                    HistorySet(
                        setNumber = 1,
                        kind = SetKind.CALCULATED,
                        targetReps = 8,
                        plannedPercent = 70.0,
                        plannedWeightKg = 100.0,
                        weightKg = 100.0,
                        reps = 8,
                    ),
                ),
            ),
        ),
    )

    @Test
    fun showsSnapshotDetails() {
        composeRule.setContent {
            MyApplicationTheme {
                HistorySessionScreen(
                    uiState = HistorySessionUiState(session = session(), loading = false),
                    onBack = {},
                )
            }
        }

        composeRule.onNodeWithText("Жим лёжа").assertIsDisplayed()
        composeRule.onNodeWithText("2026-12-10").assertIsDisplayed()
        composeRule.onNodeWithText("Тяжело").assertIsDisplayed()
        composeRule.onNodeWithText("Факт: 100 кг × 8").assertIsDisplayed()
        composeRule.onNodeWithText("норма").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Статус: норма")
            .assertIsDisplayed()
            .assertHeightIsAtLeast(32.dp)
    }

    @Test
    fun showsMissingState() {
        composeRule.setContent {
            MyApplicationTheme {
                HistorySessionScreen(
                    uiState = HistorySessionUiState(session = null, loading = false),
                    onBack = {},
                )
            }
        }

        composeRule.onNodeWithText("Тренировка не найдена").assertIsDisplayed()
    }
}
