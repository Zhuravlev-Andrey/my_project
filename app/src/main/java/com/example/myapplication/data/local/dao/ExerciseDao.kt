package com.example.myapplication.data.local.dao

import androidx.room.ColumnInfo
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Embedded
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.example.myapplication.data.local.entity.ExerciseEntity
import kotlinx.coroutines.flow.Flow

data class ExerciseWithNames(
    @Embedded val exercise: ExerciseEntity,
    @ColumnInfo(name = "machine_name") val machineName: String,
    @ColumnInfo(name = "rule_name") val ruleName: String?,
)

@Dao
abstract class ExerciseDao {
    @Query(
        """
        SELECT e.*, m.name AS machine_name, pr.name AS rule_name
        FROM exercise e
        JOIN machine m ON m.id = e.machine_id
        LEFT JOIN progression_rule pr ON pr.id = e.progression_rule_id
        ORDER BY e.name COLLATE NOCASE
        """,
    )
    abstract fun observeAll(): Flow<List<ExerciseWithNames>>

    @Query(
        """
        SELECT e.*, m.name AS machine_name, pr.name AS rule_name
        FROM exercise e
        JOIN machine m ON m.id = e.machine_id
        LEFT JOIN progression_rule pr ON pr.id = e.progression_rule_id
        WHERE e.id = :id
        """,
    )
    abstract fun observeById(id: Long): Flow<ExerciseWithNames?>

    @Query("SELECT COUNT(*) FROM machine WHERE id = :machineId")
    abstract suspend fun countMachine(machineId: Long): Int

    @Insert
    abstract suspend fun insert(exercise: ExerciseEntity): Long

    @Update
    abstract suspend fun update(exercise: ExerciseEntity)

    @Delete
    abstract suspend fun delete(exercise: ExerciseEntity)

    @Query("DELETE FROM exercise WHERE id = :id")
    abstract suspend fun deleteById(id: Long)

    @Query("SELECT * FROM exercise WHERE id = :id")
    abstract suspend fun getById(id: Long): ExerciseEntity?

    @Query(
        "SELECT COUNT(*) FROM session_exercise se " +
            "JOIN session s ON s.id = se.session_id " +
            "WHERE se.exercise_id = :exerciseId AND s.finished_at IS NULL",
    )
    abstract suspend fun countOpenSessionUsage(exerciseId: Long): Int

    @Query("DELETE FROM workout_exercise WHERE exercise_id = :exerciseId")
    abstract suspend fun deleteWorkoutUsage(exerciseId: Long)

    @Transaction
    open suspend fun deleteExerciseChecked(id: Long): Result<Unit> {
        getById(id) ?: return Result.failure(IllegalArgumentException("Упражнение не найдено"))
        if (countOpenSessionUsage(id) > 0) {
            return Result.failure(
                IllegalStateException(
                    "Нельзя удалить упражнение: оно используется в незавершённой тренировке",
                ),
            )
        }
        deleteWorkoutUsage(id)
        deleteById(id)
        return Result.success(Unit)
    }
}
