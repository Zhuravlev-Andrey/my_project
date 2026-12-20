package com.example.myapplication.data.backup

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class BackupFile(
    val formatVersion: Int,
    val exportedAt: String,
    val appVersionName: String,
    val dbSchemaVersion: Int,
    val tables: BackupTables,
)

@Serializable
data class BackupTables(
    @SerialName("machine")
    val machine: List<MachineDto>,
    @SerialName("weight_option")
    val weightOption: List<WeightOptionDto>,
    @SerialName("exercise")
    val exercise: List<ExerciseDto>,
    @SerialName("workout")
    val workout: List<WorkoutDto>,
    @SerialName("app_state")
    val appState: List<AppStateDto>,
    @SerialName("workout_exercise")
    val workoutExercise: List<WorkoutExerciseDto>,
    @SerialName("progression_rule")
    val progressionRule: List<ProgressionRuleDto>,
    @SerialName("progression_rule_row")
    val progressionRuleRow: List<ProgressionRuleRowDto>,
    @SerialName("exercise_max")
    val exerciseMax: List<ExerciseMaxDto>,
    @SerialName("session")
    val session: List<SessionDto>,
    @SerialName("session_exercise")
    val sessionExercise: List<SessionExerciseDto>,
    @SerialName("session_set")
    val sessionSet: List<SessionSetDto>,
    @SerialName("body_weight")
    val bodyWeight: List<BodyWeightDto>,
    @SerialName("machine_photo")
    val machinePhoto: List<MachinePhotoDto>? = null,
)

@Serializable
data class MachinePhotoDto(
    val machineId: Long,
    val jpegBase64: String,
)

@Serializable
data class MachineDto(
    val id: Long,
    val name: String,
    val baseWeightKg: Double,
    val note: String?,
)

@Serializable
data class WeightOptionDto(
    val id: Long,
    val machineId: Long,
    val valueKg: Double,
    val position: Int,
)

@Serializable
data class ExerciseDto(
    val id: Long,
    val machineId: Long,
    val name: String,
    val technique: String?,
    val restSeconds: Int,
    val progressionRuleId: Long?,
)

@Serializable
data class WorkoutDto(
    val id: Long,
    val name: String,
    val position: Int,
)

@Serializable
data class AppStateDto(
    val id: Long,
    val currentWorkoutId: Long?,
)

@Serializable
data class WorkoutExerciseDto(
    val id: Long,
    val workoutId: Long,
    val exerciseId: Long,
    val position: Int,
)

@Serializable
data class ProgressionRuleDto(
    val id: Long,
    val name: String,
    val successesRequired: Int,
)

@Serializable
data class ProgressionRuleRowDto(
    val id: Long,
    val ruleId: Long,
    val setNumber: Int,
    val percent: Double,
    val reps: Int,
    val kind: String,
)

@Serializable
data class ExerciseMaxDto(
    val id: Long,
    val exerciseId: Long,
    val weightKg: Double,
    val gridPosition: Int?,
    val setOn: Long,
)

@Serializable
data class SessionDto(
    val id: Long,
    val workoutId: Long?,
    val workoutName: String,
    val startedAt: Long,
    val finishedAt: Long?,
    val localDate: String,
)

@Serializable
data class SessionExerciseDto(
    val id: Long,
    val sessionId: Long,
    val exerciseId: Long?,
    val position: Int,
    val exerciseName: String,
    val description: String?,
    val status: String?,
    val skipped: Boolean,
)

@Serializable
data class SessionSetDto(
    val id: Long,
    val sessionExerciseId: Long,
    val progressionRuleRowId: Long?,
    val setNumber: Int,
    val kind: String,
    val targetReps: Int?,
    val plannedPercent: Double?,
    val plannedWeightKg: Double?,
    val weightKg: Double,
    val reps: Int,
)

@Serializable
data class BodyWeightDto(
    val id: Long,
    val sessionId: Long?,
    val weightKg: Double,
    val localDate: String,
)
