package com.example.myapplication

import androidx.lifecycle.viewModelScope
import com.example.myapplication.domain.catalog.Machine
import com.example.myapplication.domain.catalog.MachinePhotoProcessor
import com.example.myapplication.domain.catalog.MachineRepository
import com.example.myapplication.domain.catalog.WeightOption
import com.example.myapplication.ui.catalog.MachineDetailEvent
import com.example.myapplication.ui.catalog.MachineDetailViewModel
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
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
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
        val viewModel = MachineDetailViewModel(0L, repository, FakePhotoProcessor())

        viewModel.onNameChange("Жим")
        viewModel.save()
        advanceUntilIdle()

        assertEquals("Жим", repository.lastAddedName)
        assertEquals(0.0, repository.lastAddedBaseWeight ?: -1.0, 0.0)
        assertNull(viewModel.form.value.error)
        viewModel.viewModelScope.cancel()
    }

    @Test
    fun newMachineSaveStaysOnFormAndRepeatSaveEmitsSaved() = runTest(dispatcher.scheduler) {
        val repository = RecordingMachineRepository()
        val viewModel = MachineDetailViewModel(0L, repository, FakePhotoProcessor())
        val events = mutableListOf<MachineDetailEvent>()
        val job = launch(dispatcher) { viewModel.events.collect { events += it } }

        viewModel.onNameChange("Жим")
        viewModel.save()
        advanceUntilIdle()

        assertTrue(events.isEmpty())
        assertFalse(viewModel.isNew.value)

        viewModel.save()
        advanceUntilIdle()

        assertEquals(listOf(MachineDetailEvent.Saved), events)
        job.cancel()
        viewModel.viewModelScope.cancel()
    }

    @Test
    fun existingMachineSaveEmitsSaved() = runTest(dispatcher.scheduler) {
        val repository = RecordingMachineRepository().apply {
            machine = Machine(id = 5, name = "Жим", baseWeightKg = 7.0, note = null)
        }
        val viewModel = MachineDetailViewModel(5L, repository, FakePhotoProcessor())
        advanceUntilIdle()
        val events = mutableListOf<MachineDetailEvent>()
        val job = launch(dispatcher) { viewModel.events.collect { events += it } }

        viewModel.save()
        advanceUntilIdle()

        assertEquals(listOf(MachineDetailEvent.Saved), events)
        job.cancel()
        viewModel.viewModelScope.cancel()
    }

    @Test
    fun invalidBaseWeightIsRejected() = runTest(dispatcher.scheduler) {
        val repository = RecordingMachineRepository()
        val viewModel = MachineDetailViewModel(0L, repository, FakePhotoProcessor())

        viewModel.onNameChange("Жим")
        viewModel.onBaseWeightChange("abc")
        viewModel.save()
        advanceUntilIdle()

        assertEquals("Введите базовый вес числом", viewModel.form.value.error)
        assertNull(repository.lastAddedName)
        viewModel.viewModelScope.cancel()
    }

    @Test
    fun newMachineKeepsPendingPhotoAndSavesItWithMachine() = runTest(dispatcher.scheduler) {
        val repository = RecordingMachineRepository()
        val viewModel = MachineDetailViewModel(0L, repository, FakePhotoProcessor())
        val raw = byteArrayOf(1, 2)
        val processed = byteArrayOf(9, 8, 7)

        viewModel.onPhotoSelected(raw)
        advanceUntilIdle()

        assertEquals(processed.toList(), viewModel.form.value.photoJpeg?.toList())
        assertFalse(viewModel.form.value.isProcessingPhoto)
        assertNull(repository.lastSavedPhoto)

        viewModel.onNameChange("Жим")
        viewModel.save()
        advanceUntilIdle()

        assertEquals(processed.toList(), repository.lastAddedPhoto?.toList())
        viewModel.viewModelScope.cancel()
    }

    @Test
    fun existingMachinePhotoIsSavedImmediatelyAndDeleted() = runTest(dispatcher.scheduler) {
        val repository = RecordingMachineRepository().apply {
            machine = Machine(id = 5, name = "Жим", baseWeightKg = 7.0, note = null)
        }
        val viewModel = MachineDetailViewModel(5L, repository, FakePhotoProcessor())
        advanceUntilIdle()
        val processed = byteArrayOf(9, 8, 7)

        viewModel.onPhotoSelected(byteArrayOf(1))
        advanceUntilIdle()

        assertEquals(5L, repository.lastSavedPhotoId)
        assertEquals(processed.toList(), repository.lastSavedPhoto?.toList())
        assertEquals(processed.toList(), viewModel.form.value.photoJpeg?.toList())

        viewModel.deletePhoto()
        advanceUntilIdle()

        assertEquals(5L, repository.lastDeletedPhotoId)
        assertNull(viewModel.form.value.photoJpeg)
        viewModel.viewModelScope.cancel()
    }

    @Test
    fun failedPhotoProcessingKeepsPreviousPhotoAndShowsError() = runTest(dispatcher.scheduler) {
        val previous = byteArrayOf(4, 5)
        val repository = RecordingMachineRepository().apply {
            machine = Machine(id = 5, name = "Жим", baseWeightKg = 0.0, note = null)
            photo = previous
        }
        val processor = FakePhotoProcessor().apply { failure = "Битое изображение" }
        val viewModel = MachineDetailViewModel(5L, repository, processor)
        advanceUntilIdle()

        viewModel.onPhotoSelected(byteArrayOf(2))
        advanceUntilIdle()

        assertEquals(previous.toList(), viewModel.form.value.photoJpeg?.toList())
        assertEquals("Битое изображение", viewModel.message.value)
        assertTrue(repository.lastSavedPhoto == null)
        assertFalse(viewModel.form.value.isProcessingPhoto)
        viewModel.viewModelScope.cancel()
    }

    @Test
    fun deletingPendingPhotoOfNewMachineClearsIt() = runTest(dispatcher.scheduler) {
        val repository = RecordingMachineRepository()
        val viewModel = MachineDetailViewModel(0L, repository, FakePhotoProcessor())
        viewModel.onPhotoSelected(byteArrayOf(1))
        advanceUntilIdle()

        viewModel.deletePhoto()
        advanceUntilIdle()

        assertNull(viewModel.form.value.photoJpeg)
        viewModel.viewModelScope.cancel()
    }
}

private class FakePhotoProcessor : MachinePhotoProcessor {
    var failure: String? = null

    override suspend fun process(raw: ByteArray): Result<ByteArray> =
        failure?.let { Result.failure(IllegalArgumentException(it)) }
            ?: Result.success(byteArrayOf(9, 8, 7))
}

private class RecordingMachineRepository : MachineRepository {
    var lastAddedName: String? = null
    var lastAddedBaseWeight: Double? = null
    var lastAddedPhoto: ByteArray? = null
    var lastSavedPhotoId: Long? = null
    var lastSavedPhoto: ByteArray? = null
    var lastDeletedPhotoId: Long? = null
    var machine: Machine? = null
    var photo: ByteArray? = null

    override fun observeMachines(): Flow<List<Machine>> = flowOf(emptyList())

    override fun observeMachine(id: Long): Flow<Machine?> = flowOf(machine)

    override fun observeMachinePhoto(machineId: Long): Flow<ByteArray?> = flowOf(photo)

    override fun observeMachinePhotos(): Flow<Map<Long, ByteArray>> = flowOf(emptyMap())

    override suspend fun getMachinePhoto(machineId: Long): ByteArray? = photo

    override suspend fun saveMachinePhoto(machineId: Long, jpeg: ByteArray): Result<Unit> {
        lastSavedPhotoId = machineId
        lastSavedPhoto = jpeg
        photo = jpeg
        return Result.success(Unit)
    }

    override suspend fun deleteMachinePhoto(machineId: Long): Result<Unit> {
        lastDeletedPhotoId = machineId
        photo = null
        return Result.success(Unit)
    }

    override fun observeWeightOptions(machineId: Long): Flow<List<WeightOption>> = flowOf(emptyList())

    override suspend fun addMachine(
        name: String,
        baseWeightKg: Double,
        note: String?,
        photoJpeg: ByteArray?,
    ): Result<Long> {
        lastAddedName = name
        lastAddedBaseWeight = baseWeightKg
        lastAddedPhoto = photoJpeg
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
