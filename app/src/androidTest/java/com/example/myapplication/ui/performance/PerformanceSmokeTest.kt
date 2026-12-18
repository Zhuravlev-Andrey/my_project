package com.example.myapplication.ui.performance

import android.content.Context
import android.os.SystemClock
import android.util.Log
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.myapplication.domain.catalog.ProgressionRuleDraft
import com.example.myapplication.domain.catalog.ProgressionRuleRowDraft
import com.example.myapplication.domain.model.SetKind
import com.example.myapplication.domain.workout.SaveSetCommand
import com.example.myapplication.support.TestAppContainer
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class PerformanceSmokeTest {
    private lateinit var testContainer: TestAppContainer

    @Before
    fun setUp() {
        testContainer = TestAppContainer(ApplicationProvider.getApplicationContext<Context>())
    }

    @After
    fun tearDown() {
        testContainer.close()
    }

    @Test
    fun roomQueriesStayFastOnRealisticData() = runBlocking {
        val container = testContainer.container
        val setupStarted = SystemClock.elapsedRealtime()
        val machineId = container.machineRepository.addMachine("Тренажёр", 0.0, null).getOrThrow()
        val gridValues = listOf(20.0, 25.0, 30.0, 35.0, 40.0, 45.0, 50.0, 55.0, 60.0, 65.0)
        gridValues.forEach { container.machineRepository.addWeightOption(machineId, it).getOrThrow() }
        val ruleId = container.progressionRuleRepository.createRule(
            ProgressionRuleDraft(
                name = "Базовое",
                successesRequired = 2,
                rows = listOf(
                    ProgressionRuleRowDraft(1, 70.0, 8, SetKind.REQUIRED),
                    ProgressionRuleRowDraft(2, 80.0, 8, SetKind.REQUIRED),
                    ProgressionRuleRowDraft(3, 100.0, 8, SetKind.CALCULATED),
                ),
            ),
        ).getOrThrow()
        val exerciseIds = (1..6).map { index ->
            container.exerciseRepository.addExercise(
                machineId = machineId,
                name = "Упражнение $index",
                technique = null,
                restSeconds = 60,
                progressionRuleId = ruleId,
            ).getOrThrow()
        }
        val workoutId = container.programRepository.createWorkout("A").getOrThrow()
        exerciseIds.forEach { container.programRepository.addExercise(workoutId, it).getOrThrow() }

        suspend fun saveSets(sessionId: Long, sessionIndex: Int) {
            val session = container.workoutRepository.loadSession(sessionId)!!
            session.exercises.forEach { exercise ->
                exercise.ruleRows.forEach { row ->
                    container.workoutRepository.saveSet(
                        SaveSetCommand(
                            sessionId = sessionId,
                            sessionExerciseId = exercise.id,
                            setNumber = row.setNumber,
                            progressionRuleRowId = row.id,
                            kind = row.kind,
                            targetReps = row.reps,
                            plannedPercent = row.percent,
                            plannedWeightKg = row.plannedWeightKg,
                            weightKg = gridValues[sessionIndex % gridValues.size],
                            reps = 8,
                            existingSetId = null,
                            baseWeightKg = exercise.baseWeightKg,
                        ),
                    ).getOrThrow()
                }
            }
        }

        val sessionsCount = 30
        repeat(sessionsCount) { index ->
            val sessionId = container.workoutRepository.startWorkout(workoutId).getOrThrow()
            val session = container.workoutRepository.loadSession(sessionId)!!
            val firstExercise = session.exercises.first()
            container.workoutRepository.saveExerciseMax(
                sessionId,
                firstExercise.id,
                gridValues[index % gridValues.size],
            ).getOrThrow()
            saveSets(sessionId, index)
            container.workoutRepository.finishSession(sessionId).getOrThrow()
        }

        val openSessionId = container.workoutRepository.startWorkout(workoutId).getOrThrow()
        saveSets(openSessionId, 0)
        val setupMillis = SystemClock.elapsedRealtime() - setupStarted

        val loadSessionStart = SystemClock.elapsedRealtime()
        val openSession = container.workoutRepository.loadSession(openSessionId)
        val loadSessionMillis = SystemClock.elapsedRealtime() - loadSessionStart
        assertNotNull(openSession)
        assertTrue(openSession!!.exercises.size == 6)

        val completedStart = SystemClock.elapsedRealtime()
        val completed = container.historyRepository.observeCompletedSessions().first()
        val completedMillis = SystemClock.elapsedRealtime() - completedStart
        assertTrue(completed.size == sessionsCount)

        val detailsStart = SystemClock.elapsedRealtime()
        val details = container.historyRepository.loadSessionDetails(completed.first().sessionId)
        val detailsMillis = SystemClock.elapsedRealtime() - detailsStart
        assertNotNull(details)

        val historyStart = SystemClock.elapsedRealtime()
        val history = container.historyRepository.loadExerciseHistory(exerciseIds.first())
        val historyMillis = SystemClock.elapsedRealtime() - historyStart
        assertTrue(history.size == sessionsCount)

        val progressStart = SystemClock.elapsedRealtime()
        val progress = container.progressionRepository.loadProgress(exerciseIds.first())
        val progressMillis = SystemClock.elapsedRealtime() - progressStart
        assertNotNull(progress)
        assertTrue(progress!!.maxHistory.size == sessionsCount)

        val message = "setup=${setupMillis}ms loadSession=${loadSessionMillis}ms " +
            "completedSessions=${completedMillis}ms sessionDetails=${detailsMillis}ms " +
            "exerciseHistory=${historyMillis}ms loadProgress=${progressMillis}ms"
        Log.i(TAG, message)
        val maxBudgetMillis = 2_000L
        assertTrue("loadSession превысил $maxBudgetMillis мс: $message", loadSessionMillis < maxBudgetMillis)
        assertTrue("completedSessions превысил $maxBudgetMillis мс: $message", completedMillis < maxBudgetMillis)
        assertTrue("sessionDetails превысил $maxBudgetMillis мс: $message", detailsMillis < maxBudgetMillis)
        assertTrue("exerciseHistory превысил $maxBudgetMillis мс: $message", historyMillis < maxBudgetMillis)
        assertTrue("loadProgress превысил $maxBudgetMillis мс: $message", progressMillis < maxBudgetMillis)
    }

    private companion object {
        const val TAG = "PerformanceSmokeTest"
    }
}
