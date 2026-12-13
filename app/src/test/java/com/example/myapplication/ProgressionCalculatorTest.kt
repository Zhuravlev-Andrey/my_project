package com.example.myapplication

import com.example.myapplication.domain.model.ExerciseStatus
import com.example.myapplication.domain.model.SetKind
import com.example.myapplication.domain.progression.GridStep
import com.example.myapplication.domain.progression.HistoricalSession
import com.example.myapplication.domain.progression.MaxEntry
import com.example.myapplication.domain.progression.ProgressionCalculator
import com.example.myapplication.domain.progression.ProgressionRow
import com.example.myapplication.domain.progression.ProgressionRule
import com.example.myapplication.domain.progression.ProgressionSet
import com.example.myapplication.domain.progression.WeightRecommendation
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ProgressionCalculatorTest {
    private val now = 1_000_000_000_000L
    private val day = 24L * 60L * 60L * 1000L

    private val rule = ProgressionRule(
        id = 1,
        name = "Базовое",
        successesRequired = 2,
        rows = listOf(
            ProgressionRow(1, 70.0, 8, 10, SetKind.REQUIRED),
            ProgressionRow(2, 100.0, 8, 10, SetKind.CALCULATED),
        ),
    )

    private val grid = listOf(
        GridStep(1, 100.0),
        GridStep(2, 102.5),
        GridStep(3, 105.0),
    )

    private fun set(
        kind: SetKind,
        reps: Int,
        weight: Double = 100.0,
        min: Int = 8,
        max: Int = 10,
        planned: Double? = 100.0,
        number: Int = if (kind == SetKind.CALCULATED) 2 else 1,
    ) = ProgressionSet(
        setNumber = number,
        kind = kind,
        targetRepsMin = min,
        targetRepsMax = max,
        plannedWeightKg = planned,
        weightKg = weight,
        reps = reps,
    )

    private fun session(startedAt: Long, sets: List<ProgressionSet>) =
        HistoricalSession(startedAt = startedAt, localDate = "2026-01-01", sets = sets)

    @Test
    fun belowWhenRequiredSetUnderMinimum() {
        val status = ProgressionCalculator.status(
            rule = rule,
            history = emptyList(),
            currentSets = listOf(
                set(SetKind.REQUIRED, reps = 7),
                set(SetKind.CALCULATED, reps = 10),
            ),
            seriesFloorMillis = 0,
            nowMillis = now,
        )
        assertEquals(ExerciseStatus.BELOW, status)
    }

    @Test
    fun normalWhenCalculatedNotAtMaximum() {
        val status = ProgressionCalculator.status(
            rule = rule,
            history = emptyList(),
            currentSets = listOf(
                set(SetKind.REQUIRED, reps = 8),
                set(SetKind.CALCULATED, reps = 9),
            ),
            seriesFloorMillis = 0,
            nowMillis = now,
        )
        assertEquals(ExerciseStatus.NORMAL, status)
    }

    @Test
    fun aboveWhenCalculatedAtMaximumAndOneSuccessRequired() {
        val single = rule.copy(successesRequired = 1)
        val status = ProgressionCalculator.status(
            rule = single,
            history = emptyList(),
            currentSets = listOf(
                set(SetKind.REQUIRED, reps = 10),
                set(SetKind.CALCULATED, reps = 10),
            ),
            seriesFloorMillis = 0,
            nowMillis = now,
        )
        assertEquals(ExerciseStatus.ABOVE, status)
    }

    @Test
    fun notAboveUntilRequiredSuccessesCollected() {
        val status = ProgressionCalculator.status(
            rule = rule,
            history = emptyList(),
            currentSets = listOf(
                set(SetKind.REQUIRED, reps = 10),
                set(SetKind.CALCULATED, reps = 10),
            ),
            seriesFloorMillis = 0,
            nowMillis = now,
        )
        assertEquals(ExerciseStatus.NORMAL, status)
    }

    @Test
    fun weightBelowPlannedIsNotSuccess() {
        assertTrue(
            !ProgressionCalculator.isCalculatedSuccess(
                rule,
                listOf(set(SetKind.CALCULATED, reps = 10, weight = 95.0)),
            ),
        )
    }

    @Test
    fun seriesCountsSuccessfulSessionsAndSkipsNormal() {
        val history = listOf(
            session(now - day, listOf(set(SetKind.CALCULATED, reps = 9))),
            session(now - 2 * day, listOf(set(SetKind.CALCULATED, reps = 10))),
        )
        val series = ProgressionCalculator.consecutiveSuccesses(rule, history, 0, now)
        assertEquals(1, series)
    }

    @Test
    fun belowResetsSeries() {
        val history = listOf(
            session(now - day, listOf(set(SetKind.REQUIRED, reps = 7))),
            session(now - 2 * day, listOf(set(SetKind.CALCULATED, reps = 10))),
        )
        val series = ProgressionCalculator.consecutiveSuccesses(rule, history, 0, now)
        assertEquals(0, series)
    }

    @Test
    fun longBreakResetsSeries() {
        val history = listOf(session(now - 15 * day, listOf(set(SetKind.CALCULATED, reps = 10))))
        val series = ProgressionCalculator.consecutiveSuccesses(rule, history, 0, now)
        assertEquals(0, series)
    }

    @Test
    fun rejectionFloorResetsSeries() {
        val history = listOf(
            session(now - day, listOf(set(SetKind.CALCULATED, reps = 10))),
            session(now - 2 * day, listOf(set(SetKind.CALCULATED, reps = 10))),
        )
        val series = ProgressionCalculator.consecutiveSuccesses(rule, history, now - day - 1, now)
        assertEquals(1, series)
        val afterRejection = ProgressionCalculator.consecutiveSuccesses(rule, history, now, now)
        assertEquals(0, afterRejection)
    }

    @Test
    fun raiseRecommendationAfterRequiredSuccesses() {
        val max = MaxEntry(id = 1, weightKg = 100.0, gridPosition = 1, setOn = 0)
        val history = listOf(
            session(now - day, listOf(set(SetKind.CALCULATED, reps = 10))),
            session(now - 2 * day, listOf(set(SetKind.CALCULATED, reps = 10))),
        )
        val recommendation = ProgressionCalculator.recommendation(
            rule, max, grid, history, seriesFloorMillis = 0, nowMillis = now,
        )
        assertTrue(recommendation is WeightRecommendation.Raise)
        assertEquals(102.5, (recommendation as WeightRecommendation.Raise).recommendedMaxKg, 0.001)
    }

    @Test
    fun lowerRecommendationAfterBelow() {
        val max = MaxEntry(id = 1, weightKg = 102.5, gridPosition = 2, setOn = 0)
        val history = listOf(session(now - day, listOf(set(SetKind.REQUIRED, reps = 7))))
        val recommendation = ProgressionCalculator.recommendation(
            rule, max, grid, history, seriesFloorMillis = 0, nowMillis = now,
        )
        assertTrue(recommendation is WeightRecommendation.Lower)
        assertEquals(100.0, (recommendation as WeightRecommendation.Lower).recommendedMaxKg, 0.001)
        assertEquals(7, recommendation.failedReps)
        assertEquals(8, recommendation.targetRepsMin)
    }

    @Test
    fun noLowerRecommendationAfterLongBreak() {
        val max = MaxEntry(id = 1, weightKg = 102.5, gridPosition = 2, setOn = 0)
        val history = listOf(session(now - 20 * day, listOf(set(SetKind.REQUIRED, reps = 7))))
        val recommendation = ProgressionCalculator.recommendation(
            rule, max, grid, history, seriesFloorMillis = 0, nowMillis = now,
        )
        assertNull(recommendation)
    }

    @Test
    fun noRecommendationWithoutRuleOrMax() {
        val max = MaxEntry(id = 1, weightKg = 100.0, gridPosition = 1, setOn = 0)
        assertNull(
            ProgressionCalculator.recommendation(
                null, max, grid, emptyList(), 0, now,
            ),
        )
        assertNull(
            ProgressionCalculator.recommendation(
                rule, null, grid, emptyList(), 0, now,
            ),
        )
    }
}
