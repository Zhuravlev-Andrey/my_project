package com.example.myapplication.domain.catalog

import com.example.myapplication.domain.model.SetKind
import kotlinx.coroutines.flow.Flow

data class ProgressionRuleDraft(
    val name: String,
    val successesRequired: Int,
    val rows: List<ProgressionRuleRowDraft>,
)

data class ProgressionRuleRowDraft(
    val setNumber: Int,
    val percent: Double,
    val repsMin: Int,
    val repsMax: Int,
    val kind: SetKind,
)

interface ProgressionRuleRepository {
    fun observeRules(): Flow<List<ProgressionRuleSummary>>

    suspend fun getRule(id: Long): ProgressionRuleSummary?

    suspend fun countRuleUsage(id: Long): Int

    suspend fun createRule(draft: ProgressionRuleDraft): Result<Long>

    suspend fun updateRule(id: Long, draft: ProgressionRuleDraft): Result<Unit>

    suspend fun deleteRule(id: Long): Result<Unit>
}
