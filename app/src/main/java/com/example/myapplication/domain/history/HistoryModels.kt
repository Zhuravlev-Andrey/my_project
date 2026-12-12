package com.example.myapplication.domain.history

import com.example.myapplication.domain.model.ExerciseStatus
import com.example.myapplication.domain.model.SetKind

data class CompletedSessionSummary(
    val sessionId: Long,
    val workoutName: String,
    val localDate: String,
    val startedAt: Long,
)

data class HistorySet(
    val setNumber: Int,
    val kind: SetKind,
    val targetRepsMin: Int?,
    val targetRepsMax: Int?,
    val plannedPercent: Double?,
    val plannedWeightKg: Double?,
    val weightKg: Double,
    val reps: Int,
)

data class HistoryExercise(
    val id: Long,
    val exerciseId: Long,
    val name: String,
    val position: Int,
    val description: String?,
    val status: ExerciseStatus?,
    val skipped: Boolean,
    val sets: List<HistorySet>,
)

data class HistorySession(
    val id: Long,
    val workoutName: String,
    val localDate: String,
    val startedAt: Long,
    val finishedAt: Long?,
    val exercises: List<HistoryExercise>,
)

data class ExerciseHistoryEntry(
    val sessionId: Long,
    val localDate: String,
    val startedAt: Long,
    val status: ExerciseStatus?,
    val sets: List<HistorySet>,
)
