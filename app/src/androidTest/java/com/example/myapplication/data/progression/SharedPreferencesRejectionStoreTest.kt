package com.example.myapplication.data.progression

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SharedPreferencesRejectionStoreTest {
    @Test
    fun clearAllRemovesRejectionMarks() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val store = SharedPreferencesRejectionStore(context)
        store.clearAll()

        store.markRejected(exerciseId = 1, atMillis = 1000)
        store.markRejected(exerciseId = 2, atMillis = 2000)
        assertEquals(1000L, store.lastRejectedAt(1))
        assertEquals(2000L, store.lastRejectedAt(2))

        store.clearAll()

        assertNull(store.lastRejectedAt(1))
        assertNull(store.lastRejectedAt(2))
    }
}
