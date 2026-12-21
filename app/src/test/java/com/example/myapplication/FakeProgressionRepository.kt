package com.example.myapplication

import com.example.myapplication.domain.model.ExerciseStatus
import com.example.myapplication.domain.progression.BodyWeightOverview
import com.example.myapplication.domain.progression.ExerciseProgress
import com.example.myapplication.domain.progression.ProgressionExercise
import com.example.myapplication.domain.progression.ProgressionRepository
import com.example.myapplication.domain.progression.ProgressionSet
import com.example.myapplication.domain.progression.WeightRecommendation
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

class FakeProgressionRepository : ProgressionRepository {
    var recommendation: WeightRecommendation? = null
    var status: ExerciseStatus = ExerciseStatus.NORMAL
    var appliedExercises = mutableListOf<Long>()
    var rejectedExercises = mutableListOf<Long>()
    var appliedSessionStarts = mutableListOf<Long>()
    var rejectedSessionStarts = mutableListOf<Long>()
    var deleteAllBodyWeightsCalls = 0
    var deleteAllExerciseMaxCalls = 0
    var progress: ExerciseProgress? = null

    override fun observeExercisesWithMax(): Flow<List<ProgressionExercise>> = flowOf(emptyList())

    override fun observeBodyWeights(): Flow<BodyWeightOverview> =
        flowOf(BodyWeightOverview(last = null, history = emptyList()))

    override suspend fun loadProgress(exerciseId: Long): ExerciseProgress? = progress

    override suspend fun recommendationFor(exerciseId: Long): WeightRecommendation? = recommendation

    override suspend fun statusFor(
        exerciseId: Long,
        currentSets: List<ProgressionSet>,
        excludeSessionId: Long,
    ): ExerciseStatus = status

    override suspend fun applyRecommendation(exerciseId: Long, sessionStartedAt: Long): Result<Unit> {
        appliedExercises += exerciseId
        appliedSessionStarts += sessionStartedAt
        return Result.success(Unit)
    }

    override suspend fun rejectRecommendation(exerciseId: Long, sessionStartedAt: Long): Result<Unit> {
        rejectedExercises += exerciseId
        rejectedSessionStarts += sessionStartedAt
        return Result.success(Unit)
    }

    override suspend fun deleteAllBodyWeights(): Result<Unit> {
        deleteAllBodyWeightsCalls += 1
        return Result.success(Unit)
    }

    override suspend fun deleteAllExerciseMax(): Result<Unit> {
        deleteAllExerciseMaxCalls += 1
        return Result.success(Unit)
    }
}
