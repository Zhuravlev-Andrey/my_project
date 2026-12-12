package com.example.myapplication.data.history

import com.example.myapplication.data.local.dao.HistoryDao
import com.example.myapplication.data.local.entity.SessionEntity
import com.example.myapplication.data.local.entity.SessionExerciseEntity
import com.example.myapplication.data.local.entity.SessionSetEntity
import com.example.myapplication.domain.history.CompletedSessionSummary
import com.example.myapplication.domain.history.ExerciseHistoryEntry
import com.example.myapplication.domain.history.HistoryExercise
import com.example.myapplication.domain.history.HistoryRepository
import com.example.myapplication.domain.history.HistorySession
import com.example.myapplication.domain.history.HistorySet
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class HistoryRepositoryImpl(
    private val historyDao: HistoryDao,
) : HistoryRepository {

    override fun observeCompletedSessions(planId: Long): Flow<List<CompletedSessionSummary>> =
        historyDao.observeCompletedSessions(planId).map { sessions ->
            sessions.map { it.toSummary() }
        }

    override suspend fun loadSessionDetails(sessionId: Long): HistorySession? {
        val session = historyDao.getFinishedSession(sessionId) ?: return null
        val exercises = historyDao.getSessionExercises(sessionId)
        val setsByExercise = historyDao.getSessionSets(sessionId).groupBy { it.sessionExerciseId }
        return HistorySession(
            id = session.id,
            workoutName = session.workoutName,
            localDate = session.localDate,
            startedAt = session.startedAt,
            finishedAt = session.finishedAt,
            exercises = exercises.map { exercise ->
                exercise.toHistoryExercise(setsByExercise[exercise.id].orEmpty())
            },
        )
    }

    override suspend fun loadExerciseHistory(
        exerciseId: Long,
        excludeSessionId: Long?,
    ): List<ExerciseHistoryEntry> {
        val instances = historyDao.getFinishedExerciseInstances(
            exerciseId = exerciseId,
            excludeSessionId = excludeSessionId ?: -1L,
        )
        if (instances.isEmpty()) return emptyList()
        val sessions = historyDao.getSessions(instances.map { it.sessionId }.distinct())
            .associateBy { it.id }
        val setsByExercise = historyDao.getSetsForExercises(instances.map { it.id })
            .groupBy { it.sessionExerciseId }
        return instances.mapNotNull { instance ->
            val session = sessions[instance.sessionId] ?: return@mapNotNull null
            ExerciseHistoryEntry(
                sessionId = session.id,
                localDate = session.localDate,
                startedAt = session.startedAt,
                status = instance.status,
                sets = setsByExercise[instance.id].orEmpty().map { it.toHistorySet() },
            )
        }.sortedByDescending { it.startedAt }
    }

    private fun SessionEntity.toSummary() = CompletedSessionSummary(
        sessionId = id,
        workoutName = workoutName,
        localDate = localDate,
        startedAt = startedAt,
    )

    private fun SessionExerciseEntity.toHistoryExercise(
        sets: List<SessionSetEntity>,
    ) = HistoryExercise(
        id = id,
        exerciseId = exerciseId,
        name = exerciseName,
        position = position,
        description = description,
        status = status,
        skipped = skipped,
        sets = sets.map { it.toHistorySet() },
    )

    private fun SessionSetEntity.toHistorySet() = HistorySet(
        setNumber = setNumber,
        kind = kind,
        targetRepsMin = targetRepsMin,
        targetRepsMax = targetRepsMax,
        plannedPercent = plannedPercent,
        plannedWeightKg = plannedWeightKg,
        weightKg = weightKg,
        reps = reps,
    )
}
