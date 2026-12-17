package com.example.myapplication.ui.program

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import com.example.myapplication.domain.program.WorkoutDetail
import com.example.myapplication.domain.program.WorkoutExerciseItem
import com.example.myapplication.domain.program.WorkoutSummary
import com.example.myapplication.ui.theme.MyApplicationTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import kotlin.math.abs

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
    fun emptyStateShowsRewrittenHintCentered() {
        setContent(WorkoutListUiState())

        val text = "Здесь будут ваши тренировки. Создайте первую, чтобы подобрать упражнения " +
            "и начать занятия."
        val node = composeRule.onNodeWithText(text)
        node.assertIsDisplayed()
        val root = composeRule.onRoot().fetchSemanticsNode().boundsInRoot
        val bounds = node.fetchSemanticsNode().boundsInRoot
        assertTrue(abs(bounds.center.x - root.center.x) < 80f)
        assertTrue(abs(bounds.center.y - root.center.y) < 200f)
        assertTrue(bounds.top > root.height * 0.25f)
    }

    @Test
    fun emptyStateShowsCreateWorkoutFab() {
        setContent(WorkoutListUiState())

        composeRule.onNodeWithText("Создать тренировку").assertIsDisplayed()
        composeRule.onNodeWithTag("workout_create_fab").assertDoesNotExist()
    }

    @Test
    fun existingWorkoutsShowRoundPlusFab() {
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

        composeRule.onNodeWithTag("workout_create_fab").assertIsDisplayed()
        composeRule.onNodeWithText("+").assertIsDisplayed()
        composeRule.onNodeWithText("Создать тренировку").assertDoesNotExist()
        composeRule.onNodeWithText("Добавить тренировку").assertDoesNotExist()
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
        composeRule.onNodeWithText("Добавить упражнение").assertIsDisplayed()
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
        composeRule.onNodeWithText("Добавить упражнение").assertIsDisplayed()
    }
}
