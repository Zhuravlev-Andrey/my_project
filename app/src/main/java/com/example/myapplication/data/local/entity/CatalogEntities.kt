package com.example.myapplication.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "machine")
data class MachineEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    @ColumnInfo(name = "base_weight_kg") val baseWeightKg: Double,
    val note: String? = null,
)

@Entity(
    tableName = "machine_photo",
    foreignKeys = [
        ForeignKey(
            entity = MachineEntity::class,
            parentColumns = ["id"],
            childColumns = ["machine_id"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
)
data class MachinePhotoEntity(
    @PrimaryKey @ColumnInfo(name = "machine_id") val machineId: Long,
    val jpeg: ByteArray,
)

@Entity(
    tableName = "weight_option",
    foreignKeys = [
        ForeignKey(
            entity = MachineEntity::class,
            parentColumns = ["id"],
            childColumns = ["machine_id"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [
        Index(value = ["machine_id"]),
        Index(value = ["machine_id", "position"], unique = true),
        Index(value = ["machine_id", "value_kg"], unique = true),
    ],
)
data class WeightOptionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "machine_id") val machineId: Long,
    @ColumnInfo(name = "value_kg") val valueKg: Double,
    val position: Int,
)

@Entity(
    tableName = "exercise",
    foreignKeys = [
        ForeignKey(
            entity = MachineEntity::class,
            parentColumns = ["id"],
            childColumns = ["machine_id"],
            onDelete = ForeignKey.RESTRICT,
        ),
        ForeignKey(
            entity = ProgressionRuleEntity::class,
            parentColumns = ["id"],
            childColumns = ["progression_rule_id"],
            onDelete = ForeignKey.RESTRICT,
        ),
    ],
    indices = [
        Index(value = ["machine_id"]),
        Index(value = ["progression_rule_id"]),
    ],
)
data class ExerciseEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "machine_id") val machineId: Long,
    val name: String,
    val technique: String? = null,
    @ColumnInfo(name = "rest_seconds") val restSeconds: Int,
    @ColumnInfo(name = "progression_rule_id") val progressionRuleId: Long? = null,
)
