package com.example.myapplication.domain.workout

object ExerciseMaxPolicy {
    fun validateWeight(maxWeightKg: Double): String? {
        if (maxWeightKg.isNaN() || maxWeightKg.isInfinite()) {
            return "Максимальный вес должен быть числом"
        }
        if (maxWeightKg <= 0.0) return "Введите максимальный вес больше 0"
        return null
    }

    fun recalculatePlannedWeights(
        rows: List<RuleRowView>,
        maxWeightKg: Double?,
        grid: List<WeightStep>,
        baseWeightKg: Double,
    ): List<RuleRowView> = rows.map { row ->
        row.copy(
            plannedWeightKg = maxWeightKg?.let {
                WeightCalculator.calculateWeight(row.percent, it, grid, baseWeightKg)
            },
        )
    }
}
