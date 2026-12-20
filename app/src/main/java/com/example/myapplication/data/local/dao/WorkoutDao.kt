package com.example.myapplication.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.example.myapplication.data.local.entity.AppStateEntity
import com.example.myapplication.data.local.entity.BodyWeightEntity
import com.example.myapplication.data.local.entity.ExerciseEntity
import com.example.myapplication.data.local.entity.ExerciseMaxEntity
import com.example.myapplication.data.local.entity.MachineEntity
import com.example.myapplication.data.local.entity.ProgressionRuleRowEntity
import com.example.myapplication.data.local.entity.SessionEntity
import com.example.myapplication.data.local.entity.SessionExerciseEntity
import com.example.myapplication.data.local.entity.SessionSetEntity
import com.example.myapplication.data.local.entity.WeightOptionEntity
import com.example.myapplication.data.local.entity.WorkoutEntity
import com.example.myapplication.data.local.entity.WorkoutExerciseEntity
import kotlinx.coroutines.flow.Flow

@Dao
abstract class WorkoutDao {
    @Query("SELECT * FROM session WHERE finished_at IS NULL ORDER BY started_at DESC LIMIT 1")
    abstract suspend fun getOpenSession(): SessionEntity?

    @Query("SELECT * FROM session WHERE finished_at IS NULL ORDER BY started_at DESC LIMIT 1")
    abstract fun observeOpenSession(): Flow<SessionEntity?>

    @Query("SELECT * FROM session WHERE id = :id")
    abstract suspend fun getSession(id: Long): SessionEntity?

    @Insert
    abstract suspend fun insertSession(session: SessionEntity): Long

    @Query("UPDATE session SET finished_at = :finishedAt WHERE id = :id")
    abstract suspend fun finishSession(id: Long, finishedAt: Long)

    @Query("DELETE FROM session WHERE id = :id")
    abstract suspend fun deleteSession(id: Long)

    @Transaction
    @Query("DELETE FROM session WHERE id = :id AND finished_at IS NOT NULL")
    abstract suspend fun deleteFinishedSession(id: Long): Int

    @Transaction
    @Query("DELETE FROM session WHERE finished_at IS NOT NULL")
    abstract suspend fun clearFinishedSessions(): Int

    @Query("SELECT * FROM workout WHERE id = :id")
    abstract suspend fun getWorkout(id: Long): WorkoutEntity?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    abstract suspend fun insertAppStateIfMissing(state: AppStateEntity)

    @Query("SELECT current_workout_id FROM app_state WHERE id = 1")
    abstract suspend fun getCurrentWorkoutId(): Long?

    @Query("SELECT id FROM workout ORDER BY position")
    abstract suspend fun getWorkoutIds(): List<Long>

    @Query("UPDATE app_state SET current_workout_id = :workoutId WHERE id = 1")
    abstract suspend fun updateCurrentWorkout(workoutId: Long?)

    @Query("SELECT * FROM workout_exercise WHERE workout_id = :workoutId ORDER BY position")
    abstract suspend fun getWorkoutExercises(workoutId: Long): List<WorkoutExerciseEntity>

    @Query("SELECT * FROM exercise WHERE id = :id")
    abstract suspend fun getExercise(id: Long): ExerciseEntity?

    @Query("SELECT * FROM machine WHERE id = :id")
    abstract suspend fun getMachine(id: Long): MachineEntity?

    @Query("SELECT * FROM weight_option WHERE machine_id = :machineId ORDER BY value_kg, position")
    abstract suspend fun getWeightOptions(machineId: Long): List<WeightOptionEntity>

    @Query("SELECT * FROM progression_rule_row WHERE rule_id = :ruleId ORDER BY set_number")
    abstract suspend fun getRuleRows(ruleId: Long): List<ProgressionRuleRowEntity>

    @Query("SELECT name FROM progression_rule WHERE id = :ruleId")
    abstract suspend fun getRuleName(ruleId: Long): String?

    @Query("SELECT * FROM progression_rule_row WHERE id = :id")
    abstract suspend fun getRuleRow(id: Long): ProgressionRuleRowEntity?

    @Query(
        "SELECT * FROM exercise_max WHERE exercise_id = :exerciseId " +
            "ORDER BY set_on DESC, id DESC LIMIT 1",
    )
    abstract suspend fun getLatestMax(exerciseId: Long): ExerciseMaxEntity?

    @Insert
    abstract suspend fun insertMax(max: ExerciseMaxEntity): Long

    @Query("SELECT * FROM session_exercise WHERE session_id = :sessionId ORDER BY position")
    abstract suspend fun getSessionExercises(sessionId: Long): List<SessionExerciseEntity>

    @Query("SELECT * FROM session_exercise WHERE id = :id")
    abstract suspend fun getSessionExercise(id: Long): SessionExerciseEntity?

    @Insert
    abstract suspend fun insertSessionExercise(exercise: SessionExerciseEntity): Long

    @Update
    abstract suspend fun updateSessionExercise(exercise: SessionExerciseEntity)

    @Query(
        "SELECT ss.* FROM session_set ss " +
            "JOIN session_exercise se ON se.id = ss.session_exercise_id " +
            "WHERE se.session_id = :sessionId ORDER BY se.position, ss.set_number",
    )
    abstract suspend fun getSessionSets(sessionId: Long): List<SessionSetEntity>

    @Query("SELECT * FROM session_set WHERE session_exercise_id = :sessionExerciseId ORDER BY set_number")
    abstract suspend fun getSetsForExercise(sessionExerciseId: Long): List<SessionSetEntity>

    @Query("SELECT COALESCE(MAX(set_number), 0) FROM session_set WHERE session_exercise_id = :sessionExerciseId")
    abstract suspend fun maxSetNumber(sessionExerciseId: Long): Int

    @Insert
    abstract suspend fun insertSet(set: SessionSetEntity): Long

    @Update
    abstract suspend fun updateSet(set: SessionSetEntity)

    @Query("DELETE FROM session_set WHERE id = :id")
    abstract suspend fun deleteSet(id: Long)

    @Query(
        "SELECT ss.weight_kg FROM session_set ss " +
            "JOIN session_exercise se ON se.id = ss.session_exercise_id " +
            "JOIN session s ON s.id = se.session_id " +
            "WHERE se.exercise_id = :exerciseId AND s.id != :excludeSessionId " +
            "AND s.finished_at IS NOT NULL " +
            "ORDER BY s.started_at DESC LIMIT 5",
    )
    abstract suspend fun getPastWeights(exerciseId: Long, excludeSessionId: Long): List<Double>

    @Insert
    abstract suspend fun insertBodyWeight(bodyWeight: BodyWeightEntity): Long

    @Transaction
    open suspend fun appendWorkoutExercisesToEmptySession(sessionId: Long, workoutId: Long?) {
        if (workoutId == null) return
        if (getSessionExercises(sessionId).isNotEmpty()) return
        getWorkoutExercises(workoutId).forEach { link ->
            val exercise = getExercise(link.exerciseId) ?: return@forEach
            insertSessionExercise(
                SessionExerciseEntity(
                    sessionId = sessionId,
                    exerciseId = link.exerciseId,
                    position = link.position,
                    exerciseName = exercise.name,
                ),
            )
        }
    }

    @Transaction
    open suspend fun createSession(
        workout: WorkoutEntity,
        startedAt: Long,
        localDate: String,
        exercises: List<SessionExerciseEntity>,
    ): Long {
        insertAppStateIfMissing(AppStateEntity())
        updateCurrentWorkout(workout.id)
        val sessionId = insertSession(
            SessionEntity(
                workoutId = workout.id,
                workoutName = workout.name,
                startedAt = startedAt,
                localDate = localDate,
            ),
        )
        exercises.forEach { link ->
            insertSessionExercise(link.copy(sessionId = sessionId))
        }
        return sessionId
    }
}
