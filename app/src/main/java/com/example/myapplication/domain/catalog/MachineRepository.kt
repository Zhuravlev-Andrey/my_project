package com.example.myapplication.domain.catalog

import kotlinx.coroutines.flow.Flow

interface MachineRepository {
    fun observeMachines(): Flow<List<Machine>>

    fun observeMachine(id: Long): Flow<Machine?>

    fun observeWeightOptions(machineId: Long): Flow<List<WeightOption>>

    suspend fun addMachine(name: String, baseWeightKg: Double, note: String?): Result<Long>

    suspend fun updateMachine(id: Long, name: String, baseWeightKg: Double, note: String?): Result<Unit>

    suspend fun deleteMachine(id: Long): Result<Unit>

    suspend fun addWeightOption(machineId: Long, valueKg: Double): Result<Long>

    suspend fun updateWeightOption(machineId: Long, optionId: Long, valueKg: Double): Result<Unit>

    suspend fun deleteWeightOption(machineId: Long, optionId: Long): Result<Unit>

    suspend fun moveWeightOption(machineId: Long, optionId: Long, offset: Int): Result<Unit>
}
