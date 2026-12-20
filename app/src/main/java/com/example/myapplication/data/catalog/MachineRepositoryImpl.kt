package com.example.myapplication.data.catalog

import com.example.myapplication.data.local.dao.MachineDao
import com.example.myapplication.data.local.entity.MachineEntity
import com.example.myapplication.data.local.entity.MachinePhotoEntity
import com.example.myapplication.data.local.entity.WeightOptionEntity
import com.example.myapplication.domain.catalog.Machine
import com.example.myapplication.domain.catalog.MachineRepository
import com.example.myapplication.domain.catalog.MachineValidation
import com.example.myapplication.domain.catalog.WeightOption
import com.example.myapplication.domain.catalog.WeightOptionValidation
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class MachineRepositoryImpl(
    private val machineDao: MachineDao,
) : MachineRepository {

    override fun observeMachines(): Flow<List<Machine>> =
        machineDao.observeAll().map { entities -> entities.map { it.toDomain() } }

    override fun observeMachine(id: Long): Flow<Machine?> =
        machineDao.observeById(id).map { it?.toDomain() }

    override fun observeWeightOptions(machineId: Long): Flow<List<WeightOption>> =
        machineDao.observeWeightOptions(machineId).map { entities ->
            entities.map { it.toDomain() }
        }

    override fun observeMachinePhoto(machineId: Long): Flow<ByteArray?> =
        machineDao.observePhoto(machineId)

    override fun observeMachinePhotos(): Flow<Map<Long, ByteArray>> =
        machineDao.observeAllPhotos().map { photos ->
            photos.associate { it.machineId to it.jpeg }
        }

    override suspend fun getMachinePhoto(machineId: Long): ByteArray? =
        machineDao.getPhoto(machineId)

    override suspend fun saveMachinePhoto(machineId: Long, jpeg: ByteArray): Result<Unit> =
        runCatching {
            machineDao.upsertPhoto(MachinePhotoEntity(machineId = machineId, jpeg = jpeg))
        }

    override suspend fun deleteMachinePhoto(machineId: Long): Result<Unit> = runCatching {
        machineDao.deletePhoto(machineId)
    }

    override suspend fun addMachine(
        name: String,
        baseWeightKg: Double,
        note: String?,
        photoJpeg: ByteArray?,
    ): Result<Long> = runCatching {
        val validationError = MachineValidation.validate(name, baseWeightKg)
        require(validationError == null) { validationError.orEmpty() }
        machineDao.insertMachineWithPhoto(
            MachineEntity(
                name = name.trim(),
                baseWeightKg = baseWeightKg,
                note = normalizeNote(note),
            ),
            photoJpeg,
        )
    }

    override suspend fun updateMachine(
        id: Long,
        name: String,
        baseWeightKg: Double,
        note: String?,
    ): Result<Unit> = runCatching {
        val validationError = MachineValidation.validate(name, baseWeightKg)
        require(validationError == null) { validationError.orEmpty() }
        val existing = machineDao.getById(id)
            ?: throw IllegalArgumentException("Тренажёр не найден")
        machineDao.update(
            existing.copy(
                name = name.trim(),
                baseWeightKg = baseWeightKg,
                note = normalizeNote(note),
            ),
        )
    }

    override suspend fun deleteMachine(id: Long): Result<Unit> = runCatching {
        if (machineDao.countExercises(id) > 0) {
            throw IllegalStateException(
                "Нельзя удалить тренажёр: на нём основаны упражнения",
            )
        }
        machineDao.deleteById(id)
    }

    override suspend fun addWeightOption(machineId: Long, valueKg: Double): Result<Long> =
        runCatching {
            val validationError = WeightOptionValidation.validate(valueKg)
            require(validationError == null) { validationError.orEmpty() }
            machineDao.addWeightOptionSorted(machineId, valueKg).getOrThrow()
        }

    override suspend fun updateWeightOption(
        machineId: Long,
        optionId: Long,
        valueKg: Double,
    ): Result<Unit> = runCatching {
        val validationError = WeightOptionValidation.validate(valueKg)
        require(validationError == null) { validationError.orEmpty() }
        machineDao.updateWeightOptionValueChecked(machineId, optionId, valueKg).getOrThrow()
    }

    override suspend fun deleteWeightOption(
        machineId: Long,
        optionId: Long,
    ): Result<Unit> = runCatching {
        machineDao.deleteWeightOptionSorted(machineId, optionId).getOrThrow()
    }

    private fun normalizeNote(note: String?): String? =
        note?.trim()?.takeIf { it.isNotEmpty() }
}

internal fun MachineEntity.toDomain(): Machine = Machine(
    id = id,
    name = name,
    baseWeightKg = baseWeightKg,
    note = note,
)

internal fun WeightOptionEntity.toDomain(): WeightOption = WeightOption(
    id = id,
    machineId = machineId,
    valueKg = valueKg,
    position = position,
)
