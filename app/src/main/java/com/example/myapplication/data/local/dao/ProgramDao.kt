package com.example.myapplication.data.local.dao

import androidx.room.ColumnInfo
import androidx.room.Dao
import androidx.room.Embedded
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.example.myapplication.data.local.entity.AppStateEntity
import com.example.myapplication.data.local.entity.WorkoutEntity
import com.example.myapplication.data.local.entity.WorkoutExerciseEntity
import kotlinx.coroutines.flow.Flow

data class WorkoutWithCount(
    @Embedded val workout: WorkoutEntity,
    @ColumnInfo(name = "exercise_count") val exerciseCount: Int,
)

data class WorkoutExerciseWithName(
    @Embedded val workoutExercise: WorkoutExerciseEntity,
    @ColumnInfo(name = "exercise_name") val exerciseName: String,
    @ColumnInfo(name = "rule_name") val ruleName: String?,
    @ColumnInfo(name = "machine_name") val machineName: String?,
)

@Dao
abstract class ProgramDao {
    @Query(
        "SELECT w.*, " +
            "(SELECT COUNT(*) FROM workout_exercise we WHERE we.workout_id = w.id) AS exercise_count " +
            "FROM workout w ORDER BY w.position",
    )
    abstract fun observeWorkouts(): Flow<List<WorkoutWithCount>>

    @Query("SELECT * FROM app_state WHERE id = :id")
    abstract fun observeAppState(id: Long = AppStateEntity.SINGLETON_ID): Flow<AppStateEntity?>

    @Query("SELECT * FROM app_state WHERE id = :id")
    abstract suspend fun getAppState(id: Long = AppStateEntity.SINGLETON_ID): AppStateEntity?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    abstract suspend fun insertAppStateIfMissing(state: AppStateEntity)

    @Query("UPDATE app_state SET current_workout_id = :workoutId WHERE id = :id")
    abstract suspend fun updateCurrentWorkout(id: Long, workoutId: Long?)

    @Query(
        "SELECT w.*, " +
            "(SELECT COUNT(*) FROM workout_exercise we WHERE we.workout_id = w.id) AS exercise_count " +
            "FROM workout w WHERE w.id = :id",
    )
    abstract fun observeWorkout(id: Long): Flow<WorkoutWithCount?>

    @Query("SELECT * FROM workout WHERE id = :id")
    abstract fun observeWorkoutEntity(id: Long): Flow<WorkoutEntity?>

    @Query("SELECT * FROM workout WHERE id = :id")
    abstract suspend fun getWorkout(id: Long): WorkoutEntity?

    @Query("SELECT id FROM workout ORDER BY position")
    abstract suspend fun getWorkoutIds(): List<Long>

    @Query("SELECT * FROM workout ORDER BY position")
    abstract suspend fun getWorkouts(): List<WorkoutEntity>

    @Query("SELECT COALESCE(MAX(position), 0) FROM workout")
    abstract suspend fun maxWorkoutPosition(): Int

    @Insert
    abstract suspend fun insertWorkout(workout: WorkoutEntity): Long

    @Query("UPDATE workout SET name = :name WHERE id = :id")
    abstract suspend fun updateWorkoutName(id: Long, name: String)

    @Query("UPDATE workout SET position = :position WHERE id = :id")
    abstract suspend fun updateWorkoutPosition(id: Long, position: Int)

    @Query("DELETE FROM workout WHERE id = :id")
    abstract suspend fun deleteWorkoutById(id: Long)

    @Query("SELECT COUNT(*) FROM session WHERE workout_id = :workoutId")
    abstract suspend fun countSessions(workoutId: Long): Int

    @Query("SELECT COUNT(*) FROM session WHERE workout_id = :workoutId")
    abstract fun observeSessionCount(workoutId: Long): Flow<Int>

    @Query(
        "SELECT we.*, e.name AS exercise_name, m.name AS machine_name, pr.name AS rule_name " +
            "FROM workout_exercise we " +
            "JOIN exercise e ON e.id = we.exercise_id " +
            "LEFT JOIN machine m ON m.id = e.machine_id " +
            "LEFT JOIN progression_rule pr ON pr.id = e.progression_rule_id " +
            "WHERE we.workout_id = :workoutId ORDER BY we.position",
    )
    abstract fun observeWorkoutExercises(workoutId: Long): Flow<List<WorkoutExerciseWithName>>

    @Query("SELECT * FROM workout_exercise WHERE workout_id = :workoutId ORDER BY position")
    abstract suspend fun getWorkoutExercises(workoutId: Long): List<WorkoutExerciseEntity>

    @Query("SELECT * FROM workout_exercise WHERE id = :id")
    abstract suspend fun getWorkoutExercise(id: Long): WorkoutExerciseEntity?

    @Query("SELECT COALESCE(MAX(position), 0) FROM workout_exercise WHERE workout_id = :workoutId")
    abstract suspend fun maxExercisePosition(workoutId: Long): Int

    @Insert
    abstract suspend fun insertWorkoutExercise(link: WorkoutExerciseEntity): Long

    @Query("UPDATE workout_exercise SET position = :position WHERE id = :id")
    abstract suspend fun updateWorkoutExercisePosition(id: Long, position: Int)

    @Query("DELETE FROM workout_exercise WHERE id = :id AND workout_id = :workoutId")
    abstract suspend fun deleteWorkoutExercise(id: Long, workoutId: Long)

    @Transaction
    open suspend fun createWorkoutOrdered(name: String): Result<Long> {
        ensureAppState()
        val position = maxWorkoutPosition() + 1
        val id = insertWorkout(WorkoutEntity(name = name, position = position))
        val state = getAppState()
        if (state?.currentWorkoutId == null) {
            updateCurrentWorkout(AppStateEntity.SINGLETON_ID, id)
        }
        return Result.success(id)
    }

    @Transaction
    open suspend fun ensureAppState() {
        insertAppStateIfMissing(AppStateEntity())
    }

    @Transaction
    open suspend fun moveWorkoutOrdered(workoutId: Long, offset: Int): Result<Unit> {
        val workouts = getWorkouts()
        val index = workouts.indexOfFirst { it.id == workoutId }
        val targetIndex = index + offset
        if (index < 0 || targetIndex !in workouts.indices) {
            return Result.failure(IllegalStateException("Тренировка не найдена"))
        }
        val moving = workouts[index]
        val target = workouts[targetIndex]
        updateWorkoutPosition(moving.id, -1)
        updateWorkoutPosition(target.id, moving.position)
        updateWorkoutPosition(moving.id, target.position)
        return Result.success(Unit)
    }

    @Transaction
    open suspend fun deleteWorkoutChecked(id: Long): Result<Unit> {
        getWorkout(id) ?: return Result.failure(IllegalArgumentException("Тренировка не найдена"))
        if (countSessions(id) > 0) {
            return Result.failure(
                IllegalStateException("Нельзя удалить тренировку: по ней есть история"),
            )
        }
        ensureAppState()
        val state = getAppState()
        if (state?.currentWorkoutId == id) {
            updateCurrentWorkout(AppStateEntity.SINGLETON_ID, null)
        }
        deleteWorkoutById(id)
        return Result.success(Unit)
    }

    @Transaction
    open suspend fun addExerciseOrdered(workoutId: Long, exerciseId: Long): Result<Long> {
        val position = maxExercisePosition(workoutId) + 1
        return Result.success(
            insertWorkoutExercise(
                WorkoutExerciseEntity(
                    workoutId = workoutId,
                    exerciseId = exerciseId,
                    position = position,
                ),
            ),
        )
    }

    @Transaction
    open suspend fun moveExerciseOrdered(
        workoutId: Long,
        workoutExerciseId: Long,
        offset: Int,
    ): Result<Unit> {
        val exercises = getWorkoutExercises(workoutId)
        val index = exercises.indexOfFirst { it.id == workoutExerciseId }
        val targetIndex = index + offset
        if (index < 0 || targetIndex !in exercises.indices) {
            return Result.failure(IllegalStateException("Упражнение не найдено"))
        }
        val moving = exercises[index]
        val target = exercises[targetIndex]
        updateWorkoutExercisePosition(moving.id, -1)
        updateWorkoutExercisePosition(target.id, moving.position)
        updateWorkoutExercisePosition(moving.id, target.position)
        return Result.success(Unit)
    }
}
