package com.example.myapplication.domain.workout

import com.example.myapplication.domain.model.ExerciseStatus
import com.example.myapplication.domain.model.SetKind

data class ExerciseEvaluation(
    val status: ExerciseStatus?,
    val calculatedSuccess: Boolean,
    val hasRequiredBelow: Boolean,
    val streak: Int,
)

object SetStatusCalculator {
    fun isCalculatedSuccess(set: SessionSetView): Boolean {
        val repsMax = set.targetRepsMax ?: return false
        if (set.reps < repsMax) return false
        val planned = set.plannedWeightKg
        if (planned != null && set.weightKg < planned) return false
        return true
    }

    fun evaluate(
        sets: List<SessionSetView>,
        successesRequired: Int,
        priorStreak: Int = 0,
    ): ExerciseEvaluation {
        if (sets.isEmpty()) {
            return ExerciseEvaluation(
                status = null,
                calculatedSuccess = false,
                hasRequiredBelow = false,
                streak = priorStreak,
            )
        }
        val hasRequiredBelow = sets.any { set ->
            set.kind == SetKind.REQUIRED && set.reps < (set.targetRepsMin ?: 0)
        }
        val calculated = sets.firstOrNull { it.kind == SetKind.CALCULATED }
        val calculatedSuccess = calculated != null && isCalculatedSuccess(calculated)
        val status = when {
            hasRequiredBelow -> ExerciseStatus.BELOW
            calculatedSuccess && priorStreak + 1 >= successesRequired -> ExerciseStatus.ABOVE
            else -> ExerciseStatus.NORMAL
        }
        val streak = when {
            hasRequiredBelow -> 0
            calculatedSuccess -> priorStreak + 1
            else -> priorStreak
        }
        return ExerciseEvaluation(status, calculatedSuccess, hasRequiredBelow, streak)
    }
}
