package com.example.myapplication.ui.program

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.example.myapplication.domain.history.ExerciseHistoryEntry
import com.example.myapplication.domain.history.HistorySet
import com.example.myapplication.domain.model.SetKind
import com.example.myapplication.domain.program.WorkoutDetail
import com.example.myapplication.domain.program.WorkoutExerciseItem
import com.example.myapplication.domain.program.WorkoutSummary
import com.example.myapplication.ui.theme.MyApplicationTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import kotlin.math.abs

class WorkoutListScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    private fun setContent(
        uiState: WorkoutListUiState,
        onEditExercise: (Long, Long) -> Unit = { _, _ -> },
        onRemoveExercise: (Long) -> Unit = {},
    ) {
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
                    onEditExercise = onEditExercise,
                    onRemoveExercise = onRemoveExercise,
                    onMoveExercise = { _, _ -> },
                    exerciseHistory = uiState.exerciseHistory,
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
    fun tappingExerciseShowsMachineAndRuleWithoutEditingOrHistory() {
        var editedExerciseId = 0L
        setContent(
            uiState = WorkoutListUiState(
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
                            machineName = "Жим Смита",
                        ),
                    ),
                ),
            ),
            onEditExercise = { _, exerciseId -> editedExerciseId = exerciseId },
        )

        composeRule.onNodeWithText("История подходов").assertDoesNotExist()
        composeRule.onNodeWithText("1. Жим лёжа").assertIsDisplayed()
        composeRule.onNodeWithText("Правило прогрессии: Базовое").assertDoesNotExist()
        composeRule.onNodeWithText("Тренажёр: Жим Смита").assertDoesNotExist()

        composeRule.onNodeWithText("1. Жим лёжа").performClick()

        composeRule.onNodeWithText("Правило прогрессии: Базовое").assertIsDisplayed()
        composeRule.onNodeWithText("Тренажёр: Жим Смита").assertIsDisplayed()
        composeRule.onNodeWithText("История подходов").assertDoesNotExist()
        assertEquals(0L, editedExerciseId)
    }

    @Test
    fun exerciseEllipsisShowsEditAndRemoveActions() {
        var editedWorkoutId = 0L
        var editedExerciseId = 0L
        var removedExerciseId = 0L
        setContent(
            uiState = WorkoutListUiState(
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
                            machineName = "Жим Смита",
                        ),
                    ),
                ),
            ),
            onEditExercise = { workoutId, exerciseId ->
                editedWorkoutId = workoutId
                editedExerciseId = exerciseId
            },
            onRemoveExercise = { removedExerciseId = it },
        )

        composeRule.onNodeWithText("Убрать").assertDoesNotExist()

        composeRule.onAllNodesWithText("⋯")[1].performClick()
        composeRule.onNodeWithText("Редактировать").assertIsDisplayed().performClick()
        assertEquals(10L, editedWorkoutId)
        assertEquals(2L, editedExerciseId)

        composeRule.onAllNodesWithText("⋯")[1].performClick()
        composeRule.onNodeWithText("Убрать").assertIsDisplayed().performClick()
        assertEquals(5L, removedExerciseId)
    }

    @Test
    fun workoutEllipsisShowsOnlyRenameAndDelete() {
        setContent(
            uiState = WorkoutListUiState(
                workouts = listOf(
                    WorkoutSummary(
                        id = 10,
                        name = "A",
                        position = 1,
                        exerciseCount = 0,
                        isCurrent = true,
                    ),
                ),
                selectedWorkoutId = 10,
            ),
        )

        composeRule.onAllNodesWithText("⋯")[0].performClick()

        composeRule.onNodeWithText("Переименовать").assertIsDisplayed()
        composeRule.onNodeWithText("Удалить").assertIsDisplayed()
        composeRule.onNodeWithText("Выше").assertDoesNotExist()
        composeRule.onNodeWithText("Ниже").assertDoesNotExist()
        composeRule.onNodeWithText("Сделать текущей").assertDoesNotExist()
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
                            machineName = "Жим Смита",
                        ),
                    ),
                ),
            ),
        )

        composeRule.onNodeWithText("1. Жим лёжа").assertIsDisplayed()
        composeRule.onNodeWithText("Правило прогрессии: Базовое").assertDoesNotExist()
        composeRule.onNodeWithText("Тренажёр: Жим Смита").assertDoesNotExist()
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
