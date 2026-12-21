package com.example.myapplication.domain.progression

import com.example.myapplication.domain.model.ExerciseStatus
import kotlinx.coroutines.flow.Flow

interface ProgressionRepository {
    fun observeExercisesWithMax(): Flow<List<ProgressionExercise>>

    fun observeBodyWeights(): Flow<BodyWeightOverview>

    suspend fun loadProgress(exerciseId: Long): ExerciseProgress?

    suspend fun recommendationFor(exerciseId: Long): WeightRecommendation?

    suspend fun statusFor(
        exerciseId: Long,
        currentSets: List<ProgressionSet>,
        excludeSessionId: Long,
    ): ExerciseStatus

    suspend fun applyRecommendation(exerciseId: Long, sessionStartedAt: Long): Result<Unit>

    suspend fun rejectRecommendation(exerciseId: Long, sessionStartedAt: Long): Result<Unit>

    suspend fun deleteAllBodyWeights(): Result<Unit>

    suspend fun deleteAllExerciseMax(): Result<Unit>
}

interface RecommendationRejectionStore {
    fun lastRejectedAt(exerciseId: Long): Long?

    fun markRejected(exerciseId: Long, atMillis: Long)

    fun clearAll()
}
