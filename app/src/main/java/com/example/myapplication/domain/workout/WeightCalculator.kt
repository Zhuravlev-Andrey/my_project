package com.example.myapplication.domain.workout

import kotlin.math.abs

object WeightCalculator {
    /**
     * Считает вес подхода: процент от максимума, затем ближайшая ступень сетки, при равенстве —
     * верхняя, вне сетки — крайняя. Базовый вес снаряда в расчёте не участвует.
     */
    fun calculateWeight(
        percent: Double,
        maxWeightKg: Double,
        grid: List<WeightStep>,
    ): Double? {
        if (grid.isEmpty()) return null
        val target = maxWeightKg * percent / 100.0
        val selected = grid.minWithOrNull(
            compareBy(
                { abs(it.valueKg - target) },
                { -it.valueKg },
            ),
        ) ?: return null
        return selected.valueKg
    }
}
