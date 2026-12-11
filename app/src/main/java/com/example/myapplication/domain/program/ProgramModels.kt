package com.example.myapplication.domain.program

data class Program(
    val id: Long,
    val name: String,
    val currentWorkoutId: Long?,
    val workoutCount: Int,
)

data class WorkoutSummary(
    val id: Long,
    val planId: Long,
    val name: String,
    val position: Int,
    val exerciseCount: Int,
    val isCurrent: Boolean,
)

data class WorkoutExerciseItem(
    val id: Long,
    val exerciseId: Long,
    val name: String,
    val position: Int,
    val progressionRuleName: String?,
)

data class WorkoutDetail(
    val id: Long,
    val planId: Long,
    val name: String,
    val position: Int,
    val isCurrent: Boolean,
    val hasSessions: Boolean,
    val exercises: List<WorkoutExerciseItem>,
)

object ProgramValidation {
    fun validateName(name: String): String? =
        if (name.isBlank()) "Введите название" else null

    fun validateWorkoutName(name: String): String? =
        if (name.isBlank()) "Введите название тренировки" else null
}

object WorkoutOrdering {
    fun next(currentWorkoutId: Long?, orderedWorkoutIds: List<Long>): Long? {
        if (orderedWorkoutIds.isEmpty()) return null
        val index = orderedWorkoutIds.indexOf(currentWorkoutId)
        if (index < 0) return orderedWorkoutIds.first()
        return orderedWorkoutIds[(index + 1) % orderedWorkoutIds.size]
    }
}
