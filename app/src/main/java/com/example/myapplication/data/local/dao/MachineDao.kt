package com.example.myapplication.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import androidx.room.Upsert
import com.example.myapplication.data.local.entity.MachineEntity
import com.example.myapplication.data.local.entity.MachinePhotoEntity
import com.example.myapplication.data.local.entity.WeightOptionEntity
import kotlinx.coroutines.flow.Flow

@Dao
abstract class MachineDao {
    @Query("SELECT * FROM machine ORDER BY name COLLATE NOCASE")
    abstract fun observeAll(): Flow<List<MachineEntity>>

    @Query("SELECT * FROM machine WHERE id = :id")
    abstract fun observeById(id: Long): Flow<MachineEntity?>

    @Query("SELECT * FROM machine WHERE id = :id")
    abstract suspend fun getById(id: Long): MachineEntity?

    @Insert
    abstract suspend fun insert(machine: MachineEntity): Long

    @Update
    abstract suspend fun update(machine: MachineEntity)

    @Query("DELETE FROM machine WHERE id = :id")
    abstract suspend fun deleteById(id: Long)

    @Query("SELECT jpeg FROM machine_photo WHERE machine_id = :machineId")
    abstract fun observePhoto(machineId: Long): Flow<ByteArray?>

    @Query("SELECT * FROM machine_photo")
    abstract fun observeAllPhotos(): Flow<List<MachinePhotoEntity>>

    @Query("SELECT jpeg FROM machine_photo WHERE machine_id = :machineId")
    abstract suspend fun getPhoto(machineId: Long): ByteArray?

    @Upsert
    abstract suspend fun upsertPhoto(photo: MachinePhotoEntity)

    @Query("DELETE FROM machine_photo WHERE machine_id = :machineId")
    abstract suspend fun deletePhoto(machineId: Long)

    @Transaction
    open suspend fun insertMachineWithPhoto(machine: MachineEntity, jpeg: ByteArray?): Long {
        val id = insert(machine)
        if (jpeg != null) {
            upsertPhoto(MachinePhotoEntity(machineId = id, jpeg = jpeg))
        }
        return id
    }

    @Query("SELECT COUNT(*) FROM machine")
    abstract suspend fun count(): Int

    @Query("SELECT COUNT(*) FROM exercise WHERE machine_id = :machineId")
    abstract suspend fun countExercises(machineId: Long): Int

    @Query("SELECT * FROM weight_option WHERE machine_id = :machineId ORDER BY value_kg, position")
    abstract fun observeWeightOptions(machineId: Long): Flow<List<WeightOptionEntity>>

    @Query("SELECT * FROM weight_option WHERE machine_id = :machineId ORDER BY value_kg, position")
    abstract suspend fun getWeightOptions(machineId: Long): List<WeightOptionEntity>

    @Query("SELECT COALESCE(MAX(position), 0) FROM weight_option WHERE machine_id = :machineId")
    abstract suspend fun maxPosition(machineId: Long): Int

    @Query(
        "SELECT EXISTS(SELECT 1 FROM weight_option " +
            "WHERE machine_id = :machineId AND value_kg = :valueKg AND id <> :excludeId)",
    )
    abstract suspend fun valueExists(machineId: Long, valueKg: Double, excludeId: Long = -1L): Boolean

    @Insert
    abstract suspend fun insertWeightOption(option: WeightOptionEntity): Long

    @Query("UPDATE weight_option SET value_kg = :valueKg WHERE id = :optionId")
    abstract suspend fun updateWeightOptionValue(optionId: Long, valueKg: Double)

    @Query("UPDATE weight_option SET position = :position WHERE id = :optionId")
    abstract suspend fun updateWeightOptionPosition(optionId: Long, position: Int)

    @Query("DELETE FROM weight_option WHERE id = :optionId AND machine_id = :machineId")
    abstract suspend fun deleteWeightOption(optionId: Long, machineId: Long)

    @Query("UPDATE weight_option SET position = -position WHERE machine_id = :machineId")
    abstract suspend fun negateAllPositions(machineId: Long)

    @Transaction
    open suspend fun addWeightOptionSorted(machineId: Long, valueKg: Double): Result<Long> {
        if (valueExists(machineId, valueKg)) {
            return Result.failure(IllegalArgumentException("Такая ступень уже есть в сетке"))
        }
        val id = insertWeightOption(
            WeightOptionEntity(
                machineId = machineId,
                valueKg = valueKg,
                position = maxPosition(machineId) + 1,
            ),
        )
        reindexWeightOptions(machineId)
        return Result.success(id)
    }

    @Transaction
    open suspend fun updateWeightOptionValueChecked(
        machineId: Long,
        optionId: Long,
        valueKg: Double,
    ): Result<Unit> {
        if (valueExists(machineId, valueKg, excludeId = optionId)) {
            return Result.failure(IllegalArgumentException("Такая ступень уже есть в сетке"))
        }
        updateWeightOptionValue(optionId, valueKg)
        reindexWeightOptions(machineId)
        return Result.success(Unit)
    }

    @Transaction
    open suspend fun deleteWeightOptionSorted(machineId: Long, optionId: Long): Result<Unit> {
        deleteWeightOption(optionId, machineId)
        reindexWeightOptions(machineId)
        return Result.success(Unit)
    }

    private suspend fun reindexWeightOptions(machineId: Long) {
        val sorted = getWeightOptions(machineId).sortedBy { it.valueKg }
        negateAllPositions(machineId)
        sorted.forEachIndexed { index, option ->
            updateWeightOptionPosition(option.id, index + 1)
        }
    }
}
