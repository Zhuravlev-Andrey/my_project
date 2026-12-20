package com.example.myapplication

import androidx.lifecycle.viewModelScope
import com.example.myapplication.domain.history.CompletedSessionSummary
import com.example.myapplication.domain.history.ExerciseHistoryEntry
import com.example.myapplication.domain.history.HistoryRepository
import com.example.myapplication.domain.history.HistorySession
import com.example.myapplication.domain.model.SetKind
import com.example.myapplication.domain.program.ProgramRepository
import com.example.myapplication.domain.program.WorkoutDetail
import com.example.myapplication.domain.program.WorkoutExerciseItem
import com.example.myapplication.domain.program.WorkoutSummary
import com.example.myapplication.domain.workout.OpenSessionInfo
import com.example.myapplication.domain.workout.WorkoutRepository
import com.example.myapplication.ui.program.WorkoutListViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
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
            historyRepository = FakeHistoryRepository(),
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
            historyRepository = FakeHistoryRepository(),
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

    @Test
    fun loadsHistoryForSelectedWorkoutExercises() = runTest(dispatcher.scheduler) {
        val historyRepository = FakeHistoryRepository()
        val viewModel = WorkoutListViewModel(
            repository = FakeProgramRepository(),
            workoutRepository = FakeWorkoutRepository(),
            historyRepository = historyRepository,
        )
        val job = launch { viewModel.uiState.collect { } }
        advanceUntilIdle()

        assertEquals(1, viewModel.uiState.value.exerciseHistory[2]?.size)
        assertEquals("2026-12-10", viewModel.uiState.value.exerciseHistory[2]?.first()?.localDate)

        job.cancel()
        viewModel.viewModelScope.cancel()
    }

    @Test
    fun followsNewCurrentWorkoutAfterSessionFinishes() = runTest(dispatcher.scheduler) {
        val repository = FakeProgramRepository()
        val viewModel = WorkoutListViewModel(
            repository = repository,
            workoutRepository = FakeWorkoutRepository(),
            historyRepository = FakeHistoryRepository(),
        )
        val job = launch { viewModel.uiState.collect { } }
        advanceUntilIdle()
        assertEquals(2L, viewModel.uiState.value.selectedWorkoutId)

        repository.setCurrent(1L)
        advanceUntilIdle()

        assertEquals(1L, viewModel.uiState.value.selectedWorkoutId)
        assertEquals("A", viewModel.uiState.value.selectedWorkout?.name)
        job.cancel()
        viewModel.viewModelScope.cancel()
    }

    @Test
    fun manualSelectionStaysWhenCurrentWorkoutDoesNotChange() = runTest(dispatcher.scheduler) {
        val repository = FakeProgramRepository()
        val viewModel = WorkoutListViewModel(
            repository = repository,
            workoutRepository = FakeWorkoutRepository(),
            historyRepository = FakeHistoryRepository(),
        )
        val job = launch { viewModel.uiState.collect { } }
        advanceUntilIdle()

        viewModel.selectWorkout(1)
        repository.setCurrent(2L)
        advanceUntilIdle()

        assertEquals(1L, viewModel.uiState.value.selectedWorkoutId)
        job.cancel()
        viewModel.viewModelScope.cancel()
    }

    @Test
    fun continuingOpenSessionDelegatesToRepository() = runTest(dispatcher.scheduler) {
        val workoutRepository = FakeWorkoutRepository().apply {
            openSession = OpenSessionInfo(
                id = 5,
                workoutId = 1,
                workoutName = "A",
                localDate = "2026-12-20",
            )
        }
        val viewModel = WorkoutListViewModel(
            repository = FakeProgramRepository(),
            workoutRepository = workoutRepository,
            historyRepository = FakeHistoryRepository(),
        )
        val job = launch { viewModel.openSession.collect { } }
        advanceUntilIdle()

        viewModel.openCurrentSession()
        advanceUntilIdle()

        assertEquals(5L, workoutRepository.continuedSessionId)

        job.cancel()
        viewModel.viewModelScope.cancel()
    }

    @Test
    fun startWorkoutPassesSelectedWorkoutId() = runTest(dispatcher.scheduler) {
        val workoutRepository = FakeWorkoutRepository()
        val viewModel = WorkoutListViewModel(
            repository = FakeProgramRepository(),
            workoutRepository = workoutRepository,
            historyRepository = FakeHistoryRepository(),
        )
        val job = launch { viewModel.uiState.collect { } }
        advanceUntilIdle()

        viewModel.selectWorkout(1)
        advanceUntilIdle()
        viewModel.startWorkout()
        advanceUntilIdle()

        assertEquals(1L, workoutRepository.startedWorkoutId)

        job.cancel()
        viewModel.viewModelScope.cancel()
    }

    private inner class FakeHistoryRepository : HistoryRepository {
        override fun observeCompletedSessions(): Flow<List<CompletedSessionSummary>> =
            flowOf(emptyList())

        override suspend fun loadSessionDetails(sessionId: Long): HistorySession? = null

        override suspend fun loadExerciseHistory(
            exerciseId: Long,
            excludeSessionId: Long?,
        ): List<ExerciseHistoryEntry> = listOf(
            ExerciseHistoryEntry(
                sessionId = 5,
                localDate = "2026-12-10",
                startedAt = 100,
                status = null,
                sets = listOf(
                    com.example.myapplication.domain.history.HistorySet(
                        setNumber = 1,
                        kind = SetKind.CALCULATED,
                        targetReps = 8,
                        plannedPercent = 70.0,
                        plannedWeightKg = 70.0,
                        weightKg = 70.0,
                        reps = 8,
                    ),
                ),
            ),
        )
    }

    private inner class FakeProgramRepository : ProgramRepository {
        private val workoutState = MutableStateFlow(workouts)

        fun setCurrent(id: Long) {
            workoutState.value = workoutState.value.map { it.copy(isCurrent = it.id == id) }
        }

        override fun observeWorkouts(): Flow<List<WorkoutSummary>> = workoutState
        override fun observeWorkout(id: Long): Flow<WorkoutDetail?> = flowOf(
            workoutState.value.firstOrNull { it.id == id }?.let {
                WorkoutDetail(
                    id = it.id,
                    name = it.name,
                    position = it.position,
                    isCurrent = it.isCurrent,
                    exercises = if (it.id == 2L) {
                        listOf(
                            WorkoutExerciseItem(
                                id = 1,
                                exerciseId = 2,
                                name = "Жим лёжа",
                                position = 1,
                                progressionRuleName = "Базовое",
                            ),
                        )
                    } else {
                        emptyList()
                    },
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
        var openSession: OpenSessionInfo? = null
        override fun observeOpenSession(): Flow<OpenSessionInfo?> = flowOf(openSession)
        var startedWorkoutId: Long? = null
        var continuedSessionId: Long? = null
        override suspend fun startWorkout(workoutId: Long): Result<Long> {
            startedWorkoutId = workoutId
            return Result.success(1)
        }
        override suspend fun continueSession(sessionId: Long): Result<Long> {
            continuedSessionId = sessionId
            return Result.success(sessionId)
        }
        override suspend fun loadSession(
            sessionId: Long,
        ): com.example.myapplication.domain.workout.WorkoutSession? = null

        override suspend fun saveSet(
            command: com.example.myapplication.domain.workout.SaveSetCommand,
        ): Result<Unit> = Result.success(Unit)

        override suspend fun addSet(sessionId: Long, sessionExerciseId: Long): Result<Unit> =
            Result.success(Unit)

        override suspend fun deleteSet(
            sessionId: Long,
            sessionExerciseId: Long,
            setId: Long?,
            ruleRowId: Long?,
        ): Result<Unit> = Result.success(Unit)

        override suspend fun updateExerciseDescription(
            sessionId: Long,
            sessionExerciseId: Long,
            description: String,
        ): Result<Unit> = Result.success(Unit)

        override suspend fun saveExerciseMax(
            sessionId: Long,
            sessionExerciseId: Long,
            maxWeightKg: Double,
        ): Result<Unit> = Result.success(Unit)

        override suspend fun addExerciseToSession(
            sessionId: Long,
            exerciseId: Long,
        ): Result<Long> = Result.success(1)

        override suspend fun completeExercise(
            sessionId: Long,
            sessionExerciseId: Long,
            description: String,
        ): Result<Unit> = Result.success(Unit)

        override suspend fun skipExercise(sessionExerciseId: Long): Result<Unit> =
            Result.success(Unit)

        override suspend fun finishSession(
            sessionId: Long,
        ): Result<com.example.myapplication.domain.workout.FinishSessionResult> =
            Result.success(com.example.myapplication.domain.workout.FinishSessionResult(null))

        override suspend fun deleteSession(sessionId: Long): Result<Unit> = Result.success(Unit)
        override suspend fun deleteCompletedSession(sessionId: Long): Result<Unit> =
            Result.success(Unit)
        override suspend fun clearCompletedSessions(): Result<Unit> = Result.success(Unit)
        override suspend fun saveBodyWeight(
            sessionId: Long,
            weightKg: Double,
            localDate: String,
        ): Result<Unit> = Result.success(Unit)
    }
}
