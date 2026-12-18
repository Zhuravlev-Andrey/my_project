package com.example.myapplication.data.local

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.myapplication.data.local.entity.ExerciseEntity
import com.example.myapplication.data.local.entity.MachineEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ExerciseDaoTest {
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
    fun observeAllJoinsMachineName() = runBlocking {
        val machineId = database.machineDao().insert(MachineEntity(name = "Жим Смита", baseWeightKg = 7.0))
        database.exerciseDao().insert(
            ExerciseEntity(machineId = machineId, name = "Жим лёжа", restSeconds = 120),
        )

        val exercises = database.exerciseDao().observeAll().first()

        assertEquals(1, exercises.size)
        assertEquals("Жим лёжа", exercises.single().exercise.name)
        assertEquals("Жим Смита", exercises.single().machineName)
    }

    @Test
    fun deletingExerciseRemovesWorkoutLinksAndKeepsFinishedSessionSnapshots() = runBlocking {
        val machineId = database.machineDao().insert(MachineEntity(name = "Жим", baseWeightKg = 7.0))
        val exerciseId = database.exerciseDao().insert(
            ExerciseEntity(machineId = machineId, name = "Жим лёжа", restSeconds = 60),
        )
        val db = database.openHelper.writableDatabase
        db.execSQL("INSERT INTO workout (id, name, position) VALUES (1, 'A', 1)")
        db.execSQL(
            "INSERT INTO workout_exercise (id, workout_id, exercise_id, position) " +
                "VALUES (1, 1, $exerciseId, 1)",
        )
        db.execSQL(
            "INSERT INTO exercise_max (id, exercise_id, weight_kg, set_on) " +
                "VALUES (1, $exerciseId, 100.0, 1000)",
        )
        db.execSQL(
            "INSERT INTO session (id, workout_id, workout_name, started_at, finished_at, " +
                "local_date) VALUES (1, 1, 'A', 0, 2000, '2026-12-18')",
        )
        db.execSQL(
            "INSERT INTO session_exercise (id, session_id, exercise_id, position, exercise_name) " +
                "VALUES (1, 1, $exerciseId, 1, 'Жим лёжа')",
        )
        db.execSQL(
            "INSERT INTO session_set (id, session_exercise_id, set_number, kind, weight_kg, " +
                "reps) VALUES (1, 1, 1, 'REQUIRED', 70.0, 8)",
        )

        database.exerciseDao().deleteExerciseChecked(exerciseId).getOrThrow()

        assertEquals(0, database.exerciseDao().observeAll().first().size)
        db.query("SELECT COUNT(*) FROM workout_exercise").use { cursor ->
            cursor.moveToFirst()
            assertEquals(0, cursor.getInt(0))
        }
        db.query("SELECT COUNT(*) FROM exercise_max").use { cursor ->
            cursor.moveToFirst()
            assertEquals(0, cursor.getInt(0))
        }
        db.query("SELECT exercise_id, exercise_name FROM session_exercise WHERE id = 1")
            .use { cursor ->
                cursor.moveToFirst()
                assertEquals(true, cursor.isNull(0))
                assertEquals("Жим лёжа", cursor.getString(1))
            }
        db.query("SELECT COUNT(*) FROM session_set WHERE session_exercise_id = 1")
            .use { cursor ->
                cursor.moveToFirst()
                assertEquals(1, cursor.getInt(0))
            }
    }

    @Test
    fun deletingExerciseUsedInOpenSessionIsRejected() = runBlocking {
        val machineId = database.machineDao().insert(MachineEntity(name = "Жим", baseWeightKg = 7.0))
        val exerciseId = database.exerciseDao().insert(
            ExerciseEntity(machineId = machineId, name = "Жим лёжа", restSeconds = 60),
        )
        val db = database.openHelper.writableDatabase
        db.execSQL("INSERT INTO workout (id, name, position) VALUES (1, 'A', 1)")
        db.execSQL(
            "INSERT INTO workout_exercise (id, workout_id, exercise_id, position) " +
                "VALUES (1, 1, $exerciseId, 1)",
        )
        db.execSQL(
            "INSERT INTO session (id, workout_id, workout_name, started_at, local_date) " +
                "VALUES (1, 1, 'A', 0, '2026-12-11')",
        )
        db.execSQL(
            "INSERT INTO session_exercise (id, session_id, exercise_id, position, exercise_name) " +
                "VALUES (1, 1, $exerciseId, 1, 'Жим лёжа')",
        )

        val result = database.exerciseDao().deleteExerciseChecked(exerciseId)

        assertEquals(true, result.isFailure)
        assertNotNull(database.exerciseDao().getById(exerciseId))
        db.query("SELECT COUNT(*) FROM workout_exercise").use { cursor ->
            cursor.moveToFirst()
            assertEquals(1, cursor.getInt(0))
        }
        db.query("SELECT exercise_id FROM session_exercise WHERE id = 1").use { cursor ->
            cursor.moveToFirst()
            assertEquals(exerciseId, cursor.getLong(0))
        }
    }

    @Test
    fun progressionRuleSummaryLoadsRows() = runBlocking {
        val db = database.openHelper.writableDatabase
        db.execSQL("INSERT INTO progression_rule (id, name, successes_required) VALUES (1, 'Базовое', 2)")
        db.execSQL(
            "INSERT INTO progression_rule_row (id, rule_id, set_number, percent, reps, kind) " +
                "VALUES (1, 1, 1, 70.0, 8, 'REQUIRED')",
        )
        db.execSQL(
            "INSERT INTO progression_rule_row (id, rule_id, set_number, percent, reps, kind) " +
                "VALUES (2, 1, 2, 100.0, 6, 'CALCULATED')",
        )

        val rule = database.progressionRuleDao().getById(1)

        assertNotNull(rule)
        assertEquals("Базовое", rule!!.rule.name)
        assertEquals(2, rule.rows.size)
    }
}
