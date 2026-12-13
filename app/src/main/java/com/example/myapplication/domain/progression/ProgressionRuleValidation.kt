package com.example.myapplication.domain.progression

import com.example.myapplication.domain.catalog.ProgressionRuleDraft
import com.example.myapplication.domain.model.SetKind

object ProgressionRuleValidation {
    fun validate(draft: ProgressionRuleDraft): String? {
        if (draft.name.isBlank()) return "Введите название правила"
        if (draft.successesRequired <= 0) return "Число успехов должно быть больше нуля"
        if (draft.rows.isEmpty()) return "Добавьте хотя бы один подход"
        if (draft.rows.count { it.kind == SetKind.CALCULATED } != 1) {
            return "В правиле должен быть ровно один расчётный подход"
        }
        draft.rows.forEach { row ->
            if (row.percent <= 0.0) return "Процент подхода должен быть больше нуля"
            if (row.repsMin <= 0) return "Минимум повторов должен быть больше нуля"
            if (row.repsMin > row.repsMax) return "Минимум повторов не больше максимума"
        }
        return null
    }
}
