package com.example.myapplication.data.program

import com.example.myapplication.data.local.dao.ProgramDao
import com.example.myapplication.data.local.dao.ProgramWithCount
import com.example.myapplication.data.local.dao.WorkoutExerciseWithName
import com.example.myapplication.data.local.dao.WorkoutWithCount
import com.example.myapplication.data.local.entity.PlanEntity
import com.example.myapplication.data.local.entity.WorkoutEntity
import com.example.myapplication.domain.program.Program
import com.example.myapplication.domain.program.ProgramRepository
import com.example.myapplication.domain.program.ProgramValidation
import com.example.myapplication.domain.program.WorkoutDetail
import com.example.myapplication.domain.program.WorkoutExerciseItem
import com.example.myapplication.domain.program.WorkoutSummary
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map

@OptIn(ExperimentalCoroutinesApi::class)
class ProgramRepositoryImpl(
    private val programDao: ProgramDao,
) : ProgramRepository {

    override fun observePrograms(): Flow<List<Program>> =
        programDao.observePrograms().map { rows -> rows.map { it.toDomain() } }

    override fun observeProgram(id: Long): Flow<Program?> =
        programDao.observeProgram(id).map { it?.toDomain() }

    override suspend fun createProgram(name: String): Result<Long> = runCatching {
        validateProgramName(name)
        programDao.insertProgram(PlanEntity(name = name.trim()))
    }

    override suspend fun renameProgram(id: Long, name: String): Result<Unit> = runCatching {
        validateProgramName(name)
        programDao.getPlan(id) ?: throw IllegalArgumentException("Программа не найдена")
        programDao.updateProgramName(id, name.trim())
    }

    override suspend fun deleteProgram(id: Long): Result<Unit> = runCatching {
        programDao.getPlan(id) ?: throw IllegalArgumentException("Программа не найдена")
        if (programDao.countPrograms() <= 1) {
            throw IllegalStateException("Нельзя удалить единственную программу")
        }
        programDao.deleteProgramWithHistory(id)
    }

    override fun observeWorkouts(planId: Long): Flow<List<WorkoutSummary>> =
        combine(
            programDao.observeProgram(planId),
            programDao.observeWorkouts(planId),
        ) { program, workouts ->
            val currentId = program?.plan?.currentWorkoutId
            workouts.map { it.toDomain(planId, currentId) }
        }

    override fun observeWorkout(id: Long): Flow<WorkoutDetail?> =
        programDao.observeWorkout(id).flatMapLatest { workout ->
            if (workout == null) {
                flowOf(null)
            } else {
                combine(
                    programDao.observeProgram(workout.planId),
                    programDao.observeWorkoutExercises(id),
                    programDao.observeSessionCount(id),
                ) { program, exercises, sessionCount ->
                    workout.toDetail(
                        isCurrent = program?.plan?.currentWorkoutId == workout.id,
                        hasSessions = sessionCount > 0,
                        exercises = exercises.map { it.toDomain() },
                    )
                }
            }
        }

    override suspend fun createWorkout(planId: Long, name: String): Result<Long> = runCatching {
        validateWorkoutName(name)
        programDao.createWorkoutOrdered(planId, name.trim()).getOrThrow()
    }

    override suspend fun renameWorkout(id: Long, name: String): Result<Unit> = runCatching {
        validateWorkoutName(name)
        programDao.getWorkout(id) ?: throw IllegalArgumentException("Тренировка не найдена")
        programDao.updateWorkoutName(id, name.trim())
    }

    override suspend fun deleteWorkout(id: Long): Result<Unit> = runCatching {
        programDao.deleteWorkoutChecked(id).getOrThrow()
    }

    override suspend fun moveWorkout(
        planId: Long,
        workoutId: Long,
        offset: Int,
    ): Result<Unit> = runCatching {
        programDao.moveWorkoutOrdered(planId, workoutId, offset).getOrThrow()
    }

    override suspend fun setCurrentWorkout(planId: Long, workoutId: Long): Result<Unit> =
        runCatching {
            val workout = programDao.getWorkout(workoutId)
                ?: throw IllegalArgumentException("Тренировка не найдена")
            if (workout.planId != planId) {
                throw IllegalArgumentException("Тренировка не принадлежит программе")
            }
            programDao.updateCurrentWorkout(planId, workoutId)
        }

    override suspend fun addExercise(workoutId: Long, exerciseId: Long): Result<Long> =
        runCatching {
            programDao.getWorkout(workoutId)
                ?: throw IllegalArgumentException("Тренировка не найдена")
            programDao.addExerciseOrdered(workoutId, exerciseId).getOrThrow()
        }

    override suspend fun removeExercise(
        workoutId: Long,
        workoutExerciseId: Long,
    ): Result<Unit> = runCatching {
        programDao.getWorkoutExercise(workoutExerciseId)
            ?: throw IllegalArgumentException("Упражнение не найдено")
        programDao.deleteWorkoutExercise(workoutExerciseId, workoutId)
    }

    override suspend fun moveExercise(
        workoutId: Long,
        workoutExerciseId: Long,
        offset: Int,
    ): Result<Unit> = runCatching {
        programDao.moveExerciseOrdered(workoutId, workoutExerciseId, offset).getOrThrow()
    }

    private fun validateProgramName(name: String) {
        val error = ProgramValidation.validateName(name)
        require(error == null) { error.orEmpty() }
    }

    private fun validateWorkoutName(name: String) {
        val error = ProgramValidation.validateWorkoutName(name)
        require(error == null) { error.orEmpty() }
    }
}

internal fun ProgramWithCount.toDomain(): Program = Program(
    id = plan.id,
    name = plan.name,
    currentWorkoutId = plan.currentWorkoutId,
    workoutCount = workoutCount,
)

internal fun WorkoutWithCount.toDomain(planId: Long, currentWorkoutId: Long?): WorkoutSummary =
    WorkoutSummary(
        id = workout.id,
        planId = planId,
        name = workout.name,
        position = workout.position,
        exerciseCount = exerciseCount,
        isCurrent = workout.id == currentWorkoutId,
    )

internal fun WorkoutExerciseWithName.toDomain(): WorkoutExerciseItem = WorkoutExerciseItem(
    id = workoutExercise.id,
    exerciseId = workoutExercise.exerciseId,
    name = exerciseName,
    position = workoutExercise.position,
    progressionRuleName = ruleName,
)

internal fun WorkoutEntity.toDetail(
    isCurrent: Boolean,
    hasSessions: Boolean,
    exercises: List<WorkoutExerciseItem>,
): WorkoutDetail = WorkoutDetail(
    id = id,
    planId = planId,
    name = name,
    position = position,
    isCurrent = isCurrent,
    hasSessions = hasSessions,
    exercises = exercises,
)
