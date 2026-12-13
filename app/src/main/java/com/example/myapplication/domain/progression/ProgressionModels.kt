package com.example.myapplication.domain.progression

import com.example.myapplication.domain.model.ExerciseStatus
import com.example.myapplication.domain.model.SetKind

data class ProgressionRow(
    val setNumber: Int,
    val percent: Double,
    val repsMin: Int,
    val repsMax: Int,
    val kind: SetKind,
)

data class ProgressionRule(
    val id: Long,
    val name: String,
    val successesRequired: Int,
    val rows: List<ProgressionRow>,
) {
    val calculatedRow: ProgressionRow? get() = rows.firstOrNull { it.kind == SetKind.CALCULATED }
}

data class ProgressionSet(
    val setNumber: Int,
    val kind: SetKind,
    val targetRepsMin: Int?,
    val targetRepsMax: Int?,
    val plannedWeightKg: Double?,
    val weightKg: Double,
    val reps: Int,
)

data class HistoricalSession(
    val startedAt: Long,
    val localDate: String,
    val sets: List<ProgressionSet>,
)

data class GridStep(
    val position: Int,
    val valueKg: Double,
)

data class MaxEntry(
    val id: Long,
    val weightKg: Double,
    val gridPosition: Int?,
    val setOn: Long,
)

data class ChartPoint(
    val localDate: String,
    val weightKg: Double,
)

data class ProgressionExercise(
    val id: Long,
    val name: String,
)

data class ExerciseProgress(
    val exerciseId: Long,
    val exerciseName: String,
    val currentMaxKg: Double?,
    val maxHistory: List<MaxEntry>,
    val chartPoints: List<ChartPoint>,
)

data class BodyWeightEntry(
    val weightKg: Double,
    val localDate: String,
)

data class BodyWeightOverview(
    val last: BodyWeightEntry?,
    val history: List<BodyWeightEntry>,
)

sealed interface WeightRecommendation {
    val currentMaxKg: Double
    val recommendedMaxKg: Double

    data class Raise(
        override val currentMaxKg: Double,
        override val recommendedMaxKg: Double,
        val successes: Int,
    ) : WeightRecommendation

    data class Lower(
        override val currentMaxKg: Double,
        override val recommendedMaxKg: Double,
        val failedReps: Int,
        val targetRepsMin: Int,
    ) : WeightRecommendation
}

data class RecommendationTarget(
    val weightKg: Double,
    val gridPosition: Int?,
)

object ProgressionCalculator {
    const val LONG_BREAK_DAYS = 14L
    private const val DAY_MILLIS = 24L * 60L * 60L * 1000L

    fun status(
        rule: ProgressionRule?,
        history: List<HistoricalSession>,
        currentSets: List<ProgressionSet>,
        seriesFloorMillis: Long,
        nowMillis: Long,
    ): ExerciseStatus {
        if (rule == null) return ExerciseStatus.NORMAL
        if (isBelow(rule, currentSets)) return ExerciseStatus.BELOW
        if (!isCalculatedSuccess(rule, currentSets)) return ExerciseStatus.NORMAL
        val prior = consecutiveSuccesses(rule, history, seriesFloorMillis, nowMillis)
        return if (prior + 1 >= rule.successesRequired) {
            ExerciseStatus.ABOVE
        } else {
            ExerciseStatus.NORMAL
        }
    }

    fun consecutiveSuccesses(
        rule: ProgressionRule?,
        history: List<HistoricalSession>,
        seriesFloorMillis: Long,
        nowMillis: Long,
    ): Int {
        if (rule == null) return 0
        val sessions = history
            .filter { it.startedAt > seriesFloorMillis }
            .sortedByDescending { it.startedAt }
        if (sessions.isEmpty()) return 0
        if (isLongBreak(nowMillis - sessions.first().startedAt)) return 0
        var count = 0
        for (session in sessions) {
            if (isBelow(rule, session.sets)) break
            if (isCalculatedSuccess(rule, session.sets)) count++
        }
        return count
    }

    fun recommendation(
        rule: ProgressionRule?,
        max: MaxEntry?,
        grid: List<GridStep>,
        history: List<HistoricalSession>,
        seriesFloorMillis: Long,
        nowMillis: Long,
    ): WeightRecommendation? {
        if (rule == null || max == null) return null
        val last = history.maxByOrNull { it.startedAt }
        val longBreak = last != null && isLongBreak(nowMillis - last.startedAt)
        val series = consecutiveSuccesses(rule, history, seriesFloorMillis, nowMillis)

        if (!longBreak && series >= rule.successesRequired) {
            nextStep(max, grid)?.let { next ->
                return WeightRecommendation.Raise(
                    currentMaxKg = max.weightKg,
                    recommendedMaxKg = next.valueKg,
                    successes = series,
                )
            }
        }

        if (!longBreak && last != null && isBelow(rule, last.sets)) {
            previousStep(max, grid)?.let { previous ->
                val failure = firstFailure(rule, last.sets)
                return WeightRecommendation.Lower(
                    currentMaxKg = max.weightKg,
                    recommendedMaxKg = previous.valueKg,
                    failedReps = failure?.first ?: 0,
                    targetRepsMin = failure?.second ?: 0,
                )
            }
        }
        return null
    }

    fun targetOf(recommendation: WeightRecommendation, max: MaxEntry, grid: List<GridStep>): RecommendationTarget? {
        val step = when (recommendation) {
            is WeightRecommendation.Raise -> stepAfter(max, grid)
            is WeightRecommendation.Lower -> stepBefore(max, grid)
        } ?: return null
        return RecommendationTarget(weightKg = step.valueKg, gridPosition = step.position)
    }

    fun isBelow(rule: ProgressionRule?, sets: List<ProgressionSet>): Boolean =
        firstFailure(rule, sets) != null

    fun isCalculatedSuccess(rule: ProgressionRule?, sets: List<ProgressionSet>): Boolean {
        val calculatedRow = rule?.calculatedRow ?: return false
        val set = sets.firstOrNull { it.kind == SetKind.CALCULATED && it.reps > 0 } ?: return false
        val repsMax = set.targetRepsMax ?: calculatedRow.repsMax
        if (set.reps < repsMax) return false
        val planned = set.plannedWeightKg
        if (planned != null && set.weightKg < planned) return false
        return true
    }

    private fun firstFailure(rule: ProgressionRule?, sets: List<ProgressionSet>): Pair<Int, Int>? {
        if (rule == null) return null
        val rowByNumber = rule.rows.associateBy { it.setNumber }
        val required = sets.filter {
            it.kind == SetKind.REQUIRED && it.reps > 0
        }
        for (set in required) {
            val min = set.targetRepsMin
                ?: rowByNumber[set.setNumber]?.repsMin
                ?: continue
            if (set.reps < min) return set.reps to min
        }
        return null
    }

    private fun nextStep(max: MaxEntry, grid: List<GridStep>): GridStep? = stepAfter(max, grid)

    private fun previousStep(max: MaxEntry, grid: List<GridStep>): GridStep? = stepBefore(max, grid)

    private fun stepAfter(max: MaxEntry, grid: List<GridStep>): GridStep? {
        val sorted = grid.sortedBy { it.position }
        val index = indexOfMax(max, sorted) ?: return null
        return sorted.getOrNull(index + 1)
    }

    private fun stepBefore(max: MaxEntry, grid: List<GridStep>): GridStep? {
        val sorted = grid.sortedBy { it.position }
        val index = indexOfMax(max, sorted) ?: return null
        return sorted.getOrNull(index - 1)
    }

    private fun indexOfMax(max: MaxEntry, sorted: List<GridStep>): Int? {
        val position = max.gridPosition
        if (position != null) {
            val byPosition = sorted.indexOfFirst { it.position == position }
            if (byPosition >= 0) return byPosition
        }
        val byValue = sorted.indexOfFirst { kotlin.math.abs(it.valueKg - max.weightKg) < 0.001 }
        return if (byValue >= 0) byValue else null
    }

    private fun isLongBreak(elapsedMillis: Long): Boolean =
        elapsedMillis > LONG_BREAK_DAYS * DAY_MILLIS
}
