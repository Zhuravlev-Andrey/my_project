package com.example.myapplication.data.local.dao

import androidx.room.ColumnInfo
import androidx.room.Dao
import androidx.room.Embedded
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import com.example.myapplication.data.local.entity.PlanEntity
import com.example.myapplication.data.local.entity.WorkoutEntity
import com.example.myapplication.data.local.entity.WorkoutExerciseEntity
import kotlinx.coroutines.flow.Flow

data class ProgramWithCount(
    @Embedded val plan: PlanEntity,
    @ColumnInfo(name = "workout_count") val workoutCount: Int,
)

data class WorkoutWithCount(
    @Embedded val workout: WorkoutEntity,
    @ColumnInfo(name = "exercise_count") val exerciseCount: Int,
)

data class WorkoutExerciseWithName(
    @Embedded val workoutExercise: WorkoutExerciseEntity,
    @ColumnInfo(name = "exercise_name") val exerciseName: String,
    @ColumnInfo(name = "rule_name") val ruleName: String?,
)

@Dao
abstract class ProgramDao {
    @Query(
        "SELECT p.*, (SELECT COUNT(*) FROM workout w WHERE w.plan_id = p.id) AS workout_count " +
            "FROM plan p ORDER BY p.id",
    )
    abstract fun observePrograms(): Flow<List<ProgramWithCount>>

    @Query(
        "SELECT p.*, (SELECT COUNT(*) FROM workout w WHERE w.plan_id = p.id) AS workout_count " +
            "FROM plan p WHERE p.id = :id",
    )
    abstract fun observeProgram(id: Long): Flow<ProgramWithCount?>

    @Query("SELECT * FROM plan WHERE id = :id")
    abstract suspend fun getPlan(id: Long): PlanEntity?

    @Query("SELECT COUNT(*) FROM plan")
    abstract suspend fun countPrograms(): Int

    @Insert
    abstract suspend fun insertProgram(plan: PlanEntity): Long

    @Query("UPDATE plan SET name = :name WHERE id = :id")
    abstract suspend fun updateProgramName(id: Long, name: String)

    @Query("UPDATE plan SET current_workout_id = :workoutId WHERE id = :id")
    abstract suspend fun updateCurrentWorkout(id: Long, workoutId: Long?)

    @Query(
        "SELECT w.*, " +
            "(SELECT COUNT(*) FROM workout_exercise we WHERE we.workout_id = w.id) AS exercise_count " +
            "FROM workout w WHERE w.plan_id = :planId ORDER BY w.position",
    )
    abstract fun observeWorkouts(planId: Long): Flow<List<WorkoutWithCount>>

    @Query("SELECT * FROM workout WHERE id = :id")
    abstract fun observeWorkout(id: Long): Flow<WorkoutEntity?>

    @Query("SELECT * FROM workout WHERE id = :id")
    abstract suspend fun getWorkout(id: Long): WorkoutEntity?

    @Query("SELECT id FROM workout WHERE plan_id = :planId ORDER BY position")
    abstract suspend fun getWorkoutIds(planId: Long): List<Long>

    @Query("SELECT * FROM workout WHERE plan_id = :planId ORDER BY position")
    abstract suspend fun getWorkouts(planId: Long): List<WorkoutEntity>

    @Query("SELECT COALESCE(MAX(position), 0) FROM workout WHERE plan_id = :planId")
    abstract suspend fun maxWorkoutPosition(planId: Long): Int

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
        "SELECT we.*, e.name AS exercise_name, pr.name AS rule_name " +
            "FROM workout_exercise we " +
            "JOIN exercise e ON e.id = we.exercise_id " +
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
    open suspend fun createWorkoutOrdered(planId: Long, name: String): Result<Long> {
        val plan = getPlan(planId)
            ?: return Result.failure(IllegalArgumentException("Программа не найдена"))
        val position = maxWorkoutPosition(planId) + 1
        val id = insertWorkout(WorkoutEntity(planId = planId, name = name, position = position))
        if (plan.currentWorkoutId == null) {
            updateCurrentWorkout(planId, id)
        }
        return Result.success(id)
    }

    @Transaction
    open suspend fun moveWorkoutOrdered(
        planId: Long,
        workoutId: Long,
        offset: Int,
    ): Result<Unit> {
        val workouts = getWorkouts(planId)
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
        val workout = getWorkout(id)
            ?: return Result.failure(IllegalArgumentException("Тренировка не найдена"))
        if (countSessions(id) > 0) {
            return Result.failure(
                IllegalStateException("Нельзя удалить тренировку: по ней есть история"),
            )
        }
        val plan = getPlan(workout.planId)
        if (plan?.currentWorkoutId == id) {
            updateCurrentWorkout(workout.planId, null)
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

    @Transaction
    open suspend fun deleteProgramWithHistory(planId: Long) {
        updateCurrentWorkout(planId, null)
        deleteSessionSetsOfPlan(planId)
        deleteSessionExercisesOfPlan(planId)
        deleteSessionsOfPlan(planId)
        deletePlanById(planId)
    }

    @Query(
        "DELETE FROM session_set WHERE session_exercise_id IN (" +
            "SELECT se.id FROM session_exercise se " +
            "JOIN session s ON s.id = se.session_id " +
            "JOIN workout w ON w.id = s.workout_id WHERE w.plan_id = :planId)",
    )
    abstract suspend fun deleteSessionSetsOfPlan(planId: Long)

    @Query(
        "DELETE FROM session_exercise WHERE session_id IN (" +
            "SELECT s.id FROM session s JOIN workout w ON w.id = s.workout_id " +
            "WHERE w.plan_id = :planId)",
    )
    abstract suspend fun deleteSessionExercisesOfPlan(planId: Long)

    @Query(
        "DELETE FROM session WHERE workout_id IN " +
            "(SELECT id FROM workout WHERE plan_id = :planId)",
    )
    abstract suspend fun deleteSessionsOfPlan(planId: Long)

    @Query("DELETE FROM plan WHERE id = :id")
    abstract suspend fun deletePlanById(id: Long)
}
