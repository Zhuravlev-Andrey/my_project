package com.example.myapplication.domain.model

enum class ExerciseStatus(val code: String) {
    BELOW("BELOW"),
    NORMAL("NORMAL"),
    ABOVE("ABOVE");

    companion object {
        fun fromCode(code: String): ExerciseStatus =
            entries.firstOrNull { it.code == code }
                ?: error("Неизвестный код статуса упражнения: $code")
    }
}
