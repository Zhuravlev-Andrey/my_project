package com.example.myapplication

import com.example.myapplication.domain.model.SetKind
import com.example.myapplication.domain.workout.ExerciseMaxPolicy
import com.example.myapplication.domain.workout.RuleRowView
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
    fun weightIsPercentOfWorkingMaxAndAddsBaseWeight() {
        val weight = WeightCalculator.calculateWeight(70.0, 100.0, grid, 7.0)
        assertEquals(72.0, weight!!, 0.0001)
    }

    @Test
    fun maxIncludesBaseWeight() {
        val smallGrid = (1..5).map { WeightStep(it.toLong(), it.toDouble(), it) }
        val percents = listOf(30.0, 70.0, 100.0, 100.0)

        val weights = percents.map {
            WeightCalculator.calculateWeight(it, 5.0, smallGrid, 1.0)
        }

        assertEquals(listOf(2.0, 4.0, 5.0, 5.0), weights)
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
    fun calculatedSetAtTargetRepsIsSuccess() {
        val set = set(kind = SetKind.CALCULATED, reps = 10, target = 8, weight = 100.0, planned = 100.0)
        assertEquals(true, SetStatusCalculator.isCalculatedSuccess(set))
    }

    @Test
    fun calculatedSetBelowTargetRepsIsNotSuccess() {
        val set = set(kind = SetKind.CALCULATED, reps = 7, target = 8)
        assertEquals(false, SetStatusCalculator.isCalculatedSuccess(set))
    }

    @Test
    fun manualLowerWeightIsNotSuccess() {
        val set = set(kind = SetKind.CALCULATED, reps = 10, target = 8, weight = 95.0, planned = 100.0)
        assertEquals(false, SetStatusCalculator.isCalculatedSuccess(set))
    }

    @Test
    fun maxValidationRejectsNonPositiveAndNonNumeric() {
        assertEquals("Введите максимальный вес больше 0", ExerciseMaxPolicy.validateWeight(0.0))
        assertEquals("Введите максимальный вес больше 0", ExerciseMaxPolicy.validateWeight(-5.0))
        assertEquals("Максимальный вес должен быть числом", ExerciseMaxPolicy.validateWeight(Double.NaN))
        assertNull(ExerciseMaxPolicy.validateWeight(40.0))
    }

    @Test
    fun recalculatesPlannedWeightsFromMax() {
        val rows = listOf(
            RuleRowView(
                id = 30,
                setNumber = 1,
                percent = 70.0,
                reps = 8,
                kind = SetKind.CALCULATED,
                plannedWeightKg = 47.0,
            ),
        )

        val recalculated = ExerciseMaxPolicy.recalculatePlannedWeights(
            rows = rows,
            maxWeightKg = 105.0,
            grid = grid,
            baseWeightKg = 7.0,
        )

        assertEquals(77.0, recalculated.first().plannedWeightKg!!, 0.0001)
    }

    @Test
    fun plannedWeightsAreEmptyWithoutMax() {
        val rows = listOf(
            RuleRowView(
                id = 30,
                setNumber = 1,
                percent = 70.0,
                reps = 8,
                kind = SetKind.CALCULATED,
                plannedWeightKg = 47.0,
            ),
        )

        val recalculated = ExerciseMaxPolicy.recalculatePlannedWeights(
            rows = rows,
            maxWeightKg = null,
            grid = grid,
            baseWeightKg = 7.0,
        )

        assertNull(recalculated.first().plannedWeightKg)
    }

    private fun set(
        kind: SetKind,
        reps: Int,
        target: Int,
        weight: Double = 100.0,
        planned: Double? = null,
    ) = SessionSetView(
        id = 1,
        progressionRuleRowId = null,
        setNumber = 1,
        kind = kind,
        targetReps = target,
        plannedPercent = null,
        plannedWeightKg = planned,
        weightKg = weight,
        reps = reps,
    )
}
