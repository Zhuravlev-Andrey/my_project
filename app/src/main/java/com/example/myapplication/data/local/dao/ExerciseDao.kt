package com.example.myapplication.data.local.dao

import androidx.room.ColumnInfo
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Embedded
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.myapplication.data.local.entity.ExerciseEntity
import kotlinx.coroutines.flow.Flow

data class ExerciseWithNames(
    @Embedded val exercise: ExerciseEntity,
    @ColumnInfo(name = "machine_name") val machineName: String,
    @ColumnInfo(name = "rule_name") val ruleName: String?,
)

@Dao
interface ExerciseDao {
    @Query(
        """
        SELECT e.*, m.name AS machine_name, pr.name AS rule_name
        FROM exercise e
        JOIN machine m ON m.id = e.machine_id
        LEFT JOIN progression_rule pr ON pr.id = e.progression_rule_id
        ORDER BY e.name COLLATE NOCASE
        """,
    )
    fun observeAll(): Flow<List<ExerciseWithNames>>

    @Query(
        """
        SELECT e.*, m.name AS machine_name, pr.name AS rule_name
        FROM exercise e
        JOIN machine m ON m.id = e.machine_id
        LEFT JOIN progression_rule pr ON pr.id = e.progression_rule_id
        WHERE e.id = :id
        """,
    )
    fun observeById(id: Long): Flow<ExerciseWithNames?>

    @Query("SELECT COUNT(*) FROM machine WHERE id = :machineId")
    suspend fun countMachine(machineId: Long): Int

    @Insert
    suspend fun insert(exercise: ExerciseEntity): Long

    @Update
    suspend fun update(exercise: ExerciseEntity)

    @Delete
    suspend fun delete(exercise: ExerciseEntity)

    @Query("DELETE FROM exercise WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("SELECT * FROM exercise WHERE id = :id")
    suspend fun getById(id: Long): ExerciseEntity?

    @Query("SELECT COUNT(*) FROM workout_exercise WHERE exercise_id = :id")
    suspend fun countWorkoutUsage(id: Long): Int

    @Query("SELECT COUNT(*) FROM session_exercise WHERE exercise_id = :id")
    suspend fun countSessionUsage(id: Long): Int
}
