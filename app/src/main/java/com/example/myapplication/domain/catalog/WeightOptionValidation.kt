package com.example.myapplication.domain.catalog

object WeightOptionValidation {
    fun validate(valueKg: Double): String? {
        if (valueKg.isNaN() || valueKg.isInfinite()) return "Вес ступени должен быть числом"
        if (valueKg < 0) return "Вес ступени не может быть отрицательным"
        return null
    }
}
