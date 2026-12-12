package com.example.myapplication.data.local

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

object DatabaseMigrations {
    val MIGRATION_1_2 = object : Migration(1, 2) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL(
                "ALTER TABLE session_exercise ADD COLUMN replaced_exercise_id INTEGER " +
                    "REFERENCES exercise(id) ON DELETE SET NULL",
            )
            db.execSQL(
                "ALTER TABLE session_exercise ADD COLUMN skipped INTEGER NOT NULL DEFAULT 0",
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS index_session_exercise_replaced_exercise_id " +
                    "ON session_exercise(replaced_exercise_id)",
            )
        }
    }

    val ALL: Array<Migration> = arrayOf(MIGRATION_1_2)
}
