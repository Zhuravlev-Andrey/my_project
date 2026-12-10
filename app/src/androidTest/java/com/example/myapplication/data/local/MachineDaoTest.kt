package com.example.myapplication.data.local

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.myapplication.data.local.entity.MachineEntity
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
}
