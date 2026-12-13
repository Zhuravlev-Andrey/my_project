package com.example.myapplication

import com.example.myapplication.domain.catalog.Exercise
import com.example.myapplication.domain.catalog.ExerciseRepository
import com.example.myapplication.domain.history.CompletedSessionSummary
import com.example.myapplication.domain.history.ExerciseHistoryEntry
import com.example.myapplication.domain.history.HistoryRepository
import com.example.myapplication.domain.history.HistorySession
import com.example.myapplication.domain.model.SetKind
import com.example.myapplication.domain.workout.FinishSessionResult
import com.example.myapplication.domain.workout.OpenSessionInfo
import com.example.myapplication.domain.workout.RuleRowView
import com.example.myapplication.domain.workout.SaveSetCommand
import com.example.myapplication.domain.workout.SessionExerciseView
import com.example.myapplication.domain.workout.WorkoutRepository
import com.example.myapplication.domain.workout.WorkoutSession
import com.example.myapplication.ui.workout.WorkoutSessionViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Before
import org.junit.Test

class WorkoutSessionViewModelTest {
    private val dispatcher = StandardTestDispatcher()
    private val repository = FakeWorkoutRepository()
    private val historyRepository = FakeHistoryRepository()
    private val progressionRepository = FakeProgressionRepository()
    private val exerciseRepository = object : ExerciseRepository {
        override fun observeExercises(): Flow<List<Exercise>> = flowOf(emptyList())
        override fun observeExercise(id: Long): Flow<Exercise?> = flowOf(null)
        override suspend fun addExercise(
            machineId: Long,
            name: String,
            technique: String?,
            restSeconds: Int,
            progressionRuleId: Long?,
        ): Result<Long> = Result.success(0)

        override suspend fun updateExercise(
            id: Long,
            machineId: Long,
            name: String,
            technique: String?,
            restSeconds: Int,
            progressionRuleId: Long?,
        ): Result<Unit> = Result.success(Unit)

        override suspend fun deleteExercise(id: Long): Result<Unit> = Result.success(Unit)
    }

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
        repository.session = WorkoutSession(
            id = 1,
            workoutName = "A",
            startedAt = 1000,
            finishedAt = null,
            localDate = "2026-12-11",
            exercises = listOf(exercise()),
        )
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun loadsSessionOnStart() = runTest {
        val viewModel = WorkoutSessionViewModel(
            1, repository, exerciseRepository, historyRepository, progressionRepository,
        )
        advanceUntilIdle()

        assertEquals("A", viewModel.uiState.value.session?.workoutName)
    }

    @Test
    fun loadsExerciseHistoryForSessionExercises() = runTest {
        historyRepository.history = listOf(
            ExerciseHistoryEntry(
                sessionId = 2,
                localDate = "2026-12-10",
                startedAt = 500,
                status = null,
                sets = emptyList(),
            ),
        )
        val viewModel = WorkoutSessionViewModel(
            1, repository, exerciseRepository, historyRepository, progressionRepository,
        )
        advanceUntilIdle()

        assertEquals(1, viewModel.exerciseHistory.value[10]?.size)
    }

    @Test
    fun savingSetStartsRestTimer() = runTest {
        val viewModel = WorkoutSessionViewModel(
            1, repository, exerciseRepository, historyRepository, progressionRepository,
        )
        advanceUntilIdle()
        val exercise = viewModel.uiState.value.session!!.exercises.first()
        val row = exercise.ruleRows.first()

        viewModel.saveSet(exercise, row, 47.0, 10, null, 40.0)
        advanceUntilIdle()

        assertNotNull(repository.lastCommand)
        assertNotNull(viewModel.restStartedAt.value)
        assertEquals(60, viewModel.restSeconds.value)
    }

    @Test
    fun finishMarksSessionAndRequestsBodyWeight() = runTest {
        val viewModel = WorkoutSessionViewModel(
            1, repository, exerciseRepository, historyRepository, progressionRepository,
        )
        advanceUntilIdle()

        viewModel.finishSession()
        advanceUntilIdle()

        assertEquals(true, viewModel.pendingBodyWeight.value)
    }

    private fun exercise() = SessionExerciseView(
        id = 10,
        exerciseId = 5,
        name = "Жим лёжа",
        position = 1,
        description = "",
        status = null,
        skipped = false,
        replacedExerciseId = null,
        restSeconds = 60,
        machineId = 1,
        baseWeightKg = 7.0,
        maxWeightKg = 40.0,
        ruleName = "Базовое",
        ruleRows = listOf(
            RuleRowView(
                id = 30,
                setNumber = 1,
                percent = 70.0,
                repsMin = 8,
                repsMax = 10,
                kind = SetKind.CALCULATED,
                plannedWeightKg = 35.0,
            ),
        ),
        sets = emptyList(),
        pastWeights = emptyList(),
    )

    private inner class FakeWorkoutRepository : WorkoutRepository {
        var session: WorkoutSession? = null
        var lastCommand: SaveSetCommand? = null

        override fun observeOpenSession(): Flow<OpenSessionInfo?> = flowOf(null)
        override suspend fun startCurrentWorkout(planId: Long): Result<Long> = Result.success(1)
        override suspend fun loadSession(sessionId: Long): WorkoutSession? = session
        override suspend fun saveSet(command: SaveSetCommand): Result<Unit> {
            lastCommand = command
            return Result.success(Unit)
        }

        override suspend fun addSet(sessionId: Long, sessionExerciseId: Long): Result<Unit> =
            Result.success(Unit)

        override suspend fun completeExercise(
            sessionId: Long,
            sessionExerciseId: Long,
            description: String,
        ): Result<Unit> = Result.success(Unit)

        override suspend fun skipExercise(sessionExerciseId: Long): Result<Unit> = Result.success(Unit)
        override suspend fun replaceExercise(
            sessionId: Long,
            sessionExerciseId: Long,
            newExerciseId: Long,
        ): Result<Unit> = Result.success(Unit)

        override suspend fun finishSession(sessionId: Long): Result<FinishSessionResult> =
            Result.success(FinishSessionResult(null))

        override suspend fun deleteSession(sessionId: Long): Result<Unit> = Result.success(Unit)
        override suspend fun saveBodyWeight(
            sessionId: Long,
            weightKg: Double,
            localDate: String,
        ): Result<Unit> = Result.success(Unit)
    }

    private inner class FakeHistoryRepository : HistoryRepository {
        var history: List<ExerciseHistoryEntry> = emptyList()

        override fun observeCompletedSessions(planId: Long): Flow<List<CompletedSessionSummary>> =
            flowOf(emptyList())

        override suspend fun loadSessionDetails(sessionId: Long): HistorySession? = null

        override suspend fun loadExerciseHistory(
            exerciseId: Long,
            excludeSessionId: Long?,
        ): List<ExerciseHistoryEntry> = history
    }
}
