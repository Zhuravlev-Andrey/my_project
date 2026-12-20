package com.example.myapplication.data.local

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.myapplication.data.local.entity.BodyWeightEntity
import com.example.myapplication.data.local.entity.ExerciseMaxEntity
import com.example.myapplication.data.local.entity.SessionExerciseEntity
import com.example.myapplication.data.local.entity.SessionSetEntity
import com.example.myapplication.domain.model.SetKind
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class WorkoutDaoTest {
    private lateinit var database: AppDatabase

    @Before
    fun createDatabase() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).build()
        val db = database.openHelper.writableDatabase
        db.execSQL("INSERT INTO machine (id, name, base_weight_kg, note) VALUES (1, 'Жим', 7.0, NULL)")
        db.execSQL(
            "INSERT INTO exercise (id, machine_id, name, technique, rest_seconds, " +
                "progression_rule_id) VALUES (1, 1, 'Жим лёжа', NULL, 60, NULL)",
        )
        db.execSQL("INSERT INTO workout (id, name, position) VALUES (10, 'A', 1)")
        db.execSQL("INSERT INTO workout (id, name, position) VALUES (20, 'B', 2)")
    }

    @After
    fun closeDatabase() {
        database.close()
    }

    @Test
    fun createsSessionWithExercisesAndSets() = runBlocking {
        val dao = database.workoutDao()
        val workout = dao.getWorkout(10)!!
        val sessionId = dao.createSession(
            workout = workout,
            startedAt = 1000,
            localDate = "2026-12-11",
            exercises = listOf(
                SessionExerciseEntity(
                    sessionId = 0,
                    exerciseId = 1,
                    position = 1,
                    exerciseName = "Жим лёжа",
                ),
            ),
        )

        val sessionExercise = dao.getSessionExercises(sessionId).first()
        dao.insertSet(
            SessionSetEntity(
                sessionExerciseId = sessionExercise.id,
                setNumber = 1,
                kind = SetKind.CALCULATED,
                weightKg = 47.0,
                reps = 10,
            ),
        )

        assertEquals("A", dao.getSession(sessionId)!!.workoutName)
        assertEquals(1, dao.getSetsForExercise(sessionExercise.id).size)
        assertEquals(1, dao.maxSetNumber(sessionExercise.id))

        dao.insertMax(ExerciseMaxEntity(exerciseId = 1, weightKg = 40.0, setOn = 1000))
        assertEquals(40.0, dao.getLatestMax(1)!!.weightKg, 0.0001)

        dao.finishSession(sessionId, 2000)
        assertNull(dao.getOpenSession())
    }

    @Test
    fun startingWorkoutMakesItCurrentAndCreatesAppState() = runBlocking {
        val dao = database.workoutDao()
        val workout = dao.getWorkout(20)!!

        dao.createSession(workout, 1000, "2026-12-11", emptyList())

        val db = database.openHelper.readableDatabase
        db.query("SELECT current_workout_id FROM app_state WHERE id = 1").use { cursor ->
            cursor.moveToFirst()
            assertEquals(1, cursor.count)
            assertEquals(20L, cursor.getLong(0))
        }
    }

    @Test
    fun observeOpenSessionReturnsUnfinished() = runBlocking {
        val dao = database.workoutDao()
        val workout = dao.getWorkout(10)!!
        dao.createSession(workout, 1000, "2026-12-11", emptyList())

        assertEquals(1, dao.getOpenSession()!!.id)
    }

    @Test
    fun deletingFinishedSessionCascadesAndKeepsBodyWeightAndMax() = runBlocking {
        val dao = database.workoutDao()
        val workout = dao.getWorkout(10)!!
        val finishedId = dao.createSession(
            workout = workout,
            startedAt = 1000,
            localDate = "2026-12-11",
            exercises = listOf(
                SessionExerciseEntity(
                    sessionId = 0,
                    exerciseId = 1,
                    position = 1,
                    exerciseName = "Жим лёжа",
                ),
            ),
        )
        val sessionExercise = dao.getSessionExercises(finishedId).first()
        dao.insertSet(
            SessionSetEntity(
                sessionExerciseId = sessionExercise.id,
                setNumber = 1,
                kind = SetKind.CALCULATED,
                weightKg = 47.0,
                reps = 10,
            ),
        )
        dao.insertBodyWeight(
            BodyWeightEntity(sessionId = finishedId, weightKg = 80.0, localDate = "2026-12-11"),
        )
        dao.insertMax(ExerciseMaxEntity(exerciseId = 1, weightKg = 40.0, setOn = 1000))
        dao.finishSession(finishedId, 2000)
        val openId = dao.createSession(
            workout = workout,
            startedAt = 3000,
            localDate = "2026-12-12",
            exercises = emptyList(),
        )

        assertEquals(1, dao.deleteFinishedSession(finishedId))

        assertNull(dao.getSession(finishedId))
        assertTrue(dao.getSessionExercises(finishedId).isEmpty())
        assertTrue(dao.getSessionSets(finishedId).isEmpty())
        assertNotNull(dao.getSession(openId))
        val bodyWeights = database.progressionDao().observeBodyWeights().first()
        assertEquals(1, bodyWeights.size)
        assertNull(bodyWeights.first().sessionId)
        assertEquals(40.0, dao.getLatestMax(1)!!.weightKg, 0.0001)
    }

    @Test
    fun clearingFinishedSessionsKeepsOpenSession() = runBlocking {
        val dao = database.workoutDao()
        val workout = dao.getWorkout(10)!!
        val first = dao.createSession(workout, 1000, "2026-12-11", emptyList())
        val second = dao.createSession(workout, 2000, "2026-12-12", emptyList())
        dao.finishSession(first, 1500)
        dao.finishSession(second, 2500)
        val open = dao.createSession(workout, 3000, "2026-12-13", emptyList())

        assertEquals(2, dao.clearFinishedSessions())

        assertNull(dao.getSession(first))
        assertNull(dao.getSession(second))
        assertNotNull(dao.getSession(open))
        assertNull(dao.getSession(open)!!.finishedAt)
    }
}
