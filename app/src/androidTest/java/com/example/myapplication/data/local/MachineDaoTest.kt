package com.example.myapplication.data.local

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.myapplication.data.local.entity.ExerciseEntity
import com.example.myapplication.data.local.entity.MachineEntity
import com.example.myapplication.data.local.entity.MachinePhotoEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MachineDaoTest {
    private lateinit var database: AppDatabase

    @Before
    fun createDatabase() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).build()
    }

    @After
    fun closeDatabase() {
        database.close()
    }

    @Test
    fun insertAndObserveMachines() = runBlocking {
        val id = database.machineDao().insert(
            MachineEntity(name = "Жим Смита", baseWeightKg = 7.0, note = "настройка сиденья"),
        )

        val machines = database.machineDao().observeAll().first()

        assertEquals(1, machines.size)
        assertEquals(id, machines.single().id)
        assertEquals("Жим Смита", machines.single().name)
        assertTrue(database.machineDao().count() == 1)
    }

    @Test
    fun newStepsAreSortedByWeight() = runBlocking {
        val dao = database.machineDao()
        val machineId = dao.insert(MachineEntity(name = "Жим", baseWeightKg = 7.0))

        dao.addWeightOptionSorted(machineId, 25.0).getOrThrow()
        dao.addWeightOptionSorted(machineId, 20.0).getOrThrow()
        dao.addWeightOptionSorted(machineId, 22.0).getOrThrow()

        val options = dao.getWeightOptions(machineId)
        assertEquals(listOf(20.0, 22.0, 25.0), options.map { it.valueKg })
        assertEquals(listOf(1, 2, 3), options.map { it.position })
    }

    @Test
    fun duplicateStepIsRejected() = runBlocking {
        val dao = database.machineDao()
        val machineId = dao.insert(MachineEntity(name = "Жим", baseWeightKg = 7.0))
        dao.addWeightOptionSorted(machineId, 20.0).getOrThrow()

        val result = dao.addWeightOptionSorted(machineId, 20.0)

        assertTrue(result.isFailure)
        assertEquals(1, dao.getWeightOptions(machineId).size)
    }

    @Test
    fun updatingStepValueResortsGrid() = runBlocking {
        val dao = database.machineDao()
        val machineId = dao.insert(MachineEntity(name = "Жим", baseWeightKg = 7.0))
        val id20 = dao.addWeightOptionSorted(machineId, 20.0).getOrThrow()
        dao.addWeightOptionSorted(machineId, 25.0).getOrThrow()

        dao.updateWeightOptionValueChecked(machineId, id20, 30.0).getOrThrow()

        val options = dao.getWeightOptions(machineId)
        assertEquals(listOf(25.0, 30.0), options.map { it.valueKg })
        assertEquals(listOf(1, 2), options.map { it.position })
    }

    @Test
    fun deletingMachineCascadesWeightOptions() = runBlocking {
        val dao = database.machineDao()
        val machineId = dao.insert(MachineEntity(name = "Жим", baseWeightKg = 7.0))
        dao.addWeightOptionSorted(machineId, 20.0).getOrThrow()
        dao.addWeightOptionSorted(machineId, 22.0).getOrThrow()

        dao.deleteById(machineId)

        assertEquals(0, dao.getWeightOptions(machineId).size)
    }

    @Test
    fun photoIsSavedObservedReplacedAndDeleted() = runBlocking {
        val dao = database.machineDao()
        val machineId = dao.insert(MachineEntity(name = "Жим", baseWeightKg = 7.0))
        val first = byteArrayOf(1, 2, 3)
        val second = byteArrayOf(4, 5)

        dao.upsertPhoto(MachinePhotoEntity(machineId = machineId, jpeg = first))

        assertEquals(first.toList(), dao.getPhoto(machineId)?.toList())
        assertEquals(first.toList(), dao.observePhoto(machineId).first()?.toList())
        assertEquals(
            first.toList(),
            dao.observeAllPhotos().first().single { it.machineId == machineId }.jpeg.toList(),
        )

        dao.upsertPhoto(MachinePhotoEntity(machineId = machineId, jpeg = second))

        assertEquals(second.toList(), dao.getPhoto(machineId)?.toList())

        dao.deletePhoto(machineId)

        assertEquals(null, dao.getPhoto(machineId))
    }

    @Test
    fun deletingMachineCascadesPhoto() = runBlocking {
        val dao = database.machineDao()
        val machineId = dao.insertMachineWithPhoto(
            MachineEntity(name = "Жим", baseWeightKg = 7.0),
            byteArrayOf(1, 7),
        )

        assertEquals(2, dao.getPhoto(machineId)?.size)

        dao.deleteById(machineId)

        assertEquals(null, dao.getPhoto(machineId))
    }

    @Test
    fun countExercisesShowsMachineUsage() = runBlocking {
        val dao = database.machineDao()
        val machineId = dao.insert(MachineEntity(name = "Жим", baseWeightKg = 7.0))
        database.exerciseDao().insert(
            ExerciseEntity(machineId = machineId, name = "Жим лёжа", restSeconds = 60),
        )

        assertEquals(1, dao.countExercises(machineId))
    }
}
