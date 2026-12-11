package com.example.myapplication.domain.catalog

import com.example.myapplication.domain.model.SetKind

data class Exercise(
    val id: Long,
    val machineId: Long,
    val machineName: String,
    val name: String,
    val technique: String?,
    val restSeconds: Int,
    val progressionRuleId: Long?,
    val progressionRuleName: String?,
)

data class ProgressionRuleSummary(
    val id: Long,
    val name: String,
    val successesRequired: Int,
    val rows: List<ProgressionRuleRow>,
) {
    val setCount: Int get() = rows.size
    val hasCalculated: Boolean get() = rows.any { it.kind == SetKind.CALCULATED }
}

data class ProgressionRuleRow(
    val setNumber: Int,
    val percent: Double,
    val repsMin: Int,
    val repsMax: Int,
    val kind: SetKind,
)
