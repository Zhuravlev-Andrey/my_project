package com.example.myapplication.domain.program

import kotlinx.coroutines.flow.Flow

interface ProgramRepository {
    fun observePrograms(): Flow<List<Program>>

    fun observeProgram(id: Long): Flow<Program?>

    suspend fun createProgram(name: String): Result<Long>

    suspend fun renameProgram(id: Long, name: String): Result<Unit>

    suspend fun deleteProgram(id: Long): Result<Unit>

    fun observeWorkouts(planId: Long): Flow<List<WorkoutSummary>>

    fun observeWorkout(id: Long): Flow<WorkoutDetail?>

    suspend fun createWorkout(planId: Long, name: String): Result<Long>

    suspend fun renameWorkout(id: Long, name: String): Result<Unit>

    suspend fun deleteWorkout(id: Long): Result<Unit>

    suspend fun moveWorkout(planId: Long, workoutId: Long, offset: Int): Result<Unit>

    suspend fun setCurrentWorkout(planId: Long, workoutId: Long): Result<Unit>

    suspend fun addExercise(workoutId: Long, exerciseId: Long): Result<Long>

    suspend fun removeExercise(workoutId: Long, workoutExerciseId: Long): Result<Unit>

    suspend fun moveExercise(workoutId: Long, workoutExerciseId: Long, offset: Int): Result<Unit>
}
