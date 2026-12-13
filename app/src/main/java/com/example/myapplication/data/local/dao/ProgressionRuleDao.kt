package com.example.myapplication.data.local.dao

import androidx.room.Dao
import androidx.room.Embedded
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Relation
import androidx.room.Transaction
import androidx.room.Update
import com.example.myapplication.data.local.entity.ProgressionRuleEntity
import com.example.myapplication.data.local.entity.ProgressionRuleRowEntity
import kotlinx.coroutines.flow.Flow

data class ProgressionRuleWithRows(
    @Embedded val rule: ProgressionRuleEntity,
    @Relation(parentColumn = "id", entityColumn = "rule_id")
    val rows: List<ProgressionRuleRowEntity>,
)

@Dao
interface ProgressionRuleDao {
    @Transaction
    @Query("SELECT * FROM progression_rule ORDER BY name COLLATE NOCASE")
    fun observeAll(): Flow<List<ProgressionRuleWithRows>>

    @Transaction
    @Query("SELECT * FROM progression_rule WHERE id = :id")
    suspend fun getById(id: Long): ProgressionRuleWithRows?

    @Insert
    suspend fun insertRule(rule: ProgressionRuleEntity): Long

    @Update
    suspend fun updateRule(rule: ProgressionRuleEntity)

    @Insert
    suspend fun insertRows(rows: List<ProgressionRuleRowEntity>)

    @Query("DELETE FROM progression_rule_row WHERE rule_id = :ruleId")
    suspend fun deleteRows(ruleId: Long)

    @Query("DELETE FROM progression_rule WHERE id = :id")
    suspend fun deleteRule(id: Long)

    @Query("SELECT COUNT(*) FROM exercise WHERE progression_rule_id = :id")
    suspend fun countUsage(id: Long): Int

    @Query("SELECT COUNT(*) FROM progression_rule WHERE name = :name COLLATE NOCASE AND id != :excludeId")
    suspend fun countByName(name: String, excludeId: Long): Int
}
