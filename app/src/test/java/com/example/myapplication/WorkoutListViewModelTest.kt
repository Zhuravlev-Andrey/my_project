package com.example.myapplication

import androidx.lifecycle.viewModelScope
import com.example.myapplication.domain.program.ProgramRepository
import com.example.myapplication.domain.program.WorkoutDetail
import com.example.myapplication.domain.program.WorkoutSummary
import com.example.myapplication.domain.workout.OpenSessionInfo
import com.example.myapplication.domain.workout.WorkoutRepository
import com.example.myapplication.ui.program.WorkoutListViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class WorkoutListViewModelTest {
    private val dispatcher = UnconfinedTestDispatcher()
    private val workouts = listOf(
        WorkoutSummary(id = 1, name = "A", position = 1, exerciseCount = 0, isCurrent = false),
        WorkoutSummary(id = 2, name = "B", position = 2, exerciseCount = 0, isCurrent = true),
    )

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun selectsCurrentWorkoutByDefault() = runTest(dispatcher.scheduler) {
        val viewModel = WorkoutListViewModel(
            repository = FakeProgramRepository(),
            workoutRepository = FakeWorkoutRepository(),
        )
        val job = launch { viewModel.uiState.collect { } }
        advanceUntilIdle()

        assertEquals(listOf(1L, 2L), viewModel.uiState.value.workouts.map { it.id })
        assertEquals(2L, viewModel.uiState.value.selectedWorkoutId)

        job.cancel()
        viewModel.viewModelScope.cancel()
    }

    @Test
    fun selectingChipChangesSelectedWorkout() = runTest(dispatcher.scheduler) {
        val viewModel = WorkoutListViewModel(
            repository = FakeProgramRepository(),
            workoutRepository = FakeWorkoutRepository(),
        )
        val job = launch { viewModel.uiState.collect { } }
        advanceUntilIdle()

        viewModel.selectWorkout(1)
        advanceUntilIdle()

        assertEquals(1L, viewModel.uiState.value.selectedWorkoutId)
        assertEquals("A", viewModel.uiState.value.selectedWorkout?.name)

        job.cancel()
        viewModel.viewModelScope.cancel()
    }

    private inner class FakeProgramRepository : ProgramRepository {
        override fun observeWorkouts(): Flow<List<WorkoutSummary>> = flowOf(workouts)
        override fun observeWorkout(id: Long): Flow<WorkoutDetail?> = flowOf(
            workouts.firstOrNull { it.id == id }?.let {
                WorkoutDetail(
                    id = it.id,
                    name = it.name,
                    position = it.position,
                    isCurrent = it.isCurrent,
                    hasSessions = false,
                    exercises = emptyList(),
                )
            },
        )

        override suspend fun createWorkout(name: String): Result<Long> = Result.success(1)
        override suspend fun renameWorkout(id: Long, name: String): Result<Unit> =
            Result.success(Unit)
        override suspend fun deleteWorkout(id: Long): Result<Unit> = Result.success(Unit)
        override suspend fun moveWorkout(workoutId: Long, offset: Int): Result<Unit> =
            Result.success(Unit)
        override suspend fun setCurrentWorkout(workoutId: Long): Result<Unit> = Result.success(Unit)
        override suspend fun addExercise(workoutId: Long, exerciseId: Long): Result<Long> =
            Result.success(1)
        override suspend fun removeExercise(
            workoutId: Long,
            workoutExerciseId: Long,
        ): Result<Unit> = Result.success(Unit)
        override suspend fun moveExercise(
            workoutId: Long,
            workoutExerciseId: Long,
            offset: Int,
        ): Result<Unit> = Result.success(Unit)
    }

    private inner class FakeWorkoutRepository : WorkoutRepository {
        override fun observeOpenSession(): Flow<OpenSessionInfo?> = flowOf(null)
        override suspend fun startCurrentWorkout(): Result<Long> = Result.success(1)
        override suspend fun loadSession(
            sessionId: Long,
        ): com.example.myapplication.domain.workout.WorkoutSession? = null

        override suspend fun saveSet(
            command: com.example.myapplication.domain.workout.SaveSetCommand,
        ): Result<Unit> = Result.success(Unit)

        override suspend fun addSet(sessionId: Long, sessionExerciseId: Long): Result<Unit> =
            Result.success(Unit)

        override suspend fun completeExercise(
            sessionId: Long,
            sessionExerciseId: Long,
            description: String,
        ): Result<Unit> = Result.success(Unit)

        override suspend fun skipExercise(sessionExerciseId: Long): Result<Unit> =
            Result.success(Unit)

        override suspend fun replaceExercise(
            sessionId: Long,
            sessionExerciseId: Long,
            newExerciseId: Long,
        ): Result<Unit> = Result.success(Unit)

        override suspend fun finishSession(
            sessionId: Long,
        ): Result<com.example.myapplication.domain.workout.FinishSessionResult> =
            Result.success(com.example.myapplication.domain.workout.FinishSessionResult(null))

        override suspend fun deleteSession(sessionId: Long): Result<Unit> = Result.success(Unit)
        override suspend fun saveBodyWeight(
            sessionId: Long,
            weightKg: Double,
            localDate: String,
        ): Result<Unit> = Result.success(Unit)
    }
}
