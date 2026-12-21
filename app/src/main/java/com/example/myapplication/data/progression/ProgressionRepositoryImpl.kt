package com.example.myapplication.data.progression

import com.example.myapplication.data.local.dao.ProgressionDao
import com.example.myapplication.data.local.entity.ExerciseMaxEntity
import com.example.myapplication.domain.history.ExerciseHistoryEntry
import com.example.myapplication.domain.history.HistoryRepository
import com.example.myapplication.domain.history.HistorySet
import com.example.myapplication.domain.model.ExerciseStatus
import com.example.myapplication.domain.progression.BodyWeightEntry
import com.example.myapplication.domain.progression.BodyWeightOverview
import com.example.myapplication.domain.progression.ChartPoint
import com.example.myapplication.domain.progression.ExerciseProgress
import com.example.myapplication.domain.progression.GridStep
import com.example.myapplication.domain.progression.HistoricalSession
import com.example.myapplication.domain.progression.MaxEntry
import com.example.myapplication.domain.progression.ProgressionCalculator
import com.example.myapplication.domain.progression.ProgressionExercise
import com.example.myapplication.domain.progression.ProgressionRepository
import com.example.myapplication.domain.progression.ProgressionRow
import com.example.myapplication.domain.progression.ProgressionRule
import com.example.myapplication.domain.progression.ProgressionSet
import com.example.myapplication.domain.progression.RecommendationRejectionStore
import com.example.myapplication.domain.progression.WeightRecommendation
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ProgressionRepositoryImpl(
    private val progressionDao: ProgressionDao,
    private val historyRepository: HistoryRepository,
    private val rejectionStore: RecommendationRejectionStore,
    private val clock: () -> Long = { System.currentTimeMillis() },
) : ProgressionRepository {

    override fun observeExercisesWithMax(): Flow<List<ProgressionExercise>> =
        progressionDao.observeExercisesWithMax().map { refs ->
            refs.map { ProgressionExercise(id = it.id, name = it.name) }
        }

    override fun observeBodyWeights(): Flow<BodyWeightOverview> =
        progressionDao.observeBodyWeights().map { entries ->
            val mapped = entries.map { BodyWeightEntry(weightKg = it.weightKg, localDate = it.localDate) }
            BodyWeightOverview(
                last = mapped.lastOrNull(),
                history = mapped.asReversed(),
            )
        }

    override suspend fun loadProgress(exerciseId: Long): ExerciseProgress? {
        val exercise = progressionDao.getExercise(exerciseId) ?: return null
        val history = progressionDao.getMaxHistory(exerciseId).map { it.toEntry() }
        return ExerciseProgress(
            exerciseId = exercise.id,
            exerciseName = exercise.name,
            currentMaxKg = history.lastOrNull()?.weightKg,
            maxHistory = history.asReversed(),
            chartPoints = history.map { ChartPoint(localDate = localDate(it.setOn), weightKg = it.weightKg) },
        )
    }

    override suspend fun recommendationFor(exerciseId: Long): WeightRecommendation? {
        val context = loadContext(exerciseId) ?: return null
        val history = loadHistory(exerciseId)
        return ProgressionCalculator.recommendation(
            rule = context.rule,
            max = context.max,
            grid = context.grid,
            history = history,
            seriesFloorMillis = context.seriesFloor(rejectionStore.lastRejectedAt(exerciseId)),
            nowMillis = clock(),
        )
    }

    override suspend fun statusFor(
        exerciseId: Long,
        currentSets: List<ProgressionSet>,
        excludeSessionId: Long,
    ): ExerciseStatus {
        val context = loadContext(exerciseId)
        return ProgressionCalculator.status(
            rule = context?.rule,
            currentSets = currentSets,
        )
    }

    override suspend fun applyRecommendation(
        exerciseId: Long,
        sessionStartedAt: Long,
    ): Result<Unit> = runCatching {
        val context = loadContext(exerciseId)
            ?: throw IllegalStateException("Для упражнения нет правила прогрессии или максимума")
        val history = loadHistory(exerciseId)
        val recommendation = ProgressionCalculator.recommendation(
            rule = context.rule,
            max = context.max,
            grid = context.grid,
            history = history,
            seriesFloorMillis = context.seriesFloor(rejectionStore.lastRejectedAt(exerciseId)),
            nowMillis = clock(),
        ) ?: throw IllegalStateException("Нет рекомендации для применения")
        val max = context.max ?: throw IllegalStateException("Нет текущего максимума")
        val target = ProgressionCalculator.targetOf(recommendation, max, context.grid)
            ?: throw IllegalStateException("Не найдена ступень сетки для рекомендации")
        progressionDao.insertMax(
            ExerciseMaxEntity(
                exerciseId = exerciseId,
                weightKg = target.weightKg,
                gridPosition = target.gridPosition,
                setOn = sessionStartedAt,
            ),
        )
    }

    override suspend fun rejectRecommendation(
        exerciseId: Long,
        sessionStartedAt: Long,
    ): Result<Unit> = runCatching {
        rejectionStore.markRejected(exerciseId, sessionStartedAt)
    }

    override suspend fun deleteAllBodyWeights(): Result<Unit> = runCatching {
        progressionDao.deleteAllBodyWeights()
    }

    override suspend fun deleteAllExerciseMax(): Result<Unit> = runCatching {
        progressionDao.deleteAllExerciseMax()
        rejectionStore.clearAll()
    }

    private suspend fun loadContext(exerciseId: Long): ProgressionContext? {
        val exercise = progressionDao.getExercise(exerciseId) ?: return null
        val ruleId = exercise.progressionRuleId ?: return null
        val ruleEntity = progressionDao.getRule(ruleId) ?: return null
        val rows = progressionDao.getRuleRows(ruleId)
        val rule = ProgressionRule(
            id = ruleEntity.id,
            name = ruleEntity.name,
            successesRequired = ruleEntity.successesRequired,
            rows = rows.map {
                ProgressionRow(
                    setNumber = it.setNumber,
                    percent = it.percent,
                    reps = it.reps,
                    kind = it.kind,
                )
            },
        )
        val machine = progressionDao.getMachine(exercise.machineId) ?: return null
        val grid = progressionDao.getWeightOptions(machine.id)
            .map { GridStep(position = it.position, valueKg = it.valueKg) }
        val maxHistory = progressionDao.getMaxHistory(exerciseId)
        val max = maxHistory.lastOrNull()?.toEntry()
        return ProgressionContext(
            rule = rule,
            grid = grid,
            max = max,
            isInitialMax = maxHistory.size <= 1,
        )
    }

    private suspend fun loadHistory(
        exerciseId: Long,
        excludeSessionId: Long? = null,
    ): List<HistoricalSession> =
        historyRepository.loadExerciseHistory(exerciseId, excludeSessionId).map { it.toHistorical() }

    private fun ExerciseMaxEntity.toEntry(): MaxEntry =
        MaxEntry(id = id, weightKg = weightKg, gridPosition = gridPosition, setOn = setOn)

    private fun ExerciseHistoryEntry.toHistorical(): HistoricalSession =
        HistoricalSession(
            startedAt = startedAt,
            localDate = localDate,
            sets = sets.map { it.toProgressionSet() },
        )

    private fun HistorySet.toProgressionSet(): ProgressionSet =
        ProgressionSet(
            setNumber = setNumber,
            kind = kind,
            targetReps = targetReps,
            plannedWeightKg = plannedWeightKg,
            weightKg = weightKg,
            reps = reps,
        )

    private fun localDate(timestamp: Long): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(timestamp))

    private data class ProgressionContext(
        val rule: ProgressionRule,
        val grid: List<GridStep>,
        val max: MaxEntry?,
        val isInitialMax: Boolean,
    ) {
        fun seriesFloor(rejectionAtMillis: Long?): Long =
            if (isInitialMax) {
                rejectionAtMillis ?: 0L
            } else {
                maxOf(max?.setOn ?: 0L, rejectionAtMillis ?: 0L)
            }
    }
}
