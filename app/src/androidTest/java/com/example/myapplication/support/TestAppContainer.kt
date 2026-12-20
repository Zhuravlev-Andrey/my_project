package com.example.myapplication.support

import android.content.Context
import androidx.room.Room
import com.example.myapplication.data.local.AppDatabase
import com.example.myapplication.di.AppContainer
import com.example.myapplication.domain.progression.RecommendationRejectionStore

class TestAppContainer(context: Context) : AutoCloseable {
    private val applicationContext = context.applicationContext
    private val database: AppDatabase =
        Room.inMemoryDatabaseBuilder(applicationContext, AppDatabase::class.java).build()
    private val rejectionStore = InMemoryRejectionStore()

    val container = AppContainer(
        context = applicationContext,
        databaseOverride = database,
        rejectionStoreOverride = rejectionStore,
    )

    override fun close() {
        database.close()
    }
}

private class InMemoryRejectionStore : RecommendationRejectionStore {
    private val rejectedAt = mutableMapOf<Long, Long>()

    override fun lastRejectedAt(exerciseId: Long): Long? = rejectedAt[exerciseId]

    override fun markRejected(exerciseId: Long, atMillis: Long) {
        rejectedAt[exerciseId] = atMillis
    }

    override fun clearAll() {
        rejectedAt.clear()
    }
}
