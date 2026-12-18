package com.example.myapplication.domain.workout

object SetCompletionPolicy {
    fun canComplete(exercise: SessionExerciseView): Boolean =
        canComplete(exercise.ruleRows, exercise.sets)

    fun canComplete(
        ruleRows: List<RuleRowView>,
        sets: List<SessionSetView>,
    ): Boolean {
        val allRuleRowsSaved = ruleRows.all { row ->
            sets.any { set -> matchesRow(set, row) && isSaved(set) }
        }
        if (!allRuleRowsSaved) return false
        val addedSets = sets.filter { set ->
            ruleRows.none { row -> matchesRow(set, row) }
        }
        return addedSets.all(::isSaved)
    }

    private fun matchesRow(set: SessionSetView, row: RuleRowView): Boolean =
        set.progressionRuleRowId == row.id || set.setNumber == row.setNumber

    private fun isSaved(set: SessionSetView): Boolean =
        set.reps > 0 && set.weightKg >= 0.0
}
