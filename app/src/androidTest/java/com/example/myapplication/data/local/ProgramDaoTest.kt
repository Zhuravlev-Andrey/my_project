package com.example.myapplication.data.local

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ProgramDaoTest {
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
    fun creatingWorkoutsAssignsPositionsAndCurrent() = runBlocking {
        val dao = database.programDao()

        val first = dao.createWorkoutOrdered("A").getOrThrow()
        dao.createWorkoutOrdered("B").getOrThrow()

        val workouts = dao.observeWorkouts().first()
        assertEquals(listOf(1, 2), workouts.map { it.workout.position })
        assertEquals(first, dao.getAppState()!!.currentWorkoutId)
    }

    @Test
    fun movingWorkoutSwapsPositions() = runBlocking {
        val dao = database.programDao()
        val first = dao.createWorkoutOrdered("A").getOrThrow()
        val second = dao.createWorkoutOrdered("B").getOrThrow()

        dao.moveWorkoutOrdered(second, -1).getOrThrow()

        assertEquals(listOf(second, first), dao.getWorkoutIds())
    }

    @Test
    fun deletingWorkoutWithHistoryKeepsFinishedSessionSnapshots() = runBlocking {
        val dao = database.programDao()
        val workoutId = dao.createWorkoutOrdered("A").getOrThrow()
        insertSession(workoutId, finishedAt = 2000L)

        val result = dao.deleteWorkoutChecked(workoutId)

        assertTrue(result.isSuccess)
        assertTrue(dao.getWorkoutIds().isEmpty())
        val db = database.openHelper.writableDatabase
        db.query(
            "SELECT workout_id, workout_name, finished_at FROM session",
        ).use { cursor ->
            cursor.moveToFirst()
            assertEquals(1, cursor.count)
            assertEquals(true, cursor.isNull(0))
            assertEquals("A", cursor.getString(1))
            assertEquals(2000L, cursor.getLong(2))
        }
        db.query("SELECT COUNT(*) FROM session_exercise").use { cursor ->
            cursor.moveToFirst()
            assertEquals(1, cursor.getInt(0))
        }
        db.query("SELECT COUNT(*) FROM session_set").use { cursor ->
            cursor.moveToFirst()
            assertEquals(1, cursor.getInt(0))
        }
    }

    @Test
    fun deletingWorkoutWithOpenSessionDeletesOpenSession() = runBlocking {
        val dao = database.programDao()
        val workoutId = dao.createWorkoutOrdered("A").getOrThrow()
        insertSession(workoutId, finishedAt = null)

        val result = dao.deleteWorkoutChecked(workoutId)

        assertTrue(result.isSuccess)
        assertTrue(dao.getWorkoutIds().isEmpty())
        val db = database.openHelper.writableDatabase
        db.query("SELECT COUNT(*) FROM session").use { cursor ->
            cursor.moveToFirst()
            assertEquals(0, cursor.getInt(0))
        }
        db.query("SELECT COUNT(*) FROM session_exercise").use { cursor ->
            cursor.moveToFirst()
            assertEquals(0, cursor.getInt(0))
        }
        db.query("SELECT COUNT(*) FROM session_set").use { cursor ->
            cursor.moveToFirst()
            assertEquals(0, cursor.getInt(0))
        }
    }

    @Test
    fun deletingCurrentWorkoutClearsCurrent() = runBlocking {
        val dao = database.programDao()
        val workoutId = dao.createWorkoutOrdered("A").getOrThrow()

        dao.deleteWorkoutChecked(workoutId).getOrThrow()

        assertEquals(null, dao.getAppState()!!.currentWorkoutId)
    }

    @Test
    fun exerciseOrderIsAppendedAndSwapped() = runBlocking {
        val dao = database.programDao()
        val workoutId = dao.createWorkoutOrdered("A").getOrThrow()
        val machineId = database.machineDao().insert(
            com.example.myapplication.data.local.entity.MachineEntity(
                name = "Жим",
                baseWeightKg = 7.0,
            ),
        )
        val exercise = com.example.myapplication.data.local.entity.ExerciseEntity(
            machineId = machineId,
            name = "Жим лёжа",
            restSeconds = 60,
        )
        val exerciseId = database.exerciseDao().insert(exercise)
        val first = dao.addExerciseOrdered(workoutId, exerciseId).getOrThrow()
        val second = dao.addExerciseOrdered(workoutId, exerciseId).getOrThrow()

        assertEquals(listOf(first, second), dao.getWorkoutExercises(workoutId).map { it.id })

        dao.moveExerciseOrdered(workoutId, second, -1).getOrThrow()

        assertEquals(listOf(second, first), dao.getWorkoutExercises(workoutId).map { it.id })
    }

    private suspend fun insertSession(workoutId: Long, finishedAt: Long?) {
        val db = database.openHelper.writableDatabase
        db.execSQL(
            "INSERT INTO session (workout_id, workout_name, started_at, finished_at, local_date) " +
                "VALUES ($workoutId, 'A', 0, ${finishedAt ?: "NULL"}, '2026-12-11')",
        )
        val sessionId = db.query("SELECT id FROM session LIMIT 1").use {
            it.moveToFirst()
            it.getLong(0)
        }
        val machineId = database.machineDao().insert(
            com.example.myapplication.data.local.entity.MachineEntity(
                name = "Жим",
                baseWeightKg = 7.0,
            ),
        )
        val exerciseId = database.exerciseDao().insert(
            com.example.myapplication.data.local.entity.ExerciseEntity(
                machineId = machineId,
                name = "Жим лёжа",
                restSeconds = 60,
            ),
        )
        db.execSQL(
            "INSERT INTO session_exercise (session_id, exercise_id, position, exercise_name) " +
                "VALUES ($sessionId, $exerciseId, 1, 'Жим лёжа')",
        )
        val sessionExerciseId = db.query("SELECT id FROM session_exercise LIMIT 1").use {
            it.moveToFirst()
            it.getLong(0)
        }
        db.execSQL(
            "INSERT INTO session_set (session_exercise_id, set_number, kind, weight_kg, reps) " +
                "VALUES ($sessionExerciseId, 1, 'REQUIRED', 20.0, 8)",
        )
    }
}
