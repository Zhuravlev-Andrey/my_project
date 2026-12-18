package com.example.myapplication

import com.example.myapplication.data.history.HistoryRepositoryImpl
import com.example.myapplication.data.local.dao.HistoryDao
import com.example.myapplication.data.local.entity.SessionEntity
import com.example.myapplication.data.local.entity.SessionExerciseEntity
import com.example.myapplication.data.local.entity.SessionSetEntity
import com.example.myapplication.domain.model.ExerciseStatus
import com.example.myapplication.domain.model.SetKind
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class HistoryRepositoryImplTest {
    private val sessions = mutableListOf(
        session(id = 1, startedAt = 1000, finishedAt = 2000),
        session(id = 2, startedAt = 3000, finishedAt = null),
        session(id = 3, startedAt = 2000, finishedAt = 4000),
    )
    private val exercises = mutableListOf(
        exercise(id = 10, sessionId = 1, exerciseId = 5, status = ExerciseStatus.NORMAL),
        exercise(id = 20, sessionId = 2, exerciseId = 5, status = null),
        exercise(id = 30, sessionId = 3, exerciseId = 5, status = ExerciseStatus.ABOVE),
    )
    private val sets = mutableListOf(
        set(id = 100, sessionExerciseId = 10, weightKg = 100.0, reps = 8),
        set(id = 300, sessionExerciseId = 30, weightKg = 102.5, reps = 9),
    )
    private val dao = FakeHistoryDao()
    private val repository = HistoryRepositoryImpl(dao)

    @Test
    fun mapsAllCompletedSessions() = runTest {
        val result = repository.observeCompletedSessions().collectOnce()

        assertEquals(listOf(3L, 1L), result.map { it.sessionId })
        assertEquals("A", result.first().workoutName)
        assertEquals("2026-12-12", result.first().localDate)
    }

    @Test
    fun loadsFinishedSessionDetailsWithSnapshots() = runTest {
        val details = repository.loadSessionDetails(1)

        assertEquals("A", details?.workoutName)
        assertEquals(1, details?.exercises?.size)
        assertEquals(ExerciseStatus.NORMAL, details?.exercises?.first()?.status)
        assertEquals(8, details?.exercises?.first()?.sets?.first()?.reps)
        assertNull(repository.loadSessionDetails(2))
    }

    @Test
    fun loadsExerciseHistoryExcludingCurrentSession() = runTest {
        val history = repository.loadExerciseHistory(exerciseId = 5, excludeSessionId = 3)

        assertEquals(listOf(1L), history.map { it.sessionId })
        assertEquals(8, history.first().sets.first().reps)
        assertEquals(ExerciseStatus.NORMAL, history.first().status)
    }

    @Test
    fun deletedExerciseRemainsInFinishedSessionSnapshot() = runTest {
        exercises += exercise(
            id = 40,
            sessionId = 3,
            exerciseId = null,
            status = ExerciseStatus.ABOVE,
        )

        val details = repository.loadSessionDetails(3)

        val deleted = details?.exercises?.firstOrNull { it.id == 40L }
        assertNull(deleted?.exerciseId)
        assertEquals("Жим лёжа", deleted?.name)
        val history = repository.loadExerciseHistory(exerciseId = 5, excludeSessionId = 3)
        assertEquals(listOf(1L), history.map { it.sessionId })
    }

    private suspend fun <T> Flow<T>.collectOnce(): T {
        var value: T? = null
        collect { value = it }
        return value!!
    }

    private fun session(id: Long, startedAt: Long, finishedAt: Long?) = SessionEntity(
        id = id,
        workoutId = 7,
        workoutName = "A",
        startedAt = startedAt,
        finishedAt = finishedAt,
        localDate = "2026-12-12",
    )

    private fun exercise(
        id: Long,
        sessionId: Long,
        exerciseId: Long?,
        status: ExerciseStatus?,
    ) = SessionExerciseEntity(
        id = id,
        sessionId = sessionId,
        exerciseId = exerciseId,
        position = 1,
        exerciseName = "Жим лёжа",
        status = status,
    )

    private fun set(
        id: Long,
        sessionExerciseId: Long,
        weightKg: Double,
        reps: Int,
    ) = SessionSetEntity(
        id = id,
        sessionExerciseId = sessionExerciseId,
        setNumber = 1,
        kind = SetKind.CALCULATED,
        targetReps = 8,
        plannedPercent = 70.0,
        plannedWeightKg = 100.0,
        weightKg = weightKg,
        reps = reps,
    )

    private inner class FakeHistoryDao : HistoryDao {
        override fun observeCompletedSessions(): Flow<List<SessionEntity>> =
            flowOf(
                sessions.filter { it.finishedAt != null }
                    .sortedByDescending { it.startedAt },
            )

        override suspend fun getFinishedSession(sessionId: Long): SessionEntity? =
            sessions.firstOrNull { it.id == sessionId && it.finishedAt != null }

        override suspend fun getSessionExercises(sessionId: Long): List<SessionExerciseEntity> =
            exercises.filter { it.sessionId == sessionId }

        override suspend fun getSessionSets(sessionId: Long): List<SessionSetEntity> {
            val exerciseIds = exercises.filter { it.sessionId == sessionId }.map { it.id }.toSet()
            return sets.filter { it.sessionExerciseId in exerciseIds }
        }

        override suspend fun getFinishedExerciseInstances(
            exerciseId: Long,
            excludeSessionId: Long,
        ): List<SessionExerciseEntity> {
            val finishedIds = sessions.filter { it.finishedAt != null && it.id != excludeSessionId }
                .sortedByDescending { it.startedAt }
                .map { it.id }
            return exercises.filter { it.exerciseId == exerciseId && it.sessionId in finishedIds }
                .sortedBy { finishedIds.indexOf(it.sessionId) }
        }

        override suspend fun getSessions(ids: List<Long>): List<SessionEntity> =
            sessions.filter { it.id in ids }

        override suspend fun getSetsForExercises(ids: List<Long>): List<SessionSetEntity> =
            sets.filter { it.sessionExerciseId in ids }
    }
}
