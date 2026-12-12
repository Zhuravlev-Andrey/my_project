package com.example.myapplication

import androidx.lifecycle.viewModelScope
import com.example.myapplication.domain.history.CompletedSessionSummary
import com.example.myapplication.domain.history.ExerciseHistoryEntry
import com.example.myapplication.domain.history.HistoryRepository
import com.example.myapplication.domain.history.HistorySession
import com.example.myapplication.domain.program.Program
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
    private val programs = listOf(
        Program(id = 1, name = "Первая", currentWorkoutId = null, workoutCount = 0),
        Program(id = 2, name = "Вторая", currentWorkoutId = null, workoutCount = 0),
    )
    private val completed = mapOf(
        1L to listOf(CompletedSessionSummary(10, "A", "2026-12-12", 2000)),
        2L to listOf(CompletedSessionSummary(20, "B", "2026-12-11", 1000)),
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
    fun showsCompletedSessionsForSelectedProgram() = runTest(dispatcher.scheduler) {
        val viewModel = WorkoutListViewModel(
            repository = FakeProgramRepository(),
            workoutRepository = FakeWorkoutRepository(),
            historyRepository = FakeHistoryRepository(),
        )
        val job = launch { viewModel.uiState.collect { } }
        advanceUntilIdle()

        assertEquals(listOf(10L), viewModel.uiState.value.completedSessions.map { it.sessionId })

        viewModel.selectProgram(2)
        advanceUntilIdle()

        assertEquals(listOf(20L), viewModel.uiState.value.completedSessions.map { it.sessionId })

        job.cancel()
        viewModel.viewModelScope.cancel()
    }

    private inner class FakeProgramRepository : ProgramRepository {
        override fun observePrograms(): Flow<List<Program>> = flowOf(programs)
        override fun observeProgram(id: Long): Flow<Program?> =
            flowOf(programs.firstOrNull { it.id == id })

        override suspend fun createProgram(name: String): Result<Long> = Result.success(1)
        override suspend fun renameProgram(id: Long, name: String): Result<Unit> = Result.success(Unit)
        override suspend fun deleteProgram(id: Long): Result<Unit> = Result.success(Unit)
        override fun observeWorkouts(planId: Long): Flow<List<WorkoutSummary>> = flowOf(emptyList())
        override fun observeWorkout(id: Long): Flow<WorkoutDetail?> = flowOf(null)
        override suspend fun createWorkout(planId: Long, name: String): Result<Long> =
            Result.success(1)
        override suspend fun renameWorkout(id: Long, name: String): Result<Unit> =
            Result.success(Unit)
        override suspend fun deleteWorkout(id: Long): Result<Unit> = Result.success(Unit)
        override suspend fun moveWorkout(
            planId: Long,
            workoutId: Long,
            offset: Int,
        ): Result<Unit> = Result.success(Unit)
        override suspend fun setCurrentWorkout(planId: Long, workoutId: Long): Result<Unit> =
            Result.success(Unit)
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

    private inner class FakeHistoryRepository : HistoryRepository {
        override fun observeCompletedSessions(planId: Long): Flow<List<CompletedSessionSummary>> =
            flowOf(completed[planId].orEmpty())

        override suspend fun loadSessionDetails(sessionId: Long): HistorySession? = null

        override suspend fun loadExerciseHistory(
            exerciseId: Long,
            excludeSessionId: Long?,
        ): List<ExerciseHistoryEntry> = emptyList()
    }

    private inner class FakeWorkoutRepository : WorkoutRepository {
        override fun observeOpenSession(): Flow<OpenSessionInfo?> = flowOf(null)
        override suspend fun startCurrentWorkout(planId: Long): Result<Long> = Result.success(1)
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
