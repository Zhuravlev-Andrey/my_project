package com.example.myapplication.data.catalog

import com.example.myapplication.data.local.dao.ProgressionRuleDao
import com.example.myapplication.data.local.dao.ProgressionRuleWithRows
import com.example.myapplication.domain.catalog.ProgressionRuleRepository
import com.example.myapplication.domain.catalog.ProgressionRuleRow
import com.example.myapplication.domain.catalog.ProgressionRuleSummary
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ProgressionRuleRepositoryImpl(
    private val progressionRuleDao: ProgressionRuleDao,
) : ProgressionRuleRepository {

    override fun observeRules(): Flow<List<ProgressionRuleSummary>> =
        progressionRuleDao.observeAll().map { rules -> rules.map { it.toDomain() } }

    override suspend fun getRule(id: Long): ProgressionRuleSummary? =
        progressionRuleDao.getById(id)?.toDomain()
}

internal fun ProgressionRuleWithRows.toDomain(): ProgressionRuleSummary =
    ProgressionRuleSummary(
        id = rule.id,
        name = rule.name,
        successesRequired = rule.successesRequired,
        rows = rows.sortedBy { it.setNumber }.map { row ->
            ProgressionRuleRow(
                setNumber = row.setNumber,
                percent = row.percent,
                repsMin = row.repsMin,
                repsMax = row.repsMax,
                kind = row.kind,
            )
        },
    )
