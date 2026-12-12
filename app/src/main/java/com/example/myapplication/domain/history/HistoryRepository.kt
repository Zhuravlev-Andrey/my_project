package com.example.myapplication.domain.history

import kotlinx.coroutines.flow.Flow

interface HistoryRepository {
    fun observeCompletedSessions(planId: Long): Flow<List<CompletedSessionSummary>>

    suspend fun loadSessionDetails(sessionId: Long): HistorySession?

    suspend fun loadExerciseHistory(
        exerciseId: Long,
        excludeSessionId: Long? = null,
    ): List<ExerciseHistoryEntry>
}
