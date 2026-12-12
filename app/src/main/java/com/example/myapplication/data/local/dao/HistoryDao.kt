package com.example.myapplication.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import com.example.myapplication.data.local.entity.SessionEntity
import com.example.myapplication.data.local.entity.SessionExerciseEntity
import com.example.myapplication.data.local.entity.SessionSetEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface HistoryDao {
    @Query(
        "SELECT s.* FROM session s " +
            "JOIN workout w ON w.id = s.workout_id " +
            "WHERE s.finished_at IS NOT NULL AND w.plan_id = :planId " +
            "ORDER BY s.started_at DESC",
    )
    fun observeCompletedSessions(planId: Long): Flow<List<SessionEntity>>

    @Query("SELECT * FROM session WHERE id = :sessionId AND finished_at IS NOT NULL")
    suspend fun getFinishedSession(sessionId: Long): SessionEntity?

    @Query("SELECT * FROM session_exercise WHERE session_id = :sessionId ORDER BY position")
    suspend fun getSessionExercises(sessionId: Long): List<SessionExerciseEntity>

    @Query(
        "SELECT ss.* FROM session_set ss " +
            "JOIN session_exercise se ON se.id = ss.session_exercise_id " +
            "WHERE se.session_id = :sessionId ORDER BY se.position, ss.set_number",
    )
    suspend fun getSessionSets(sessionId: Long): List<SessionSetEntity>

    @Query(
        "SELECT se.* FROM session_exercise se " +
            "JOIN session s ON s.id = se.session_id " +
            "WHERE se.exercise_id = :exerciseId AND s.finished_at IS NOT NULL " +
            "AND s.id != :excludeSessionId " +
            "ORDER BY s.started_at DESC",
    )
    suspend fun getFinishedExerciseInstances(
        exerciseId: Long,
        excludeSessionId: Long,
    ): List<SessionExerciseEntity>

    @Query("SELECT * FROM session WHERE id IN (:ids)")
    suspend fun getSessions(ids: List<Long>): List<SessionEntity>

    @Query("SELECT * FROM session_set WHERE session_exercise_id IN (:ids) ORDER BY set_number")
    suspend fun getSetsForExercises(ids: List<Long>): List<SessionSetEntity>
}
