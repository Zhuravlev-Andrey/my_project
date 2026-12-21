package com.example.myapplication

import com.example.myapplication.data.local.dao.ExerciseRef
import com.example.myapplication.data.local.dao.ProgressionDao
import com.example.myapplication.data.local.entity.BodyWeightEntity
import com.example.myapplication.data.local.entity.ExerciseEntity
import com.example.myapplication.data.local.entity.ExerciseMaxEntity
import com.example.myapplication.data.local.entity.MachineEntity
import com.example.myapplication.data.local.entity.ProgressionRuleEntity
import com.example.myapplication.data.local.entity.ProgressionRuleRowEntity
import com.example.myapplication.data.local.entity.WeightOptionEntity
import com.example.myapplication.data.progression.ProgressionRepositoryImpl
import com.example.myapplication.domain.history.CompletedSessionSummary
import com.example.myapplication.domain.history.ExerciseHistoryEntry
import com.example.myapplication.domain.history.HistoryRepository
import com.example.myapplication.domain.history.HistorySession
import com.example.myapplication.domain.history.HistorySet
import com.example.myapplication.domain.model.ExerciseStatus
import com.example.myapplication.domain.model.SetKind
import com.example.myapplication.domain.progression.RecommendationRejectionStore
import com.example.myapplication.domain.progression.WeightRecommendation
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ProgressionRepositoryImplTest {
    private val now = 1_000_000_000_000L
    private val day = 24L * 60L * 60L * 1000L
    private val dao = FakeProgressionDao()
    private val store = FakeRejectionStore()
    private val history = FakeHistory()
    private val repository = ProgressionRepositoryImpl(dao, history, store) { now }

    private fun seed() {
        dao.exercises[1] = ExerciseEntity(
            id = 1,
            machineId = 1,
            name = "Жим лёжа",
            restSeconds = 60,
            progressionRuleId = 3,
        )
        dao.machines[1] = MachineEntity(id = 1, name = "Жим", baseWeightKg = 0.0)
        dao.options[1] = listOf(
            WeightOptionEntity(id = 1, machineId = 1, valueKg = 100.0, position = 1),
            WeightOptionEntity(id = 2, machineId = 1, valueKg = 102.5, position = 2),
            WeightOptionEntity(id = 3, machineId = 1, valueKg = 105.0, position = 3),
        )
        dao.rules[3] = ProgressionRuleEntity(id = 3, name = "Базовое", successesRequired = 2)
        dao.rows[3] = listOf(
            ProgressionRuleRowEntity(
                id = 30, ruleId = 3, setNumber = 1, percent = 100.0,
                reps = 8, kind = SetKind.CALCULATED,
            ),
        )
        dao.maxes += ExerciseMaxEntity(
            id = 1, exerciseId = 1, weightKg = 100.0, gridPosition = 1, setOn = 0,
        )
    }

    private fun successEntry(
        startedAt: Long,
        weightKg: Double = 100.0,
    ) = ExerciseHistoryEntry(
        sessionId = startedAt,
        localDate = "2026-12-01",
        startedAt = startedAt,
        status = ExerciseStatus.ABOVE,
        sets = listOf(
            HistorySet(
                setNumber = 1,
                kind = SetKind.CALCULATED,
                targetReps = 8,
                plannedPercent = 100.0,
                plannedWeightKg = weightKg,
                weightKg = weightKg,
                reps = 10,
            ),
        ),
    )

    private fun failureEntry(startedAt: Long) = ExerciseHistoryEntry(
        sessionId = startedAt,
        localDate = "2026-12-01",
        startedAt = startedAt,
        status = ExerciseStatus.BELOW,
        sets = listOf(
            HistorySet(
                setNumber = 1,
                kind = SetKind.REQUIRED,
                targetReps = 10,
                plannedPercent = 100.0,
                plannedWeightKg = 100.0,
                weightKg = 100.0,
                reps = 9,
            ),
        ),
    )

    @Test
    fun recommendsRaiseAfterRequiredSuccesses() = runTest {
        seed()
        history.entries = listOf(successEntry(now - day), successEntry(now - 2 * day))

        val recommendation = repository.recommendationFor(1)

        assertTrue(recommendation is WeightRecommendation.Raise)
        assertEquals(102.5, (recommendation as WeightRecommendation.Raise).recommendedMaxKg, 0.001)
    }

    @Test
    fun applyInsertsNextMax() = runTest {
        seed()
        history.entries = listOf(successEntry(now - day), successEntry(now - 2 * day))

        val sessionStartedAt = now - day
        repository.applyRecommendation(1, sessionStartedAt).getOrThrow()

        assertEquals(102.5, dao.maxes.last().weightKg, 0.001)
        assertEquals(2, dao.maxes.last().gridPosition)
        assertEquals(sessionStartedAt, dao.maxes.last().setOn)
    }

    @Test
    fun rejectStoresTimestamp() = runTest {
        seed()

        val sessionStartedAt = now - day
        repository.rejectRecommendation(1, sessionStartedAt).getOrThrow()

        assertEquals(sessionStartedAt, store.rejected[1])
    }

    @Test
    fun appliedRaiseSessionCountsAsFirstSuccessOfNewSeries() = runTest {
        seed()
        val applySessionStart = now - 4 * day
        history.entries = listOf(
            successEntry(now - 5 * day),
            successEntry(now - 6 * day),
        )

        repository.applyRecommendation(1, applySessionStart).getOrThrow()
        assertEquals(applySessionStart, dao.maxes.last().setOn)

        history.entries = listOf(
            successEntry(applySessionStart, weightKg = 102.5),
            successEntry(now - 5 * day),
            successEntry(now - 6 * day),
        )
        assertNull(repository.recommendationFor(1))

        history.entries = listOf(
            successEntry(now - 3 * day, weightKg = 102.5),
            successEntry(applySessionStart, weightKg = 102.5),
            successEntry(now - 5 * day),
            successEntry(now - 6 * day),
        )
        val recommendation = repository.recommendationFor(1)
        assertTrue(recommendation is WeightRecommendation.Raise)
        assertEquals(
            105.0,
            (recommendation as WeightRecommendation.Raise).recommendedMaxKg,
            0.001,
        )
    }

    @Test
    fun appliedLowerSessionCountsAsFirstSuccessOfNewSeries() = runTest {
        seed()
        dao.maxes.clear()
        dao.maxes += ExerciseMaxEntity(
            id = 2,
            exerciseId = 1,
            weightKg = 102.5,
            gridPosition = 2,
            setOn = 0,
        )
        val applySessionStart = now - 2 * day
        history.entries = listOf(failureEntry(now - 3 * day))
        assertTrue(repository.recommendationFor(1) is WeightRecommendation.Lower)

        repository.applyRecommendation(1, applySessionStart).getOrThrow()
        assertEquals(100.0, dao.maxes.last().weightKg, 0.001)
        assertEquals(applySessionStart, dao.maxes.last().setOn)

        history.entries = listOf(
            successEntry(applySessionStart, weightKg = 100.0),
            successEntry(now - 5 * day, weightKg = 100.0),
            failureEntry(now - 3 * day),
        )
        assertNull(repository.recommendationFor(1))

        history.entries = listOf(
            successEntry(now - day, weightKg = 100.0),
            successEntry(applySessionStart, weightKg = 100.0),
            failureEntry(now - 3 * day),
        )
        val recommendation = repository.recommendationFor(1)
        assertTrue(recommendation is WeightRecommendation.Raise)
        assertEquals(
            102.5,
            (recommendation as WeightRecommendation.Raise).recommendedMaxKg,
            0.001,
        )
    }

    @Test
    fun sessionAfterRejectionCountsAsFirstSuccessOfNewSeries() = runTest {
        seed()
        val rejectSessionStart = now - 2 * day
        repository.rejectRecommendation(1, rejectSessionStart).getOrThrow()
        assertEquals(rejectSessionStart, store.rejected[1])

        history.entries = listOf(
            successEntry(rejectSessionStart),
            successEntry(now - 4 * day),
            successEntry(now - 5 * day),
        )
        assertNull(repository.recommendationFor(1))

        history.entries = listOf(
            successEntry(now - day),
            successEntry(rejectSessionStart),
            successEntry(now - 4 * day),
            successEntry(now - 5 * day),
        )
        val recommendation = repository.recommendationFor(1)
        assertTrue(recommendation is WeightRecommendation.Raise)
        assertEquals(
            102.5,
            (recommendation as WeightRecommendation.Raise).recommendedMaxKg,
            0.001,
        )
    }

    @Test
    fun deleteAllBodyWeightsKeepsMaxWeights() = runTest {
        seed()
        dao.bodyWeights += BodyWeightEntity(
            id = 1,
            sessionId = null,
            weightKg = 80.0,
            localDate = "2026-12-20",
        )

        repository.deleteAllBodyWeights().getOrThrow()

        assertTrue(dao.bodyWeights.isEmpty())
        assertEquals(1, dao.maxes.size)
    }

    @Test
    fun deleteAllExerciseMaxAlsoClearsRejectionMarks() = runTest {
        seed()
        dao.bodyWeights += BodyWeightEntity(
            id = 1,
            sessionId = null,
            weightKg = 80.0,
            localDate = "2026-12-20",
        )
        store.rejected[1] = now

        repository.deleteAllExerciseMax().getOrThrow()

        assertTrue(dao.maxes.isEmpty())
        assertTrue(store.rejected.isEmpty())
        assertEquals(1, dao.bodyWeights.size)
    }

    @Test
    fun statusForBelowWhenRequiredUnderMinimum() = runTest {
        seed()
        val sets = listOf(
            com.example.myapplication.domain.progression.ProgressionSet(
                setNumber = 1,
                kind = SetKind.REQUIRED,
                targetReps = 8,
                plannedWeightKg = 100.0,
                weightKg = 100.0,
                reps = 7,
            ),
        )

        val status = repository.statusFor(1, sets, excludeSessionId = 99)

        assertEquals(ExerciseStatus.BELOW, status)
    }

    private class FakeProgressionDao : ProgressionDao {
        val exercises = mutableMapOf<Long, ExerciseEntity>()
        val machines = mutableMapOf<Long, MachineEntity>()
        val options = mutableMapOf<Long, List<WeightOptionEntity>>()
        val rules = mutableMapOf<Long, ProgressionRuleEntity>()
        val rows = mutableMapOf<Long, List<ProgressionRuleRowEntity>>()
        val maxes = mutableListOf<ExerciseMaxEntity>()
        val bodyWeights = mutableListOf<BodyWeightEntity>()

        override fun observeExercisesWithMax(): Flow<List<ExerciseRef>> = flowOf(emptyList())
        override suspend fun getMaxHistory(exerciseId: Long): List<ExerciseMaxEntity> =
            maxes.filter { it.exerciseId == exerciseId }.sortedBy { it.setOn }

        override suspend fun getLatestMax(exerciseId: Long): ExerciseMaxEntity? =
            getMaxHistory(exerciseId).lastOrNull()

        override fun observeBodyWeights(): Flow<List<BodyWeightEntity>> =
            flowOf(bodyWeights.sortedWith(compareBy({ it.localDate }, { it.id })))
        override suspend fun getExercise(id: Long): ExerciseEntity? = exercises[id]
        override suspend fun getMachine(id: Long): MachineEntity? = machines[id]
        override suspend fun getWeightOptions(machineId: Long): List<WeightOptionEntity> =
            options[machineId].orEmpty()

        override suspend fun getRule(id: Long): ProgressionRuleEntity? = rules[id]
        override suspend fun getRuleRows(ruleId: Long): List<ProgressionRuleRowEntity> =
            rows[ruleId].orEmpty()

        override suspend fun insertMax(max: ExerciseMaxEntity): Long {
            maxes += max
            return max.id
        }

        override suspend fun deleteAllBodyWeights() {
            bodyWeights.clear()
        }

        override suspend fun deleteAllExerciseMax() {
            maxes.clear()
        }
    }

    private class FakeRejectionStore : RecommendationRejectionStore {
        val rejected = mutableMapOf<Long, Long>()
        override fun lastRejectedAt(exerciseId: Long): Long? = rejected[exerciseId]
        override fun markRejected(exerciseId: Long, atMillis: Long) {
            rejected[exerciseId] = atMillis
        }

        override fun clearAll() {
            rejected.clear()
        }
    }

    private class FakeHistory : HistoryRepository {
        var entries: List<ExerciseHistoryEntry> = emptyList()
        override fun observeCompletedSessions(): Flow<List<CompletedSessionSummary>> =
            flowOf(emptyList())

        override suspend fun loadSessionDetails(sessionId: Long): HistorySession? = null
        override suspend fun loadExerciseHistory(
            exerciseId: Long,
            excludeSessionId: Long?,
        ): List<ExerciseHistoryEntry> = entries
    }
}
