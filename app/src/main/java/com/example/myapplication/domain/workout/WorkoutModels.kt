package com.example.myapplication.domain.workout

import com.example.myapplication.domain.model.ExerciseStatus
import com.example.myapplication.domain.model.SetKind

data class WeightStep(
    val id: Long,
    val valueKg: Double,
    val position: Int,
)

data class RuleRowView(
    val id: Long,
    val setNumber: Int,
    val percent: Double,
    val reps: Int,
    val kind: SetKind,
    val plannedWeightKg: Double?,
)

data class SessionSetView(
    val id: Long,
    val progressionRuleRowId: Long?,
    val setNumber: Int,
    val kind: SetKind,
    val targetReps: Int?,
    val plannedPercent: Double?,
    val plannedWeightKg: Double?,
    val weightKg: Double,
    val reps: Int,
)

data class SessionExerciseView(
    val id: Long,
    val exerciseId: Long,
    val name: String,
    val position: Int,
    val description: String,
    val status: ExerciseStatus?,
    val computedStatus: ExerciseStatus? = null,
    val skipped: Boolean,
    val replacedExerciseId: Long?,
    val restSeconds: Int,
    val machineId: Long,
    val baseWeightKg: Double,
    val maxWeightKg: Double?,
    val ruleName: String?,
    val ruleRows: List<RuleRowView>,
    val sets: List<SessionSetView>,
    val pastWeights: List<Double>,
    val hasWeightGrid: Boolean = true,
) {
    val hasMax: Boolean get() = maxWeightKg != null
    val hasSavedSet: Boolean get() = sets.isNotEmpty()
    val isCompleted: Boolean get() = status != null || skipped
    val hasRuleWithoutWeightGrid: Boolean get() = ruleRows.isNotEmpty() && !hasWeightGrid
}

data class WorkoutSession(
    val id: Long,
    val workoutName: String,
    val startedAt: Long,
    val finishedAt: Long?,
    val localDate: String,
    val exercises: List<SessionExerciseView>,
) {
    val isFinished: Boolean get() = finishedAt != null
}

data class OpenSessionInfo(
    val id: Long,
    val workoutName: String,
    val localDate: String,
)

data class FinishSessionResult(
    val nextWorkoutId: Long?,
)

data class SaveSetCommand(
    val sessionId: Long,
    val sessionExerciseId: Long,
    val setNumber: Int,
    val progressionRuleRowId: Long?,
    val kind: SetKind,
    val targetReps: Int?,
    val plannedPercent: Double?,
    val plannedWeightKg: Double?,
    val weightKg: Double,
    val reps: Int,
    val existingSetId: Long?,
    val baseWeightKg: Double,
    val startingWeightKg: Double?,
)
