package com.example.myapplication.data.catalog

import com.example.myapplication.data.local.dao.ExerciseDao
import com.example.myapplication.data.local.dao.ExerciseWithNames
import com.example.myapplication.data.local.entity.ExerciseEntity
import com.example.myapplication.domain.catalog.Exercise
import com.example.myapplication.domain.catalog.ExerciseRepository
import com.example.myapplication.domain.catalog.ExerciseValidation
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ExerciseRepositoryImpl(
    private val exerciseDao: ExerciseDao,
) : ExerciseRepository {

    override fun observeExercises(): Flow<List<Exercise>> =
        exerciseDao.observeAll().map { rows -> rows.map { it.toDomain() } }

    override fun observeExercise(id: Long): Flow<Exercise?> =
        exerciseDao.observeById(id).map { it?.toDomain() }

    override suspend fun addExercise(
        machineId: Long,
        name: String,
        technique: String?,
        restSeconds: Int,
        progressionRuleId: Long?,
    ): Result<Long> = runCatching {
        validate(machineId, name, restSeconds)
        exerciseDao.insert(
            ExerciseEntity(
                machineId = machineId,
                name = name.trim(),
                technique = normalizeText(technique),
                restSeconds = restSeconds,
                progressionRuleId = progressionRuleId,
            ),
        )
    }

    override suspend fun updateExercise(
        id: Long,
        machineId: Long,
        name: String,
        technique: String?,
        restSeconds: Int,
        progressionRuleId: Long?,
    ): Result<Unit> = runCatching {
        validate(machineId, name, restSeconds)
        val existing = exerciseDao.getById(id)
            ?: throw IllegalArgumentException("Упражнение не найдено")
        exerciseDao.update(
            existing.copy(
                machineId = machineId,
                name = name.trim(),
                technique = normalizeText(technique),
                restSeconds = restSeconds,
                progressionRuleId = progressionRuleId,
            ),
        )
    }

    override suspend fun deleteExercise(id: Long): Result<Unit> = runCatching {
        val usedInWorkouts = exerciseDao.countWorkoutUsage(id)
        val usedInSessions = exerciseDao.countSessionUsage(id)
        if (usedInWorkouts > 0 || usedInSessions > 0) {
            throw IllegalStateException(
                "Нельзя удалить упражнение: оно используется в тренировках",
            )
        }
        exerciseDao.deleteById(id)
    }

    private suspend fun validate(machineId: Long, name: String, restSeconds: Int) {
        val validationError = ExerciseValidation.validate(name, restSeconds)
        require(validationError == null) { validationError.orEmpty() }
        if (machineId <= 0 || exerciseDao.countMachine(machineId) == 0) {
            throw IllegalArgumentException("Выберите тренажёр для упражнения")
        }
    }

    private fun normalizeText(value: String?): String? =
        value?.trim()?.takeIf { it.isNotEmpty() }
}

internal fun ExerciseWithNames.toDomain(): Exercise = Exercise(
    id = exercise.id,
    machineId = exercise.machineId,
    machineName = machineName,
    name = exercise.name,
    technique = exercise.technique,
    restSeconds = exercise.restSeconds,
    progressionRuleId = exercise.progressionRuleId,
    progressionRuleName = ruleName,
)
