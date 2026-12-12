package com.example.myapplication

import com.example.myapplication.domain.model.ExerciseStatus
import com.example.myapplication.domain.model.SetKind
import com.example.myapplication.domain.workout.ExerciseMaxPolicy
import com.example.myapplication.domain.workout.SessionSetView
import com.example.myapplication.domain.workout.SetStatusCalculator
import com.example.myapplication.domain.workout.WeightCalculator
import com.example.myapplication.domain.workout.WeightStep
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class WorkoutCalcTest {
    private val grid = listOf(
        WeightStep(1, 65.0, 1),
        WeightStep(2, 70.0, 2),
        WeightStep(3, 75.0, 3),
    )

    @Test
    fun weightAddsBaseWeight() {
        val weight = WeightCalculator.calculateWeight(70.0, 100.0, grid, 7.0)
        assertEquals(77.0, weight!!, 0.0001)
    }

    @Test
    fun tieRoundsUp() {
        val weight = WeightCalculator.calculateWeight(67.5, 100.0, grid, 0.0)
        assertEquals(70.0, weight!!, 0.0001)
    }

    @Test
    fun aboveGridUsesLastStep() {
        val weight = WeightCalculator.calculateWeight(80.0, 100.0, grid, 0.0)
        assertEquals(75.0, weight!!, 0.0001)
    }

    @Test
    fun belowGridUsesFirstStep() {
        val weight = WeightCalculator.calculateWeight(50.0, 100.0, grid, 0.0)
        assertEquals(65.0, weight!!, 0.0001)
    }

    @Test
    fun emptyGridHasNoWeight() {
        assertNull(WeightCalculator.calculateWeight(70.0, 100.0, emptyList(), 0.0))
    }

    @Test
    fun requiredBelowGivesBelowStatus() {
        val evaluation = SetStatusCalculator.evaluate(
            sets = listOf(
                set(kind = SetKind.REQUIRED, reps = 7, min = 8, max = 10),
                set(kind = SetKind.CALCULATED, reps = 10, min = 8, max = 10),
            ),
            successesRequired = 2,
        )
        assertEquals(ExerciseStatus.BELOW, evaluation.status)
        assertEquals(0, evaluation.streak)
    }

    @Test
    fun calculatedMaxGivesNormalUntilEnoughSuccesses() {
        val evaluation = SetStatusCalculator.evaluate(
            sets = listOf(set(kind = SetKind.CALCULATED, reps = 10, min = 8, max = 10)),
            successesRequired = 2,
            priorStreak = 0,
        )
        assertEquals(ExerciseStatus.NORMAL, evaluation.status)
        assertEquals(1, evaluation.streak)
    }

    @Test
    fun calculatedMaxWithEnoughSuccessesGivesAbove() {
        val evaluation = SetStatusCalculator.evaluate(
            sets = listOf(set(kind = SetKind.CALCULATED, reps = 10, min = 8, max = 10)),
            successesRequired = 2,
            priorStreak = 1,
        )
        assertEquals(ExerciseStatus.ABOVE, evaluation.status)
        assertEquals(2, evaluation.streak)
    }

    @Test
    fun manualLowerWeightIsNotSuccess() {
        val evaluation = SetStatusCalculator.evaluate(
            sets = listOf(
                set(kind = SetKind.CALCULATED, reps = 10, min = 8, max = 10, weight = 95.0, planned = 100.0),
            ),
            successesRequired = 1,
        )
        assertEquals(false, evaluation.calculatedSuccess)
        assertEquals(ExerciseStatus.NORMAL, evaluation.status)
    }

    @Test
    fun firstMaxUsesMaxActualWithoutBase() {
        val max = ExerciseMaxPolicy.initialMax(
            startingWeightKg = 40.0,
            sets = listOf(
                set(kind = SetKind.CALCULATED, reps = 10, min = 8, max = 10, weight = 47.0),
            ),
            baseWeightKg = 7.0,
        )
        assertEquals(40.0, max, 0.0001)
    }

    @Test
    fun failedCalculatedSetKeepsStartingWeight() {
        val max = ExerciseMaxPolicy.initialMax(
            startingWeightKg = 40.0,
            sets = listOf(
                set(kind = SetKind.CALCULATED, reps = 9, min = 8, max = 10, weight = 47.0),
            ),
            baseWeightKg = 7.0,
        )
        assertEquals(40.0, max, 0.0001)
    }

    @Test
    fun maxIsCreatedOnlyForFirstSetWithoutMax() {
        assertEquals(true, ExerciseMaxPolicy.shouldCreateMax(null, 0))
        assertEquals(false, ExerciseMaxPolicy.shouldCreateMax(null, 1))
        assertEquals(false, ExerciseMaxPolicy.shouldCreateMax(40.0, 0))
    }

    private fun set(
        kind: SetKind,
        reps: Int,
        min: Int,
        max: Int,
        weight: Double = 100.0,
        planned: Double? = null,
    ) = SessionSetView(
        id = 1,
        progressionRuleRowId = null,
        setNumber = 1,
        kind = kind,
        targetRepsMin = min,
        targetRepsMax = max,
        plannedPercent = null,
        plannedWeightKg = planned,
        weightKg = weight,
        reps = reps,
    )
}
