package com.example.myapplication.domain.catalog

import kotlinx.coroutines.flow.Flow

interface ProgressionRuleRepository {
    fun observeRules(): Flow<List<ProgressionRuleSummary>>

    suspend fun getRule(id: Long): ProgressionRuleSummary?
}
