package com.example.myapplication.domain.workout

import kotlinx.coroutines.flow.Flow

interface WorkoutRepository {
    fun observeOpenSession(): Flow<OpenSessionInfo?>

    suspend fun startWorkout(workoutId: Long): Result<Long>

    suspend fun continueSession(sessionId: Long): Result<Long>

    suspend fun loadSession(sessionId: Long): WorkoutSession?

    suspend fun saveSet(command: SaveSetCommand): Result<Unit>

    suspend fun addSet(sessionId: Long, sessionExerciseId: Long): Result<Unit>

    suspend fun deleteSet(
        sessionId: Long,
        sessionExerciseId: Long,
        setId: Long?,
        ruleRowId: Long?,
    ): Result<Unit>

    suspend fun updateExerciseDescription(
        sessionId: Long,
        sessionExerciseId: Long,
        description: String,
    ): Result<Unit>

    suspend fun saveExerciseMax(
        sessionId: Long,
        sessionExerciseId: Long,
        maxWeightKg: Double,
    ): Result<Unit>

    suspend fun addExerciseToSession(sessionId: Long, exerciseId: Long): Result<Long>

    suspend fun completeExercise(
        sessionId: Long,
        sessionExerciseId: Long,
        description: String,
    ): Result<Unit>

    suspend fun skipExercise(sessionExerciseId: Long): Result<Unit>

    suspend fun finishSession(sessionId: Long): Result<FinishSessionResult>

    suspend fun deleteSession(sessionId: Long): Result<Unit>

    suspend fun deleteCompletedSession(sessionId: Long): Result<Unit>

    suspend fun clearCompletedSessions(): Result<Unit>

    suspend fun saveBodyWeight(
        sessionId: Long,
        weightKg: Double,
        localDate: String,
    ): Result<Unit>
}
