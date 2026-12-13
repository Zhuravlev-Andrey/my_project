package com.example.myapplication.data.catalog

import com.example.myapplication.data.local.dao.ProgressionRuleDao
import com.example.myapplication.data.local.dao.ProgressionRuleWithRows
import com.example.myapplication.data.local.entity.ProgressionRuleEntity
import com.example.myapplication.data.local.entity.ProgressionRuleRowEntity
import com.example.myapplication.domain.catalog.ProgressionRuleDraft
import com.example.myapplication.domain.catalog.ProgressionRuleRepository
import com.example.myapplication.domain.catalog.ProgressionRuleRow
import com.example.myapplication.domain.catalog.ProgressionRuleSummary
import com.example.myapplication.domain.progression.ProgressionRuleValidation
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ProgressionRuleRepositoryImpl(
    private val progressionRuleDao: ProgressionRuleDao,
) : ProgressionRuleRepository {

    override fun observeRules(): Flow<List<ProgressionRuleSummary>> =
        progressionRuleDao.observeAll().map { rules -> rules.map { it.toDomain() } }

    override suspend fun getRule(id: Long): ProgressionRuleSummary? =
        progressionRuleDao.getById(id)?.toDomain()

    override suspend fun countRuleUsage(id: Long): Int = progressionRuleDao.countUsage(id)

    override suspend fun createRule(draft: ProgressionRuleDraft): Result<Long> = runCatching {
        validate(draft, excludeId = 0L)
        val id = progressionRuleDao.insertRule(
            ProgressionRuleEntity(
                name = draft.name.trim(),
                successesRequired = draft.successesRequired,
            ),
        )
        progressionRuleDao.insertRows(draft.toRows(ruleId = id))
        id
    }

    override suspend fun updateRule(id: Long, draft: ProgressionRuleDraft): Result<Unit> =
        runCatching {
            validate(draft, excludeId = id)
            val existing = progressionRuleDao.getById(id)?.rule
                ?: throw IllegalArgumentException("Правило не найдено")
            progressionRuleDao.updateRule(
                existing.copy(
                    name = draft.name.trim(),
                    successesRequired = draft.successesRequired,
                ),
            )
            progressionRuleDao.deleteRows(id)
            progressionRuleDao.insertRows(draft.toRows(ruleId = id))
        }

    override suspend fun deleteRule(id: Long): Result<Unit> = runCatching {
        if (progressionRuleDao.countUsage(id) > 0) {
            throw IllegalStateException("Нельзя удалить правило: оно используется упражнениями")
        }
        progressionRuleDao.deleteRule(id)
    }

    private suspend fun validate(draft: ProgressionRuleDraft, excludeId: Long) {
        ProgressionRuleValidation.validate(draft)?.let { throw IllegalArgumentException(it) }
        if (progressionRuleDao.countByName(draft.name.trim(), excludeId) > 0) {
            throw IllegalArgumentException("Правило с таким названием уже существует")
        }
    }

    private fun ProgressionRuleDraft.toRows(ruleId: Long): List<ProgressionRuleRowEntity> =
        rows.mapIndexed { index, row ->
            ProgressionRuleRowEntity(
                ruleId = ruleId,
                setNumber = index + 1,
                percent = row.percent,
                repsMin = row.repsMin,
                repsMax = row.repsMax,
                kind = row.kind,
            )
        }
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
