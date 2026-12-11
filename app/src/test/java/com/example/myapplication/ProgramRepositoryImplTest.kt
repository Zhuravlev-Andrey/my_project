package com.example.myapplication

import com.example.myapplication.data.local.dao.ProgramDao
import com.example.myapplication.data.local.dao.ProgramWithCount
import com.example.myapplication.data.local.dao.WorkoutExerciseWithName
import com.example.myapplication.data.local.dao.WorkoutWithCount
import com.example.myapplication.data.local.entity.PlanEntity
import com.example.myapplication.data.local.entity.WorkoutEntity
import com.example.myapplication.data.local.entity.WorkoutExerciseEntity
import com.example.myapplication.data.program.ProgramRepositoryImpl
import com.example.myapplication.domain.program.WorkoutOrdering
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ProgramRepositoryImplTest {
    private val dao = FakeProgramDao()
    private val repository = ProgramRepositoryImpl(dao)

    @Test
    fun createProgramTrimsName() = runTest {
        val id = repository.createProgram("  Фулбади ").getOrThrow()

        val program = repository.observePrograms().first().single()
        assertEquals(id, program.id)
        assertEquals("Фулбади", program.name)
        assertEquals(0, program.workoutCount)
    }

    @Test
    fun blankProgramNameFails() = runTest {
        assertTrue(repository.createProgram(" ").isFailure)
    }

    @Test
    fun cannotDeleteSoleProgram() = runTest {
        val id = repository.createProgram("Фулбади").getOrThrow()

        val result = repository.deleteProgram(id)

        assertTrue(result.isFailure)
        assertEquals(1, repository.observePrograms().first().size)
    }

    @Test
    fun deleteProgramRemovesSessionsBeforePlan() = runTest {
        val keep = repository.createProgram("Сила").getOrThrow()
        val remove = repository.createProgram("Фулбади").getOrThrow()
        val workout = repository.createWorkout(remove, "A").getOrThrow()
        dao.sessions.value = dao.sessions.value + (workout to 2)

        val result = repository.deleteProgram(remove)

        assertTrue(result.isSuccess)
        assertEquals(listOf(remove), dao.deletedPrograms)
        assertEquals(
            listOf("session_set", "session_exercise", "session", "plan"),
            dao.deletions,
        )
        assertTrue(repository.observePrograms().first().any { it.id == keep })
    }

    @Test
    fun firstWorkoutBecomesCurrent() = runTest {
        val plan = repository.createProgram("Фулбади").getOrThrow()

        val first = repository.createWorkout(plan, "A").getOrThrow()
        val second = repository.createWorkout(plan, "B").getOrThrow()

        val workouts = repository.observeWorkouts(plan).first()
        assertEquals(listOf(1, 2), workouts.map { it.position })
        assertEquals(first, workouts.first { it.isCurrent }.id)
        assertEquals(second, workouts.last().id)
        assertTrue(!workouts.last().isCurrent)
    }

    @Test
    fun nextWorkoutRotatesAfterLast() = runTest {
        val plan = repository.createProgram("Фулбади").getOrThrow()
        repository.createWorkout(plan, "A").getOrThrow()
        repository.createWorkout(plan, "B").getOrThrow()

        val ordered = repository.observeWorkouts(plan).first().map { it.id }
        val current = repository.observeProgram(plan).first()!!.currentWorkoutId

        assertEquals(ordered.first(), WorkoutOrdering.next(ordered.last(), ordered))
        assertEquals(ordered.first(), current)
    }

    @Test
    fun setCurrentWorkoutKeepsExactlyOne() = runTest {
        val plan = repository.createProgram("Фулбади").getOrThrow()
        repository.createWorkout(plan, "A").getOrThrow()
        val b = repository.createWorkout(plan, "B").getOrThrow()

        repository.setCurrentWorkout(plan, b).getOrThrow()

        val workouts = repository.observeWorkouts(plan).first()
        assertEquals(b, workouts.single { it.isCurrent }.id)
    }

    @Test
    fun moveWorkoutSwapsPositions() = runTest {
        val plan = repository.createProgram("Фулбади").getOrThrow()
        val a = repository.createWorkout(plan, "A").getOrThrow()
        val b = repository.createWorkout(plan, "B").getOrThrow()

        repository.moveWorkout(plan, b, -1).getOrThrow()

        val workouts = repository.observeWorkouts(plan).first()
        assertEquals(listOf(b, a), workouts.map { it.id })
    }

    @Test
    fun deleteWorkoutWithHistoryIsRejected() = runTest {
        val plan = repository.createProgram("Фулбади").getOrThrow()
        val workout = repository.createWorkout(plan, "A").getOrThrow()
        dao.sessions.value = mapOf(workout to 1)

        val result = repository.deleteWorkout(workout)

        assertTrue(result.isFailure)
        assertEquals(1, repository.observeWorkouts(plan).first().size)
    }

    @Test
    fun deleteWorkoutClearsCurrentOnlyForCurrent() = runTest {
        val plan = repository.createProgram("Фулбади").getOrThrow()
        val a = repository.createWorkout(plan, "A").getOrThrow()
        repository.createWorkout(plan, "B").getOrThrow()

        repository.deleteWorkout(a).getOrThrow()

        val workouts = repository.observeWorkouts(plan).first()
        assertEquals(1, workouts.size)
        assertTrue(!workouts.single().isCurrent)
    }

    @Test
    fun addAndMoveExerciseKeepsOrder() = runTest {
        val plan = repository.createProgram("Фулбади").getOrThrow()
        val workout = repository.createWorkout(plan, "A").getOrThrow()
        val first = repository.addExercise(workout, 10L).getOrThrow()
        val second = repository.addExercise(workout, 20L).getOrThrow()

        assertEquals(listOf(1, 2), repository.observeWorkout(workout).first()!!.exercises.map {
            it.position
        })

        repository.moveExercise(workout, second, -1).getOrThrow()

        val ordered = repository.observeWorkout(workout).first()!!.exercises
        assertEquals(listOf(second, first), ordered.map { it.id })
    }

    @Test
    fun removeExerciseDeletesLink() = runTest {
        val plan = repository.createProgram("Фулбади").getOrThrow()
        val workout = repository.createWorkout(plan, "A").getOrThrow()
        val link = repository.addExercise(workout, 10L).getOrThrow()

        repository.removeExercise(workout, link).getOrThrow()

        assertTrue(repository.observeWorkout(workout).first()!!.exercises.isEmpty())
    }
}

private class FakeProgramDao : ProgramDao() {
    val plans = MutableStateFlow<List<PlanEntity>>(emptyList())
    val workouts = MutableStateFlow<List<WorkoutEntity>>(emptyList())
    val links = MutableStateFlow<List<WorkoutExerciseEntity>>(emptyList())
    val sessions = MutableStateFlow<Map<Long, Int>>(emptyMap())
    val deletedPrograms = mutableListOf<Long>()
    val deletions = mutableListOf<String>()
    private var nextPlanId = 1L
    private var nextWorkoutId = 1L
    private var nextLinkId = 1L

    override fun observePrograms(): Flow<List<ProgramWithCount>> =
        plans.map { list -> list.map { it.withCount() } }

    override fun observeProgram(id: Long): Flow<ProgramWithCount?> =
        plans.map { list -> list.firstOrNull { it.id == id }?.withCount() }

    override suspend fun getPlan(id: Long): PlanEntity? = plans.value.firstOrNull { it.id == id }

    override suspend fun countPrograms(): Int = plans.value.size

    override suspend fun insertProgram(plan: PlanEntity): Long {
        val id = nextPlanId++
        plans.value = plans.value + plan.copy(id = id)
        return id
    }

    override suspend fun updateProgramName(id: Long, name: String) {
        plans.value = plans.value.map { if (it.id == id) it.copy(name = name) else it }
    }

    override suspend fun updateCurrentWorkout(id: Long, workoutId: Long?) {
        plans.value = plans.value.map {
            if (it.id == id) it.copy(currentWorkoutId = workoutId) else it
        }
    }

    override fun observeWorkouts(planId: Long): Flow<List<WorkoutWithCount>> =
        workouts.map { list -> list.filter { it.planId == planId }.sortedBy { it.position }
            .map { it.withCount() } }

    override fun observeWorkout(id: Long): Flow<WorkoutEntity?> =
        workouts.map { list -> list.firstOrNull { it.id == id } }

    override suspend fun getWorkout(id: Long): WorkoutEntity? =
        workouts.value.firstOrNull { it.id == id }

    override suspend fun getWorkoutIds(planId: Long): List<Long> =
        workouts.value.filter { it.planId == planId }.sortedBy { it.position }.map { it.id }

    override suspend fun getWorkouts(planId: Long): List<WorkoutEntity> =
        workouts.value.filter { it.planId == planId }.sortedBy { it.position }

    override suspend fun maxWorkoutPosition(planId: Long): Int =
        workouts.value.filter { it.planId == planId }.maxOfOrNull { it.position } ?: 0

    override suspend fun insertWorkout(workout: WorkoutEntity): Long {
        val id = nextWorkoutId++
        workouts.value = workouts.value + workout.copy(id = id)
        return id
    }

    override suspend fun updateWorkoutName(id: Long, name: String) {
        workouts.value = workouts.value.map { if (it.id == id) it.copy(name = name) else it }
    }

    override suspend fun updateWorkoutPosition(id: Long, position: Int) {
        workouts.value = workouts.value.map { if (it.id == id) it.copy(position = position) else it }
    }

    override suspend fun deleteWorkoutById(id: Long) {
        workouts.value = workouts.value.filterNot { it.id == id }
        links.value = links.value.filterNot { it.workoutId == id }
        sessions.value = sessions.value - id
    }

    override suspend fun countSessions(workoutId: Long): Int = sessions.value[workoutId] ?: 0

    override fun observeSessionCount(workoutId: Long): Flow<Int> =
        sessions.map { it[workoutId] ?: 0 }

    override fun observeWorkoutExercises(workoutId: Long): Flow<List<WorkoutExerciseWithName>> =
        links.map { list ->
            list.filter { it.workoutId == workoutId }.sortedBy { it.position }.map { it.withName() }
        }

    override suspend fun getWorkoutExercises(workoutId: Long): List<WorkoutExerciseEntity> =
        links.value.filter { it.workoutId == workoutId }.sortedBy { it.position }

    override suspend fun getWorkoutExercise(id: Long): WorkoutExerciseEntity? =
        links.value.firstOrNull { it.id == id }

    override suspend fun maxExercisePosition(workoutId: Long): Int =
        links.value.filter { it.workoutId == workoutId }.maxOfOrNull { it.position } ?: 0

    override suspend fun insertWorkoutExercise(link: WorkoutExerciseEntity): Long {
        val id = nextLinkId++
        links.value = links.value + link.copy(id = id)
        return id
    }

    override suspend fun updateWorkoutExercisePosition(id: Long, position: Int) {
        links.value = links.value.map { if (it.id == id) it.copy(position = position) else it }
    }

    override suspend fun deleteWorkoutExercise(id: Long, workoutId: Long) {
        links.value = links.value.filterNot { it.id == id && it.workoutId == workoutId }
    }

    override suspend fun deleteSessionSetsOfPlan(planId: Long) {
        deletions += "session_set"
    }

    override suspend fun deleteSessionExercisesOfPlan(planId: Long) {
        deletions += "session_exercise"
    }

    override suspend fun deleteSessionsOfPlan(planId: Long) {
        deletions += "session"
    }

    override suspend fun deletePlanById(id: Long) {
        deletions += "plan"
        deletedPrograms += id
        plans.value = plans.value.filterNot { it.id == id }
        workouts.value = workouts.value.filterNot { it.planId == id }
    }

    private fun PlanEntity.withCount() = ProgramWithCount(
        plan = this,
        workoutCount = workouts.value.count { it.planId == id },
    )

    private fun WorkoutEntity.withCount() = WorkoutWithCount(
        workout = this,
        exerciseCount = links.value.count { it.workoutId == id },
    )

    private fun WorkoutExerciseEntity.withName() = WorkoutExerciseWithName(
        workoutExercise = this,
        exerciseName = "Упражнение $exerciseId",
        ruleName = null,
    )
}
