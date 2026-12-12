package com.example.myapplication.data.local

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.myapplication.domain.model.SetKind
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class HistoryDaoTest {
    private lateinit var database: AppDatabase

    @Before
    fun createDatabase() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).build()
        val db = database.openHelper.writableDatabase
        db.execSQL("INSERT INTO machine (id, name, base_weight_kg, note) VALUES (1, 'Жим', 0, NULL)")
        db.execSQL(
            "INSERT INTO exercise (id, machine_id, name, technique, rest_seconds, " +
                "progression_rule_id) VALUES (1, 1, 'Жим лёжа', NULL, 60, NULL)",
        )
        db.execSQL("INSERT INTO plan (id, name, current_workout_id) VALUES (1, 'План', NULL)")
        db.execSQL("INSERT INTO plan (id, name, current_workout_id) VALUES (2, 'Другой', NULL)")
        db.execSQL("INSERT INTO workout (id, plan_id, name, position) VALUES (10, 1, 'A', 1)")
        db.execSQL("INSERT INTO workout (id, plan_id, name, position) VALUES (20, 2, 'B', 1)")
        db.execSQL(
            "INSERT INTO session (id, workout_id, workout_name, started_at, finished_at, " +
                "local_date) VALUES (100, 10, 'A', 1000, 2000, '2026-12-10')",
        )
        db.execSQL(
            "INSERT INTO session (id, workout_id, workout_name, started_at, finished_at, " +
                "local_date) VALUES (200, 10, 'A', 3000, NULL, '2026-12-12')",
        )
        db.execSQL(
            "INSERT INTO session (id, workout_id, workout_name, started_at, finished_at, " +
                "local_date) VALUES (300, 10, 'A', 2000, 4000, '2026-12-11')",
        )
        db.execSQL(
            "INSERT INTO session (id, workout_id, workout_name, started_at, finished_at, " +
                "local_date) VALUES (400, 20, 'B', 5000, 6000, '2026-12-12')",
        )
        db.execSQL(
            "INSERT INTO session_exercise (id, session_id, exercise_id, replaced_exercise_id, " +
                "position, exercise_name, description, status, skipped) " +
                "VALUES (1000, 100, 1, NULL, 1, 'Жим лёжа', 'Тяжело', 'NORMAL', 0)",
        )
        db.execSQL(
            "INSERT INTO session_exercise (id, session_id, exercise_id, replaced_exercise_id, " +
                "position, exercise_name, description, status, skipped) " +
                "VALUES (2000, 200, 1, NULL, 1, 'Жим лёжа', NULL, NULL, 0)",
        )
        db.execSQL(
            "INSERT INTO session_exercise (id, session_id, exercise_id, replaced_exercise_id, " +
                "position, exercise_name, description, status, skipped) " +
                "VALUES (3000, 300, 1, NULL, 1, 'Жим лёжа', NULL, 'ABOVE', 0)",
        )
        db.execSQL(
            "INSERT INTO session_set (id, session_exercise_id, progression_rule_row_id, " +
                "set_number, kind, target_reps_min, target_reps_max, planned_percent, " +
                "planned_weight_kg, weight_kg, reps) " +
                "VALUES (1, 1000, NULL, 1, 'CALCULATED', 8, 10, 70.0, 100.0, 100.0, 8)",
        )
        db.execSQL(
            "INSERT INTO session_set (id, session_exercise_id, progression_rule_row_id, " +
                "set_number, kind, target_reps_min, target_reps_max, planned_percent, " +
                "planned_weight_kg, weight_kg, reps) " +
                "VALUES (2, 3000, NULL, 1, 'CALCULATED', 8, 10, 70.0, 100.0, 102.5, 9)",
        )
    }

    @After
    fun closeDatabase() {
        database.close()
    }

    @Test
    fun observesOnlyFinishedSessionsOfPlanOrderedByStart() = runBlocking {
        val sessions = database.historyDao().observeCompletedSessions(1).first()

        assertEquals(listOf(300L, 100L), sessions.map { it.id })
    }

    @Test
    fun loadsFinishedSessionWithSnapshots() = runBlocking {
        val dao = database.historyDao()

        val session = dao.getFinishedSession(100)
        val exercises = dao.getSessionExercises(100)
        val sets = dao.getSessionSets(100)

        assertEquals("A", session?.workoutName)
        assertEquals("Тяжело", exercises.first().description)
        assertEquals(1, sets.size)
        assertEquals(100.0, sets.first().weightKg, 0.0001)
        assertNull(dao.getFinishedSession(200))
    }

    @Test
    fun loadsExerciseHistoryExcludingCurrentSession() = runBlocking {
        val dao = database.historyDao()

        val instances = dao.getFinishedExerciseInstances(exerciseId = 1, excludeSessionId = 300)
        val sessions = dao.getSessions(instances.map { it.sessionId })
        val sets = dao.getSetsForExercises(instances.map { it.id })

        assertEquals(listOf(1000L), instances.map { it.id })
        assertEquals(listOf(100L), sessions.map { it.id })
        assertEquals(listOf(1L), sets.map { it.id })
        assertEquals(SetKind.CALCULATED, sets.first().kind)
    }
}
