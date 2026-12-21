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
            ProgressionRow(1, 70.0, 10, SetKind.REQUIRED),
            ProgressionRow(2, 100.0, 10, SetKind.CALCULATED),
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
        target: Int = 10,
        planned: Double? = 100.0,
        number: Int = if (kind == SetKind.CALCULATED) 2 else 1,
    ) = ProgressionSet(
        setNumber = number,
        kind = kind,
        targetReps = target,
        plannedWeightKg = planned,
        weightKg = weight,
        reps = reps,
    )

    private fun session(startedAt: Long, sets: List<ProgressionSet>) =
        HistoricalSession(startedAt = startedAt, localDate = "2026-01-01", sets = sets)

    private fun fullSession(startedAt: Long) = session(
        startedAt,
        listOf(
            set(SetKind.REQUIRED, reps = 10),
            set(SetKind.CALCULATED, reps = 10),
        ),
    )

    @Test
    fun belowWhenRequiredSetUnderTarget() {
        val status = ProgressionCalculator.status(
            rule = rule,
            currentSets = listOf(
                set(SetKind.REQUIRED, reps = 9),
                set(SetKind.CALCULATED, reps = 10),
            ),
        )
        assertEquals(ExerciseStatus.BELOW, status)
    }

    @Test
    fun normalWhenCalculatedBelowTarget() {
        val status = ProgressionCalculator.status(
            rule = rule,
            currentSets = listOf(
                set(SetKind.REQUIRED, reps = 10),
                set(SetKind.CALCULATED, reps = 9),
            ),
        )
        assertEquals(ExerciseStatus.NORMAL, status)
    }

    @Test
    fun aboveWhenAllRequiredAndCalculatedReachTarget() {
        val status = ProgressionCalculator.status(
            rule = rule,
            currentSets = listOf(
                set(SetKind.REQUIRED, reps = 10),
                set(SetKind.CALCULATED, reps = 10),
            ),
        )
        assertEquals(ExerciseStatus.ABOVE, status)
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
    fun seriesCountsAboveSessionsAndSkipsNormal() {
        val history = listOf(
            session(now - day, listOf(set(SetKind.CALCULATED, reps = 9))),
            fullSession(now - 2 * day),
        )
        val series = ProgressionCalculator.consecutiveSuccesses(rule, history, 0, now)
        assertEquals(1, series)
    }

    @Test
    fun belowResetsSeries() {
        val history = listOf(
            session(now - day, listOf(set(SetKind.REQUIRED, reps = 9))),
            fullSession(now - 2 * day),
        )
        val series = ProgressionCalculator.consecutiveSuccesses(rule, history, 0, now)
        assertEquals(0, series)
    }

    @Test
    fun longBreakResetsSeries() {
        val history = listOf(fullSession(now - 15 * day))
        val series = ProgressionCalculator.consecutiveSuccesses(rule, history, 0, now)
        assertEquals(0, series)
    }

    @Test
    fun sessionAtSeriesFloorIsCountedAndOlderSessionsAreExcluded() {
        val floor = now - day
        val history = listOf(
            fullSession(floor),
            fullSession(floor - day),
        )

        val series = ProgressionCalculator.consecutiveSuccesses(rule, history, floor, now)
        assertEquals(1, series)
    }

    @Test
    fun rejectionFloorResetsSeries() {
        val history = listOf(
            fullSession(now - day),
            fullSession(now - 2 * day),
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
            fullSession(now - day),
            fullSession(now - 2 * day),
        )
        val recommendation = ProgressionCalculator.recommendation(
            rule, max, grid, history, seriesFloorMillis = 0, nowMillis = now,
        )
        assertTrue(recommendation is WeightRecommendation.Raise)
        assertEquals(102.5, (recommendation as WeightRecommendation.Raise).recommendedMaxKg, 0.001)
    }

    @Test
    fun noRaiseRecommendationAfterNormalSessions() {
        val max = MaxEntry(id = 1, weightKg = 100.0, gridPosition = 1, setOn = 0)
        val history = listOf(
            session(now - day, listOf(set(SetKind.CALCULATED, reps = 9))),
            session(now - 2 * day, listOf(set(SetKind.CALCULATED, reps = 9))),
        )
        val recommendation = ProgressionCalculator.recommendation(
            rule, max, grid, history, seriesFloorMillis = 0, nowMillis = now,
        )
        assertNull(recommendation)
    }

    @Test
    fun lowerRecommendationAfterBelow() {
        val max = MaxEntry(id = 1, weightKg = 102.5, gridPosition = 2, setOn = 0)
        val history = listOf(session(now - day, listOf(set(SetKind.REQUIRED, reps = 9))))
        val recommendation = ProgressionCalculator.recommendation(
            rule, max, grid, history, seriesFloorMillis = 0, nowMillis = now,
        )
        assertTrue(recommendation is WeightRecommendation.Lower)
        assertEquals(100.0, (recommendation as WeightRecommendation.Lower).recommendedMaxKg, 0.001)
        assertEquals(9, recommendation.failedReps)
        assertEquals(10, recommendation.targetReps)
    }

    @Test
    fun noLowerRecommendationAfterLongBreak() {
        val max = MaxEntry(id = 1, weightKg = 102.5, gridPosition = 2, setOn = 0)
        val history = listOf(session(now - 20 * day, listOf(set(SetKind.REQUIRED, reps = 9))))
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

    @Test
    fun recommendationUsesGridSortedByWeight() {
        val max = MaxEntry(id = 1, weightKg = 25.0, gridPosition = 1, setOn = 0)
        val reorderedGrid = listOf(
            GridStep(2, 25.0),
            GridStep(1, 30.0),
        )
        val history = listOf(
            fullSession(now - day),
            fullSession(now - 2 * day),
        )
        val recommendation = ProgressionCalculator.recommendation(
            rule, max, reorderedGrid, history, seriesFloorMillis = 0, nowMillis = now,
        )
        assertTrue(recommendation is WeightRecommendation.Raise)
        assertEquals(30.0, (recommendation as WeightRecommendation.Raise).recommendedMaxKg, 0.001)
    }
}
