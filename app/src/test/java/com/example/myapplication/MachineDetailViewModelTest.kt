package com.example.myapplication

import androidx.lifecycle.viewModelScope
import com.example.myapplication.domain.catalog.Machine
import com.example.myapplication.domain.catalog.MachineRepository
import com.example.myapplication.domain.catalog.WeightOption
import com.example.myapplication.ui.catalog.MachineDetailViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class MachineDetailViewModelTest {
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
    fun blankBaseWeightIsSavedAsZero() = runTest(dispatcher.scheduler) {
        val repository = RecordingMachineRepository()
        val viewModel = MachineDetailViewModel(machineId = 0L, repository = repository)

        viewModel.onNameChange("Жим")
        viewModel.save()
        advanceUntilIdle()

        assertEquals("Жим", repository.lastAddedName)
        assertEquals(0.0, repository.lastAddedBaseWeight ?: -1.0, 0.0)
        assertNull(viewModel.form.value.error)
        viewModel.viewModelScope.cancel()
    }

    @Test
    fun invalidBaseWeightIsRejected() = runTest(dispatcher.scheduler) {
        val repository = RecordingMachineRepository()
        val viewModel = MachineDetailViewModel(machineId = 0L, repository = repository)

        viewModel.onNameChange("Жим")
        viewModel.onBaseWeightChange("abc")
        viewModel.save()
        advanceUntilIdle()

        assertEquals("Введите базовый вес числом", viewModel.form.value.error)
        assertNull(repository.lastAddedName)
        viewModel.viewModelScope.cancel()
    }
}

private class RecordingMachineRepository : MachineRepository {
    var lastAddedName: String? = null
    var lastAddedBaseWeight: Double? = null

    override fun observeMachines(): Flow<List<Machine>> = flowOf(emptyList())

    override fun observeMachine(id: Long): Flow<Machine?> = flowOf(null)

    override fun observeWeightOptions(machineId: Long): Flow<List<WeightOption>> = flowOf(emptyList())

    override suspend fun addMachine(name: String, baseWeightKg: Double, note: String?): Result<Long> {
        lastAddedName = name
        lastAddedBaseWeight = baseWeightKg
        return Result.success(1)
    }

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
