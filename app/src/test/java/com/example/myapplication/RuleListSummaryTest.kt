package com.example.myapplication

import com.example.myapplication.domain.catalog.ProgressionRuleRow
import com.example.myapplication.domain.catalog.ProgressionRuleSummary
import com.example.myapplication.domain.model.SetKind
import com.example.myapplication.ui.progression.ruleSummaryLines
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class RuleListSummaryTest {
    private fun rule(): ProgressionRuleSummary = ProgressionRuleSummary(
        id = 1L,
        name = "Базовое",
        successesRequired = 2,
        rows = listOf(
            ProgressionRuleRow(1, 100.0, 8, SetKind.CALCULATED),
            ProgressionRuleRow(2, 80.0, 8, SetKind.REQUIRED),
            ProgressionRuleRow(3, 70.0, 8, SetKind.REQUIRED),
            ProgressionRuleRow(4, 60.0, 8, SetKind.REQUIRED),
        ),
    )

    @Test
    fun parametersAreShownAsSeparateLines() {
        assertEquals(
            listOf(
                "Подходов: 4",
                "Полных тренировок для повышения: 2",
            ),
            ruleSummaryLines(rule()),
        )
    }

    @Test
    fun calculatedApproachIsNotShown() {
        assertFalse(ruleSummaryLines(rule()).any { it.contains("%") || it.contains("асчётн") })
    }
}
