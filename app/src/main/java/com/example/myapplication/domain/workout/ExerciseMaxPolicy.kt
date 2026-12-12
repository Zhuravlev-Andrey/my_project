package com.example.myapplication.domain.workout

import com.example.myapplication.domain.model.SetKind

object ExerciseMaxPolicy {
    /**
     * Первичный максимум после первого сохранённого подхода. Максимум хранится без базового веса.
     * Если расчётный подход выполнен на все повторы, максимум — максимальный фактический рабочий
     * вес без базового веса; иначе — введённый стартовый вес.
     */
    fun initialMax(
        startingWeightKg: Double,
        sets: List<SessionSetView>,
        baseWeightKg: Double,
    ): Double {
        val calculated = sets.firstOrNull { it.kind == SetKind.CALCULATED } ?: return startingWeightKg
        if (!SetStatusCalculator.isCalculatedSuccess(calculated)) return startingWeightKg
        val maxActualWithBase = sets.maxOf { it.weightKg }
        return WeightCalculator.weightWithoutBase(maxActualWithBase, baseWeightKg)
    }

    fun shouldCreateMax(existingMaxWeightKg: Double?, setCountBeforeSave: Int): Boolean =
        existingMaxWeightKg == null && setCountBeforeSave == 0
}
