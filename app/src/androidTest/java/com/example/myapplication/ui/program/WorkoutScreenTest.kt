package com.example.myapplication.ui.program

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithText
import com.example.myapplication.domain.history.CompletedSessionSummary
import com.example.myapplication.domain.program.Program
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
                    onSelectProgram = {},
                    onCreateProgram = {},
                    onRenameProgram = { _, _ -> },
                    onDeleteProgram = {},
                    onCreateWorkout = {},
                    onWorkoutClick = {},
                    onHistorySessionClick = {},
                    onRenameWorkout = { _, _ -> },
                    onDeleteWorkout = {},
                    onMoveWorkout = { _, _ -> },
                    onSetCurrentWorkout = {},
                )
            }
        }
    }

    @Test
    fun emptyProgramsStateShowsCreateAction() {
        setContent(WorkoutListUiState())

        composeRule.onNodeWithText("Создать программу").assertIsDisplayed()
    }

    @Test
    fun contentShowsProgramAndWorkout() {        setContent(
            WorkoutListUiState(
                programs = listOf(Program(1, "Фулбади", currentWorkoutId = 10, workoutCount = 1)),
                selectedProgramId = 1,
                workouts = listOf(
                    WorkoutSummary(
                        id = 10,
                        planId = 1,
                        name = "A",
                        position = 1,
                        exerciseCount = 2,
                        isCurrent = true,
                    ),
                ),
            ),
        )

        composeRule.onAllNodesWithText("Фулбади").onFirst().assertIsDisplayed()
        composeRule.onNodeWithText("A").assertIsDisplayed()
        composeRule.onNodeWithText("2 упражнения · текущая").assertIsDisplayed()
    }

    @Test
    fun showsCompletedSessions() {
        setContent(
            WorkoutListUiState(
                programs = listOf(Program(1, "Фулбади", currentWorkoutId = 10, workoutCount = 1)),
                selectedProgramId = 1,
                completedSessions = listOf(
                    CompletedSessionSummary(100, "A", "2026-12-10", 1000),
                ),
            ),
        )

        composeRule.onNodeWithText("Завершённые тренировки").assertIsDisplayed()
        composeRule.onNodeWithText("2026-12-10").assertIsDisplayed()
    }

    @Test
    fun showsEmptyCompletedState() {
        setContent(
            WorkoutListUiState(
                programs = listOf(Program(1, "Фулбади", currentWorkoutId = 10, workoutCount = 1)),
                selectedProgramId = 1,
            ),
        )

        composeRule.onNodeWithText("Завершённых тренировок пока нет.").assertIsDisplayed()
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
                planId = 1,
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
                planId = 1,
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
