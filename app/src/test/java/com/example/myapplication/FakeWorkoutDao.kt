package com.example.myapplication

import com.example.myapplication.data.local.dao.WorkoutDao
import com.example.myapplication.data.local.entity.AppStateEntity
import com.example.myapplication.data.local.entity.ExerciseEntity
import com.example.myapplication.data.local.entity.ExerciseMaxEntity
import com.example.myapplication.data.local.entity.MachineEntity
import com.example.myapplication.data.local.entity.ProgressionRuleRowEntity
import com.example.myapplication.data.local.entity.SessionEntity
import com.example.myapplication.data.local.entity.SessionExerciseEntity
import com.example.myapplication.data.local.entity.SessionSetEntity
import com.example.myapplication.data.local.entity.WeightOptionEntity
import com.example.myapplication.data.local.entity.WorkoutEntity
import com.example.myapplication.data.local.entity.WorkoutExerciseEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import com.example.myapplication.data.local.entity.BodyWeightEntity

class FakeWorkoutDao : WorkoutDao() {
    var currentWorkoutId: Long? = null
    var workout: WorkoutEntity? = null
    var workoutIds: List<Long> = emptyList()
    var workoutExercises: List<WorkoutExerciseEntity> = emptyList()
    val exercises = mutableMapOf<Long, ExerciseEntity>()
    val machines = mutableMapOf<Long, MachineEntity>()
    val weightOptions = mutableMapOf<Long, List<WeightOptionEntity>>()
    val ruleRows = mutableMapOf<Long, List<ProgressionRuleRowEntity>>()
    val ruleNames = mutableMapOf<Long, String>()
    var latestMax: ExerciseMaxEntity? = null
    val sessions = mutableMapOf<Long, SessionEntity>()
    val sessionExercises = mutableMapOf<Long, SessionExerciseEntity>()
    val sessionSets = mutableMapOf<Long, SessionSetEntity>()
    val pastWeights = mutableListOf<Double>()
    val createdMaxes = mutableListOf<ExerciseMaxEntity>()
    val bodyWeights = mutableListOf<BodyWeightEntity>()
    private var nextId = 1L

    override suspend fun getOpenSession(): SessionEntity? =
        sessions.values.firstOrNull { it.finishedAt == null }

    override fun observeOpenSession(): Flow<SessionEntity?> = flowOf(getOpenSessionBlocking())

    private fun getOpenSessionBlocking(): SessionEntity? =
        sessions.values.firstOrNull { it.finishedAt == null }

    override suspend fun getSession(id: Long): SessionEntity? = sessions[id]

    override suspend fun insertSession(session: SessionEntity): Long {
        val id = nextId++
        sessions[id] = session.copy(id = id)
        return id
    }

    override suspend fun finishSession(id: Long, finishedAt: Long) {
        sessions[id] = sessions.getValue(id).copy(finishedAt = finishedAt)
    }

    override suspend fun deleteSession(id: Long) {
        sessions.remove(id)
    }

    override suspend fun deleteFinishedSession(id: Long): Int {
        val session = sessions[id] ?: return 0
        if (session.finishedAt == null) return 0
        removeSessionCascade(id)
        return 1
    }

    override suspend fun clearFinishedSessions(): Int {
        val ids = sessions.values.filter { it.finishedAt != null }.map { it.id }
        ids.forEach { removeSessionCascade(it) }
        return ids.size
    }

    private fun removeSessionCascade(id: Long) {
        val exerciseIds = sessionExercises.values
            .filter { it.sessionId == id }
            .map { it.id }
            .toSet()
        sessionSets.keys.removeAll { key -> sessionSets[key]?.sessionExerciseId in exerciseIds }
        sessionExercises.keys.removeAll { key -> sessionExercises[key]?.sessionId == id }
        for (index in bodyWeights.indices) {
            val weight = bodyWeights[index]
            if (weight.sessionId == id) {
                bodyWeights[index] = weight.copy(sessionId = null)
            }
        }
        sessions.remove(id)
    }

    override suspend fun getWorkout(id: Long): WorkoutEntity? = workout?.takeIf { it.id == id }

    override suspend fun insertAppStateIfMissing(state: AppStateEntity) {}

    override suspend fun getCurrentWorkoutId(): Long? = currentWorkoutId

    override suspend fun getWorkoutIds(): List<Long> = workoutIds

    override suspend fun updateCurrentWorkout(workoutId: Long?) {
        currentWorkoutId = workoutId
    }

    override suspend fun getWorkoutExercises(workoutId: Long): List<WorkoutExerciseEntity> =
        workoutExercises

    override suspend fun getExercise(id: Long): ExerciseEntity? = exercises[id]

    override suspend fun getMachine(id: Long): MachineEntity? = machines[id]

    override suspend fun getWeightOptions(machineId: Long): List<WeightOptionEntity> =
        weightOptions[machineId].orEmpty()

    override suspend fun getRuleRows(ruleId: Long): List<ProgressionRuleRowEntity> =
        ruleRows[ruleId].orEmpty()

    override suspend fun getRuleName(ruleId: Long): String? = ruleNames[ruleId]

    override suspend fun getRuleRow(id: Long): ProgressionRuleRowEntity? =
        ruleRows.values.flatten().firstOrNull { it.id == id }

    override suspend fun getLatestMax(exerciseId: Long): ExerciseMaxEntity? =
        latestMax?.takeIf { it.exerciseId == exerciseId }

    override suspend fun insertMax(max: ExerciseMaxEntity): Long {
        createdMaxes += max
        latestMax = max
        return nextId++
    }

    override suspend fun getSessionExercises(sessionId: Long): List<SessionExerciseEntity> =
        sessionExercises.values.filter { it.sessionId == sessionId }.sortedBy { it.position }

    override suspend fun getSessionExercise(id: Long): SessionExerciseEntity? = sessionExercises[id]

    override suspend fun insertSessionExercise(exercise: SessionExerciseEntity): Long {
        val id = nextId++
        sessionExercises[id] = exercise.copy(id = id)
        return id
    }

    override suspend fun updateSessionExercise(exercise: SessionExerciseEntity) {
        sessionExercises[exercise.id] = exercise
    }

    override suspend fun getSessionSets(sessionId: Long): List<SessionSetEntity> =
        sessionSets.values.filter { set ->
            sessionExercises[set.sessionExerciseId]?.sessionId == sessionId
        }

    override suspend fun getSetsForExercise(sessionExerciseId: Long): List<SessionSetEntity> =
        sessionSets.values.filter { it.sessionExerciseId == sessionExerciseId }
            .sortedBy { it.setNumber }

    override suspend fun maxSetNumber(sessionExerciseId: Long): Int =
        getSetsForExercise(sessionExerciseId).maxOfOrNull { it.setNumber } ?: 0

    override suspend fun insertSet(set: SessionSetEntity): Long {
        val id = nextId++
        sessionSets[id] = set.copy(id = id)
        return id
    }

    override suspend fun updateSet(set: SessionSetEntity) {
        sessionSets[set.id] = set
    }

    override suspend fun deleteSet(id: Long) {
        sessionSets.remove(id)
    }

    override suspend fun getPastWeights(exerciseId: Long, excludeSessionId: Long): List<Double> =
        pastWeights

    override suspend fun insertBodyWeight(bodyWeight: BodyWeightEntity): Long {
        bodyWeights += bodyWeight
        return nextId++
    }
}
