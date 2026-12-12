package com.example.myapplication.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.myapplication.domain.model.ExerciseStatus
import com.example.myapplication.domain.model.SetKind

@Entity(
    tableName = "session",
    foreignKeys = [
        ForeignKey(
            entity = WorkoutEntity::class,
            parentColumns = ["id"],
            childColumns = ["workout_id"],
            onDelete = ForeignKey.RESTRICT,
        ),
    ],
    indices = [
        Index(value = ["workout_id"]),
        Index(value = ["local_date"]),
    ],
)
data class SessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "workout_id") val workoutId: Long,
    @ColumnInfo(name = "workout_name") val workoutName: String,
    @ColumnInfo(name = "started_at") val startedAt: Long,
    @ColumnInfo(name = "finished_at") val finishedAt: Long? = null,
    @ColumnInfo(name = "local_date") val localDate: String,
)

@Entity(
    tableName = "session_exercise",
    foreignKeys = [
        ForeignKey(
            entity = SessionEntity::class,
            parentColumns = ["id"],
            childColumns = ["session_id"],
            onDelete = ForeignKey.CASCADE,
        ),
        ForeignKey(
            entity = ExerciseEntity::class,
            parentColumns = ["id"],
            childColumns = ["exercise_id"],
            onDelete = ForeignKey.RESTRICT,
        ),
        ForeignKey(
            entity = ExerciseEntity::class,
            parentColumns = ["id"],
            childColumns = ["replaced_exercise_id"],
            onDelete = ForeignKey.SET_NULL,
        ),
    ],
    indices = [
        Index(value = ["session_id", "position"], unique = true),
        Index(value = ["exercise_id"]),
        Index(value = ["replaced_exercise_id"]),
    ],
)
data class SessionExerciseEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "session_id") val sessionId: Long,
    @ColumnInfo(name = "exercise_id") val exerciseId: Long,
    @ColumnInfo(name = "replaced_exercise_id") val replacedExerciseId: Long? = null,
    val position: Int,
    @ColumnInfo(name = "exercise_name") val exerciseName: String,
    val description: String? = null,
    val status: ExerciseStatus? = null,
    @ColumnInfo(name = "skipped", defaultValue = "0") val skipped: Boolean = false,
)

@Entity(
    tableName = "session_set",
    foreignKeys = [
        ForeignKey(
            entity = SessionExerciseEntity::class,
            parentColumns = ["id"],
            childColumns = ["session_exercise_id"],
            onDelete = ForeignKey.CASCADE,
        ),
        ForeignKey(
            entity = ProgressionRuleRowEntity::class,
            parentColumns = ["id"],
            childColumns = ["progression_rule_row_id"],
            onDelete = ForeignKey.SET_NULL,
        ),
    ],
    indices = [
        Index(value = ["session_exercise_id", "set_number"], unique = true),
        Index(value = ["progression_rule_row_id"]),
    ],
)
data class SessionSetEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "session_exercise_id") val sessionExerciseId: Long,
    @ColumnInfo(name = "progression_rule_row_id") val progressionRuleRowId: Long? = null,
    @ColumnInfo(name = "set_number") val setNumber: Int,
    val kind: SetKind,
    @ColumnInfo(name = "target_reps_min") val targetRepsMin: Int? = null,
    @ColumnInfo(name = "target_reps_max") val targetRepsMax: Int? = null,
    @ColumnInfo(name = "planned_percent") val plannedPercent: Double? = null,
    @ColumnInfo(name = "planned_weight_kg") val plannedWeightKg: Double? = null,
    @ColumnInfo(name = "weight_kg") val weightKg: Double,
    val reps: Int,
)

@Entity(
    tableName = "body_weight",
    foreignKeys = [
        ForeignKey(
            entity = SessionEntity::class,
            parentColumns = ["id"],
            childColumns = ["session_id"],
            onDelete = ForeignKey.SET_NULL,
        ),
    ],
    indices = [
        Index(value = ["local_date"]),
        Index(value = ["session_id"]),
    ],
)
data class BodyWeightEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "session_id") val sessionId: Long? = null,
    @ColumnInfo(name = "weight_kg") val weightKg: Double,
    @ColumnInfo(name = "local_date") val localDate: String,
)
