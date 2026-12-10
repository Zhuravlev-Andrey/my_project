package com.example.myapplication.domain.model

enum class SetKind(val code: String) {
    REQUIRED("REQUIRED"),
    CALCULATED("CALCULATED");

    companion object {
        fun fromCode(code: String): SetKind =
            entries.firstOrNull { it.code == code }
                ?: error("Неизвестный код роли подхода: $code")
    }
}
