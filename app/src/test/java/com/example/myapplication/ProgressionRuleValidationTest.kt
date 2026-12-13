package com.example.myapplication

import com.example.myapplication.domain.catalog.ProgressionRuleDraft
import com.example.myapplication.domain.catalog.ProgressionRuleRowDraft
import com.example.myapplication.domain.model.SetKind
import com.example.myapplication.domain.progression.ProgressionRuleValidation
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ProgressionRuleValidationTest {
    private fun row(
        kind: SetKind = SetKind.REQUIRED,
        repsMin: Int = 8,
        repsMax: Int = 10,
        percent: Double = 70.0,
    ) = ProgressionRuleRowDraft(0, percent, repsMin, repsMax, kind)

    private fun draft(
        rows: List<ProgressionRuleRowDraft> = listOf(row(SetKind.CALCULATED)),
        successes: Int = 2,
        name: String = "Базовое",
    ) = ProgressionRuleDraft(name = name, successesRequired = successes, rows = rows)

    @Test
    fun validRulePasses() {
        assertNull(ProgressionRuleValidation.validate(draft()))
    }

    @Test
    fun requiresName() {
        assertEquals(
            "Введите название правила",
            ProgressionRuleValidation.validate(draft(name = " ")),
        )
    }

    @Test
    fun requiresPositiveSuccesses() {
        assertEquals(
            "Число успехов должно быть больше нуля",
            ProgressionRuleValidation.validate(draft(successes = 0)),
        )
    }

    @Test
    fun requiresExactlyOneCalculatedRow() {
        assertEquals(
            "В правиле должен быть ровно один расчётный подход",
            ProgressionRuleValidation.validate(
                draft(rows = listOf(row(SetKind.REQUIRED), row(SetKind.REQUIRED))),
            ),
        )
    }

    @Test
    fun rejectsRepsOrder() {
        assertEquals(
            "Минимум повторов не больше максимума",
            ProgressionRuleValidation.validate(
                draft(rows = listOf(row(SetKind.CALCULATED, repsMin = 12, repsMax = 10))),
            ),
        )
    }

    @Test
    fun rejectsEmptyRows() {
        assertEquals(
            "Добавьте хотя бы один подход",
            ProgressionRuleValidation.validate(draft(rows = emptyList())),
        )
    }
}
