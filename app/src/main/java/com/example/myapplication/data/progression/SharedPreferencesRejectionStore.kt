package com.example.myapplication.data.progression

import android.content.Context
import com.example.myapplication.domain.progression.RecommendationRejectionStore

class SharedPreferencesRejectionStore(context: Context) : RecommendationRejectionStore {
    private val preferences =
        context.applicationContext.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)

    override fun lastRejectedAt(exerciseId: Long): Long? {
        val value = preferences.getLong(key(exerciseId), 0L)
        return value.takeIf { it > 0L }
    }

    override fun markRejected(exerciseId: Long, atMillis: Long) {
        preferences.edit().putLong(key(exerciseId), atMillis).apply()
    }

    override fun clearAll() {
        preferences.edit().clear().apply()
    }

    private fun key(exerciseId: Long): String = "exercise_$exerciseId"

    private companion object {
        const val PREFERENCES_NAME = "progression_rejections"
    }
}
