package com.example.myapplication.data.local

import android.content.Context
import android.database.Cursor
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AppDatabaseSchemaTest {
    private lateinit var database: AppDatabase

    @Before
    fun createDatabase() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).build()
    }

    @After
    fun closeDatabase() {
        database.close()
    }

    @Test
    fun deletingMachineCascadesWeightOptions() = runBlocking {
        val db = database.openHelper.writableDatabase
        db.execSQL("INSERT INTO machine (id, name, base_weight_kg, note) VALUES (1, 'Жим', 7.0, NULL)")
        db.execSQL("INSERT INTO weight_option (id, machine_id, value_kg, position) VALUES (1, 1, 20.0, 1)")
        db.execSQL("INSERT INTO weight_option (id, machine_id, value_kg, position) VALUES (2, 1, 22.0, 2)")

        db.execSQL("DELETE FROM machine WHERE id = 1")

        assertEquals(0, count(db, "SELECT COUNT(*) FROM weight_option"))
    }

    @Test
    fun deletingCurrentWorkoutSetsPlanReferenceToNull() = runBlocking {
        val db = database.openHelper.writableDatabase
        db.execSQL("INSERT INTO plan (id, name, current_workout_id) VALUES (1, 'Фулбади', NULL)")
        db.execSQL("INSERT INTO workout (id, plan_id, name, position) VALUES (1, 1, 'A', 1)")
        db.execSQL("UPDATE plan SET current_workout_id = 1 WHERE id = 1")

        db.execSQL("DELETE FROM workout WHERE id = 1")

        val cursor = db.query("SELECT current_workout_id FROM plan WHERE id = 1")
        cursor.moveToFirst()
        assertNull(if (cursor.isNull(0)) null else cursor.getLong(0))
        cursor.close()
    }

    private fun count(db: androidx.sqlite.db.SupportSQLiteDatabase, sql: String): Int {
        val cursor: Cursor = db.query(sql)
        cursor.moveToFirst()
        val value = cursor.getInt(0)
        cursor.close()
        return value
    }
}
