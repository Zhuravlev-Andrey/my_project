package com.example.myapplication.ui.program

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performCustomAccessibilityActionWithLabel
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.dp
import com.example.myapplication.domain.history.ExerciseHistoryEntry
import com.example.myapplication.domain.history.HistorySet
import com.example.myapplication.domain.model.SetKind
import com.example.myapplication.domain.program.WorkoutDetail
import com.example.myapplication.domain.program.WorkoutExerciseItem
import com.example.myapplication.domain.program.WorkoutSummary
import com.example.myapplication.domain.workout.OpenSessionInfo
import com.example.myapplication.ui.theme.MyApplicationTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import kotlin.math.abs

@OptIn(ExperimentalTestApi::class)
class WorkoutListScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    private fun setContent(
        uiState: WorkoutListUiState,
        openSession: OpenSessionInfo? = null,
        onEditExercise: (Long, Long) -> Unit = { _, _ -> },
        onRemoveExercise: (Long) -> Unit = {},
        onDeleteWorkout: (Long) -> Unit = {},
        onMoveWorkout: (Long, Int) -> Unit = { _, _ -> },
        onMoveExercise: (Long, Int) -> Unit = { _, _ -> },
    ) {
        composeRule.setContent {
            MyApplicationTheme {
                WorkoutListScreen(
                    uiState = uiState,
                    openSession = openSession,
                    message = null,
                    onMessageShown = {},
                    onStartWorkout = {},
                    onContinueSession = {},
                    onDeleteOpenSession = {},
                    onSelectWorkout = {},
                    onCreateWorkout = {},
                    onRenameWorkout = { _, _ -> },
                    onDeleteWorkout = onDeleteWorkout,
                    onMoveWorkout = onMoveWorkout,
                    onSetCurrentWorkout = {},
                    onAddExercise = {},
                    onEditExercise = onEditExercise,
                    onRemoveExercise = onRemoveExercise,
                    onMoveExercise = onMoveExercise,
                    exerciseHistory = uiState.exerciseHistory,
                )
            }
        }
    }

    private fun twoWorkoutsState() = WorkoutListUiState(
        workouts = listOf(
            WorkoutSummary(
                id = 10,
                name = "A",
                position = 1,
                exerciseCount = 1,
                isCurrent = true,
            ),
            WorkoutSummary(
                id = 20,
                name = "B",
                position = 2,
                exerciseCount = 1,
                isCurrent = false,
            ),
        ),
        selectedWorkoutId = 10,
        selectedWorkout = WorkoutDetail(
            id = 10,
            name = "A",
            position = 1,
            isCurrent = true,
            exercises = emptyList(),
        ),
    )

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

        val fab = composeRule.onNodeWithTag("workout_create_fab")
            .assertIsDisplayed()
            .assertHasClickAction()
        val bounds = fab.fetchSemanticsNode().boundsInRoot
        assertTrue("FAB должен быть круглым", abs(bounds.width - bounds.height) < 1f)
        composeRule.onNodeWithContentDescription("Создать тренировку").assertIsDisplayed()
        composeRule.onNodeWithText("+").assertDoesNotExist()
        composeRule.onNodeWithText("Создать тренировку").assertDoesNotExist()
        composeRule.onNodeWithText("Добавить тренировку").assertDoesNotExist()
    }

    @Test
    fun selectedNonCurrentWorkoutShowsStartButton() {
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
                    WorkoutSummary(
                        id = 20,
                        name = "B",
                        position = 2,
                        exerciseCount = 0,
                        isCurrent = false,
                    ),
                ),
                selectedWorkoutId = 20,
                selectedWorkout = WorkoutDetail(
                    id = 20,
                    name = "B",
                    position = 2,
                    isCurrent = false,
                    exercises = emptyList(),
                ),
            ),
        )

        composeRule.onNodeWithText("Начать тренировку").assertIsDisplayed()
    }

    @Test
    fun selectedWorkoutShowsStartWhenOpenSessionBelongsToAnotherWorkout() {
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
                    WorkoutSummary(
                        id = 20,
                        name = "B",
                        position = 2,
                        exerciseCount = 1,
                        isCurrent = false,
                    ),
                ),
                selectedWorkoutId = 20,
                selectedWorkout = WorkoutDetail(
                    id = 20,
                    name = "B",
                    position = 2,
                    isCurrent = false,
                    exercises = emptyList(),
                ),
            ),
            openSession = OpenSessionInfo(
                id = 5,
                workoutId = 10,
                workoutName = "A",
                localDate = "2026-12-20",
            ),
        )

        composeRule.onNodeWithText("Начать тренировку").assertIsDisplayed()
        composeRule.onNodeWithText("Продолжить «A»").assertDoesNotExist()
    }

    @Test
    fun selectedWorkoutShowsContinueForItsOpenSession() {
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
                    exercises = emptyList(),
                ),
            ),
            openSession = OpenSessionInfo(
                id = 5,
                workoutId = 10,
                workoutName = "A",
                localDate = "2026-12-20",
            ),
        )

        composeRule.onNodeWithText("Продолжить «A»").assertIsDisplayed()
        composeRule.onNodeWithText("Начать тренировку").assertDoesNotExist()
    }

    @Test
    fun selectedWorkoutShowsStartButtonInBottomAndAddAboveExercises() {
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

        val start = composeRule.onNodeWithTag("workout_start_button")
            .assertIsDisplayed()
            .assertHeightIsAtLeast(56.dp)
            .fetchSemanticsNode().boundsInRoot
        val add = composeRule.onNodeWithTag("workout_add_exercise_button")
            .assertIsDisplayed()
            .fetchSemanticsNode().boundsInRoot
        val exercise = composeRule.onNodeWithText("1. Жим лёжа")
            .assertIsDisplayed()
            .fetchSemanticsNode().boundsInRoot
        assertTrue(add.bottom <= exercise.top)
        assertTrue(exercise.bottom <= start.top)
    }

    @Test
    fun selectedChipShowsDragHandle() {
        setContent(twoWorkoutsState())

        composeRule.onNodeWithTag("workout_drag_handle", useUnmergedTree = true)
            .assertIsDisplayed()
        composeRule.onAllNodesWithTag("workout_drag_handle", useUnmergedTree = true)
            .assertCountEquals(1)
    }

    @Test
    fun chipsTalkBackActionsMoveWorkout() {
        val moves = mutableListOf<Pair<Long, Int>>()
        setContent(
            uiState = twoWorkoutsState(),
            onMoveWorkout = { id, offset -> moves += id to offset },
        )

        composeRule.onNode(hasText("B") and hasClickAction())
            .performCustomAccessibilityActionWithLabel("Переместить «B» левее")
        composeRule.onNode(hasText("A") and hasClickAction())
            .performCustomAccessibilityActionWithLabel("Переместить «A» правее")

        assertEquals(listOf(20L to -1, 10L to 1), moves)
    }

    @Test
    fun longPressDragMovesChipHorizontally() {
        val moves = mutableListOf<Pair<Long, Int>>()
        setContent(
            uiState = twoWorkoutsState(),
            onMoveWorkout = { id, offset -> moves += id to offset },
        )

        composeRule.onNode(hasText("B") and hasClickAction()).performTouchInput {
            down(center)
            advanceEventTime(1_000)
            moveBy(Offset(-20f, 0f))
            moveBy(Offset(-(72.dp.toPx() + 20f), 0f))
            up()
        }

        assertEquals(listOf(20L to -1), moves)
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

        composeRule.onNode(hasText("A") and hasClickAction()).assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Текущая тренировка").assertIsDisplayed()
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

        composeRule.onNodeWithContentDescription("Меню упражнения Жим лёжа").performClick()
        composeRule.onNodeWithText("Редактировать").assertIsDisplayed().performClick()
        assertEquals(10L, editedWorkoutId)
        assertEquals(2L, editedExerciseId)

        composeRule.onNodeWithContentDescription("Меню упражнения Жим лёжа").performClick()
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

        composeRule.onNodeWithContentDescription("Меню тренировки").performClick()

        composeRule.onNodeWithText("Переименовать").assertIsDisplayed()
        composeRule.onNodeWithText("Удалить").assertIsDisplayed()
        composeRule.onNodeWithText("Выше").assertDoesNotExist()
        composeRule.onNodeWithText("Ниже").assertDoesNotExist()
        composeRule.onNodeWithText("Сделать текущей").assertDoesNotExist()
    }

    @Test
    fun workoutDeleteDialogExplainsHistoryIsKept() {
        var deletedWorkoutId = 0L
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
            onDeleteWorkout = { deletedWorkoutId = it },
        )

        composeRule.onNodeWithContentDescription("Меню тренировки").performClick()
        composeRule.onNodeWithText("Удалить").performClick()

        composeRule.onNodeWithText("Удалить тренировку?").assertIsDisplayed()
        composeRule.onNodeWithText(
            "Тренировка будет удалена. История завершённых тренировок сохранится.",
        ).assertIsDisplayed()
        composeRule.onNodeWithText("Отмена").assertIsDisplayed().assertHeightIsAtLeast(48.dp)
        composeRule.onNodeWithText("Удалить")
            .assertIsDisplayed()
            .assertHeightIsAtLeast(48.dp)
            .performClick()
        assertEquals(10L, deletedWorkoutId)
    }

    @Test
    fun unfinishedSessionReminderCanBePostponed() {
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
            openSession = OpenSessionInfo(
                id = 5,
                workoutId = 10,
                workoutName = "A",
                localDate = "2000-01-01",
            ),
        )

        composeRule.onNodeWithText("Незавершённая тренировка").assertIsDisplayed()
        composeRule.onNodeWithText("Позже").performClick()
        composeRule.onNodeWithText("Незавершённая тренировка").assertDoesNotExist()
        composeRule.onNodeWithText("Продолжить «A»").assertIsDisplayed()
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

    @Test
    fun exerciseCardsShowDragHandleAndNoHint() {
        setContent(
            uiState = WorkoutListUiState(
                workouts = listOf(
                    WorkoutSummary(
                        id = 10,
                        name = "A",
                        position = 1,
                        exerciseCount = 2,
                        isCurrent = true,
                    ),
                ),
                selectedWorkoutId = 10,
                selectedWorkout = WorkoutDetail(
                    id = 10,
                    name = "A",
                    position = 1,
                    isCurrent = true,
                    exercises = listOf(
                        WorkoutExerciseItem(
                            id = 5,
                            exerciseId = 2,
                            name = "Жим лёжа",
                            position = 1,
                            progressionRuleName = null,
                        ),
                        WorkoutExerciseItem(
                            id = 6,
                            exerciseId = 3,
                            name = "Тяга",
                            position = 2,
                            progressionRuleName = null,
                        ),
                    ),
                ),
            ),
        )

        composeRule.onNodeWithTag("exercise_drag_handle_5", useUnmergedTree = true)
            .assertIsDisplayed()
        composeRule.onNodeWithTag("exercise_drag_handle_6", useUnmergedTree = true)
            .assertIsDisplayed()
        composeRule.onNodeWithText("Удерживайте", substring = true).assertDoesNotExist()
    }

    @Test
    fun exerciseTalkBackActionsMoveExercise() {
        val moves = mutableListOf<Pair<Long, Int>>()
        setContent(
            uiState = WorkoutListUiState(
                workouts = listOf(
                    WorkoutSummary(
                        id = 10,
                        name = "A",
                        position = 1,
                        exerciseCount = 2,
                        isCurrent = true,
                    ),
                ),
                selectedWorkoutId = 10,
                selectedWorkout = WorkoutDetail(
                    id = 10,
                    name = "A",
                    position = 1,
                    isCurrent = true,
                    exercises = listOf(
                        WorkoutExerciseItem(
                            id = 5,
                            exerciseId = 2,
                            name = "Жим лёжа",
                            position = 1,
                            progressionRuleName = null,
                        ),
                        WorkoutExerciseItem(
                            id = 6,
                            exerciseId = 3,
                            name = "Тяга",
                            position = 2,
                            progressionRuleName = null,
                        ),
                    ),
                ),
            ),
            onMoveExercise = { id, offset -> moves += id to offset },
        )

        composeRule.onNodeWithTag("exercise_card_6")
            .performCustomAccessibilityActionWithLabel("Переместить «Тяга» выше")

        assertEquals(listOf(6L to -1), moves)
    }

    @Test
    fun longPressDragMovesExerciseCard() {
        val moves = mutableListOf<Pair<Long, Int>>()
        setContent(
            uiState = WorkoutListUiState(
                workouts = listOf(
                    WorkoutSummary(
                        id = 10,
                        name = "A",
                        position = 1,
                        exerciseCount = 2,
                        isCurrent = true,
                    ),
                ),
                selectedWorkoutId = 10,
                selectedWorkout = WorkoutDetail(
                    id = 10,
                    name = "A",
                    position = 1,
                    isCurrent = true,
                    exercises = listOf(
                        WorkoutExerciseItem(
                            id = 5,
                            exerciseId = 2,
                            name = "Жим лёжа",
                            position = 1,
                            progressionRuleName = null,
                        ),
                        WorkoutExerciseItem(
                            id = 6,
                            exerciseId = 3,
                            name = "Тяга",
                            position = 2,
                            progressionRuleName = null,
                        ),
                    ),
                ),
            ),
            onMoveExercise = { id, offset -> moves += id to offset },
        )

        composeRule.onNodeWithTag("exercise_card_6").performTouchInput {
            down(center)
            advanceEventTime(1_000)
            moveBy(Offset(0f, -20f))
            moveBy(Offset(0f, -(72.dp.toPx() + 20f)))
            up()
        }

        assertEquals(listOf(6L to -1), moves)
    }
}

class WorkoutDetailScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    private fun setContent(
        workout: WorkoutDetail?,
        onDeleteWorkout: () -> Unit = {},
    ) {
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
                    onDeleteWorkout = onDeleteWorkout,
                )
            }
        }
    }

    @Test
    fun workoutDetailDeleteDialogExplainsHistoryIsKept() {
        var deleted = false
        setContent(
            workout = WorkoutDetail(
                id = 1,
                name = "A",
                position = 1,
                isCurrent = true,
                exercises = emptyList(),
            ),
            onDeleteWorkout = { deleted = true },
        )

        composeRule.onNodeWithText("Удалить тренировку").performClick()

        composeRule.onNodeWithText("Удалить тренировку?").assertIsDisplayed()
        composeRule.onNodeWithText(
            "Тренировка будет удалена. История завершённых тренировок сохранится.",
        ).assertIsDisplayed()
        composeRule.onNodeWithText("Удалить").performClick()
        assertTrue(deleted)
    }

    @Test
    fun emptyWorkoutShowsHint() {
        setContent(
            WorkoutDetail(
                id = 1,
                name = "A",
                position = 1,
                isCurrent = true,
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
