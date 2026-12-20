package com.example.myapplication.domain.catalog

import kotlinx.coroutines.flow.Flow

interface MachineRepository {
    fun observeMachines(): Flow<List<Machine>>

    fun observeMachine(id: Long): Flow<Machine?>

    fun observeWeightOptions(machineId: Long): Flow<List<WeightOption>>

    fun observeMachinePhoto(machineId: Long): Flow<ByteArray?>

    fun observeMachinePhotos(): Flow<Map<Long, ByteArray>>

    suspend fun getMachinePhoto(machineId: Long): ByteArray?

    suspend fun saveMachinePhoto(machineId: Long, jpeg: ByteArray): Result<Unit>

    suspend fun deleteMachinePhoto(machineId: Long): Result<Unit>

    suspend fun addMachine(
        name: String,
        baseWeightKg: Double,
        note: String?,
        photoJpeg: ByteArray? = null,
    ): Result<Long>

    suspend fun updateMachine(id: Long, name: String, baseWeightKg: Double, note: String?): Result<Unit>

    suspend fun deleteMachine(id: Long): Result<Unit>

    suspend fun addWeightOption(machineId: Long, valueKg: Double): Result<Long>

    suspend fun updateWeightOption(machineId: Long, optionId: Long, valueKg: Double): Result<Unit>

    suspend fun deleteWeightOption(machineId: Long, optionId: Long): Result<Unit>

}
