package com.example.myapplication

import com.example.myapplication.data.catalog.MachineRepositoryImpl
import com.example.myapplication.data.local.dao.MachineDao
import com.example.myapplication.data.local.entity.MachineEntity
import com.example.myapplication.domain.catalog.Machine
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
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
    fun addMachineRejectsNegativeWeight() = runTest {
        val result = repository.addMachine("Жим", -5.0, null)

        assertTrue(result.isFailure)
        assertEquals(0, dao.count())
    }
}

private class FakeMachineDao : MachineDao {
    private val state = MutableStateFlow<List<MachineEntity>>(emptyList())
    private var nextId = 1L

    override fun observeAll(): Flow<List<MachineEntity>> = state

    override suspend fun insert(machine: MachineEntity): Long {
        val id = nextId++
        state.value = state.value + machine.copy(id = id)
        return id
    }

    override suspend fun count(): Int = state.value.size
}
