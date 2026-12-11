package com.example.myapplication.data.local

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.myapplication.data.local.entity.PlanEntity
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
        val planId = dao.insertProgram(PlanEntity(name = "Фулбади"))

        val first = dao.createWorkoutOrdered(planId, "A").getOrThrow()
        dao.createWorkoutOrdered(planId, "B").getOrThrow()

        val workouts = dao.observeWorkouts(planId).first()
        assertEquals(listOf(1, 2), workouts.map { it.workout.position })
        assertEquals(first, dao.getPlan(planId)!!.currentWorkoutId)
    }

    @Test
    fun movingWorkoutSwapsPositions() = runBlocking {
        val dao = database.programDao()
        val planId = dao.insertProgram(PlanEntity(name = "Фулбади"))
        val first = dao.createWorkoutOrdered(planId, "A").getOrThrow()
        val second = dao.createWorkoutOrdered(planId, "B").getOrThrow()

        dao.moveWorkoutOrdered(planId, second, -1).getOrThrow()

        assertEquals(listOf(second, first), dao.getWorkoutIds(planId))
    }

    @Test
    fun deletingWorkoutWithHistoryIsRejected() = runBlocking {
        val dao = database.programDao()
        val planId = dao.insertProgram(PlanEntity(name = "Фулбади"))
        val workoutId = dao.createWorkoutOrdered(planId, "A").getOrThrow()
        insertSession(workoutId)

        val result = dao.deleteWorkoutChecked(workoutId)

        assertTrue(result.isFailure)
        assertEquals(1, dao.getWorkoutIds(planId).size)
    }

    @Test
    fun deletingCurrentWorkoutClearsCurrent() = runBlocking {
        val dao = database.programDao()
        val planId = dao.insertProgram(PlanEntity(name = "Фулбади"))
        val workoutId = dao.createWorkoutOrdered(planId, "A").getOrThrow()

        dao.deleteWorkoutChecked(workoutId).getOrThrow()

        assertEquals(null, dao.getPlan(planId)!!.currentWorkoutId)
    }

    @Test
    fun deletingProgramRemovesSessionsAndWorkouts() = runBlocking {
        val dao = database.programDao()
        val planId = dao.insertProgram(PlanEntity(name = "Фулбади"))
        val workoutId = dao.createWorkoutOrdered(planId, "A").getOrThrow()
        insertSession(workoutId)

        dao.deleteProgramWithHistory(planId)

        assertEquals(0, count("plan"))
        assertEquals(0, count("workout"))
        assertEquals(0, count("session"))
        assertEquals(0, count("session_exercise"))
        assertEquals(0, count("session_set"))
    }

    @Test
    fun exerciseOrderIsAppendedAndSwapped() = runBlocking {
        val dao = database.programDao()
        val planId = dao.insertProgram(PlanEntity(name = "Фулбади"))
        val workoutId = dao.createWorkoutOrdered(planId, "A").getOrThrow()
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

    private suspend fun insertSession(workoutId: Long) {
        val db = database.openHelper.writableDatabase
        db.execSQL(
            "INSERT INTO session (workout_id, workout_name, started_at, finished_at, local_date) " +
                "VALUES ($workoutId, 'A', 0, NULL, '2026-12-11')",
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

    private fun count(table: String): Int =
        database.query("SELECT COUNT(*) FROM $table", null).use {
            it.moveToFirst()
            it.getInt(0)
        }
}
