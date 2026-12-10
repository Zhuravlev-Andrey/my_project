package com.example.myapplication.data.catalog

import com.example.myapplication.data.local.dao.MachineDao
import com.example.myapplication.data.local.entity.MachineEntity
import com.example.myapplication.domain.catalog.Machine
import com.example.myapplication.domain.catalog.MachineRepository
import com.example.myapplication.domain.catalog.MachineValidation
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class MachineRepositoryImpl(
    private val machineDao: MachineDao,
) : MachineRepository {

    override fun observeMachines(): Flow<List<Machine>> =
        machineDao.observeAll().map { entities -> entities.map { it.toDomain() } }

    override suspend fun addMachine(
        name: String,
        baseWeightKg: Double,
        note: String?,
    ): Result<Long> = runCatching {
        val validationError = MachineValidation.validate(name, baseWeightKg)
        require(validationError == null) { validationError.orEmpty() }
        machineDao.insert(
            MachineEntity(
                name = name.trim(),
                baseWeightKg = baseWeightKg,
                note = note?.trim()?.takeIf { it.isNotEmpty() },
            ),
        )
    }
}

internal fun MachineEntity.toDomain(): Machine = Machine(
    id = id,
    name = name,
    baseWeightKg = baseWeightKg,
    note = note,
)
