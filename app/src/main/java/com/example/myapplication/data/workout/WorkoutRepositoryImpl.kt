package com.example.myapplication.data.workout

import com.example.myapplication.data.local.dao.WorkoutDao
import com.example.myapplication.data.local.entity.BodyWeightEntity
import com.example.myapplication.data.local.entity.ExerciseMaxEntity
import com.example.myapplication.data.local.entity.SessionEntity
import com.example.myapplication.data.local.entity.SessionExerciseEntity
import com.example.myapplication.data.local.entity.SessionSetEntity
import com.example.myapplication.domain.model.SetKind
import com.example.myapplication.domain.program.WorkoutOrdering
import com.example.myapplication.domain.progression.ProgressionRepository
import com.example.myapplication.domain.progression.ProgressionSet
import com.example.myapplication.domain.workout.ExerciseMaxPolicy
import com.example.myapplication.domain.workout.FinishSessionResult
import com.example.myapplication.domain.workout.OpenSessionInfo
import com.example.myapplication.domain.workout.RuleRowView
import com.example.myapplication.domain.workout.SaveSetCommand
import com.example.myapplication.domain.workout.SessionExerciseView
import com.example.myapplication.domain.workout.SessionSetView
import com.example.myapplication.domain.workout.SetCompletionPolicy
import com.example.myapplication.domain.workout.WeightStep
import com.example.myapplication.domain.workout.WorkoutRepository
import com.example.myapplication.domain.workout.WorkoutSession
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class WorkoutRepositoryImpl(
    private val workoutDao: WorkoutDao,
    private val progressionRepository: ProgressionRepository,
) : WorkoutRepository {

    override fun observeOpenSession(): Flow<OpenSessionInfo?> =
        workoutDao.observeOpenSession().map { session ->
            session?.let {
                OpenSessionInfo(
                    id = it.id,
                    workoutId = it.workoutId,
                    workoutName = it.workoutName,
                    localDate = it.localDate,
                )
            }
        }

    override suspend fun startWorkout(workoutId: Long): Result<Long> = runCatching {
        val workout = workoutDao.getWorkout(workoutId)
            ?: throw IllegalArgumentException("Тренировка не найдена")
        val openSession = workoutDao.getOpenSession()
        if (openSession != null && openSession.workoutId == workoutId) {
            workoutDao.appendWorkoutExercisesToEmptySession(openSession.id, workoutId)
            return Result.success(openSession.id)
        }
        val exercises = buildSessionExercises(workoutId)
        if (exercises.isEmpty()) {
            throw IllegalArgumentException("В тренировке нет упражнений")
        }
        if (openSession != null) {
            val now = System.currentTimeMillis()
            if (workoutDao.getSessionExercises(openSession.id).isEmpty()) {
                workoutDao.deleteSession(openSession.id)
            } else {
                workoutDao.finishSession(openSession.id, now)
            }
        }
        val now = System.currentTimeMillis()
        workoutDao.createSession(
            workout = workout,
            startedAt = now,
            localDate = localDate(now),
            exercises = exercises,
        )
    }

    override suspend fun continueSession(sessionId: Long): Result<Long> = runCatching {
        val session = workoutDao.getSession(sessionId)
            ?: throw IllegalArgumentException("Сессия не найдена")
        if (session.finishedAt != null) {
            throw IllegalStateException("Тренировка уже завершена")
        }
        workoutDao.appendWorkoutExercisesToEmptySession(sessionId, session.workoutId)
        sessionId
    }

    private suspend fun buildSessionExercises(workoutId: Long): List<SessionExerciseEntity> =
        workoutDao.getWorkoutExercises(workoutId).mapNotNull { link ->
            val exercise = workoutDao.getExercise(link.exerciseId) ?: return@mapNotNull null
            SessionExerciseEntity(
                sessionId = 0,
                exerciseId = link.exerciseId,
                position = link.position,
                exerciseName = exercise.name,
            )
        }

    override suspend fun loadSession(sessionId: Long): WorkoutSession? {
        val session = workoutDao.getSession(sessionId) ?: return null
        val exerciseEntities = workoutDao.getSessionExercises(sessionId)
        val setsByExercise = workoutDao.getSessionSets(sessionId)
            .groupBy { it.sessionExerciseId }
        val exercises = exerciseEntities.map { sessionExercise ->
            buildExerciseView(sessionExercise, setsByExercise[sessionExercise.id].orEmpty(), sessionId)
        }
        return WorkoutSession(
            id = session.id,
            workoutName = session.workoutName,
            startedAt = session.startedAt,
            finishedAt = session.finishedAt,
            localDate = session.localDate,
            exercises = exercises,
        )
    }

    private suspend fun buildExerciseView(
        sessionExercise: SessionExerciseEntity,
        sets: List<SessionSetEntity>,
        sessionId: Long,
    ): SessionExerciseView {
        val exerciseId = sessionExercise.exerciseId
        val exercise = exerciseId?.let { workoutDao.getExercise(it) }
        val machine = exercise?.let { workoutDao.getMachine(it.machineId) }
        val grid = machine?.let { workoutDao.getWeightOptions(it.id) }.orEmpty()
            .map { WeightStep(it.id, it.valueKg, it.position) }
        val baseWeight = machine?.baseWeightKg ?: 0.0
        val ruleId = exercise?.progressionRuleId
        val hiddenRuleRowIds = sets
            .filter { it.isHiddenRuleRowMarker() }
            .mapNotNull { it.progressionRuleRowId }
            .toSet()
        val visibleSets = sets.filterNot { it.isHiddenRuleRowMarker() }
        val ruleRows = ruleId?.let { workoutDao.getRuleRows(it) }.orEmpty()
            .filter { it.id !in hiddenRuleRowIds }
        val ruleName = ruleId?.let { workoutDao.getRuleName(it) }
        val latestMax = exerciseId?.let { workoutDao.getLatestMax(it) }
        val maxWeight = latestMax?.weightKg
        val pastWeights = exerciseId
            ?.let { workoutDao.getPastWeights(it, sessionId) }
            .orEmpty()
        val computedStatus = if (
            exerciseId != null &&
            sessionExercise.status == null &&
            !sessionExercise.skipped &&
            visibleSets.any { it.reps > 0 }
        ) {
            progressionRepository.statusFor(
                exerciseId = exerciseId,
                currentSets = visibleSets.map { it.toProgressionSet() },
                excludeSessionId = sessionId,
            )
        } else {
            null
        }
        return SessionExerciseView(
            id = sessionExercise.id,
            exerciseId = exerciseId ?: 0L,
            name = sessionExercise.exerciseName,
            position = sessionExercise.position,
            description = sessionExercise.description.orEmpty(),
            status = sessionExercise.status,
            computedStatus = computedStatus,
            skipped = sessionExercise.skipped,
            restSeconds = exercise?.restSeconds ?: 60,
            machineId = machine?.id ?: 0L,
            baseWeightKg = baseWeight,
            hasWeightGrid = grid.isNotEmpty(),
            maxWeightKg = maxWeight,
            ruleName = ruleName,
            ruleRows = ExerciseMaxPolicy.recalculatePlannedWeights(
                rows = ruleRows.map { row ->
                    RuleRowView(
                        id = row.id,
                        setNumber = row.setNumber,
                        percent = row.percent,
                        reps = row.reps,
                        kind = row.kind,
                        plannedWeightKg = null,
                    )
                },
                maxWeightKg = maxWeight,
                grid = grid,
            ),
            sets = visibleSets.map { it.toView() },
            pastWeights = pastWeights,
        )
    }

    override suspend fun saveSet(command: SaveSetCommand): Result<Unit> = runCatching {
        val session = workoutDao.getSession(command.sessionId)
            ?: throw IllegalArgumentException("Сессия не найдена")
        if (session.finishedAt != null) {
            throw IllegalStateException("Завершённую тренировку нельзя изменить")
        }
        val entity = SessionSetEntity(
            id = command.existingSetId ?: 0,
            sessionExerciseId = command.sessionExerciseId,
            progressionRuleRowId = command.progressionRuleRowId,
            setNumber = command.setNumber,
            kind = command.kind,
            targetReps = command.targetReps,
            plannedPercent = command.plannedPercent,
            plannedWeightKg = command.plannedWeightKg,
            weightKg = command.weightKg,
            reps = command.reps,
        )
        if (command.existingSetId != null) {
            workoutDao.updateSet(entity)
        } else {
            workoutDao.insertSet(entity)
        }
    }

    override suspend fun addSet(sessionId: Long, sessionExerciseId: Long): Result<Unit> = runCatching {
        val session = workoutDao.getSession(sessionId)
            ?: throw IllegalArgumentException("Сессия не найдена")
        if (session.finishedAt != null) {
            throw IllegalStateException("Завершённую тренировку нельзя изменить")
        }
        val nextNumber = workoutDao.maxSetNumber(sessionExerciseId) + 1
        workoutDao.insertSet(
            SessionSetEntity(
                sessionExerciseId = sessionExerciseId,
                setNumber = nextNumber,
                kind = SetKind.REQUIRED,
                weightKg = 0.0,
                reps = 0,
            ),
        )
    }

    override suspend fun deleteSet(
        sessionId: Long,
        sessionExerciseId: Long,
        setId: Long?,
        ruleRowId: Long?,
    ): Result<Unit> = runCatching {
        ensureSessionEditable(sessionId)
        val sessionExercise = workoutDao.getSessionExercise(sessionExerciseId)
            ?: throw IllegalArgumentException("Упражнение не найдено")
        if (sessionExercise.sessionId != sessionId) {
            throw IllegalArgumentException("Упражнение не найдено")
        }
        val sets = workoutDao.getSetsForExercise(sessionExerciseId)
        if (ruleRowId == null) {
            val targetId = setId ?: throw IllegalArgumentException("Подход не найден")
            val target = sets.firstOrNull { it.id == targetId }
                ?: throw IllegalArgumentException("Подход не найден")
            workoutDao.deleteSet(target.id)
        } else {
            val ruleRow = workoutDao.getRuleRow(ruleRowId)
            val existing = sets.firstOrNull { it.progressionRuleRowId == ruleRowId }
                ?: ruleRow?.let { row -> sets.firstOrNull { it.setNumber == row.setNumber } }
            if (existing != null) {
                workoutDao.updateSet(existing.copy(weightKg = -1.0, reps = 0))
            } else {
                val row = ruleRow ?: throw IllegalArgumentException("Подход не найден")
                workoutDao.insertSet(
                    SessionSetEntity(
                        sessionExerciseId = sessionExerciseId,
                        progressionRuleRowId = row.id,
                        setNumber = row.setNumber,
                        kind = row.kind,
                        targetReps = row.reps,
                        plannedPercent = row.percent,
                        plannedWeightKg = null,
                        weightKg = -1.0,
                        reps = 0,
                    ),
                )
            }
        }
    }

    override suspend fun updateExerciseDescription(
        sessionId: Long,
        sessionExerciseId: Long,
        description: String,
    ): Result<Unit> = runCatching {
        ensureSessionEditable(sessionId)
        val sessionExercise = workoutDao.getSessionExercise(sessionExerciseId)
            ?: throw IllegalArgumentException("Упражнение не найдено")
        if (sessionExercise.sessionId != sessionId) {
            throw IllegalArgumentException("Упражнение не найдено")
        }
        workoutDao.updateSessionExercise(
            sessionExercise.copy(description = description.trim().ifBlank { null }),
        )
    }

    override suspend fun saveExerciseMax(
        sessionId: Long,
        sessionExerciseId: Long,
        maxWeightKg: Double,
    ): Result<Unit> = runCatching {
        ensureSessionEditable(sessionId)
        val sessionExercise = workoutDao.getSessionExercise(sessionExerciseId)
            ?: throw IllegalArgumentException("Упражнение не найдено")
        if (sessionExercise.sessionId != sessionId) {
            throw IllegalArgumentException("Упражнение не найдено")
        }
        ExerciseMaxPolicy.validateWeight(maxWeightKg)?.let {
            throw IllegalArgumentException(it)
        }
        val exerciseId = sessionExercise.exerciseId
            ?: throw IllegalStateException("Упражнение удалено из справочника")
        workoutDao.insertMax(
            ExerciseMaxEntity(
                exerciseId = exerciseId,
                weightKg = maxWeightKg,
                setOn = System.currentTimeMillis(),
            ),
        )
    }

    override suspend fun addExerciseToSession(
        sessionId: Long,
        exerciseId: Long,
    ): Result<Long> = runCatching {
        ensureSessionEditable(sessionId)
        val exercise = workoutDao.getExercise(exerciseId)
            ?: throw IllegalArgumentException("Упражнение не найдено")
        val nextPosition = (workoutDao.getSessionExercises(sessionId)
            .maxOfOrNull { it.position } ?: 0) + 1
        workoutDao.insertSessionExercise(
            SessionExerciseEntity(
                sessionId = sessionId,
                exerciseId = exercise.id,
                position = nextPosition,
                exerciseName = exercise.name,
            ),
        )
    }

    override suspend fun completeExercise(
        sessionId: Long,
        sessionExerciseId: Long,
        description: String,
    ): Result<Unit> = runCatching {
        ensureSessionEditable(sessionId)
        val sessionExercise = workoutDao.getSessionExercise(sessionExerciseId)
            ?: throw IllegalArgumentException("Упражнение не найдено")
        if (sessionExercise.sessionId != sessionId) {
            throw IllegalArgumentException("Упражнение не найдено")
        }
        val markers = workoutDao.getSetsForExercise(sessionExerciseId)
            .filter { it.isHiddenRuleRowMarker() }
        val hiddenRuleRowIds = markers.mapNotNull { it.progressionRuleRowId }.toSet()
        val sets = workoutDao.getSetsForExercise(sessionExerciseId)
            .filterNot { it.isHiddenRuleRowMarker() }
        val exerciseId = sessionExercise.exerciseId
            ?: throw IllegalStateException("Упражнение удалено из справочника")
        val ruleId = workoutDao.getExercise(exerciseId)?.progressionRuleId
        val ruleRows = ruleId?.let { workoutDao.getRuleRows(it) }.orEmpty()
            .filter { it.id !in hiddenRuleRowIds }
        val completionAllowed = SetCompletionPolicy.canComplete(
            ruleRows = ruleRows.map { row ->
                RuleRowView(
                    id = row.id,
                    setNumber = row.setNumber,
                    percent = row.percent,
                    reps = row.reps,
                    kind = row.kind,
                    plannedWeightKg = null,
                )
            },
            sets = sets.map { it.toView() },
        )
        if (!completionAllowed) {
            throw IllegalStateException("Сначала сохраните все подходы")
        }
        val status = progressionRepository.statusFor(
            exerciseId = exerciseId,
            currentSets = sets.map { it.toProgressionSet() },
            excludeSessionId = sessionId,
        )
        workoutDao.updateSessionExercise(
            sessionExercise.copy(
                description = description.trim().ifBlank { null },
                status = status,
            ),
        )
    }

    override suspend fun skipExercise(sessionExerciseId: Long): Result<Unit> = runCatching {
        val sessionExercise = workoutDao.getSessionExercise(sessionExerciseId)
            ?: throw IllegalArgumentException("Упражнение не найдено")
        ensureSessionEditable(sessionExercise.sessionId)
        workoutDao.updateSessionExercise(
            sessionExercise.copy(skipped = true, status = null),
        )
    }

    override suspend fun finishSession(sessionId: Long): Result<FinishSessionResult> = runCatching {
        val session = workoutDao.getSession(sessionId)
            ?: throw IllegalArgumentException("Сессия не найдена")
        if (session.finishedAt != null) {
            throw IllegalStateException("Тренировка уже завершена")
        }
        val now = System.currentTimeMillis()
        workoutDao.finishSession(sessionId, now)
        val workout = session.workoutId?.let { workoutDao.getWorkout(it) }
        val nextWorkoutId = if (workout != null) {
            val next = WorkoutOrdering.next(
                workoutDao.getCurrentWorkoutId(),
                workoutDao.getWorkoutIds(),
            )
            workoutDao.updateCurrentWorkout(next)
            next
        } else {
            null
        }
        FinishSessionResult(nextWorkoutId)
    }

    override suspend fun deleteSession(sessionId: Long): Result<Unit> = runCatching {
        val session = workoutDao.getSession(sessionId)
            ?: throw IllegalArgumentException("Сессия не найдена")
        if (session.finishedAt != null) {
            throw IllegalStateException("Завершённую тренировку нельзя удалить")
        }
        workoutDao.deleteSession(sessionId)
    }

    override suspend fun deleteCompletedSession(sessionId: Long): Result<Unit> = runCatching {
        val session = workoutDao.getSession(sessionId)
            ?: throw IllegalArgumentException("Сессия не найдена")
        if (session.finishedAt == null) {
            throw IllegalStateException("Незавершённую тренировку нельзя удалить")
        }
        if (workoutDao.deleteFinishedSession(sessionId) == 0) {
            throw IllegalStateException("Завершённая тренировка не найдена")
        }
    }

    override suspend fun clearCompletedSessions(): Result<Unit> = runCatching {
        workoutDao.clearFinishedSessions()
    }

    override suspend fun saveBodyWeight(
        sessionId: Long,
        weightKg: Double,
        localDate: String,
    ): Result<Unit> = runCatching {
        if (weightKg <= 0.0) throw IllegalArgumentException("Введите вес тела")
        workoutDao.insertBodyWeight(
            BodyWeightEntity(
                sessionId = sessionId,
                weightKg = weightKg,
                localDate = localDate,
            ),
        )
    }

    private suspend fun ensureSessionEditable(sessionId: Long) {
        val session = workoutDao.getSession(sessionId)
            ?: throw IllegalArgumentException("Сессия не найдена")
        if (session.finishedAt != null) {
            throw IllegalStateException("Завершённую тренировку нельзя изменить")
        }
    }


    private fun localDate(timestamp: Long): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(timestamp))
}

private fun SessionSetEntity.isHiddenRuleRowMarker(): Boolean =
    progressionRuleRowId != null && reps <= 0 && weightKg < 0.0

private fun SessionSetEntity.toProgressionSet(): ProgressionSet = ProgressionSet(
    setNumber = setNumber,
    kind = kind,
    targetReps = targetReps,
    plannedWeightKg = plannedWeightKg,
    weightKg = weightKg,
    reps = reps,
)

private fun SessionSetEntity.toView(): SessionSetView = SessionSetView(
    id = id,
    progressionRuleRowId = progressionRuleRowId,
    setNumber = setNumber,
    kind = kind,
    targetReps = targetReps,
    plannedPercent = plannedPercent,
    plannedWeightKg = plannedWeightKg,
    weightKg = weightKg,
    reps = reps,
)
