package com.example.myapplication

import androidx.lifecycle.viewModelScope
import com.example.myapplication.domain.catalog.Exercise
import com.example.myapplication.domain.catalog.ExerciseRepository
import com.example.myapplication.domain.catalog.Machine
import com.example.myapplication.domain.catalog.MachineRepository
import com.example.myapplication.domain.catalog.ProgressionRuleDraft
import com.example.myapplication.domain.catalog.ProgressionRuleRepository
import com.example.myapplication.domain.catalog.ProgressionRuleSummary
import com.example.myapplication.domain.catalog.WeightOption
import com.example.myapplication.ui.catalog.ExerciseDetailViewModel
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
class ExerciseDetailViewModelTest {
    private val dispatcher = UnconfinedTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun observesWeightOptionsOfSelectedMachine() = runTest(dispatcher.scheduler) {
        val machineRepository = ExerciseDetailFakeMachineRepository(
            options = mapOf(
                1L to emptyList(),
                2L to listOf(WeightOption(id = 10, machineId = 2, valueKg = 20.0, position = 1)),
            ),
        )
        val emptyHistory = object : com.example.myapplication.domain.history.HistoryRepository {
            override fun observeCompletedSessions(): Flow<List<com.example.myapplication.domain.history.CompletedSessionSummary>> =
                flowOf(emptyList())

            override suspend fun loadSessionDetails(
                sessionId: Long,
            ): com.example.myapplication.domain.history.HistorySession? = null

            override suspend fun loadExerciseHistory(
                exerciseId: Long,
                excludeSessionId: Long?,
            ): List<com.example.myapplication.domain.history.ExerciseHistoryEntry> = emptyList()
        }
        val viewModel = ExerciseDetailViewModel(
            exerciseId = 0L,
            exerciseRepository = ExerciseDetailFakeExerciseRepository(),
            machineRepository = machineRepository,
            progressionRuleRepository = ExerciseDetailFakeRuleRepository(),
            historyRepository = emptyHistory,
        )
        val job = launch { viewModel.weightOptions.collect { } }

        viewModel.onMachineChange(1L)
        advanceUntilIdle()
        assertEquals(emptyList<WeightOption>(), viewModel.weightOptions.value)

        viewModel.onMachineChange(2L)
        advanceUntilIdle()
        assertEquals(1, viewModel.weightOptions.value?.size)

        job.cancel()
        viewModel.viewModelScope.cancel()
    }
}

private class ExerciseDetailFakeExerciseRepository : ExerciseRepository {
    override fun observeExercises(): Flow<List<Exercise>> = flowOf(emptyList())

    override fun observeExercise(id: Long): Flow<Exercise?> = flowOf(null)

    override suspend fun addExercise(
        machineId: Long,
        name: String,
        technique: String?,
        restSeconds: Int,
        progressionRuleId: Long?,
    ): Result<Long> = Result.success(1)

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

private class ExerciseDetailFakeMachineRepository(
    private val options: Map<Long, List<WeightOption>>,
) : MachineRepository {
    override fun observeMachines(): Flow<List<Machine>> = flowOf(emptyList())

    override fun observeMachine(id: Long): Flow<Machine?> = flowOf(null)

    override fun observeWeightOptions(machineId: Long): Flow<List<WeightOption>> =
        flowOf(options[machineId].orEmpty())

    override fun observeMachinePhoto(machineId: Long): Flow<ByteArray?> = flowOf(null)

    override fun observeMachinePhotos(): Flow<Map<Long, ByteArray>> = flowOf(emptyMap())

    override suspend fun getMachinePhoto(machineId: Long): ByteArray? = null

    override suspend fun saveMachinePhoto(machineId: Long, jpeg: ByteArray): Result<Unit> =
        Result.success(Unit)

    override suspend fun deleteMachinePhoto(machineId: Long): Result<Unit> = Result.success(Unit)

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

private class ExerciseDetailFakeRuleRepository : ProgressionRuleRepository {
    override fun observeRules(): Flow<List<ProgressionRuleSummary>> = flowOf(emptyList())

    override suspend fun getRule(id: Long): ProgressionRuleSummary? = null

    override suspend fun countRuleUsage(id: Long): Int = 0

    override suspend fun createRule(draft: ProgressionRuleDraft): Result<Long> = Result.success(1)

    override suspend fun updateRule(id: Long, draft: ProgressionRuleDraft): Result<Unit> =
        Result.success(Unit)

    override suspend fun deleteRule(id: Long): Result<Unit> = Result.success(Unit)
}
