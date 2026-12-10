package com.example.myapplication

import androidx.lifecycle.viewModelScope
import com.example.myapplication.domain.catalog.Machine
import com.example.myapplication.domain.catalog.MachineRepository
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
    fun saveAddsMachineAndUpdatesState() = runTest(dispatcher.scheduler) {
        val repository = FakeMachineRepository()
        val viewModel = MachineListViewModel(repository)
        val job = launch { viewModel.uiState.collect { } }
        viewModel.onNameChange("Жим Смита")
        viewModel.onBaseWeightChange("7")
        viewModel.save()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertTrue(state is MachineListUiState.Content)
        assertEquals("Жим Смита", (state as MachineListUiState.Content).machines.single().name)
        assertEquals("", viewModel.formState.value.name)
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
    fun invalidWeightShowsFormError() = runTest(dispatcher.scheduler) {
        val viewModel = MachineListViewModel(FakeMachineRepository())
        viewModel.onNameChange("Жим")
        viewModel.onBaseWeightChange("abc")
        viewModel.save()

        assertEquals("Введите базовый вес числом", viewModel.formState.value.error)
        viewModel.viewModelScope.cancel()
    }
}

private class FakeMachineRepository : MachineRepository {
    private val state = MutableStateFlow<List<Machine>>(emptyList())
    private var nextId = 1L

    override fun observeMachines(): Flow<List<Machine>> = state

    override suspend fun addMachine(name: String, baseWeightKg: Double, note: String?): Result<Long> {
        val id = nextId++
        state.value = state.value + Machine(id, name.trim(), baseWeightKg, note)
        return Result.success(id)
    }
}

private class FailingMachineRepository : MachineRepository {
    override fun observeMachines(): Flow<List<Machine>> = flow {
        throw IllegalStateException("boom")
    }

    override suspend fun addMachine(name: String, baseWeightKg: Double, note: String?): Result<Long> =
        Result.failure(IllegalStateException("boom"))
}
