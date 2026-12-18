package com.example.myapplication

import com.example.myapplication.data.catalog.ExerciseRepositoryImpl
import com.example.myapplication.data.local.dao.ExerciseDao
import com.example.myapplication.data.local.dao.ExerciseWithNames
import com.example.myapplication.data.local.entity.ExerciseEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExerciseRepositoryImplTest {
    private val dao = FakeExerciseDao()
    private val repository = ExerciseRepositoryImpl(dao)

    @Test
    fun addExercisePersistsAndMapsNames() = runTest {
        dao.machines += 1L

        val result = repository.addExercise(1L, "Жим лёжа", null, 120, null)

        assertTrue(result.isSuccess)
        val exercise = repository.observeExercises().first().single()
        assertEquals("Жим лёжа", exercise.name)
        assertEquals("Жим Смита", exercise.machineName)
        assertEquals(120, exercise.restSeconds)
    }

    @Test
    fun addExerciseRequiresExistingMachine() = runTest {
        val result = repository.addExercise(99L, "Жим лёжа", null, 120, null)

        assertTrue(result.isFailure)
        assertEquals(0, dao.getById(1L)?.let { 1 } ?: 0)
    }

    @Test
    fun addExerciseRejectsBlankName() = runTest {
        dao.machines += 1L

        val result = repository.addExercise(1L, "  ", null, 120, null)

        assertTrue(result.isFailure)
    }

    @Test
    fun deleteExerciseUsedInOpenSessionIsRejected() = runTest {
        dao.machines += 1L
        val id = repository.addExercise(1L, "Жим", null, 60, null).getOrThrow()
        dao.openSessionUsage = 1

        val result = repository.deleteExercise(id)

        assertTrue(result.isFailure)
        assertEquals(1, dao.items.value.size)
        assertEquals(0, dao.deletedWorkoutLinks.size)
    }

    @Test
    fun deleteExerciseUsedInWorkoutIsAllowed() = runTest {
        dao.machines += 1L
        val id = repository.addExercise(1L, "Жим", null, 60, null).getOrThrow()
        dao.workoutUsage = 1

        val result = repository.deleteExercise(id)

        assertTrue(result.isSuccess)
        assertEquals(0, dao.items.value.size)
        assertEquals(0, dao.workoutUsage)
        assertEquals(listOf(id), dao.deletedWorkoutLinks)
    }

    @Test
    fun deleteUnusedExerciseSucceeds() = runTest {
        dao.machines += 1L
        val id = repository.addExercise(1L, "Жим", null, 60, null).getOrThrow()

        val result = repository.deleteExercise(id)

        assertTrue(result.isSuccess)
        assertEquals(0, dao.items.value.size)
    }
}

private class FakeExerciseDao : ExerciseDao() {
    val machines = mutableListOf<Long>()
    var openSessionUsage = 0
    var workoutUsage = 0
    val deletedWorkoutLinks = mutableListOf<Long>()
    val items = MutableStateFlow<List<ExerciseEntity>>(emptyList())
    private var nextId = 1L

    override fun observeAll(): Flow<List<ExerciseWithNames>> =
        items.map { list -> list.map { it.withNames() } }

    override fun observeById(id: Long): Flow<ExerciseWithNames?> =
        items.map { list -> list.firstOrNull { it.id == id }?.withNames() }

    override suspend fun countMachine(machineId: Long): Int = if (machineId in machines) 1 else 0

    override suspend fun insert(exercise: ExerciseEntity): Long {
        val id = nextId++
        items.value = items.value + exercise.copy(id = id)
        return id
    }

    override suspend fun update(exercise: ExerciseEntity) {
        items.value = items.value.map { if (it.id == exercise.id) exercise else it }
    }

    override suspend fun delete(exercise: ExerciseEntity) {
        items.value = items.value.filterNot { it.id == exercise.id }
    }

    override suspend fun deleteById(id: Long) {
        items.value = items.value.filterNot { it.id == id }
    }

    override suspend fun getById(id: Long): ExerciseEntity? = items.value.firstOrNull { it.id == id }

    override suspend fun countOpenSessionUsage(exerciseId: Long): Int =
        if (openSessionUsage > 0) openSessionUsage else 0

    override suspend fun deleteWorkoutUsage(exerciseId: Long) {
        deletedWorkoutLinks += exerciseId
        workoutUsage = 0
    }

    private fun ExerciseEntity.withNames() = ExerciseWithNames(
        exercise = this,
        machineName = "Жим Смита",
        ruleName = null,
    )
}
