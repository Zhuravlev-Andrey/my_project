package com.example.myapplication.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.myapplication.domain.model.SetKind

@Entity(
    tableName = "progression_rule",
    indices = [Index(value = ["name"], unique = true)],
)
data class ProgressionRuleEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    @ColumnInfo(name = "successes_required") val successesRequired: Int,
)

@Entity(
    tableName = "progression_rule_row",
    foreignKeys = [
        ForeignKey(
            entity = ProgressionRuleEntity::class,
            parentColumns = ["id"],
            childColumns = ["rule_id"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [
        Index(value = ["rule_id"]),
        Index(value = ["rule_id", "set_number"], unique = true),
    ],
)
data class ProgressionRuleRowEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "rule_id") val ruleId: Long,
    @ColumnInfo(name = "set_number") val setNumber: Int,
    val percent: Double,
    @ColumnInfo(name = "reps_min") val repsMin: Int,
    @ColumnInfo(name = "reps_max") val repsMax: Int,
    val kind: SetKind,
)

@Entity(
    tableName = "exercise_max",
    foreignKeys = [
        ForeignKey(
            entity = ExerciseEntity::class,
            parentColumns = ["id"],
            childColumns = ["exercise_id"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index(value = ["exercise_id"])],
)
data class ExerciseMaxEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "exercise_id") val exerciseId: Long,
    @ColumnInfo(name = "weight_kg") val weightKg: Double,
    @ColumnInfo(name = "grid_position") val gridPosition: Int? = null,
    @ColumnInfo(name = "set_on") val setOn: Long,
)
