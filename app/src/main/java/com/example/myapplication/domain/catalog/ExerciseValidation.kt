package com.example.myapplication.domain.catalog

object ExerciseValidation {
    fun validate(name: String, restSeconds: Int): String? {
        if (name.isBlank()) return "Введите название упражнения"
        if (restSeconds < 0) return "Время отдыха не может быть отрицательным"
        return null
    }
}
