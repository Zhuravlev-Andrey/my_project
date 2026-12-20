package com.example.myapplication.ui.progress

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.example.myapplication.domain.progression.BodyWeightEntry
import com.example.myapplication.domain.progression.BodyWeightOverview
import com.example.myapplication.domain.progression.ChartPoint
import com.example.myapplication.domain.progression.ExerciseProgress
import com.example.myapplication.domain.progression.MaxEntry
import com.example.myapplication.domain.progression.ProgressionExercise
import com.example.myapplication.domain.progression.ProgressPeriod
import java.text.SimpleDateFormat
import java.util.Locale
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class ProgressScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val nowMillis: Long =
        SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).parse("2026-12-20 12:00")!!.time

    private fun millis(date: String): Long =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(date)!!.time

    private fun assertDateShown(text: String) {
        assertTrue(
            "Ожидался текст $text",
            composeRule.onAllNodesWithText(text).fetchSemanticsNodes().isNotEmpty(),
        )
    }

    private fun assertDateNotShown(text: String) {
        assertFalse(
            "Не ожидался текст $text",
            composeRule.onAllNodesWithText(text).fetchSemanticsNodes().isNotEmpty(),
        )
    }

    private fun setContent(
        uiState: () -> ProgressUiState,
        onSelectTab: (ProgressTab) -> Unit = {},
        onSelectPeriod: (ProgressPeriod) -> Unit = {},
    ) {
        composeRule.setContent {
            ProgressScreen(
                uiState = uiState(),
                onBack = {},
                onSelectExercise = {},
                onSelectTab = onSelectTab,
                onSelectPeriod = onSelectPeriod,
            )
        }
    }

    private fun maximaState(
        history: List<MaxEntry> = listOf(
            MaxEntry(id = 2, weightKg = 102.5, gridPosition = 2, setOn = millis("2026-12-15")),
            MaxEntry(id = 1, weightKg = 100.0, gridPosition = 1, setOn = millis("2026-12-01")),
        ),
        chartPoints: List<ChartPoint> = listOf(
            ChartPoint("2026-12-01", 100.0),
            ChartPoint("2026-12-15", 102.5),
        ),
    ): ProgressUiState = ProgressUiState(
        exercises = listOf(ProgressionExercise(id = 1, name = "Жим лёжа")),
        selectedExerciseId = 1,
        progress = ExerciseProgress(
            exerciseId = 1,
            exerciseName = "Жим лёжа",
            currentMaxKg = 102.5,
            maxHistory = history,
            chartPoints = chartPoints,
        ),
    ).recompute(nowMillis)

    @Test
    fun showsCurrentMaxAndHistory() {
        setContent({ maximaState() })

        composeRule.onNodeWithText("Текущий максимум: 102.5 кг").assertIsDisplayed()
        composeRule.onNodeWithText("История максимумов").assertIsDisplayed()
        assertDateShown("2026-12-01")
        composeRule.onNodeWithContentDescription("График максимума", substring = true)
            .assertIsDisplayed()
    }

    @Test
    fun showsBodyWeightTabByDefaultWhenSelected() {
        setContent({
            ProgressUiState(
                selectedTab = ProgressTab.BODY_WEIGHT,
                bodyWeight = BodyWeightOverview(
                    last = BodyWeightEntry(weightKg = 80.0, localDate = "2026-12-12"),
                    history = listOf(BodyWeightEntry(weightKg = 80.0, localDate = "2026-12-12")),
                ),
            ).recompute(nowMillis)
        })

        composeRule.onNodeWithText("Последний: 80 кг").assertIsDisplayed()
        assertDateShown("2026-12-12")
        composeRule.onNodeWithContentDescription("График веса тела", substring = true)
            .assertIsDisplayed()
    }

    @Test
    fun bodyWeightChartDescriptionUsesChronologicalDates() {
        setContent({
            ProgressUiState(
                selectedTab = ProgressTab.BODY_WEIGHT,
                bodyWeight = BodyWeightOverview(
                    last = BodyWeightEntry(weightKg = 81.0, localDate = "2026-12-15"),
                    history = listOf(
                        BodyWeightEntry(weightKg = 81.0, localDate = "2026-12-15"),
                        BodyWeightEntry(weightKg = 80.0, localDate = "2026-12-01"),
                    ),
                ),
            ).recompute(nowMillis)
        })

        composeRule.onNodeWithContentDescription(
            "График веса тела (Последние 30 дней): 2026-12-01 — 2026-12-15, последний вес 81 кг",
        ).assertIsDisplayed()
    }

    @Test
    fun switchesBetweenMaximaAndBodyWeightChips() {
        var state by mutableStateOf(
            maximaState().copy(
                bodyWeight = BodyWeightOverview(
                    last = BodyWeightEntry(weightKg = 80.0, localDate = "2026-12-12"),
                    history = listOf(BodyWeightEntry(weightKg = 80.0, localDate = "2026-12-12")),
                ),
            ),
        )
        setContent(
            uiState = { state },
            onSelectTab = { tab ->
                state = state.copy(selectedTab = tab).recompute(nowMillis)
            },
        )

        composeRule.onNodeWithText("Максимумы").assertIsDisplayed()
        composeRule.onNodeWithText("Текущий максимум: 102.5 кг").assertIsDisplayed()

        composeRule.onNodeWithText("Вес тела").performClick()
        composeRule.onNodeWithText("Текущий максимум: 102.5 кг").assertDoesNotExist()
        composeRule.onNodeWithText("Последний: 80 кг").assertIsDisplayed()
    }

    @Test
    fun emptyStateWhenNoExercises() {
        setContent({
            ProgressUiState(exercises = emptyList(), loading = false).recompute(nowMillis)
        })

        composeRule.onNodeWithText("Нужно хотя бы одно завершённое упражнение.")
            .assertIsDisplayed()
    }

    @Test
    fun showsLoadingWhileInitialDataLoads() {
        setContent({ ProgressUiState() })

        composeRule.onNodeWithText("Загрузка…").assertIsDisplayed()
    }

    @Test
    fun showsEmptyBodyWeightState() {
        setContent({
            ProgressUiState(selectedTab = ProgressTab.BODY_WEIGHT, loading = false)
                .recompute(nowMillis)
        })

        composeRule.onNodeWithText("Вес тела пока не записан").assertIsDisplayed()
    }

    @Test
    fun periodFiltersBodyWeightHistory() {
        var state by mutableStateOf(
            ProgressUiState(
                selectedTab = ProgressTab.BODY_WEIGHT,
                bodyWeight = BodyWeightOverview(
                    last = BodyWeightEntry(weightKg = 80.0, localDate = "2026-12-15"),
                    history = listOf(
                        BodyWeightEntry(weightKg = 80.0, localDate = "2026-12-15"),
                        BodyWeightEntry(weightKg = 81.0, localDate = "2026-11-10"),
                        BodyWeightEntry(weightKg = 82.0, localDate = "2026-10-05"),
                    ),
                ),
            ).recompute(nowMillis),
        )
        setContent(
            uiState = { state },
            onSelectPeriod = { period ->
                state = state.copy(period = period).recompute(nowMillis)
            },
        )

        assertDateShown("2026-12-15")
        assertDateNotShown("2026-11-10")
        assertDateNotShown("2026-10-05")

        composeRule.onNodeWithTag("progress_period_selector").performClick()
        composeRule.onNodeWithText("Весь период").performClick()
        assertDateShown("2026-11-10")
        assertDateShown("2026-10-05")

        composeRule.onNodeWithTag("progress_period_selector").performClick()
        composeRule.onNodeWithText("Ноябрь 2026").performClick()
        assertDateShown("2026-11-10")
        assertDateNotShown("2026-12-15")
        assertDateNotShown("2026-10-05")
    }

    @Test
    fun periodFiltersMaximaHistory() {
        var state by mutableStateOf(
            maximaState(
                history = listOf(
                    MaxEntry(id = 3, weightKg = 105.0, gridPosition = 3, setOn = millis("2026-12-15")),
                    MaxEntry(id = 2, weightKg = 100.0, gridPosition = 2, setOn = millis("2026-10-05")),
                ),
                chartPoints = listOf(
                    ChartPoint("2026-10-05", 100.0),
                    ChartPoint("2026-12-15", 105.0),
                ),
            ),
        )
        setContent(
            uiState = { state },
            onSelectPeriod = { period ->
                state = state.copy(period = period).recompute(nowMillis)
            },
        )

        assertDateShown("2026-12-15")
        assertDateNotShown("2026-10-05")

        composeRule.onNodeWithTag("progress_period_selector").performClick()
        composeRule.onNodeWithText("Весь период").performClick()
        assertDateShown("2026-10-05")
    }
}
