package com.example.myapplication.data.local.dao

import androidx.room.Dao
import androidx.room.Embedded
import androidx.room.Query
import androidx.room.Relation
import androidx.room.Transaction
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
}
