package com.example.myapplication

import com.example.myapplication.data.local.dao.ProgramDao
import com.example.myapplication.data.local.dao.WorkoutExerciseWithName
import com.example.myapplication.data.local.dao.WorkoutWithCount
import com.example.myapplication.data.local.entity.AppStateEntity
import com.example.myapplication.data.local.entity.WorkoutEntity
import com.example.myapplication.data.local.entity.WorkoutExerciseEntity
import com.example.myapplication.data.program.ProgramRepositoryImpl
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
    fun createWorkoutTrimsNameAndBecomesCurrent() = runTest {
        val id = repository.createWorkout("  A ").getOrThrow()

        val workout = repository.observeWorkouts().first().single()
        assertEquals(id, workout.id)
        assertEquals("A", workout.name)
        assertEquals(1, workout.position)
        assertTrue(workout.isCurrent)
    }

    @Test
    fun blankWorkoutNameFails() = runTest {
        assertTrue(repository.createWorkout(" ").isFailure)
    }

    @Test
    fun newWorkoutIsNotCurrentWhenCurrentExists() = runTest {
        val first = repository.createWorkout("A").getOrThrow()
        val second = repository.createWorkout("B").getOrThrow()

        val workouts = repository.observeWorkouts().first()
        assertEquals(listOf(1, 2), workouts.map { it.position })
        assertEquals(first, workouts.first { it.isCurrent }.id)
        assertEquals(second, workouts.last().id)
        assertTrue(!workouts.last().isCurrent)
    }

    @Test
    fun setCurrentWorkoutKeepsExactlyOne() = runTest {
        repository.createWorkout("A").getOrThrow()
        val b = repository.createWorkout("B").getOrThrow()

        repository.setCurrentWorkout(b).getOrThrow()

        val workouts = repository.observeWorkouts().first()
        assertEquals(b, workouts.single { it.isCurrent }.id)
    }

    @Test
    fun moveWorkoutSwapsPositions() = runTest {
        val a = repository.createWorkout("A").getOrThrow()
        val b = repository.createWorkout("B").getOrThrow()

        repository.moveWorkout(b, -1).getOrThrow()

        val workouts = repository.observeWorkouts().first()
        assertEquals(listOf(b, a), workouts.map { it.id })
    }

    @Test
    fun deleteWorkoutWithHistoryKeepsSessions() = runTest {
        val workout = repository.createWorkout("A").getOrThrow()
        dao.sessions.value = mapOf(100L to workout)

        val result = repository.deleteWorkout(workout)

        assertTrue(result.isSuccess)
        assertTrue(repository.observeWorkouts().first().isEmpty())
        assertEquals(mapOf(100L to null), dao.sessions.value)
    }

    @Test
    fun deleteWorkoutDeletesOpenSessionAndKeepsFinishedHistory() = runTest {
        val workout = repository.createWorkout("A").getOrThrow()
        dao.sessions.value = mapOf(100L to workout, 200L to workout)
        dao.openSessionIds += 200L

        val result = repository.deleteWorkout(workout)

        assertTrue(result.isSuccess)
        assertEquals(mapOf(100L to null), dao.sessions.value)
    }

    @Test
    fun deleteCurrentWorkoutClearsCurrent() = runTest {
        val a = repository.createWorkout("A").getOrThrow()
        repository.createWorkout("B").getOrThrow()

        repository.deleteWorkout(a).getOrThrow()

        val workouts = repository.observeWorkouts().first()
        assertEquals(1, workouts.size)
        assertTrue(workouts.none { it.isCurrent })
    }

    @Test
    fun addAndMoveExerciseKeepsOrder() = runTest {
        val workout = repository.createWorkout("A").getOrThrow()
        val first = repository.addExercise(workout, 10L).getOrThrow()
        val second = repository.addExercise(workout, 20L).getOrThrow()

        assertEquals(
            listOf(1, 2),
            repository.observeWorkout(workout).first()!!.exercises.map { it.position },
        )

        repository.moveExercise(workout, second, -1).getOrThrow()

        val ordered = repository.observeWorkout(workout).first()!!.exercises
        assertEquals(listOf(second, first), ordered.map { it.id })
        assertEquals("Тренажёр 10", ordered.last().machineName)
    }

    @Test
    fun removeExerciseDeletesLink() = runTest {
        val workout = repository.createWorkout("A").getOrThrow()
        val link = repository.addExercise(workout, 10L).getOrThrow()

        repository.removeExercise(workout, link).getOrThrow()

        assertTrue(repository.observeWorkout(workout).first()!!.exercises.isEmpty())
    }
}

private class FakeProgramDao : ProgramDao() {
    val state = MutableStateFlow<AppStateEntity?>(null)
    val workouts = MutableStateFlow<List<WorkoutEntity>>(emptyList())
    val links = MutableStateFlow<List<WorkoutExerciseEntity>>(emptyList())
    val sessions = MutableStateFlow<Map<Long, Long?>>(emptyMap())
    val openSessionIds = mutableSetOf<Long>()
    private var nextWorkoutId = 1L
    private var nextLinkId = 1L

    override fun observeWorkouts(): Flow<List<WorkoutWithCount>> =
        workouts.map { list -> list.sortedBy { it.position }.map { it.withCount() } }

    override fun observeAppState(id: Long): Flow<AppStateEntity?> = state

    override suspend fun getAppState(id: Long): AppStateEntity? = state.value

    override suspend fun insertAppStateIfMissing(state: AppStateEntity) {
        if (this.state.value == null) this.state.value = state
    }

    override suspend fun updateCurrentWorkout(id: Long, workoutId: Long?) {
        state.value = (state.value ?: AppStateEntity()).copy(currentWorkoutId = workoutId)
    }

    override fun observeWorkout(id: Long): Flow<WorkoutWithCount?> =
        workouts.map { list -> list.firstOrNull { it.id == id }?.withCount() }

    override fun observeWorkoutEntity(id: Long): Flow<WorkoutEntity?> =
        workouts.map { list -> list.firstOrNull { it.id == id } }

    override suspend fun getWorkout(id: Long): WorkoutEntity? =
        workouts.value.firstOrNull { it.id == id }

    override suspend fun getWorkoutIds(): List<Long> =
        workouts.value.sortedBy { it.position }.map { it.id }

    override suspend fun getWorkouts(): List<WorkoutEntity> =
        workouts.value.sortedBy { it.position }

    override suspend fun maxWorkoutPosition(): Int =
        workouts.value.maxOfOrNull { it.position } ?: 0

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

    override suspend fun deleteOpenSessionsForWorkout(workoutId: Long) {
        sessions.value = sessions.value.filterNot { (sessionId, value) ->
            value == workoutId && sessionId in openSessionIds
        }
    }

    override suspend fun deleteWorkoutById(id: Long) {
        workouts.value = workouts.value.filterNot { it.id == id }
        links.value = links.value.filterNot { it.workoutId == id }
        sessions.value = sessions.value.mapValues { (_, workoutId) ->
            if (workoutId == id) null else workoutId
        }
    }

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

    private fun WorkoutEntity.withCount() = WorkoutWithCount(
        workout = this,
        exerciseCount = links.value.count { it.workoutId == id },
    )

    private fun WorkoutExerciseEntity.withName() = WorkoutExerciseWithName(
        workoutExercise = this,
        exerciseName = "Упражнение $exerciseId",
        ruleName = null,
        machineName = "Тренажёр $exerciseId",
    )
}
