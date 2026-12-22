package com.example.myapplication

import com.example.myapplication.domain.catalog.Exercise
import com.example.myapplication.domain.catalog.ExerciseRepository
import com.example.myapplication.domain.catalog.Machine
import com.example.myapplication.domain.catalog.MachineRepository
import com.example.myapplication.domain.catalog.WeightOption
import com.example.myapplication.domain.history.CompletedSessionSummary
import com.example.myapplication.domain.history.ExerciseHistoryEntry
import com.example.myapplication.domain.history.HistoryRepository
import com.example.myapplication.domain.history.HistorySession
import com.example.myapplication.domain.model.ExerciseStatus
import com.example.myapplication.domain.model.SetKind
import com.example.myapplication.domain.workout.FinishSessionResult
import com.example.myapplication.domain.workout.OpenSessionInfo
import com.example.myapplication.domain.workout.RuleRowView
import com.example.myapplication.domain.workout.SaveSetCommand
import com.example.myapplication.domain.workout.SessionSetView
import com.example.myapplication.domain.workout.SessionExerciseView
import com.example.myapplication.domain.workout.WorkoutRepository
import com.example.myapplication.domain.workout.WorkoutSession
import com.example.myapplication.ui.workout.SessionStatusKind
import com.example.myapplication.ui.workout.SessionStatusMessage
import com.example.myapplication.ui.workout.WorkoutSessionEvent
import com.example.myapplication.ui.workout.WorkoutSessionViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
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
    private val machineRepository = FakeMachineRepository()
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
            machineRepository,
        )
        advanceUntilIdle()

        assertEquals("A", viewModel.uiState.value.session?.workoutName)
    }

    @Test
    fun loadsMachinePhotosForSessionExercises() = runTest {
        machineRepository.photos[1] = byteArrayOf(7, 8, 9)
        val viewModel = WorkoutSessionViewModel(
            1, repository, exerciseRepository, historyRepository, progressionRepository,
            machineRepository,
        )
        advanceUntilIdle()

        assertEquals(
            listOf<Byte>(7, 8, 9),
            viewModel.uiState.value.machinePhotos[1]?.toList(),
        )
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
            machineRepository,
        )
        advanceUntilIdle()

        assertEquals(1, viewModel.exerciseHistory.value[10]?.size)
    }

    @Test
    fun savingSetStartsRestTimer() = runTest {
        val viewModel = WorkoutSessionViewModel(
            1, repository, exerciseRepository, historyRepository, progressionRepository,
            machineRepository,
        )
        advanceUntilIdle()
        val exercise = viewModel.uiState.value.session!!.exercises.first()
        val row = exercise.ruleRows.first()

        viewModel.saveSet(exercise, row, 47.0, 10, null)
        advanceUntilIdle()

        assertNotNull(repository.lastCommand)
        assertNotNull(viewModel.restStartedAt.value)
        assertEquals(60, viewModel.restSeconds.value)
    }

    @Test
    fun savingMaxDelegatesToRepository() = runTest {
        val viewModel = WorkoutSessionViewModel(
            1, repository, exerciseRepository, historyRepository, progressionRepository,
            machineRepository,
        )
        advanceUntilIdle()

        viewModel.saveExerciseMax(10, 42.5)
        advanceUntilIdle()

        assertEquals(10L, repository.savedMaxExerciseId)
        assertEquals(42.5, repository.savedMaxWeight!!, 0.0001)
    }

    @Test
    fun applyRecommendationPassesSessionStart() = runTest {
        val viewModel = WorkoutSessionViewModel(
            1, repository, exerciseRepository, historyRepository, progressionRepository,
            machineRepository,
        )
        advanceUntilIdle()

        viewModel.applyRecommendation(5)
        advanceUntilIdle()

        assertEquals(listOf(5L), progressionRepository.appliedExercises)
        assertEquals(listOf(1000L), progressionRepository.appliedSessionStarts)
    }

    @Test
    fun rejectRecommendationPassesSessionStart() = runTest {
        val viewModel = WorkoutSessionViewModel(
            1, repository, exerciseRepository, historyRepository, progressionRepository,
            machineRepository,
        )
        advanceUntilIdle()

        viewModel.rejectRecommendation(5, 10)
        advanceUntilIdle()

        assertEquals(listOf(5L), progressionRepository.rejectedExercises)
        assertEquals(listOf(1000L), progressionRepository.rejectedSessionStarts)
    }

    @Test
    fun applyRecommendationWithoutSessionDoesNotWrite() = runTest {
        repository.session = null
        val viewModel = WorkoutSessionViewModel(
            1, repository, exerciseRepository, historyRepository, progressionRepository,
            machineRepository,
        )
        advanceUntilIdle()

        viewModel.applyRecommendation(5)
        advanceUntilIdle()

        assertEquals(emptyList<Long>(), progressionRepository.appliedExercises)
        assertEquals("Не удалось применить рекомендацию", viewModel.message.value)
    }

    @Test
    fun completeMovesFocusToNextIncompleteExercise() = runTest {
        repository.session = WorkoutSession(
            id = 1,
            workoutName = "A",
            startedAt = 1000,
            finishedAt = null,
            localDate = "2026-12-11",
            exercises = listOf(
                exercise(id = 10, position = 1),
                exercise(id = 11, position = 2, exerciseId = 6, name = "Тяга"),
            ),
        )
        repository.onComplete = { exerciseId ->
            repository.session = repository.session?.let { session ->
                session.copy(
                    exercises = session.exercises.map {
                        if (it.id == exerciseId) it.copy(status = ExerciseStatus.NORMAL) else it
                    },
                )
            }
        }
        val viewModel = WorkoutSessionViewModel(
            1, repository, exerciseRepository, historyRepository, progressionRepository,
            machineRepository,
        )
        advanceUntilIdle()
        assertEquals(10L, viewModel.uiState.value.focusedExerciseId)

        viewModel.completeExercise(10, "Описание")
        advanceUntilIdle()

        assertEquals(11L, viewModel.uiState.value.focusedExerciseId)
    }

    @Test
    fun completeEmitsStatusMessageWhenMovingToNextExercise() = runTest {
        repository.session = WorkoutSession(
            id = 1,
            workoutName = "A",
            startedAt = 1000,
            finishedAt = null,
            localDate = "2026-12-11",
            exercises = listOf(
                exercise(id = 10, position = 1),
                exercise(id = 11, position = 2, exerciseId = 6, name = "Тяга"),
            ),
        )
        repository.onComplete = { exerciseId ->
            repository.session = repository.session?.let { session ->
                session.copy(
                    exercises = session.exercises.map {
                        if (it.id == exerciseId) {
                            it.copy(status = ExerciseStatus.ABOVE)
                        } else {
                            it
                        }
                    },
                )
            }
        }
        val events = mutableListOf<WorkoutSessionEvent>()
        val viewModel = WorkoutSessionViewModel(
            1, repository, exerciseRepository, historyRepository, progressionRepository,
            machineRepository,
        )
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.events.collect { events += it }
        }
        advanceUntilIdle()

        viewModel.completeExercise(10, "Описание")
        advanceUntilIdle()

        assertEquals(11L, viewModel.uiState.value.focusedExerciseId)
        val message = events.filterIsInstance<WorkoutSessionEvent.StatusMessage>().single()
        assertEquals(SessionStatusMessage("Жим лёжа", SessionStatusKind.ABOVE), message.message)
    }

    @Test
    fun skipMovesFocusToNextIncompleteExercise() = runTest {
        repository.session = WorkoutSession(
            id = 1,
            workoutName = "A",
            startedAt = 1000,
            finishedAt = null,
            localDate = "2026-12-11",
            exercises = listOf(
                exercise(id = 10, position = 1),
                exercise(id = 11, position = 2, exerciseId = 6, name = "Тяга"),
            ),
        )
        repository.onSkip = { exerciseId ->
            repository.session = repository.session?.let { session ->
                session.copy(
                    exercises = session.exercises.map {
                        if (it.id == exerciseId) it.copy(skipped = true) else it
                    },
                )
            }
        }
        val viewModel = WorkoutSessionViewModel(
            1, repository, exerciseRepository, historyRepository, progressionRepository,
            machineRepository,
        )
        advanceUntilIdle()

        viewModel.skipExercise(10)
        advanceUntilIdle()

        assertEquals(11L, viewModel.uiState.value.focusedExerciseId)
    }

    @Test
    fun skipEmitsStatusMessageWhenMovingToNextExercise() = runTest {
        repository.session = WorkoutSession(
            id = 1,
            workoutName = "A",
            startedAt = 1000,
            finishedAt = null,
            localDate = "2026-12-11",
            exercises = listOf(
                exercise(id = 10, position = 1),
                exercise(id = 11, position = 2, exerciseId = 6, name = "Тяга"),
            ),
        )
        repository.onSkip = { exerciseId ->
            repository.session = repository.session?.let { session ->
                session.copy(
                    exercises = session.exercises.map {
                        if (it.id == exerciseId) it.copy(skipped = true) else it
                    },
                )
            }
        }
        val events = mutableListOf<WorkoutSessionEvent>()
        val viewModel = WorkoutSessionViewModel(
            1, repository, exerciseRepository, historyRepository, progressionRepository,
            machineRepository,
        )
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.events.collect { events += it }
        }
        advanceUntilIdle()

        viewModel.skipExercise(10)
        advanceUntilIdle()

        assertEquals(11L, viewModel.uiState.value.focusedExerciseId)
        val message = events.filterIsInstance<WorkoutSessionEvent.StatusMessage>().single()
        assertEquals(SessionStatusMessage("Жим лёжа", SessionStatusKind.SKIPPED), message.message)
    }

    @Test
    fun addExerciseFocusesNewExercise() = runTest {
        repository.session = WorkoutSession(
            id = 1,
            workoutName = "A",
            startedAt = 1000,
            finishedAt = null,
            localDate = "2026-12-11",
            exercises = listOf(exercise(id = 10, position = 1)),
        )
        repository.onAddExercise = { id ->
            repository.session = repository.session?.let { session ->
                session.copy(
                    exercises = session.exercises + exercise(
                        id = 12,
                        position = 2,
                        exerciseId = 7,
                        name = "Тяга",
                    ),
                )
            }
            12L
        }
        val viewModel = WorkoutSessionViewModel(
            1, repository, exerciseRepository, historyRepository, progressionRepository,
            machineRepository,
        )
        advanceUntilIdle()

        viewModel.addExercise(7)
        advanceUntilIdle()

        assertEquals(12L, viewModel.uiState.value.focusedExerciseId)
    }

    @Test
    fun finishMarksSessionAndRequestsBodyWeight() = runTest {
        val viewModel = WorkoutSessionViewModel(
            1, repository, exerciseRepository, historyRepository, progressionRepository,
            machineRepository,
        )
        advanceUntilIdle()

        viewModel.finishSession()
        advanceUntilIdle()

        assertEquals(true, viewModel.pendingBodyWeight.value)
    }

    @Test
    fun completingLastExerciseDoesNotFinishSessionAutomatically() = runTest {
        repository.onComplete = { exerciseId ->
            repository.session = repository.session?.let { session ->
                session.copy(
                    exercises = session.exercises.map {
                        if (it.id == exerciseId) it.copy(status = ExerciseStatus.NORMAL) else it
                    },
                )
            }
        }
        val viewModel = WorkoutSessionViewModel(
            1, repository, exerciseRepository, historyRepository, progressionRepository,
            machineRepository,
        )
        advanceUntilIdle()

        viewModel.completeExercise(10, "Последнее")
        advanceUntilIdle()

        assertEquals(0, repository.finishCount)
        assertEquals(false, viewModel.pendingBodyWeight.value)
        assertEquals(10L, viewModel.uiState.value.focusedExerciseId)
    }

    @Test
    fun completingLastExerciseDoesNotEmitTransitionMessage() = runTest {
        repository.onComplete = { exerciseId ->
            repository.session = repository.session?.let { session ->
                session.copy(
                    exercises = session.exercises.map {
                        if (it.id == exerciseId) {
                            it.copy(status = ExerciseStatus.NORMAL)
                        } else {
                            it
                        }
                    },
                )
            }
        }
        val events = mutableListOf<WorkoutSessionEvent>()
        val viewModel = WorkoutSessionViewModel(
            1, repository, exerciseRepository, historyRepository, progressionRepository,
            machineRepository,
        )
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.events.collect { events += it }
        }
        advanceUntilIdle()

        viewModel.completeExercise(10, "Последнее")
        advanceUntilIdle()

        assertEquals(
            emptyList<WorkoutSessionEvent.StatusMessage>(),
            events.filterIsInstance<WorkoutSessionEvent.StatusMessage>(),
        )
    }

    @Test
    fun skippingLastExerciseDoesNotFinishSessionAutomatically() = runTest {
        repository.onSkip = { exerciseId ->
            repository.session = repository.session?.let { session ->
                session.copy(
                    exercises = session.exercises.map {
                        if (it.id == exerciseId) it.copy(skipped = true) else it
                    },
                )
            }
        }
        val viewModel = WorkoutSessionViewModel(
            1, repository, exerciseRepository, historyRepository, progressionRepository,
            machineRepository,
        )
        advanceUntilIdle()

        viewModel.skipExercise(10)
        advanceUntilIdle()

        assertEquals(0, repository.finishCount)
        assertEquals(false, viewModel.pendingBodyWeight.value)
    }

    @Test
    fun savingAddedSetWithoutRuleDropsRuleLinkAndTargets() = runTest {
        val viewModel = WorkoutSessionViewModel(
            1, repository, exerciseRepository, historyRepository, progressionRepository,
            machineRepository,
        )
        advanceUntilIdle()
        val exercise = viewModel.uiState.value.session!!.exercises.first()
        val addedRow = RuleRowView(
            id = 0,
            setNumber = 2,
            percent = 0.0,
            reps = 0,
            kind = SetKind.REQUIRED,
            plannedWeightKg = null,
        )

        viewModel.saveSet(exercise, addedRow, 20.0, 10, existingSetId = 7)
        advanceUntilIdle()

        val command = repository.lastCommand!!
        assertEquals(null, command.progressionRuleRowId)
        assertEquals(null, command.targetReps)
        assertEquals(null, command.plannedPercent)
        assertEquals(20.0, command.weightKg, 0.0001)
        assertEquals(10, command.reps)
    }

    @Test
    fun completeExerciseWithUnsavedSetsShowsMessageAndDoesNotComplete() = runTest {
        repository.session = WorkoutSession(
            id = 1,
            workoutName = "A",
            startedAt = 1000,
            finishedAt = null,
            localDate = "2026-12-11",
            exercises = listOf(exercise(id = 10, position = 1, sets = emptyList())),
        )
        val viewModel = WorkoutSessionViewModel(
            1, repository, exerciseRepository, historyRepository, progressionRepository,
            machineRepository,
        )
        advanceUntilIdle()

        viewModel.completeExercise(10, "Описание")
        advanceUntilIdle()

        assertEquals("Сначала сохраните все подходы", viewModel.message.value)
        assertEquals(null, repository.session?.exercises?.first()?.status)
    }

    @Test
    fun selectExerciseUpdatesFocusedExercise() = runTest {
        repository.session = WorkoutSession(
            id = 1,
            workoutName = "A",
            startedAt = 1000,
            finishedAt = null,
            localDate = "2026-12-11",
            exercises = listOf(
                exercise(id = 10, position = 1),
                exercise(id = 11, position = 2, exerciseId = 6, name = "Тяга"),
            ),
        )
        val viewModel = WorkoutSessionViewModel(
            1, repository, exerciseRepository, historyRepository, progressionRepository,
            machineRepository,
        )
        advanceUntilIdle()

        viewModel.selectExercise(11)
        advanceUntilIdle()

        assertEquals(11L, viewModel.uiState.value.focusedExerciseId)
    }

    @Test
    fun updateDescriptionDelegatesToRepository() = runTest {
        val viewModel = WorkoutSessionViewModel(
            1, repository, exerciseRepository, historyRepository, progressionRepository,
            machineRepository,
        )
        advanceUntilIdle()

        viewModel.updateDescription(10, "Новое описание")
        advanceUntilIdle()

        assertEquals(Triple(1L, 10L, "Новое описание"), repository.updatedDescription)
        assertEquals(10L, viewModel.uiState.value.focusedExerciseId)
    }

    @Test
    fun deleteSetDelegatesToRepository() = runTest {
        val viewModel = WorkoutSessionViewModel(
            1, repository, exerciseRepository, historyRepository, progressionRepository,
            machineRepository,
        )
        advanceUntilIdle()

        viewModel.deleteSet(10, 5, 30)
        advanceUntilIdle()

        assertEquals(Triple(10L, 5L as Long?, 30L as Long?), repository.deletedSet)
    }

    private fun exercise(
        id: Long = 10,
        exerciseId: Long = 5,
        name: String = "Жим лёжа",
        position: Int = 1,
        sets: List<SessionSetView> = listOf(
            SessionSetView(
                id = 1,
                progressionRuleRowId = 30,
                setNumber = 1,
                kind = SetKind.CALCULATED,
                targetReps = 8,
                plannedPercent = 70.0,
                plannedWeightKg = 35.0,
                weightKg = 35.0,
                reps = 8,
            ),
        ),
    ) = SessionExerciseView(
        id = id,
        exerciseId = exerciseId,
        name = name,
        machineName = "Тренажёр",
        position = position,
        description = "",
        status = null,
        skipped = false,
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
                reps = 8,
                kind = SetKind.CALCULATED,
                plannedWeightKg = 35.0,
            ),
        ),
        sets = sets,
    )

    private inner class FakeWorkoutRepository : WorkoutRepository {
        var session: WorkoutSession? = null
        var lastCommand: SaveSetCommand? = null
        var savedMaxExerciseId: Long? = null
        var savedMaxWeight: Double? = null
        var onComplete: (Long) -> Unit = {}
        var onSkip: (Long) -> Unit = {}
        var onAddExercise: (Long) -> Long = { 12L }
        var finishCount = 0
        var updatedDescription: Triple<Long, Long, String>? = null
        var deletedSet: Triple<Long, Long?, Long?>? = null

        override fun observeOpenSession(): Flow<OpenSessionInfo?> = flowOf(null)
        override suspend fun startWorkout(workoutId: Long): Result<Long> = Result.success(1)
        override suspend fun continueSession(sessionId: Long): Result<Long> =
            Result.success(sessionId)
        override suspend fun loadSession(sessionId: Long): WorkoutSession? = session
        override suspend fun saveSet(command: SaveSetCommand): Result<Unit> {
            lastCommand = command
            return Result.success(Unit)
        }

        override suspend fun addSet(sessionId: Long, sessionExerciseId: Long): Result<Unit> =
            Result.success(Unit)

        override suspend fun deleteSet(
            sessionId: Long,
            sessionExerciseId: Long,
            setId: Long?,
            ruleRowId: Long?,
        ): Result<Unit> {
            deletedSet = Triple(sessionExerciseId, setId, ruleRowId)
            return Result.success(Unit)
        }

        override suspend fun updateExerciseDescription(
            sessionId: Long,
            sessionExerciseId: Long,
            description: String,
        ): Result<Unit> {
            updatedDescription = Triple(sessionId, sessionExerciseId, description)
            return Result.success(Unit)
        }

        override suspend fun saveExerciseMax(
            sessionId: Long,
            sessionExerciseId: Long,
            maxWeightKg: Double,
        ): Result<Unit> {
            savedMaxExerciseId = sessionExerciseId
            savedMaxWeight = maxWeightKg
            return Result.success(Unit)
        }

        override suspend fun addExerciseToSession(
            sessionId: Long,
            exerciseId: Long,
        ): Result<Long> = Result.success(onAddExercise(exerciseId))

        override suspend fun completeExercise(
            sessionId: Long,
            sessionExerciseId: Long,
            description: String,
        ): Result<Unit> {
            onComplete(sessionExerciseId)
            return Result.success(Unit)
        }

        override suspend fun skipExercise(sessionExerciseId: Long): Result<Unit> {
            onSkip(sessionExerciseId)
            return Result.success(Unit)
        }

        override suspend fun finishSession(sessionId: Long): Result<FinishSessionResult> {
            finishCount++
            return Result.success(FinishSessionResult(null))
        }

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

    private class FakeMachineRepository : MachineRepository {
        val photos = mutableMapOf<Long, ByteArray>()

        override fun observeMachines(): Flow<List<Machine>> = flowOf(emptyList())
        override fun observeMachine(id: Long): Flow<Machine?> = flowOf(null)
        override fun observeWeightOptions(machineId: Long): Flow<List<WeightOption>> =
            flowOf(emptyList())

        override fun observeMachinePhoto(machineId: Long): Flow<ByteArray?> =
            flowOf(photos[machineId])

        override fun observeMachinePhotos(): Flow<Map<Long, ByteArray>> = flowOf(photos)

        override suspend fun getMachinePhoto(machineId: Long): ByteArray? = photos[machineId]
        override suspend fun saveMachinePhoto(machineId: Long, jpeg: ByteArray): Result<Unit> {
            photos[machineId] = jpeg
            return Result.success(Unit)
        }

        override suspend fun deleteMachinePhoto(machineId: Long): Result<Unit> {
            photos.remove(machineId)
            return Result.success(Unit)
        }

        override suspend fun addMachine(
            name: String,
            baseWeightKg: Double,
            note: String?,
            photoJpeg: ByteArray?,
        ): Result<Long> = Result.success(1)

        override suspend fun updateMachine(
            id: Long,
            name: String,
            baseWeightKg: Double,
            note: String?,
        ): Result<Unit> = Result.success(Unit)

        override suspend fun deleteMachine(id: Long): Result<Unit> = Result.success(Unit)
        override suspend fun addWeightOption(machineId: Long, valueKg: Double): Result<Long> =
            Result.success(1)

        override suspend fun updateWeightOption(
            machineId: Long,
            optionId: Long,
            valueKg: Double,
        ): Result<Unit> = Result.success(Unit)

        override suspend fun deleteWeightOption(machineId: Long, optionId: Long): Result<Unit> =
            Result.success(Unit)
    }

    private inner class FakeHistoryRepository : HistoryRepository {
        var history: List<ExerciseHistoryEntry> = emptyList()

        override fun observeCompletedSessions(): Flow<List<CompletedSessionSummary>> =
            flowOf(emptyList())

        override suspend fun loadSessionDetails(sessionId: Long): HistorySession? = null

        override suspend fun loadExerciseHistory(
            exerciseId: Long,
            excludeSessionId: Long?,
        ): List<ExerciseHistoryEntry> = history
    }
}
