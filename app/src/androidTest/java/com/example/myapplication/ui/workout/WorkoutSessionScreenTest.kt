package com.example.myapplication.ui.workout

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.click
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performImeAction
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeLeft
import androidx.compose.ui.test.swipeRight
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.example.myapplication.domain.catalog.Exercise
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
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.io.ByteArrayOutputStream

class WorkoutSessionScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    private fun createJpeg(): ByteArray {
        val bitmap = Bitmap.createBitmap(16, 12, Bitmap.Config.ARGB_8888)
        Canvas(bitmap).drawColor(Color.rgb(40, 90, 140))
        val output = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, 80, output)
        bitmap.recycle()
        return output.toByteArray()
    }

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
                machineName = "Тренажёр",
                position = 1,
                description = "",
                status = null,
                skipped = false,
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
        restStartedAt: Long? = null,
        restSeconds: Int? = null,
        onStopRest: () -> Unit = {},
        onCompleteExercise: (Long, String) -> Unit = { _, _ -> },
        onDeleteSet: (Long, Long?, Long?) -> Unit = { _, _, _ -> },
        onSelectExercise: (Long) -> Unit = {},
        onUpdateDescription: (Long, String) -> Unit = { _, _ -> },
        onSaveMax: (SessionExerciseView, Double) -> Unit = { _, _ -> },
        pendingBodyWeight: Boolean = false,
        onSaveBodyWeight: (Double) -> Unit = {},
        onSkipBodyWeight: () -> Unit = {},
        onFinish: () -> Unit = {},
        onExercisePickerVisibleChange: (Boolean) -> Unit = {},
        onApplyRecommendation: (Long) -> Unit = {},
        onRejectRecommendation: (Long, Long) -> Unit = { _, _ -> },
        fontScale: Float = 1f,
        machinePhotos: Map<Long, ByteArray> = emptyMap(),
        statusMessage: SessionStatusMessage? = null,
        onStatusMessageShown: () -> Unit = {},
    ) {
        setContentWithCallbacks(
            onSave = onSave,
            exerciseHistory = exerciseHistory,
            recommendations = recommendations,
            hasWeightGrid = hasWeightGrid,
            sessionOverride = sessionOverride,
            focusedExerciseId = focusedExerciseId,
            restStartedAt = restStartedAt,
            restSeconds = restSeconds,
            onStopRest = onStopRest,
            onCompleteExercise = onCompleteExercise,
            onDeleteSet = onDeleteSet,
            onSelectExercise = onSelectExercise,
            onUpdateDescription = onUpdateDescription,
            onSaveMax = onSaveMax,
            pendingBodyWeight = pendingBodyWeight,
            onSaveBodyWeight = onSaveBodyWeight,
            onSkipBodyWeight = onSkipBodyWeight,
            onFinish = onFinish,
            onExercisePickerVisibleChange = onExercisePickerVisibleChange,
            onApplyRecommendation = onApplyRecommendation,
            onRejectRecommendation = onRejectRecommendation,
            fontScale = fontScale,
            machinePhotos = machinePhotos,
            statusMessage = statusMessage,
            onStatusMessageShown = onStatusMessageShown,
        )
    }

    private fun setContentWithCallbacks(
        onSave: (SessionExerciseView, RuleRowView, Double, Int, Long?) -> Unit,
        exerciseHistory: Map<Long, List<ExerciseHistoryEntry>>,
        recommendations: Map<Long, WeightRecommendation>,
        hasWeightGrid: Boolean,
        sessionOverride: WorkoutSession?,
        focusedExerciseId: Long?,
        restStartedAt: Long?,
        restSeconds: Int?,
        onStopRest: () -> Unit,
        onCompleteExercise: (Long, String) -> Unit,
        onDeleteSet: (Long, Long?, Long?) -> Unit,
        onSelectExercise: (Long) -> Unit,
        onUpdateDescription: (Long, String) -> Unit,
        onSaveMax: (SessionExerciseView, Double) -> Unit,
        pendingBodyWeight: Boolean,
        onSaveBodyWeight: (Double) -> Unit,
        onSkipBodyWeight: () -> Unit,
        onFinish: () -> Unit,
        onExercisePickerVisibleChange: (Boolean) -> Unit,
        onApplyRecommendation: (Long) -> Unit,
        onRejectRecommendation: (Long, Long) -> Unit,
        fontScale: Float,
        machinePhotos: Map<Long, ByteArray>,
        statusMessage: SessionStatusMessage?,
        onStatusMessageShown: () -> Unit,
    ) {
        composeRule.setContent {
            val density = LocalDensity.current
            CompositionLocalProvider(
                LocalDensity provides Density(density.density, fontScale),
            ) {
                MyApplicationTheme {
                    WorkoutSessionScreen(
                        uiState = WorkoutSessionUiState(
                            session = sessionOverride ?: session(hasWeightGrid),
                            loading = false,
                            focusedExerciseId = focusedExerciseId,
                            machinePhotos = machinePhotos,
                        ),
                        message = null,
                        exercises = emptyList(),
                        restStartedAt = restStartedAt,
                        restSeconds = restSeconds,
                        pendingBodyWeight = pendingBodyWeight,
                        exerciseHistory = exerciseHistory,
                        recommendations = recommendations,
                        statusMessage = statusMessage,
                        onStatusMessageShown = onStatusMessageShown,
                        onMessageShown = {},
                        onSaveSet = onSave,
                        onSaveMax = onSaveMax,
                        onAddSet = {},
                        onDeleteSet = onDeleteSet,
                        onCompleteExercise = onCompleteExercise,
                        onSkipExercise = {},
                        onAddExercise = {},
                        onSelectExercise = onSelectExercise,
                        onUpdateDescription = onUpdateDescription,
                        onApplyRecommendation = onApplyRecommendation,
                        onRejectRecommendation = onRejectRecommendation,
                        onFinish = onFinish,
                        onSaveBodyWeight = onSaveBodyWeight,
                        onSkipBodyWeight = onSkipBodyWeight,
                        onStopRest = onStopRest,
                        onBack = {},
                        onExercisePickerVisibleChange = onExercisePickerVisibleChange,
                    )
                }
            }
        }
    }

    private fun setRestContent(
        startedAt: Long,
        seconds: Int,
        haptic: HapticFeedback? = null,
    ) {
        composeRule.setContent {
            MyApplicationTheme {
                var restStartedAt by remember { mutableStateOf<Long?>(startedAt) }
                var restSeconds by remember { mutableStateOf<Int?>(seconds) }
                WorkoutSessionScreen(
                    uiState = WorkoutSessionUiState(
                        session = session(),
                        loading = false,
                        focusedExerciseId = 10,
                    ),
                    message = null,
                    exercises = emptyList(),
                    restStartedAt = restStartedAt,
                    restSeconds = restSeconds,
                    pendingBodyWeight = false,
                    exerciseHistory = emptyMap(),
                    recommendations = emptyMap(),
                    onMessageShown = {},
                    onSaveSet = { _, _, _, _, _ -> },
                    onSaveMax = { _, _ -> },
                    onAddSet = {},
                    onDeleteSet = { _, _, _ -> },
                    onCompleteExercise = { _, _ -> },
                    onSkipExercise = {},
                    onAddExercise = {},
                    onSelectExercise = {},
                    onUpdateDescription = { _, _ -> },
                    onApplyRecommendation = {},
                    onRejectRecommendation = { _, _ -> },
                    onFinish = {},
                    onSaveBodyWeight = {},
                    onSkipBodyWeight = {},
                    onStopRest = {
                        restStartedAt = null
                        restSeconds = null
                    },
                    onBack = {},
                    hapticFeedback = haptic ?: LocalHapticFeedback.current,
                )
            }
        }
    }

    @Test
    fun showsMachinePhotoThumbnailAndOpensFullScreenDialog() {
        setContent(machinePhotos = mapOf(1L to createJpeg()))

        composeRule.onNodeWithTag("machine_photo_thumbnail").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Открыть фото тренажёра: Жим лёжа")
            .assertIsDisplayed()
        composeRule.onNodeWithTag("machine_photo_thumbnail").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("machine_photo_dialog").assertIsDisplayed()
        composeRule.onNodeWithText("Закрыть").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("machine_photo_dialog").assertDoesNotExist()
    }

    @Test
    fun tappingFullScreenPhotoClosesIt() {
        setContent(machinePhotos = mapOf(1L to createJpeg()))

        composeRule.onNodeWithTag("machine_photo_thumbnail").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("machine_photo_dialog").assertIsDisplayed()
        composeRule.onNodeWithTag("machine_photo_dialog").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("machine_photo_dialog").assertDoesNotExist()
    }

    @Test
    fun hidesMachinePhotoThumbnailWhenNoPhoto() {
        setContent()

        composeRule.onNodeWithTag("machine_photo_thumbnail").assertDoesNotExist()
    }

    @Test
    fun showsMachineNameWithPhoto() {
        setContent(machinePhotos = mapOf(1L to createJpeg()))

        composeRule.onNodeWithText("Тренажёр: Тренажёр").assertIsDisplayed()
        composeRule.onNodeWithTag("machine_photo_thumbnail").assertIsDisplayed()
    }

    @Test
    fun showsMachineNameWithoutPhoto() {
        setContent()

        composeRule.onNodeWithText("Тренажёр: Тренажёр").assertIsDisplayed()
        composeRule.onNodeWithTag("machine_photo_thumbnail").assertDoesNotExist()
    }

    @Test
    fun showsRecommendationInModalDialogWithDesignActions() {
        var appliedExerciseId = 0L
        var rejected: Pair<Long, Long>? = null
        setContent(
            recommendations = mapOf(
                10L to WeightRecommendation.Raise(
                    currentMaxKg = 40.0,
                    recommendedMaxKg = 42.5,
                    successes = 2,
                ),
            ),
            onApplyRecommendation = { appliedExerciseId = it },
            onRejectRecommendation = { exerciseId, sessionExerciseId ->
                rejected = exerciseId to sessionExerciseId
            },
        )

        composeRule.onNodeWithTag("recommendation_dialog").assertIsDisplayed()
        composeRule.onNodeWithText("Следующий максимальный вес").assertIsDisplayed()
        composeRule.onNodeWithText(
            "Следующий максимальный вес: 42.5 кг вместо 40 кг.",
        ).assertIsDisplayed()
        val apply = composeRule.onNodeWithTag("recommendation_apply")
            .assertIsDisplayed()
            .assertHeightIsAtLeast(48.dp)
        val reject = composeRule.onNodeWithTag("recommendation_reject")
            .assertIsDisplayed()
            .assertHeightIsAtLeast(48.dp)

        apply.performClick()
        assertEquals(5L, appliedExerciseId)
        reject.performClick()
        assertEquals(5L to 10L, rejected)
    }

    @Test
    fun showsExerciseAndRuleRow() {
        setContent()

        composeRule.onNodeWithText("Жим лёжа").assertIsDisplayed()
        composeRule.onNodeWithText("Правило: Базовое").assertIsDisplayed()
        composeRule.onNodeWithText("Добавить подход").assertIsDisplayed()
        composeRule.onNodeWithText("Завершить упражнение").assertIsDisplayed()
        composeRule.onNodeWithText("Перейти к следующему упражнению").assertDoesNotExist()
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
    fun showsBaseWeightHintAndHidesPastWeights() {
        setContent()

        composeRule.onNodeWithText(
            "У тренажёра базовый вес 7 кг; в расчёте веса не участвует",
        ).assertIsDisplayed()
        composeRule.onNodeWithText("Прошлые веса", substring = true).assertDoesNotExist()
    }

    @Test
    fun saveInvokesCallback() {
        var savedExerciseId = 0L
        setContent(onSave = { exercise, _, _, _, _ -> savedExerciseId = exercise.id })

        composeRule.onNodeWithTag("set_save_1").performClick()

        assertEquals(10L, savedExerciseId)
    }

    @Test
    fun showsSkipAndHasNoReplaceAction() {
        setContent()

        composeRule.onNodeWithText("Пропустить упражнение").assertIsDisplayed()
        composeRule.onNodeWithText("Заменить").assertDoesNotExist()
    }

    @Test
    fun showsStatusMessageAfterCompletion() {
        setContent(
            statusMessage = SessionStatusMessage("Жим лёжа", SessionStatusKind.ABOVE),
        )

        composeRule.waitUntil(3_000) {
            composeRule.onAllNodesWithText("Жим лёжа: статус — выше")
                .fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("Жим лёжа: статус — выше").assertIsDisplayed()
    }

    @Test
    fun showsStatusMessageAfterSkip() {
        setContent(
            statusMessage = SessionStatusMessage("Тяга", SessionStatusKind.SKIPPED),
        )

        composeRule.waitUntil(3_000) {
            composeRule.onAllNodesWithText("Тяга: статус — пропущено")
                .fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("Тяга: статус — пропущено").assertIsDisplayed()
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
        composeRule.onNodeWithContentDescription("Статус: норма")
            .assertIsDisplayed()
            .assertHeightIsAtLeast(32.dp)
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
        composeRule.onNodeWithText("Завершить тренировку").assertIsDisplayed()
        composeRule.onNodeWithText("Завершить упражнение").assertDoesNotExist()
        composeRule.onNodeWithText("Добавить упражнение").assertIsDisplayed()
    }

    private fun savedSetSession() = session().let { base ->
        base.copy(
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
    }

    @Test
    fun savedSetIsLockedAndEditIsOpenedFromLongPressMenu() {
        var savedWeight = 0.0
        var savedReps = 0
        var savedSetId: Long? = null
        setContent(
            sessionOverride = savedSetSession(),
            onSave = { _, _, weight, reps, setId ->
                savedWeight = weight
                savedReps = reps
                savedSetId = setId
            },
        )

        composeRule.onNodeWithTag("set_weight_1").assertIsNotEnabled()
        composeRule.onNodeWithTag("set_reps_1").assertIsNotEnabled()
        composeRule.onNodeWithText("Обновить").assertDoesNotExist()
        composeRule.onNodeWithText("Сохранить").assertDoesNotExist()

        composeRule.onNodeWithTag("set_row_label_1", useUnmergedTree = true).performTouchInput { longClick() }
        composeRule.onNodeWithText("Изменить/Обновить").assertIsDisplayed().performClick()

        composeRule.onNodeWithTag("set_weight_1").assertIsEnabled()
        composeRule.onNodeWithTag("set_reps_1").assertIsEnabled()
        composeRule.onNodeWithTag("set_save_1").performClick()

        assertEquals(35.0, savedWeight, 0.0001)
        assertEquals(8, savedReps)
        assertEquals(7L, savedSetId)
    }

    @Test
    fun visibleSetMenuButtonOpensEditAction() {
        setContent(sessionOverride = savedSetSession())

        composeRule.onNodeWithTag("set_weight_1").assertIsNotEnabled()
        composeRule.onNodeWithContentDescription("Меню подхода 1").performClick()
        composeRule.onNodeWithText("Изменить/Обновить").assertIsDisplayed().performClick()
        composeRule.onNodeWithTag("set_weight_1").assertIsEnabled()
    }

    @Test
    fun longPressMenuDeletesSet() {
        var deletedSetId: Long? = null
        var deletedRuleRowId: Long? = null
        setContent(
            sessionOverride = savedSetSession(),
            onDeleteSet = { _, setId, ruleRowId ->
                deletedSetId = setId
                deletedRuleRowId = ruleRowId
            },
        )

        composeRule.onNodeWithTag("set_row_label_1", useUnmergedTree = true).performTouchInput { longClick() }
        composeRule.onNodeWithText("Удалить").assertIsDisplayed().performClick()

        assertEquals(7L, deletedSetId)
        assertEquals(30L, deletedRuleRowId)
    }

    @Test
    fun showsMaxWeightAndEditAction() {
        setContent()

        composeRule.onNodeWithText("Максимальный вес: 40 кг").assertIsDisplayed()
        composeRule.onNodeWithText("Изменить").assertIsDisplayed()
        composeRule.onNodeWithText("Изменить максимальный вес").assertDoesNotExist()
        composeRule.onNodeWithTag("exercise_max_input").assertDoesNotExist()
    }

    @Test
    fun maxWeightFieldAndSaveAreStacked() {
        setContent(sessionOverride = sessionWithoutMax())

        composeRule.onNodeWithText("Макс. вес, кг").assertIsDisplayed()
        val input = composeRule.onNodeWithTag("exercise_max_input")
            .fetchSemanticsNode().boundsInRoot
        val save = composeRule.onNodeWithTag("exercise_max_save")
            .fetchSemanticsNode().boundsInRoot
        assertTrue(save.top >= input.bottom)
        assertTrue(save.left > input.left)
    }

    @Test
    fun maxWeightButtonsStayUnderFieldAt200Percent() {
        setContent(sessionOverride = sessionWithoutMax(), fontScale = 2f)

        val input = composeRule.onNodeWithTag("exercise_max_input")
            .fetchSemanticsNode().boundsInRoot
        val save = composeRule.onNodeWithTag("exercise_max_save")
            .fetchSemanticsNode().boundsInRoot
        assertTrue(save.top >= input.bottom)
    }

    @Test
    fun maxWeightSaveUsesSaveLabelAndInvokesCallback() {
        var savedValue = 0.0
        setContent(
            sessionOverride = sessionWithoutMax(),
            onSaveMax = { _, value -> savedValue = value },
        )

        composeRule.onNodeWithText("Ок").assertDoesNotExist()
        composeRule.onNodeWithTag("exercise_max_input").performTextReplacement("42.5")
        composeRule.onNodeWithTag("exercise_max_save").assertTextEquals("Сохранить")
            .performClick()

        assertEquals(42.5, savedValue, 0.0001)
    }

    private fun sessionWithoutMax() = session().let { base ->
        base.copy(
            exercises = base.exercises.map { it.copy(maxWeightKg = null) },
        )
    }

    @Test
    fun editMaxWeightShowsCancelAndSaveUnderField() {
        setContent()

        composeRule.onNodeWithText("Изменить").performClick()

        composeRule.onNodeWithText("Макс. вес, кг").assertIsDisplayed()
        val input = composeRule.onNodeWithTag("exercise_max_input")
            .fetchSemanticsNode().boundsInRoot
        val cancel = composeRule.onNodeWithText("Отмена")
            .fetchSemanticsNode().boundsInRoot
        val save = composeRule.onNodeWithTag("exercise_max_save")
            .fetchSemanticsNode().boundsInRoot
        assertTrue(cancel.top >= input.bottom)
        assertTrue(save.top >= input.bottom)
        assertTrue(save.left >= cancel.right)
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
                        status = ExerciseStatus.ABOVE,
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
        composeRule.onNodeWithContentDescription("Статус: выше")
            .performScrollTo()
            .assertIsDisplayed()
            .assertHeightIsAtLeast(32.dp)
    }

    @Test
    fun showsWarningWhenRuleHasNoWeightGrid() {
        setContent(hasWeightGrid = false)

        composeRule.onNodeWithText(
            "У тренажёра нет сетки весов — расчёт весов и рекомендации недоступны",
        ).assertIsDisplayed()
    }

    @Test
    fun cardOrderIsSetsThenActionsThenDescriptionThenHistory() {
        setContent(
            exerciseHistory = mapOf(
                10L to listOf(
                    ExerciseHistoryEntry(
                        sessionId = 2,
                        localDate = "2026-12-10",
                        startedAt = 1000,
                        status = null,
                        sets = emptyList(),
                    ),
                ),
            ),
        )

        val finish = composeRule.onNodeWithText("Завершить упражнение")
            .fetchSemanticsNode().boundsInRoot
        val add = composeRule.onNodeWithText("Добавить упражнение")
            .fetchSemanticsNode().boundsInRoot
        val skip = composeRule.onNodeWithText("Пропустить упражнение")
            .fetchSemanticsNode().boundsInRoot
        val description = composeRule.onNodeWithText("Добавить описание к упражнению")
            .fetchSemanticsNode().boundsInRoot
        val history = composeRule.onNodeWithText("История подходов")
            .fetchSemanticsNode().boundsInRoot
        assertTrue(finish.bottom <= add.top)
        assertTrue(finish.bottom <= skip.top)
        assertTrue(add.bottom <= description.top)
        assertTrue(skip.bottom <= description.top)
        assertTrue(description.bottom <= history.top)
        assertTrue(finish.width > add.width)
        assertTrue(add.width > 0f && skip.width > 0f)
    }

    @Test
    fun completedExerciseHidesPrimaryAndShowsStatusInPlace() {
        val base = session()
        setContent(
            sessionOverride = base.copy(
                exercises = base.exercises.map {
                    it.copy(status = ExerciseStatus.NORMAL, skipped = false)
                },
            ),
        )

        composeRule.onNodeWithText("Завершить упражнение").assertDoesNotExist()
        composeRule.onNodeWithTag("exercise_status_placeholder").assertIsDisplayed()
        composeRule.onNodeWithText("норма").assertIsDisplayed()
        composeRule.onNodeWithText("Добавить упражнение").assertIsDisplayed()
    }

    @Test
    fun addExerciseOnlyShownOnceInCard() {
        setContent()

        composeRule.onAllNodesWithText("Добавить упражнение").assertCountEquals(1)
    }

    @Test
    fun exercisePickerAddClosesSheetAndRowOpensExercise() {
        var addedId = 0L
        var openedId = 0L
        var pickerVisible by mutableStateOf(false)
        composeRule.setContent {
            MyApplicationTheme {
                WorkoutSessionScreen(
                    uiState = WorkoutSessionUiState(
                        session = session(),
                        loading = false,
                        focusedExerciseId = 10,
                    ),
                    message = null,
                    exercises = listOf(
                        Exercise(
                            id = 7,
                            machineId = 1,
                            machineName = "Жим Смита",
                            name = "Тяга",
                            technique = null,
                            restSeconds = 60,
                            progressionRuleId = 1,
                            progressionRuleName = "Базовое",
                        ),
                    ),
                    restStartedAt = null,
                    restSeconds = null,
                    pendingBodyWeight = false,
                    onMessageShown = {},
                    onSaveSet = { _, _, _, _, _ -> },
                    onSaveMax = { _, _ -> },
                    onAddSet = {},
                    onDeleteSet = { _, _, _ -> },
                    onCompleteExercise = { _, _ -> },
                    onSkipExercise = {},
                    onAddExercise = { addedId = it },
                    onSelectExercise = {},
                    onUpdateDescription = { _, _ -> },
                    onApplyRecommendation = {},
                    onRejectRecommendation = { _, _ -> },
                    onFinish = {},
                    onSaveBodyWeight = {},
                    onSkipBodyWeight = {},
                    onStopRest = {},
                    onBack = {},
                    showExercisePicker = pickerVisible,
                    onExercisePickerVisibleChange = { pickerVisible = it },
                    onExerciseClick = { openedId = it },
                )
            }
        }

        composeRule.onNodeWithText("Добавить упражнение").performClick()
        composeRule.onNodeWithText("Тренажёр: Жим Смита").assertIsDisplayed()

        composeRule.onNodeWithContentDescription("Добавить упражнение «Тяга»").performClick()
        composeRule.waitForIdle()

        assertEquals(7L, addedId)
        assertEquals(false, pickerVisible)
        composeRule.onNodeWithText("Тренажёр: Жим Смита").assertDoesNotExist()

        composeRule.onNodeWithText("Добавить упражнение").performClick()
        composeRule.onNodeWithTag("exercise_picker_row_7").performClick()
        composeRule.waitForIdle()

        assertEquals(7L, openedId)
    }

    @Test
    fun descriptionSavesAfterExerciseCompleted() {
        var savedDescription: String? = null
        val base = session()
        setContent(
            sessionOverride = base.copy(
                exercises = base.exercises.map {
                    it.copy(status = ExerciseStatus.NORMAL)
                },
            ),
            onUpdateDescription = { _, description -> savedDescription = description },
        )

        composeRule.onNodeWithTag("exercise_description").assertIsEnabled()
        composeRule.onNodeWithTag("exercise_description").performTextInput("Правка")
        composeRule.onNodeWithTag("exercise_description").performImeAction()

        assertEquals("Правка", savedDescription)
    }

    @Test
    fun swipeLeftAndRightSwitchesFocusedExercise() {
        val base = session()
        val twoExercises = base.copy(
            exercises = base.exercises + base.exercises.first().copy(
                id = 11,
                exerciseId = 6,
                name = "Тяга",
                position = 2,
            ),
        )
        val selected = mutableListOf<Long>()
        setContent(
            sessionOverride = twoExercises,
            focusedExerciseId = 10,
            onSelectExercise = { selected += it },
        )

        composeRule.onNodeWithTag("session_content").performTouchInput { swipeLeft() }
        composeRule.waitForIdle()
        assertTrue(11L in selected)

        composeRule.onNodeWithTag("session_content").performTouchInput { swipeRight() }
        composeRule.waitForIdle()
        assertTrue(10L in selected)
    }

    @Test
    fun restTimerShowsModalAndSkipsIt() {
        var stopped = false
        setContent(
            restStartedAt = System.currentTimeMillis(),
            restSeconds = 60,
            onStopRest = { stopped = true },
        )

        composeRule.onNodeWithTag("rest_timer_modal").assertIsDisplayed()
        composeRule.onNodeWithTag("rest_timer_banner").assertDoesNotExist()
        composeRule.onNodeWithText("Пропустить отдых").performClick()
        assertTrue(stopped)
    }

    @Test
    fun tappingOutsideHidesModalAndShowsBannerWithSameRemaining() {
        setContent(
            restStartedAt = System.currentTimeMillis(),
            restSeconds = 60,
        )

        composeRule.onNodeWithTag("rest_timer_modal").assertIsDisplayed()
        composeRule.onNodeWithTag("rest_timer_scrim").performTouchInput { click(Offset(2f, 2f)) }

        composeRule.onNodeWithTag("rest_timer_modal").assertDoesNotExist()
        composeRule.onNodeWithTag("rest_timer_banner").assertIsDisplayed()
        composeRule.onNodeWithText("Отдых:", substring = true).assertIsDisplayed()
    }

    @Test
    fun restTimerDisappearsAtZero() {
        setRestContent(
            startedAt = System.currentTimeMillis() - 61_000,
            seconds = 60,
        )
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("rest_timer_modal").assertDoesNotExist()
        composeRule.onNodeWithTag("rest_timer_banner").assertDoesNotExist()
    }

    @Test
    fun restTimerVibratesWhenFinished() {
        val haptic = RecordingHaptic()
        setRestContent(
            startedAt = System.currentTimeMillis() - 61_000,
            seconds = 60,
            haptic = haptic,
        )
        composeRule.waitForIdle()

        assertEquals(listOf(HapticFeedbackType.LongPress), haptic.types)
        composeRule.onNodeWithTag("rest_timer_modal").assertDoesNotExist()
    }

    @Test
    fun bodyWeightDialogValidatesPositiveValue() {
        var saved: Double? = null
        setContent(pendingBodyWeight = true, onSaveBodyWeight = { saved = it })

        composeRule.onNodeWithTag("body_weight_save").assertIsNotEnabled()
        composeRule.onNodeWithTag("body_weight_input").performTextInput("-5")
        composeRule.onNodeWithText("Введите вес тела больше 0").assertIsDisplayed()
        composeRule.onNodeWithTag("body_weight_save").assertIsNotEnabled()

        composeRule.onNodeWithTag("body_weight_input").performTextReplacement("80,5")
        composeRule.onNodeWithText("Введите вес тела больше 0").assertDoesNotExist()
        composeRule.onNodeWithTag("body_weight_save").assertIsEnabled().performClick()

        assertEquals(80.5, saved ?: 0.0, 0.0001)
    }

    @Test
    fun emptySessionShowsAddExerciseAction() {
        var pickerOpened = false
        setContent(
            sessionOverride = session().copy(exercises = emptyList()),
            onExercisePickerVisibleChange = { pickerOpened = it },
        )

        composeRule.onNodeWithText("В тренировке нет упражнений").assertIsDisplayed()
        composeRule.onNodeWithText("Завершить тренировку").assertIsDisplayed()
        composeRule.onNodeWithText("Добавить упражнение").performClick()
        assertTrue(pickerOpened)
    }

    @Test
    fun emptySessionCanBeFinishedManuallyOnlyAfterConfirmation() {
        var finished = false
        setContent(
            sessionOverride = session().copy(exercises = emptyList()),
            onFinish = { finished = true },
        )

        composeRule.onNodeWithTag("session_finish_top").assertDoesNotExist()
        composeRule.onNodeWithTag("session_finish_bottom").assertDoesNotExist()
        composeRule.onNodeWithText("Завершить тренировку").performClick()
        composeRule.onNodeWithText("Завершить тренировку?").assertIsDisplayed()
        assertTrue(!finished)

        composeRule.onNodeWithText("Отмена").performClick()
        composeRule.onNodeWithText("Завершить тренировку?").assertDoesNotExist()
        assertTrue(!finished)

        composeRule.onNodeWithText("Завершить тренировку").performClick()
        composeRule.onNodeWithText("Завершить").performClick()
        assertTrue(finished)
    }

    @Test
    fun finalFinishButtonRequiresConfirmationAfterLastExercise() {
        var finished = false
        val base = session()
        setContent(
            sessionOverride = base.copy(
                exercises = base.exercises.map { it.copy(skipped = true) },
            ),
            onFinish = { finished = true },
        )

        composeRule.onNodeWithTag("session_finish_top").assertDoesNotExist()
        composeRule.onNodeWithText("Завершить тренировку").performClick()
        composeRule.onNodeWithText("Завершить тренировку?").assertIsDisplayed()
        assertTrue(!finished)
        composeRule.onNodeWithText("Завершить").performClick()

        assertTrue(finished)
    }

    @Test
    fun topBarFinishIsNamedFinishWorkoutAndRequiresConfirmation() {
        var finished = false
        setContent(onFinish = { finished = true })

        composeRule.onNodeWithTag("session_finish_top").assertIsDisplayed()
        composeRule.onNodeWithText("Завершить тренировку").assertIsDisplayed()
        composeRule.onNodeWithText("Завершить").assertDoesNotExist()
        composeRule.onNodeWithTag("session_finish_top").performClick()
        composeRule.onNodeWithText("Завершить тренировку?").assertIsDisplayed()
        composeRule.onNodeWithText("Выполнено: 0 из 1. Пропущено: 0.", substring = true)
            .assertIsDisplayed()
        assertTrue(!finished)

        composeRule.onNodeWithText("Отмена").performClick()
        composeRule.onNodeWithText("Завершить тренировку?").assertDoesNotExist()
        assertTrue(!finished)

        composeRule.onNodeWithTag("session_finish_top").performClick()
        composeRule.onNodeWithText("Завершить").performClick()
        assertTrue(finished)
    }

    @Test
    fun completedSessionHidesTopFinishAndShowsOnlyBottomFinish() {
        val base = session()
        setContent(
            sessionOverride = base.copy(
                exercises = base.exercises.map { it.copy(skipped = true) },
            ),
        )

        composeRule.onNodeWithTag("session_finish_top").assertDoesNotExist()
        composeRule.onNodeWithTag("session_finish_bottom").assertIsDisplayed()
        composeRule.onNodeWithText("Завершить тренировку").assertIsDisplayed()
    }

    private class RecordingHaptic : HapticFeedback {
        val types = mutableListOf<HapticFeedbackType>()

        override fun performHapticFeedback(hapticFeedbackType: HapticFeedbackType) {
            types += hapticFeedbackType
        }
    }
}
