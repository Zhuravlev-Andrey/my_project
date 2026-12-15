package com.example.myapplication.domain.program

import kotlinx.coroutines.flow.Flow

interface ProgramRepository {
    fun observeWorkouts(): Flow<List<WorkoutSummary>>

    fun observeWorkout(id: Long): Flow<WorkoutDetail?>

    suspend fun createWorkout(name: String): Result<Long>

    suspend fun renameWorkout(id: Long, name: String): Result<Unit>

    suspend fun deleteWorkout(id: Long): Result<Unit>

    suspend fun moveWorkout(workoutId: Long, offset: Int): Result<Unit>

    suspend fun setCurrentWorkout(workoutId: Long): Result<Unit>

    suspend fun addExercise(workoutId: Long, exerciseId: Long): Result<Long>

    suspend fun removeExercise(workoutId: Long, workoutExerciseId: Long): Result<Unit>

    suspend fun moveExercise(workoutId: Long, workoutExerciseId: Long, offset: Int): Result<Unit>
}
