package com.example.myapplication

import androidx.lifecycle.viewModelScope
import com.example.myapplication.domain.catalog.Machine
import com.example.myapplication.domain.catalog.MachineRepository
import com.example.myapplication.domain.catalog.WeightOption
import com.example.myapplication.ui.catalog.MachineListUiState
import com.example.myapplication.ui.catalog.MachineListViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class MachineListViewModelTest {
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
    fun emptyRepositoryProducesEmptyState() = runTest(dispatcher.scheduler) {
        val viewModel = MachineListViewModel(FakeMachineRepository())
        val job = launch { viewModel.uiState.collect { } }
        advanceUntilIdle()

        assertEquals(MachineListUiState.Empty, viewModel.uiState.value)
        job.cancel()
        viewModel.viewModelScope.cancel()
    }

    @Test
    fun failedLoadProducesErrorState() = runTest(dispatcher.scheduler) {
        val viewModel = MachineListViewModel(FailingMachineRepository())
        val job = launch { viewModel.uiState.collect { } }
        advanceUntilIdle()

        assertTrue(viewModel.uiState.value is MachineListUiState.Error)
        job.cancel()
        viewModel.viewModelScope.cancel()
    }

    @Test
    fun contentIncludesMachinePhotos() = runTest(dispatcher.scheduler) {
        val machine = Machine(id = 1, name = "Жим Смита", baseWeightKg = 7.0, note = null)
        val photo = byteArrayOf(1, 2, 3)
        val viewModel = MachineListViewModel(
            FakeMachineRepository(
                machines = listOf(machine),
                photos = mapOf(1L to photo),
            ),
        )
        val job = launch { viewModel.uiState.collect { } }
        advanceUntilIdle()

        val content = viewModel.uiState.value as MachineListUiState.Content
        assertEquals(listOf(machine), content.machines)
        assertEquals(photo.toList(), content.photos[1L]?.toList())
        job.cancel()
        viewModel.viewModelScope.cancel()
    }

    @Test
    fun deleteFailureExposesMessage() = runTest(dispatcher.scheduler) {
        val viewModel = MachineListViewModel(FailingMachineRepository())
        viewModel.deleteMachine(1)
        advanceUntilIdle()

        assertEquals("Нельзя удалить", viewModel.message.value)
        viewModel.viewModelScope.cancel()
    }
}

private class FakeMachineRepository(
    machines: List<Machine> = emptyList(),
    private val photos: Map<Long, ByteArray> = emptyMap(),
) : MachineRepository {
    private val state = MutableStateFlow(machines)

    override fun observeMachines(): Flow<List<Machine>> = state

    override fun observeMachine(id: Long): Flow<Machine?> = flow { emit(null) }

    override fun observeWeightOptions(machineId: Long): Flow<List<WeightOption>> = flow { emit(emptyList()) }

    override fun observeMachinePhoto(machineId: Long): Flow<ByteArray?> = flow { emit(null) }

    override fun observeMachinePhotos(): Flow<Map<Long, ByteArray>> = flow { emit(photos) }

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

private class FailingMachineRepository : MachineRepository {
    override fun observeMachines(): Flow<List<Machine>> = flow {
        throw IllegalStateException("boom")
    }

    override fun observeMachine(id: Long): Flow<Machine?> = flow { throw IllegalStateException("boom") }

    override fun observeWeightOptions(machineId: Long): Flow<List<WeightOption>> = flow {
        throw IllegalStateException("boom")
    }

    override fun observeMachinePhoto(machineId: Long): Flow<ByteArray?> = flow {
        throw IllegalStateException("boom")
    }

    override fun observeMachinePhotos(): Flow<Map<Long, ByteArray>> = flow {
        throw IllegalStateException("boom")
    }

    override suspend fun getMachinePhoto(machineId: Long): ByteArray? =
        throw IllegalStateException("boom")

    override suspend fun saveMachinePhoto(machineId: Long, jpeg: ByteArray): Result<Unit> =
        Result.failure(IllegalStateException("boom"))

    override suspend fun deleteMachinePhoto(machineId: Long): Result<Unit> =
        Result.failure(IllegalStateException("boom"))

    override suspend fun addMachine(
        name: String,
        baseWeightKg: Double,
        note: String?,
        photoJpeg: ByteArray?,
    ): Result<Long> = Result.failure(IllegalStateException("boom"))

    override suspend fun updateMachine(
        id: Long,
        name: String,
        baseWeightKg: Double,
        note: String?,
    ): Result<Unit> = Result.failure(IllegalStateException("boom"))

    override suspend fun deleteMachine(id: Long): Result<Unit> =
        Result.failure(IllegalStateException("Нельзя удалить"))

    override suspend fun addWeightOption(machineId: Long, valueKg: Double): Result<Long> =
        Result.failure(IllegalStateException("boom"))

    override suspend fun updateWeightOption(
        machineId: Long,
        optionId: Long,
        valueKg: Double,
    ): Result<Unit> = Result.failure(IllegalStateException("boom"))

    override suspend fun deleteWeightOption(machineId: Long, optionId: Long): Result<Unit> =
        Result.failure(IllegalStateException("boom"))

}
