package com.example.myapplication.data.local

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.myapplication.data.local.entity.ExerciseMaxEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ProgressionDaoTest {
    private lateinit var database: AppDatabase

    @Before
    fun createDatabase() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).build()
        val db = database.openHelper.writableDatabase
        db.execSQL("INSERT INTO machine (id, name, base_weight_kg, note) VALUES (1, 'Жим', 7, NULL)")
        db.execSQL(
            "INSERT INTO exercise (id, machine_id, name, technique, rest_seconds, " +
                "progression_rule_id) VALUES (1, 1, 'Жим лёжа', NULL, 60, NULL)",
        )
        db.execSQL(
            "INSERT INTO exercise (id, machine_id, name, technique, rest_seconds, " +
                "progression_rule_id) VALUES (2, 1, 'Без максимума', NULL, 60, NULL)",
        )
        db.execSQL(
            "INSERT INTO exercise_max (id, exercise_id, weight_kg, grid_position, set_on) " +
                "VALUES (1, 1, 100.0, 1, 1000)",
        )
        db.execSQL(
            "INSERT INTO exercise_max (id, exercise_id, weight_kg, grid_position, set_on) " +
                "VALUES (2, 1, 102.5, 2, 3000)",
        )
        db.execSQL(
            "INSERT INTO body_weight (id, session_id, weight_kg, local_date) " +
                "VALUES (1, NULL, 80.0, '2026-12-10')",
        )
        db.execSQL(
            "INSERT INTO body_weight (id, session_id, weight_kg, local_date) " +
                "VALUES (2, NULL, 79.5, '2026-12-12')",
        )
    }

    @After
    fun closeDatabase() {
        database.close()
    }

    @Test
    fun maxHistoryIsChronologicalAndLatestIsLast() = runBlocking {
        val history = database.progressionDao().getMaxHistory(1)
        assertEquals(listOf(100.0, 102.5), history.map { it.weightKg })
        assertEquals(102.5, database.progressionDao().getLatestMax(1)!!.weightKg, 0.001)
    }

    @Test
    fun exercisesWithMaxExcludeExercisesWithoutMax() = runBlocking {
        val exercises = database.progressionDao().observeExercisesWithMax().first()
        assertEquals(listOf("Жим лёжа"), exercises.map { it.name })
    }

    @Test
    fun bodyWeightsAreOrderedByDate() = runBlocking {
        val weights = database.progressionDao().observeBodyWeights().first()
        assertEquals(listOf(80.0, 79.5), weights.map { it.weightKg })
    }

    @Test
    fun insertedMaxBecomesLatest() = runBlocking {
        database.progressionDao().insertMax(
            ExerciseMaxEntity(
                exerciseId = 1,
                weightKg = 105.0,
                gridPosition = 3,
                setOn = 4000,
            ),
        )
        assertEquals(105.0, database.progressionDao().getLatestMax(1)!!.weightKg, 0.001)
        assertEquals(3, database.progressionDao().getMaxHistory(1).size)
    }

    @Test
    fun deleteAllBodyWeightsLeavesMaxes() = runBlocking {
        database.progressionDao().deleteAllBodyWeights()

        assertTrue(database.progressionDao().observeBodyWeights().first().isEmpty())
        assertEquals(2, database.progressionDao().getMaxHistory(1).size)
    }

    @Test
    fun deleteAllExerciseMaxLeavesBodyWeights() = runBlocking {
        database.progressionDao().deleteAllExerciseMax()

        assertTrue(database.progressionDao().getMaxHistory(1).isEmpty())
        assertEquals(2, database.progressionDao().observeBodyWeights().first().size)
    }
}
