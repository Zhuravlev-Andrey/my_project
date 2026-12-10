package com.example.myapplication.domain.catalog

import kotlinx.coroutines.flow.Flow

interface MachineRepository {
    fun observeMachines(): Flow<List<Machine>>

    suspend fun addMachine(name: String, baseWeightKg: Double, note: String?): Result<Long>
}
