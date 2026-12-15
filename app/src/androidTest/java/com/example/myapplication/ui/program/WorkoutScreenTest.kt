package com.example.myapplication.ui.program

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import com.example.myapplication.domain.program.WorkoutDetail
import com.example.myapplication.domain.program.WorkoutExerciseItem
import com.example.myapplication.domain.program.WorkoutSummary
import com.example.myapplication.ui.theme.MyApplicationTheme
import org.junit.Rule
import org.junit.Test

class WorkoutListScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    private fun setContent(uiState: WorkoutListUiState) {
        composeRule.setContent {
            MyApplicationTheme {
                WorkoutListScreen(
                    uiState = uiState,
                    openSession = null,
                    message = null,
                    onMessageShown = {},
                    onStartWorkout = {},
                    onContinueSession = {},
                    onDeleteOpenSession = {},
                    onSelectWorkout = {},
                    onCreateWorkout = {},
                    onRenameWorkout = { _, _ -> },
                    onDeleteWorkout = {},
                    onMoveWorkout = { _, _ -> },
                    onSetCurrentWorkout = {},
                    onAddExercise = {},
                    onEditExercise = { _, _ -> },
                    onRemoveExercise = {},
                    onMoveExercise = { _, _ -> },
                )
            }
        }
    }

    @Test
    fun emptyStateShowsHint() {
        setContent(WorkoutListUiState())

        composeRule.onNodeWithText("Пока нет тренировок. Создайте первую.").assertIsDisplayed()
    }

    @Test
    fun chipsShowCurrentIndicator() {
        setContent(
            WorkoutListUiState(
                workouts = listOf(
                    WorkoutSummary(
                        id = 10,
                        name = "A",
                        position = 1,
                        exerciseCount = 1,
                        isCurrent = true,
                    ),
                ),
                selectedWorkoutId = 10,
            ),
        )

        composeRule.onNodeWithText("● A").assertIsDisplayed()
    }

    @Test
    fun selectedWorkoutShowsExercises() {
        setContent(
            WorkoutListUiState(
                workouts = listOf(
                    WorkoutSummary(
                        id = 10,
                        name = "A",
                        position = 1,
                        exerciseCount = 1,
                        isCurrent = true,
                    ),
                ),
                selectedWorkoutId = 10,
                selectedWorkout = WorkoutDetail(
                    id = 10,
                    name = "A",
                    position = 1,
                    isCurrent = true,
                    hasSessions = false,
                    exercises = listOf(
                        WorkoutExerciseItem(
                            id = 5,
                            exerciseId = 2,
                            name = "Жим лёжа",
                            position = 1,
                            progressionRuleName = "Базовое",
                        ),
                    ),
                ),
            ),
        )

        composeRule.onNodeWithText("1. Жим лёжа").assertIsDisplayed()
        composeRule.onNodeWithText("Базовое").assertIsDisplayed()
    }
}

class WorkoutDetailScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    private fun setContent(workout: WorkoutDetail?) {
        composeRule.setContent {
            MyApplicationTheme {
                WorkoutDetailScreen(
                    workout = workout,
                    form = WorkoutDetailFormState(name = workout?.name.orEmpty()),
                    message = null,
                    onMessageShown = {},
                    onBack = {},
                    onNameChange = {},
                    onSaveName = {},
                    onAddExercise = {},
                    onEditExercise = {},
                    onRemoveExercise = {},
                    onMoveExercise = { _, _ -> },
                    onDeleteWorkout = {},
                )
            }
        }
    }

    @Test
    fun emptyWorkoutShowsHint() {
        setContent(
            WorkoutDetail(
                id = 1,
                name = "A",
                position = 1,
                isCurrent = true,
                hasSessions = false,
                exercises = emptyList(),
            ),
        )

        composeRule.onNodeWithText(
            "Добавьте упражнения из справочника или создайте новое.",
        ).assertIsDisplayed()
    }

    @Test
    fun workoutShowsExercisesWithRuleName() {
        setContent(
            WorkoutDetail(
                id = 1,
                name = "A",
                position = 1,
                isCurrent = true,
                hasSessions = false,
                exercises = listOf(
                    WorkoutExerciseItem(
                        id = 5,
                        exerciseId = 2,
                        name = "Жим лёжа",
                        position = 1,
                        progressionRuleName = "Базовое",
                    ),
                ),
            ),
        )

        composeRule.onNodeWithText("1. Жим лёжа").assertIsDisplayed()
        composeRule.onNodeWithText("Базовое").assertIsDisplayed()
    }
}
