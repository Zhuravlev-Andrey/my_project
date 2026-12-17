package com.example.myapplication.domain.workout

import kotlin.math.abs

object WeightCalculator {
    /**
     * Считает вес подхода: процент от максимума без базового веса, ближайшая ступень сетки,
     * при равенстве — верхняя, вне сетки — крайняя ступень, затем прибавляется базовый вес
     * снаряда. Максимальный вес задан с базовым весом (100% = введённый максимум).
     */
    fun calculateWeight(
        percent: Double,
        maxWeightKg: Double,
        grid: List<WeightStep>,
        baseWeightKg: Double,
    ): Double? {
        if (grid.isEmpty()) return null
        val workingMax = (maxWeightKg - baseWeightKg).coerceAtLeast(0.0)
        val target = workingMax * percent / 100.0
        val selected = grid.minWithOrNull(
            compareBy(
                { abs(it.valueKg - target) },
                { -it.valueKg },
            ),
        ) ?: return null
        return selected.valueKg + baseWeightKg
    }

    fun weightWithoutBase(weightWithBaseKg: Double, baseWeightKg: Double): Double =
        weightWithBaseKg - baseWeightKg

    fun weightWithBase(weightWithoutBaseKg: Double, baseWeightKg: Double): Double =
        weightWithoutBaseKg + baseWeightKg
}
