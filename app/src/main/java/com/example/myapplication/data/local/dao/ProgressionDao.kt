package com.example.myapplication.data.local.dao

import androidx.room.ColumnInfo
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.myapplication.data.local.entity.BodyWeightEntity
import com.example.myapplication.data.local.entity.ExerciseEntity
import com.example.myapplication.data.local.entity.ExerciseMaxEntity
import com.example.myapplication.data.local.entity.MachineEntity
import com.example.myapplication.data.local.entity.ProgressionRuleEntity
import com.example.myapplication.data.local.entity.ProgressionRuleRowEntity
import com.example.myapplication.data.local.entity.WeightOptionEntity
import kotlinx.coroutines.flow.Flow

data class ExerciseRef(
    val id: Long,
    val name: String,
)

@Dao
interface ProgressionDao {
    @Query(
        "SELECT e.id AS id, e.name AS name FROM exercise e " +
            "WHERE EXISTS (SELECT 1 FROM exercise_max m WHERE m.exercise_id = e.id) " +
            "ORDER BY e.name COLLATE NOCASE",
    )
    fun observeExercisesWithMax(): Flow<List<ExerciseRef>>

    @Query(
        "SELECT * FROM exercise_max WHERE exercise_id = :exerciseId " +
            "ORDER BY set_on ASC, id ASC",
    )
    suspend fun getMaxHistory(exerciseId: Long): List<ExerciseMaxEntity>

    @Query(
        "SELECT * FROM exercise_max WHERE exercise_id = :exerciseId " +
            "ORDER BY set_on DESC, id DESC LIMIT 1",
    )
    suspend fun getLatestMax(exerciseId: Long): ExerciseMaxEntity?

    @Query("SELECT * FROM body_weight ORDER BY local_date ASC, id ASC")
    fun observeBodyWeights(): Flow<List<BodyWeightEntity>>

    @Query("SELECT * FROM exercise WHERE id = :id")
    suspend fun getExercise(id: Long): ExerciseEntity?

    @Query("SELECT * FROM machine WHERE id = :id")
    suspend fun getMachine(id: Long): MachineEntity?

    @Query("SELECT * FROM weight_option WHERE machine_id = :machineId ORDER BY value_kg, position")
    suspend fun getWeightOptions(machineId: Long): List<WeightOptionEntity>

    @Query("SELECT * FROM progression_rule WHERE id = :id")
    suspend fun getRule(id: Long): ProgressionRuleEntity?

    @Query("SELECT * FROM progression_rule_row WHERE rule_id = :ruleId ORDER BY set_number")
    suspend fun getRuleRows(ruleId: Long): List<ProgressionRuleRowEntity>

    @Insert
    suspend fun insertMax(max: ExerciseMaxEntity): Long

    @Query("DELETE FROM body_weight")
    suspend fun deleteAllBodyWeights()

    @Query("DELETE FROM exercise_max")
    suspend fun deleteAllExerciseMax()
}
