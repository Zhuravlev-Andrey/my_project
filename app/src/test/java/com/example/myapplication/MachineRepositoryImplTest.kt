package com.example.myapplication

import com.example.myapplication.data.catalog.MachineRepositoryImpl
import com.example.myapplication.data.local.dao.MachineDao
import com.example.myapplication.data.local.entity.MachineEntity
import com.example.myapplication.data.local.entity.MachinePhotoEntity
import com.example.myapplication.data.local.entity.WeightOptionEntity
import com.example.myapplication.domain.catalog.Machine
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MachineRepositoryImplTest {
    private val dao = FakeMachineDao()
    private val repository = MachineRepositoryImpl(dao)

    @Test
    fun observeMachinesMapsEntitiesToDomain() = runTest {
        dao.insert(MachineEntity(name = "Жим Смита", baseWeightKg = 7.0))

        val machines = repository.observeMachines().first()

        assertEquals(listOf(Machine(id = 1, name = "Жим Смита", baseWeightKg = 7.0, note = null)), machines)
    }

    @Test
    fun addMachinePersistsAndReturnsId() = runTest {
        val result = repository.addMachine("Гантели", 31.0, "  вес одной гантели  ")

        assertTrue(result.isSuccess)
        val saved = dao.observeAll().first().single()
        assertEquals("Гантели", saved.name)
        assertEquals(31.0, saved.baseWeightKg, 0.0)
        assertEquals("вес одной гантели", saved.note)
    }

    @Test
    fun addMachineWithPhotoPersistsBoth() = runTest {
        val photo = byteArrayOf(1, 2, 3)

        val id = repository.addMachine("Жим", 7.0, null, photo).getOrThrow()

        assertEquals(photo.toList(), repository.getMachinePhoto(id)?.toList())
        assertEquals(photo.toList(), repository.observeMachinePhoto(id).first()?.toList())
    }

    @Test
    fun observeMachinePhotosReturnsPhotosByMachineId() = runTest {
        val photo = byteArrayOf(1, 2, 3)
        val id = repository.addMachine("Жим", 7.0, null, photo).getOrThrow()

        val photos = repository.observeMachinePhotos().first()

        assertEquals(photo.toList(), photos[id]?.toList())
    }

    @Test
    fun saveReplaceAndDeletePhoto() = runTest {
        val id = repository.addMachine("Жим", 7.0, null).getOrThrow()
        val first = byteArrayOf(1, 2)
        val second = byteArrayOf(3, 4, 5)

        repository.saveMachinePhoto(id, first).getOrThrow()
        assertEquals(first.toList(), repository.getMachinePhoto(id)?.toList())

        repository.saveMachinePhoto(id, second).getOrThrow()
        assertEquals(second.toList(), repository.getMachinePhoto(id)?.toList())

        repository.deleteMachinePhoto(id).getOrThrow()
        assertEquals(null, repository.getMachinePhoto(id))
    }

    @Test
    fun deleteMachineRemovesPhoto() = runTest {
        val id = repository.addMachine("Жим", 7.0, null, byteArrayOf(1)).getOrThrow()

        repository.deleteMachine(id).getOrThrow()

        assertEquals(null, repository.getMachinePhoto(id))
    }

    @Test
    fun addMachineRejectsNegativeWeight() = runTest {
        val result = repository.addMachine("Жим", -5.0, null)

        assertTrue(result.isFailure)
        assertEquals(0, dao.count())
    }

    @Test
    fun updateMachineKeepsNoteWhenChanged() = runTest {
        val id = repository.addMachine("Жим", 7.0, "заметка").getOrThrow()

        val result = repository.updateMachine(id, "Жим Смита", 9.0, "заметка")

        assertTrue(result.isSuccess)
        val saved = dao.getById(id)!!
        assertEquals("Жим Смита", saved.name)
        assertEquals(9.0, saved.baseWeightKg, 0.0)
        assertEquals("заметка", saved.note)
    }

    @Test
    fun deleteUsedMachineIsRejected() = runTest {
        val id = repository.addMachine("Жим", 7.0, null).getOrThrow()
        dao.exercisesUsingMachine = 1

        val result = repository.deleteMachine(id)

        assertTrue(result.isFailure)
        assertEquals(1, dao.count())
    }

    @Test
    fun deleteUnusedMachineRemovesGrid() = runTest {
        val id = repository.addMachine("Жим", 7.0, null).getOrThrow()
        repository.addWeightOption(id, 20.0).getOrThrow()

        val result = repository.deleteMachine(id)

        assertTrue(result.isSuccess)
        assertEquals(0, dao.count())
        assertEquals(0, dao.getWeightOptions(id).size)
    }

    @Test
    fun newStepsAreSortedByWeight() = runTest {
        val machineId = repository.addMachine("Жим", 7.0, null).getOrThrow()

        repository.addWeightOption(machineId, 25.0).getOrThrow()
        repository.addWeightOption(machineId, 20.0).getOrThrow()
        repository.addWeightOption(machineId, 22.0).getOrThrow()

        val options = repository.observeWeightOptions(machineId).first()
        assertEquals(listOf(20.0, 22.0, 25.0), options.map { it.valueKg })
        assertEquals(listOf(1, 2, 3), options.map { it.position })
    }

    @Test
    fun duplicateStepIsRejected() = runTest {
        val machineId = repository.addMachine("Жим", 7.0, null).getOrThrow()
        repository.addWeightOption(machineId, 20.0).getOrThrow()

        val result = repository.addWeightOption(machineId, 20.0)

        assertTrue(result.isFailure)
        assertEquals(1, dao.getWeightOptions(machineId).size)
    }

    @Test
    fun updateStepValueResortsGrid() = runTest {
        val machineId = repository.addMachine("Жим", 7.0, null).getOrThrow()
        val id20 = repository.addWeightOption(machineId, 20.0).getOrThrow()
        repository.addWeightOption(machineId, 25.0).getOrThrow()

        repository.updateWeightOption(machineId, id20, 30.0).getOrThrow()

        val options = repository.observeWeightOptions(machineId).first()
        assertEquals(listOf(25.0, 30.0), options.map { it.valueKg })
        assertEquals(listOf(1, 2), options.map { it.position })
    }

    @Test
    fun deleteStepRenumbersGrid() = runTest {
        val machineId = repository.addMachine("Жим", 7.0, null).getOrThrow()
        val id20 = repository.addWeightOption(machineId, 20.0).getOrThrow()
        repository.addWeightOption(machineId, 22.0).getOrThrow()
        repository.addWeightOption(machineId, 25.0).getOrThrow()

        repository.deleteWeightOption(machineId, id20).getOrThrow()

        val options = repository.observeWeightOptions(machineId).first()
        assertEquals(listOf(22.0, 25.0), options.map { it.valueKg })
        assertEquals(listOf(1, 2), options.map { it.position })
    }

    @Test
    fun duplicateStepValueOnUpdateIsRejected() = runTest {
        val machineId = repository.addMachine("Жим", 7.0, null).getOrThrow()
        repository.addWeightOption(machineId, 20.0).getOrThrow()
        val id22 = repository.addWeightOption(machineId, 22.0).getOrThrow()

        val result = repository.updateWeightOption(machineId, id22, 20.0)

        assertTrue(result.isFailure)
        assertEquals(22.0, dao.getWeightOptions(machineId).first { it.id == id22 }.valueKg, 0.0)
    }
}

private class FakeMachineDao : MachineDao() {
    private val machines = MutableStateFlow<List<MachineEntity>>(emptyList())
    private val photos = MutableStateFlow<Map<Long, ByteArray>>(emptyMap())
    private val options = MutableStateFlow<List<WeightOptionEntity>>(emptyList())
    private var nextMachineId = 1L
    private var nextOptionId = 1L
    var exercisesUsingMachine: Int = 0

    override fun observeAll(): Flow<List<MachineEntity>> = machines

    override fun observeAllPhotos(): Flow<List<MachinePhotoEntity>> =
        photos.map { map ->
            map.map { (machineId, jpeg) -> MachinePhotoEntity(machineId = machineId, jpeg = jpeg) }
        }

    override fun observeById(id: Long): Flow<MachineEntity?> =
        machines.map { list -> list.firstOrNull { it.id == id } }

    override suspend fun getById(id: Long): MachineEntity? = machines.value.firstOrNull { it.id == id }

    override suspend fun insert(machine: MachineEntity): Long {
        val id = nextMachineId++
        machines.value = machines.value + machine.copy(id = id)
        return id
    }

    override suspend fun update(machine: MachineEntity) {
        machines.value = machines.value.map { if (it.id == machine.id) machine else it }
    }

    override suspend fun deleteById(id: Long) {
        machines.value = machines.value.filterNot { it.id == id }
        options.value = options.value.filterNot { it.machineId == id }
        photos.value = photos.value - id
    }

    override fun observePhoto(machineId: Long): Flow<ByteArray?> =
        photos.map { it[machineId] }

    override suspend fun getPhoto(machineId: Long): ByteArray? = photos.value[machineId]

    override suspend fun upsertPhoto(photo: MachinePhotoEntity) {
        photos.value = photos.value + (photo.machineId to photo.jpeg)
    }

    override suspend fun deletePhoto(machineId: Long) {
        photos.value = photos.value - machineId
    }

    override suspend fun insertMachineWithPhoto(machine: MachineEntity, jpeg: ByteArray?): Long {
        val id = insert(machine)
        if (jpeg != null) {
            upsertPhoto(MachinePhotoEntity(machineId = id, jpeg = jpeg))
        }
        return id
    }

    override suspend fun count(): Int = machines.value.size

    override suspend fun countExercises(machineId: Long): Int = exercisesUsingMachine

    override fun observeWeightOptions(machineId: Long): Flow<List<WeightOptionEntity>> =
        options.map { list ->
            list.filter { it.machineId == machineId }
                .sortedWith(compareBy({ it.valueKg }, { it.position }))
        }

    override suspend fun getWeightOptions(machineId: Long): List<WeightOptionEntity> =
        options.value.filter { it.machineId == machineId }
            .sortedWith(compareBy({ it.valueKg }, { it.position }))

    override suspend fun maxPosition(machineId: Long): Int =
        options.value.filter { it.machineId == machineId }.maxOfOrNull { it.position } ?: 0

    override suspend fun valueExists(machineId: Long, valueKg: Double, excludeId: Long): Boolean =
        options.value.any {
            it.machineId == machineId && it.valueKg == valueKg && it.id != excludeId
        }

    override suspend fun insertWeightOption(option: WeightOptionEntity): Long {
        val id = nextOptionId++
        options.value = options.value + option.copy(id = id)
        return id
    }

    override suspend fun updateWeightOptionValue(optionId: Long, valueKg: Double) {
        options.value = options.value.map {
            if (it.id == optionId) it.copy(valueKg = valueKg) else it
        }
    }

    override suspend fun updateWeightOptionPosition(optionId: Long, position: Int) {
        options.value = options.value.map {
            if (it.id == optionId) it.copy(position = position) else it
        }
    }

    override suspend fun deleteWeightOption(optionId: Long, machineId: Long) {
        options.value = options.value.filterNot { it.id == optionId && it.machineId == machineId }
    }

    override suspend fun negateAllPositions(machineId: Long) {
        options.value = options.value.map {
            if (it.machineId == machineId) it.copy(position = -it.position) else it
        }
    }
}
