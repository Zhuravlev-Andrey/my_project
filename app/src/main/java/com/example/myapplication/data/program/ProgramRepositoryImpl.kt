package com.example.myapplication.data.program

import com.example.myapplication.data.local.dao.ProgramDao
import com.example.myapplication.data.local.dao.WorkoutExerciseWithName
import com.example.myapplication.data.local.dao.WorkoutWithCount
import com.example.myapplication.data.local.entity.WorkoutEntity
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

    override fun observeWorkouts(): Flow<List<WorkoutSummary>> =
        combine(
            programDao.observeWorkouts(),
            programDao.observeAppState(),
        ) { workouts, state ->
            val currentId = state?.currentWorkoutId
            workouts.map { it.toDomain(currentId) }
        }

    override fun observeWorkout(id: Long): Flow<WorkoutDetail?> =
        combine(
            programDao.observeWorkoutEntity(id),
            programDao.observeAppState(),
        ) { workout, state ->
            workout to (state?.currentWorkoutId == id)
        }.flatMapLatest { (workout, isCurrent) ->
            if (workout == null) {
                flowOf(null)
            } else {
                combine(
                    programDao.observeWorkoutExercises(id),
                    programDao.observeSessionCount(id),
                ) { exercises, sessionCount ->
                    workout.toDetail(
                        isCurrent = isCurrent,
                        hasSessions = sessionCount > 0,
                        exercises = exercises.map { it.toDomain() },
                    )
                }
            }
        }

    override suspend fun createWorkout(name: String): Result<Long> = runCatching {
        validateWorkoutName(name)
        programDao.createWorkoutOrdered(name.trim()).getOrThrow()
    }

    override suspend fun renameWorkout(id: Long, name: String): Result<Unit> = runCatching {
        validateWorkoutName(name)
        programDao.getWorkout(id) ?: throw IllegalArgumentException("Тренировка не найдена")
        programDao.updateWorkoutName(id, name.trim())
    }

    override suspend fun deleteWorkout(id: Long): Result<Unit> = runCatching {
        programDao.deleteWorkoutChecked(id).getOrThrow()
    }

    override suspend fun moveWorkout(workoutId: Long, offset: Int): Result<Unit> = runCatching {
        programDao.moveWorkoutOrdered(workoutId, offset).getOrThrow()
    }

    override suspend fun setCurrentWorkout(workoutId: Long): Result<Unit> = runCatching {
        programDao.getWorkout(workoutId)
            ?: throw IllegalArgumentException("Тренировка не найдена")
        programDao.ensureAppState()
        programDao.updateCurrentWorkout(
            com.example.myapplication.data.local.entity.AppStateEntity.SINGLETON_ID,
            workoutId,
        )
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

    private fun validateWorkoutName(name: String) {
        val error = ProgramValidation.validateWorkoutName(name)
        require(error == null) { error.orEmpty() }
    }
}

internal fun WorkoutWithCount.toDomain(currentWorkoutId: Long?): WorkoutSummary =
    WorkoutSummary(
        id = workout.id,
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
    machineName = machineName.orEmpty(),
)

internal fun WorkoutEntity.toDetail(
    isCurrent: Boolean,
    hasSessions: Boolean,
    exercises: List<WorkoutExerciseItem>,
): WorkoutDetail = WorkoutDetail(
    id = id,
    name = name,
    position = position,
    isCurrent = isCurrent,
    hasSessions = hasSessions,
    exercises = exercises,
)
