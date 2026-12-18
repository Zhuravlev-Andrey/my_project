package com.example.myapplication.support

import com.example.myapplication.di.AppContainer
import com.example.myapplication.domain.catalog.ProgressionRuleDraft
import com.example.myapplication.domain.catalog.ProgressionRuleRowDraft
import com.example.myapplication.domain.model.SetKind

data class SeededWorkout(
    val machineId: Long,
    val ruleId: Long,
    val exerciseId: Long,
    val workoutId: Long,
)

suspend fun AppContainer.seedWorkoutWithExercise(workoutName: String = "A"): SeededWorkout {
    val machineId = machineRepository.addMachine("Тренажёр", 0.0, null).getOrThrow()
    listOf(30.0, 35.0, 40.0).forEach { machineRepository.addWeightOption(machineId, it).getOrThrow() }
    val ruleId = progressionRuleRepository.createRule(
        ProgressionRuleDraft(
            name = "Базовое",
            successesRequired = 2,
            rows = listOf(
                ProgressionRuleRowDraft(
                    setNumber = 1,
                    percent = 100.0,
                    reps = 8,
                    kind = SetKind.CALCULATED,
                ),
            ),
        ),
    ).getOrThrow()
    val exerciseId = exerciseRepository.addExercise(
        machineId = machineId,
        name = "Жим лёжа",
        technique = null,
        restSeconds = 60,
        progressionRuleId = ruleId,
    ).getOrThrow()
    val workoutId = programRepository.createWorkout(workoutName).getOrThrow()
    programRepository.addExercise(workoutId, exerciseId).getOrThrow()
    return SeededWorkout(machineId, ruleId, exerciseId, workoutId)
}
