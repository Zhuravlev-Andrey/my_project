package com.example.myapplication.domain.catalog

import kotlinx.coroutines.flow.Flow

interface ExerciseRepository {
    fun observeExercises(): Flow<List<Exercise>>

    fun observeExercise(id: Long): Flow<Exercise?>

    suspend fun addExercise(
        machineId: Long,
        name: String,
        technique: String?,
        restSeconds: Int,
        progressionRuleId: Long?,
    ): Result<Long>

    suspend fun updateExercise(
        id: Long,
        machineId: Long,
        name: String,
        technique: String?,
        restSeconds: Int,
        progressionRuleId: Long?,
    ): Result<Unit>

    suspend fun deleteExercise(id: Long): Result<Unit>
}
