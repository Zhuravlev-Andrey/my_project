package com.example.myapplication.domain.workout

object SetStatusCalculator {
    /**
     * Локальная проверка успеха расчётного подхода для первичного максимума: повторы достигли
     * целевого числа, а фактический вес не ниже планового. Полный расчёт статуса и серии успехов —
     * область `progression` (`05-add-progression`).
     */
    fun isCalculatedSuccess(set: SessionSetView): Boolean {
        val targetReps = set.targetReps ?: return false
        if (set.reps < targetReps) return false
        val planned = set.plannedWeightKg
        if (planned != null && set.weightKg < planned) return false
        return true
    }
}
