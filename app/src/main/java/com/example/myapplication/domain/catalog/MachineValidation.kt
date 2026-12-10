package com.example.myapplication.domain.catalog

object MachineValidation {
    fun validate(name: String, baseWeightKg: Double): String? {
        if (name.isBlank()) return "Введите название тренажёра"
        if (baseWeightKg.isNaN() || baseWeightKg.isInfinite()) return "Базовый вес должен быть числом"
        if (baseWeightKg < 0) return "Базовый вес не может быть отрицательным"
        return null
    }
}
