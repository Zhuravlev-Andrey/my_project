package com.example.myapplication

import com.example.myapplication.data.local.entity.ExerciseEntity
import com.example.myapplication.data.local.entity.MachineEntity
import com.example.myapplication.data.local.entity.ProgressionRuleRowEntity
import com.example.myapplication.data.local.entity.SessionEntity
import com.example.myapplication.data.local.entity.WeightOptionEntity
import com.example.myapplication.data.local.entity.WorkoutEntity
import com.example.myapplication.data.local.entity.WorkoutExerciseEntity
import com.example.myapplication.data.workout.WorkoutRepositoryImpl
import com.example.myapplication.domain.model.SetKind
import com.example.myapplication.domain.workout.SaveSetCommand
import com.example.myapplication.domain.workout.WorkoutRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class WorkoutRepositoryImplTest {
    private val dao = FakeWorkoutDao()
    private val progressionRepository = FakeProgressionRepository()
    private val repository = WorkoutRepositoryImpl(dao, progressionRepository)

    private fun seedWorkout() {
        dao.currentWorkoutId = 10
        dao.workout = WorkoutEntity(id = 10, name = "A", position = 1)
        dao.workoutIds = listOf(10, 20)
        dao.workoutExercises = listOf(
            WorkoutExerciseEntity(id = 100, workoutId = 10, exerciseId = 5, position = 1),
        )
        dao.machines[1] = MachineEntity(id = 1, name = "Жим", baseWeightKg = 7.0)
        dao.exercises[5] = ExerciseEntity(
            id = 5,
            machineId = 1,
            name = "Жим лёжа",
            restSeconds = 60,
            progressionRuleId = 3,
        )
        dao.weightOptions[1] = listOf(
            WeightOptionEntity(id = 1, machineId = 1, valueKg = 65.0, position = 1),
            WeightOptionEntity(id = 2, machineId = 1, valueKg = 70.0, position = 2),
            WeightOptionEntity(id = 3, machineId = 1, valueKg = 75.0, position = 3),
        )
        dao.ruleNames[3] = "Базовое"
        dao.ruleRows[3] = listOf(
            ProgressionRuleRowEntity(
                id = 30,
                ruleId = 3,
                setNumber = 1,
                percent = 70.0,
                reps = 8,
                kind = SetKind.CALCULATED,
            ),
        )
    }

    @Test
    fun startCreatesSessionWithSnapshot() = runTest {
        seedWorkout()

        val sessionId = repository.startWorkout(10L).getOrThrow()

        val session = repository.loadSession(sessionId)
        assertNotNull(session)
        assertEquals("A", session!!.workoutName)
        assertEquals(1, session.exercises.size)
        assertEquals("Жим лёжа", session.exercises.first().name)
        assertEquals("Жим", session.exercises.first().machineName)
        assertEquals(60, session.exercises.first().restSeconds)
    }

    @Test
    fun startReturnsExistingOpenSession() = runTest {
        seedWorkout()
        val first = repository.startWorkout(10L).getOrThrow()

        val second = repository.startWorkout(10L).getOrThrow()

        assertEquals(first, second)
    }

    @Test
    fun startingNonCurrentWorkoutMakesItCurrent() = runTest {
        seedWorkout()
        dao.workout = WorkoutEntity(id = 20, name = "B", position = 2)

        val sessionId = repository.startWorkout(20L).getOrThrow()

        assertEquals("B", repository.loadSession(sessionId)!!.workoutName)
        assertEquals(20L, dao.currentWorkoutId)
    }

    @Test
    fun startingMissingWorkoutFails() = runTest {
        seedWorkout()

        assertTrue(repository.startWorkout(99L).isFailure)
        assertTrue(dao.sessions.isEmpty())
        assertEquals(10L, dao.currentWorkoutId)
    }

    @Test
    fun startingEmptyWorkoutFailsWithoutCreatingSession() = runTest {
        seedWorkout()
        dao.workoutExercises = emptyList()

        val result = repository.startWorkout(10L)

        assertTrue(result.isFailure)
        assertEquals("В тренировке нет упражнений", result.exceptionOrNull()?.message)
        assertTrue(dao.sessions.isEmpty())
    }

    @Test
    fun continuingEmptySessionPicksUpNewWorkoutExercises() = runTest {
        seedWorkout()
        dao.workoutExercises = emptyList()
        val sessionId = dao.insertSession(
            SessionEntity(
                workoutId = 10,
                workoutName = "A",
                startedAt = 1000,
                localDate = "2026-12-20",
            ),
        )
        dao.workoutExercises = listOf(
            WorkoutExerciseEntity(id = 100, workoutId = 10, exerciseId = 5, position = 1),
        )

        val result = repository.continueSession(sessionId).getOrThrow()

        assertEquals(sessionId, result)
        assertEquals(1, repository.loadSession(sessionId)!!.exercises.size)
    }

    @Test
    fun continuingNonEmptySessionKeepsSnapshot() = runTest {
        seedWorkout()
        val sessionId = repository.startWorkout(10L).getOrThrow()
        dao.exercises[6] = ExerciseEntity(
            id = 6,
            machineId = 1,
            name = "Тяга",
            restSeconds = 90,
            progressionRuleId = null,
        )
        dao.workoutExercises = dao.workoutExercises + WorkoutExerciseEntity(
            id = 101,
            workoutId = 10,
            exerciseId = 6,
            position = 2,
        )

        repository.continueSession(sessionId).getOrThrow()

        assertEquals(1, repository.loadSession(sessionId)!!.exercises.size)
    }

    @Test
    fun startingAnotherWorkoutClosesPreviousOpenSession() = runTest {
        seedWorkout()
        val firstSessionId = repository.startWorkout(10L).getOrThrow()
        dao.workout = WorkoutEntity(id = 20, name = "B", position = 2)
        dao.workoutExercises = listOf(
            WorkoutExerciseEntity(id = 200, workoutId = 20, exerciseId = 5, position = 1),
        )

        val secondSessionId = repository.startWorkout(20L).getOrThrow()

        assertTrue(firstSessionId != secondSessionId)
        assertNotNull(dao.sessions.getValue(firstSessionId).finishedAt)
        assertEquals("B", repository.loadSession(secondSessionId)!!.workoutName)
        assertNull(dao.sessions.getValue(secondSessionId).finishedAt)
    }

    @Test
    fun startingAnotherWorkoutDeletesEmptyOpenSession() = runTest {
        seedWorkout()
        val emptySessionId = dao.insertSession(
            SessionEntity(
                workoutId = 10,
                workoutName = "A",
                startedAt = 1000,
                localDate = "2026-12-20",
            ),
        )
        dao.workout = WorkoutEntity(id = 20, name = "B", position = 2)
        dao.workoutExercises = listOf(
            WorkoutExerciseEntity(id = 200, workoutId = 20, exerciseId = 5, position = 1),
        )

        val newSessionId = repository.startWorkout(20L).getOrThrow()

        assertTrue(emptySessionId != newSessionId)
        assertNull(dao.sessions[emptySessionId])
        assertEquals("B", repository.loadSession(newSessionId)!!.workoutName)
    }

    @Test
    fun startingEmptyAnotherWorkoutKeepsOpenSession() = runTest {
        seedWorkout()
        val openSessionId = repository.startWorkout(10L).getOrThrow()
        dao.workout = WorkoutEntity(id = 20, name = "B", position = 2)
        dao.workoutExercises = emptyList()

        val result = repository.startWorkout(20L)

        assertTrue(result.isFailure)
        assertEquals("В тренировке нет упражнений", result.exceptionOrNull()?.message)
        assertNull(dao.sessions.getValue(openSessionId).finishedAt)
        assertEquals(10L, dao.currentWorkoutId)
    }

    @Test
    fun startSameWorkoutWithEmptyOpenSessionPicksUpNewExercises() = runTest {
        seedWorkout()
        dao.workoutExercises = emptyList()
        val emptySessionId = dao.insertSession(
            SessionEntity(
                workoutId = 10,
                workoutName = "A",
                startedAt = 1000,
                localDate = "2026-12-20",
            ),
        )
        dao.workoutExercises = listOf(
            WorkoutExerciseEntity(id = 100, workoutId = 10, exerciseId = 5, position = 1),
        )

        val result = repository.startWorkout(10L).getOrThrow()

        assertEquals(emptySessionId, result)
        assertEquals(1, repository.loadSession(emptySessionId)!!.exercises.size)
    }

    @Test
    fun savingSetDoesNotCreateMax() = runTest {
        seedWorkout()
        val sessionId = repository.startWorkout(10L).getOrThrow()
        val exercise = repository.loadSession(sessionId)!!.exercises.first()

        repository.saveSet(
            SaveSetCommand(
                sessionId = sessionId,
                sessionExerciseId = exercise.id,
                setNumber = 1,
                progressionRuleRowId = 30,
                kind = SetKind.CALCULATED,
                targetReps = 8,
                plannedPercent = 70.0,
                plannedWeightKg = 47.0,
                weightKg = 47.0,
                reps = 10,
                existingSetId = null,
                baseWeightKg = 7.0,
            ),
        ).getOrThrow()

        assertTrue(dao.createdMaxes.isEmpty())
    }

    @Test
    fun savingMaxRecalculatesUnsavedPlannedWeightsAndKeepsSavedSet() = runTest {
        seedWorkout()
        val sessionId = repository.startWorkout(10L).getOrThrow()
        val exercise = repository.loadSession(sessionId)!!.exercises.first()
        repository.saveSet(
            SaveSetCommand(
                sessionId = sessionId,
                sessionExerciseId = exercise.id,
                setNumber = 1,
                progressionRuleRowId = 30,
                kind = SetKind.CALCULATED,
                targetReps = 8,
                plannedPercent = 70.0,
                plannedWeightKg = 47.0,
                weightKg = 47.0,
                reps = 10,
                existingSetId = null,
                baseWeightKg = 7.0,
            ),
        ).getOrThrow()

        repository.saveExerciseMax(sessionId, exercise.id, 105.0).getOrThrow()

        val updated = repository.loadSession(sessionId)!!.exercises.first()
        assertEquals(105.0, updated.maxWeightKg!!, 0.0001)
        assertEquals(75.0, updated.ruleRows.first().plannedWeightKg!!, 0.0001)
        assertEquals(47.0, updated.sets.first().weightKg, 0.0001)
    }

    @Test
    fun maxIsStoredWithoutBaseWeightAndUpdatedAppendOnly() = runTest {
        seedWorkout()
        val sessionId = repository.startWorkout(10L).getOrThrow()
        val exercise = repository.loadSession(sessionId)!!.exercises.first()

        repository.saveExerciseMax(sessionId, exercise.id, 40.0).getOrThrow()
        repository.saveExerciseMax(sessionId, exercise.id, 42.5).getOrThrow()

        assertEquals(listOf(40.0, 42.5), dao.createdMaxes.map { it.weightKg })
        assertEquals(5L, dao.createdMaxes.last().exerciseId)
        assertEquals(42.5, repository.loadSession(sessionId)!!.exercises.first().maxWeightKg!!, 0.0001)
    }

    @Test
    fun savingMaxRejectsInvalidWeightAndFinishedSession() = runTest {
        seedWorkout()
        val sessionId = repository.startWorkout(10L).getOrThrow()
        val exercise = repository.loadSession(sessionId)!!.exercises.first()

        assertTrue(repository.saveExerciseMax(sessionId, exercise.id, 0.0).isFailure)
        repository.finishSession(sessionId).getOrThrow()
        assertTrue(repository.saveExerciseMax(sessionId, exercise.id, 40.0).isFailure)
        assertTrue(dao.createdMaxes.isEmpty())
    }

    @Test
    fun addingExerciseToSessionDoesNotChangeWorkoutTemplate() = runTest {
        seedWorkout()
        dao.exercises[6] = ExerciseEntity(
            id = 6,
            machineId = 1,
            name = "Тяга",
            restSeconds = 90,
            progressionRuleId = null,
        )
        val sessionId = repository.startWorkout(10L).getOrThrow()

        val newId = repository.addExerciseToSession(sessionId, 6).getOrThrow()

        val session = repository.loadSession(sessionId)!!
        assertEquals(2, session.exercises.size)
        assertEquals("Тяга", session.exercises.last().name)
        assertEquals(2, session.exercises.last().position)
        assertEquals(newId, session.exercises.last().id)
        assertEquals(1, dao.workoutExercises.size)
    }

    @Test
    fun addingExerciseToFinishedSessionFails() = runTest {
        seedWorkout()
        dao.exercises[6] = ExerciseEntity(
            id = 6,
            machineId = 1,
            name = "Тяга",
            restSeconds = 90,
            progressionRuleId = null,
        )
        val sessionId = repository.startWorkout(10L).getOrThrow()
        repository.finishSession(sessionId).getOrThrow()

        assertTrue(repository.addExerciseToSession(sessionId, 6).isFailure)
    }

    private suspend fun saveRuleSet(sessionId: Long, exerciseId: Long) = repository.saveSet(
        SaveSetCommand(
            sessionId = sessionId,
            sessionExerciseId = exerciseId,
            setNumber = 1,
            progressionRuleRowId = 30,
            kind = SetKind.CALCULATED,
            targetReps = 8,
            plannedPercent = 70.0,
            plannedWeightKg = 47.0,
            weightKg = 47.0,
            reps = 10,
            existingSetId = null,
            baseWeightKg = 7.0,
        ),
    )

    @Test
    fun completeExerciseRequiresSavedSetsAndSavesDescription() = runTest {
        seedWorkout()
        val sessionId = repository.startWorkout(10L).getOrThrow()
        val exercise = repository.loadSession(sessionId)!!.exercises.first()

        val failed = repository.completeExercise(sessionId, exercise.id, "Описание")
        assertTrue(failed.isFailure)
        assertEquals("Сначала сохраните все подходы", failed.exceptionOrNull()?.message)
        assertNull(repository.loadSession(sessionId)!!.exercises.first().status)

        saveRuleSet(sessionId, exercise.id).getOrThrow()
        repository.completeExercise(sessionId, exercise.id, "Описание").getOrThrow()

        assertEquals("Описание", repository.loadSession(sessionId)!!.exercises.first().description)
        assertNotNull(repository.loadSession(sessionId)!!.exercises.first().status)
    }

    @Test
    fun updateDescriptionWorksAfterExerciseCompletedAndRejectsFinishedSession() = runTest {
        seedWorkout()
        val sessionId = repository.startWorkout(10L).getOrThrow()
        val exercise = repository.loadSession(sessionId)!!.exercises.first()
        saveRuleSet(sessionId, exercise.id).getOrThrow()
        repository.completeExercise(sessionId, exercise.id, "Старое").getOrThrow()

        repository.updateExerciseDescription(sessionId, exercise.id, "Новое").getOrThrow()
        assertEquals("Новое", repository.loadSession(sessionId)!!.exercises.first().description)

        repository.finishSession(sessionId).getOrThrow()
        assertTrue(repository.updateExerciseDescription(sessionId, exercise.id, "Ещё").isFailure)
    }

    @Test
    fun deletingAddedSetRemovesItFromSession() = runTest {
        seedWorkout()
        val sessionId = repository.startWorkout(10L).getOrThrow()
        val exercise = repository.loadSession(sessionId)!!.exercises.first()
        repository.addSet(sessionId, exercise.id).getOrThrow()
        val added = repository.loadSession(sessionId)!!.exercises.first().sets.single()

        repository.deleteSet(sessionId, exercise.id, added.id, null).getOrThrow()

        assertTrue(repository.loadSession(sessionId)!!.exercises.first().sets.isEmpty())
    }

    @Test
    fun deletingRuleRowHidesItWithoutChangingRuleAndAllowsCompletion() = runTest {
        seedWorkout()
        val sessionId = repository.startWorkout(10L).getOrThrow()
        val exercise = repository.loadSession(sessionId)!!.exercises.first()
        saveRuleSet(sessionId, exercise.id).getOrThrow()
        val saved = repository.loadSession(sessionId)!!.exercises.first().sets.single()

        repository.deleteSet(sessionId, exercise.id, saved.id, 30).getOrThrow()

        val updated = repository.loadSession(sessionId)!!.exercises.first()
        assertTrue(updated.ruleRows.isEmpty())
        assertTrue(updated.sets.isEmpty())
        assertEquals(1, dao.ruleRows.getValue(3).size)
        repository.completeExercise(sessionId, exercise.id, "").getOrThrow()
    }

    @Test
    fun emptyWeightGridIsReportedForRule() = runTest {
        seedWorkout()
        dao.weightOptions[1] = emptyList()
        val sessionId = repository.startWorkout(10L).getOrThrow()

        val exercise = repository.loadSession(sessionId)!!.exercises.first()

        assertFalse(exercise.hasWeightGrid)
        assertTrue(exercise.hasRuleWithoutWeightGrid)
        assertNull(exercise.ruleRows.first().plannedWeightKg)
    }

    @Test
    fun ruleRowsComeFromOwnExerciseRule() = runTest {
        seedWorkout()
        dao.exercises[6] = ExerciseEntity(
            id = 6,
            machineId = 1,
            name = "Тяга",
            restSeconds = 90,
            progressionRuleId = 4,
        )
        dao.ruleNames[4] = "Силовое"
        dao.ruleRows[4] = listOf(
            ProgressionRuleRowEntity(
                id = 40,
                ruleId = 4,
                setNumber = 1,
                percent = 80.0,
                reps = 5,
                kind = SetKind.CALCULATED,
            ),
        )
        val sessionId = repository.startWorkout(10L).getOrThrow()
        repository.addExerciseToSession(sessionId, 6).getOrThrow()

        val exercises = repository.loadSession(sessionId)!!.exercises

        assertEquals("Базовое", exercises[0].ruleName)
        assertEquals(listOf(30L), exercises[0].ruleRows.map { it.id })
        assertEquals("Силовое", exercises[1].ruleName)
        assertEquals(listOf(40L), exercises[1].ruleRows.map { it.id })
    }

    @Test
    fun repositoryHasNoReplaceExerciseMethod() {
        assertFalse(
            WorkoutRepository::class.java.methods.any { it.name == "replaceExercise" },
        )
    }

    @Test
    fun finishingSessionShiftsCurrentWorkout() = runTest {
        seedWorkout()
        val sessionId = repository.startWorkout(10L).getOrThrow()

        val result = repository.finishSession(sessionId).getOrThrow()

        assertNotNull(dao.sessions.getValue(sessionId).finishedAt)
        assertEquals(20L, result.nextWorkoutId)
        assertEquals(20L, dao.currentWorkoutId)
    }

    @Test
    fun finishingSessionWithDeletedWorkoutKeepsCurrentWorkout() = runTest {
        seedWorkout()
        val sessionId = repository.startWorkout(10L).getOrThrow()
        dao.sessions[sessionId] = dao.sessions.getValue(sessionId).copy(workoutId = null)

        val result = repository.finishSession(sessionId).getOrThrow()

        assertNotNull(dao.sessions.getValue(sessionId).finishedAt)
        assertNull(result.nextWorkoutId)
        assertEquals(10L, dao.currentWorkoutId)
    }

    @Test
    fun loadSessionHandlesDeletedExerciseWithSnapshot() = runTest {
        seedWorkout()
        val sessionId = repository.startWorkout(10L).getOrThrow()
        val exercise = repository.loadSession(sessionId)!!.exercises.first()
        dao.sessionExercises[exercise.id] = dao.sessionExercises.getValue(exercise.id)
            .copy(exerciseId = null)
        dao.exercises.clear()

        val loaded = repository.loadSession(sessionId)!!.exercises.first()

        assertEquals("Жим лёжа", loaded.name)
        assertEquals(0L, loaded.exerciseId)
        assertNull(loaded.maxWeightKg)
    }

    @Test
    fun deleteCompletedSessionKeepsOpenSessionMaxWeightsBodyWeightsAndTemplate() = runTest {
        seedWorkout()
        val completedId = repository.startWorkout(10L).getOrThrow()
        val exercise = repository.loadSession(completedId)!!.exercises.first()
        repository.saveExerciseMax(completedId, exercise.id, 50.0).getOrThrow()
        repository.saveBodyWeight(completedId, 80.0, "2026-12-20").getOrThrow()
        repository.finishSession(completedId).getOrThrow()
        val openId = repository.startWorkout(10L).getOrThrow()
        val completedExerciseIds = dao.sessionExercises.values
            .filter { it.sessionId == completedId }
            .map { it.id }
            .toSet()

        repository.deleteCompletedSession(completedId).getOrThrow()

        assertNull(dao.sessions[completedId])
        assertTrue(dao.sessionExercises.values.none { it.sessionId == completedId })
        assertTrue(dao.sessionSets.values.none { it.sessionExerciseId in completedExerciseIds })
        assertNull(dao.sessions.getValue(openId).finishedAt)
        assertEquals(10L, dao.currentWorkoutId)
        assertEquals(1, dao.workoutExercises.size)
        assertEquals(1, dao.createdMaxes.size)
        assertEquals(1, dao.bodyWeights.size)
        assertNull(dao.bodyWeights.first().sessionId)
    }

    @Test
    fun deleteCompletedSessionRejectsOpenSession() = runTest {
        seedWorkout()
        val openId = repository.startWorkout(10L).getOrThrow()

        assertTrue(repository.deleteCompletedSession(openId).isFailure)
        assertNotNull(dao.sessions[openId])
    }

    @Test
    fun clearCompletedSessionsRemovesOnlyFinishedAndKeepsOpenSession() = runTest {
        seedWorkout()
        val first = repository.startWorkout(10L).getOrThrow()
        val firstExercise = repository.loadSession(first)!!.exercises.first()
        repository.saveExerciseMax(first, firstExercise.id, 40.0).getOrThrow()
        repository.saveBodyWeight(first, 80.0, "2026-12-20").getOrThrow()
        repository.finishSession(first).getOrThrow()
        val second = repository.startWorkout(10L).getOrThrow()
        repository.finishSession(second).getOrThrow()
        val open = repository.startWorkout(10L).getOrThrow()

        repository.clearCompletedSessions().getOrThrow()

        assertEquals(setOf(open), dao.sessions.keys)
        assertNull(dao.sessions.getValue(open).finishedAt)
        assertTrue(dao.sessionExercises.values.all { it.sessionId == open })
        assertTrue(dao.sessionSets.values.isEmpty())
        assertEquals(1, dao.createdMaxes.size)
        assertEquals(1, dao.bodyWeights.size)
        assertNull(dao.bodyWeights.first().sessionId)
        assertEquals(1, dao.workoutExercises.size)
    }

    @Test
    fun finishedSessionCannotChangeSets() = runTest {
        seedWorkout()
        val sessionId = repository.startWorkout(10L).getOrThrow()
        val exercise = repository.loadSession(sessionId)!!.exercises.first()
        repository.finishSession(sessionId).getOrThrow()

        val result = repository.saveSet(
            SaveSetCommand(
                sessionId = sessionId,
                sessionExerciseId = exercise.id,
                setNumber = 1,
                progressionRuleRowId = 30,
                kind = SetKind.CALCULATED,
                targetReps = 8,
                plannedPercent = 70.0,
                plannedWeightKg = 47.0,
                weightKg = 47.0,
                reps = 10,
                existingSetId = null,
                baseWeightKg = 7.0,
            ),
        )

        assertTrue(result.isFailure)
    }
}
