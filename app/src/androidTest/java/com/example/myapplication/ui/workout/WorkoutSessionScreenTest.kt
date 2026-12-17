package com.example.myapplication.ui.workout

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.example.myapplication.domain.model.ExerciseStatus
import com.example.myapplication.domain.model.SetKind
import com.example.myapplication.domain.progression.WeightRecommendation
import com.example.myapplication.domain.history.ExerciseHistoryEntry
import com.example.myapplication.domain.history.HistorySet
import com.example.myapplication.domain.workout.RuleRowView
import com.example.myapplication.domain.workout.SessionExerciseView
import com.example.myapplication.domain.workout.SessionSetView
import com.example.myapplication.domain.workout.WorkoutSession
import com.example.myapplication.ui.theme.MyApplicationTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class WorkoutSessionScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    private fun session(hasWeightGrid: Boolean = true) = WorkoutSession(
        id = 1,
        workoutName = "A",
        startedAt = 1000,
        finishedAt = null,
        localDate = "2026-12-11",
        exercises = listOf(
            SessionExerciseView(
                id = 10,
                exerciseId = 5,
                name = "Жим лёжа",
                position = 1,
                description = "",
                status = null,
                skipped = false,
                replacedExerciseId = null,
                restSeconds = 60,
                machineId = 1,
                baseWeightKg = 7.0,
                maxWeightKg = 40.0,
                ruleName = "Базовое",
                ruleRows = listOf(
                    RuleRowView(
                        id = 30,
                        setNumber = 1,
                        percent = 70.0,
                        reps = 8,
                        kind = SetKind.CALCULATED,
                        plannedWeightKg = 35.0,
                    ),
                ),
                sets = emptyList(),
                pastWeights = listOf(33.0),
                hasWeightGrid = hasWeightGrid,
            ),
        ),
    )

    private fun setContent(
        onSave: (SessionExerciseView, RuleRowView, Double, Int, Long?) -> Unit = { _, _, _, _, _ -> },
        exerciseHistory: Map<Long, List<ExerciseHistoryEntry>> = emptyMap(),
        recommendations: Map<Long, WeightRecommendation> = emptyMap(),
        hasWeightGrid: Boolean = true,
        sessionOverride: WorkoutSession? = null,
        focusedExerciseId: Long? = null,
    ) {
        composeRule.setContent {
            MyApplicationTheme {
                WorkoutSessionScreen(
                    uiState = WorkoutSessionUiState(
                        session = sessionOverride ?: session(hasWeightGrid),
                        loading = false,
                        focusedExerciseId = focusedExerciseId,
                    ),
                    message = null,
                    exercises = emptyList(),
                    restStartedAt = null,
                    restSeconds = null,
                    pendingBodyWeight = false,
                    exerciseHistory = exerciseHistory,
                    recommendations = recommendations,
                    onMessageShown = {},
                    onSaveSet = onSave,
                    onSaveMax = { _, _ -> },
                    onAddSet = {},
                    onCompleteExercise = { _, _ -> },
                    onSkipExercise = {},
                    onNextExercise = {},
                    onAddExercise = {},
                    onReplaceExercise = { _, _ -> },
                    onApplyRecommendation = {},
                    onRejectRecommendation = { _, _ -> },
                    onFinish = {},
                    onSaveBodyWeight = {},
                    onSkipBodyWeight = {},
                    onStopRest = {},
                    onBack = {},
                )
            }
        }
    }

    @Test
    fun showsRecommendationWithActions() {
        setContent(
            recommendations = mapOf(
                10L to WeightRecommendation.Raise(
                    currentMaxKg = 40.0,
                    recommendedMaxKg = 42.5,
                    successes = 2,
                ),
            ),
        )

        composeRule.onNodeWithText(
            "Следующий максимальный вес: 42.5 кг вместо 40 кг.",
        ).assertIsDisplayed()
        composeRule.onNodeWithText("Применить").assertIsDisplayed()
        composeRule.onNodeWithText("Отклонить").assertIsDisplayed()
    }

    @Test
    fun showsExerciseAndRuleRow() {
        setContent()

        composeRule.onNodeWithText("Жим лёжа").assertIsDisplayed()
        composeRule.onNodeWithText("Правило: Базовое").assertIsDisplayed()
        composeRule.onNodeWithText("Добавить подход").assertIsDisplayed()
        composeRule.onNodeWithText("Завершить упражнение").assertIsDisplayed()
    }

    @Test
    fun showsOnlyCurrentExercisePage() {
        val base = session()
        val twoExercises = base.copy(
            exercises = base.exercises + base.exercises.first().copy(
                id = 11,
                exerciseId = 6,
                name = "Тяга",
                position = 2,
            ),
        )
        setContent(sessionOverride = twoExercises, focusedExerciseId = 10)

        composeRule.onNodeWithText("Упражнение 1 из 2").assertIsDisplayed()
        composeRule.onNodeWithText("Жим лёжа").assertIsDisplayed()
        composeRule.onNodeWithText("Тяга").assertDoesNotExist()
    }

    @Test
    fun showsBaseWeightHintAndPastWeights() {
        setContent()

        composeRule.onNodeWithText(
            "У тренажёра базовый вес 7 кг; сетка указана без него",
        ).assertIsDisplayed()
        composeRule.onNodeWithText("Прошлые веса: 33").assertIsDisplayed()
    }

    @Test
    fun saveInvokesCallback() {
        var savedExerciseId = 0L
        setContent(onSave = { exercise, _, _, _, _ -> savedExerciseId = exercise.id })

        composeRule.onNodeWithText("Сохранить").performClick()

        assertEquals(10L, savedExerciseId)
    }

    @Test
    fun showsStatusChipText() {
        val base = session()
        setContent(
            sessionOverride = base.copy(
                exercises = base.exercises.map {
                    it.copy(status = ExerciseStatus.NORMAL, skipped = false)
                },
            ),
        )

        composeRule.onNodeWithText("норма").assertIsDisplayed()
    }

    @Test
    fun showsSkippedChipAndAddExerciseAction() {
        val base = session()
        setContent(
            sessionOverride = base.copy(
                exercises = base.exercises.map { it.copy(skipped = true) },
            ),
        )

        composeRule.onNodeWithText("пропущено").assertIsDisplayed()
        composeRule.onNodeWithText("Завершить тренировку").assertDoesNotExist()
        composeRule.onNodeWithText("Завершить упражнение").assertDoesNotExist()
        composeRule.onNodeWithText("Добавить упражнение").assertIsDisplayed()
    }

    @Test
    fun savedSetIsLockedUntilUpdatePressed() {
        var savedWeight = 0.0
        var savedReps = 0
        var savedSetId: Long? = null
        val base = session()
        val withSavedSet = base.copy(
            exercises = base.exercises.map {
                it.copy(
                    sets = listOf(
                        SessionSetView(
                            id = 7,
                            progressionRuleRowId = 30,
                            setNumber = 1,
                            kind = SetKind.CALCULATED,
                            targetReps = 8,
                            plannedPercent = 70.0,
                            plannedWeightKg = 35.0,
                            weightKg = 35.0,
                            reps = 8,
                        ),
                    ),
                )
            },
        )
        setContent(
            sessionOverride = withSavedSet,
            onSave = { _, _, weight, reps, setId ->
                savedWeight = weight
                savedReps = reps
                savedSetId = setId
            },
        )

        composeRule.onNodeWithTag("set_weight_1").assertIsNotEnabled()
        composeRule.onNodeWithTag("set_reps_1").assertIsNotEnabled()
        composeRule.onNodeWithText("Обновить").performClick()

        composeRule.onNodeWithTag("set_weight_1").assertIsEnabled()
        composeRule.onNodeWithTag("set_reps_1").assertIsEnabled()
        composeRule.onNodeWithText("Сохранить").performClick()

        assertEquals(35.0, savedWeight, 0.0001)
        assertEquals(8, savedReps)
        assertEquals(7L, savedSetId)
    }

    @Test
    fun showsMaxWeightAndEditAction() {
        setContent()

        composeRule.onNodeWithText("Изменить максимальный вес").assertIsDisplayed()
    }

    @Test
    fun showsExerciseHistory() {
        setContent(
            exerciseHistory = mapOf(
                10L to listOf(
                    ExerciseHistoryEntry(
                        sessionId = 2,
                        localDate = "2026-12-10",
                        startedAt = 1000,
                        status = null,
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
            ),
        )

        composeRule.onNodeWithText("История подходов").assertIsDisplayed()
        composeRule.onNodeWithText("2026-12-10").assertIsDisplayed()
        composeRule.onNodeWithText("Подход 1: 100 кг × 8").assertIsDisplayed()
    }

    @Test
    fun showsWarningWhenRuleHasNoWeightGrid() {
        setContent(hasWeightGrid = false)

        composeRule.onNodeWithText(
            "У тренажёра нет сетки весов — расчёт весов и рекомендации недоступны",
        ).assertIsDisplayed()
    }
}
