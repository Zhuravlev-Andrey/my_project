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

    val MIGRATION_2_3 = object : Migration(2, 3) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL("DELETE FROM session_set")
            db.execSQL("DELETE FROM session_exercise")
            db.execSQL("DELETE FROM session")
            db.execSQL("DELETE FROM workout_exercise")
            db.execSQL("DELETE FROM workout")
            db.execSQL("DELETE FROM plan")
            db.execSQL("DROP TABLE plan")
            db.execSQL("DROP TABLE workout")
            db.execSQL(
                "CREATE TABLE IF NOT EXISTS `workout` (" +
                    "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                    "`name` TEXT NOT NULL, " +
                    "`position` INTEGER NOT NULL)",
            )
            db.execSQL(
                "CREATE UNIQUE INDEX IF NOT EXISTS `index_workout_position` " +
                    "ON `workout` (`position`)",
            )
            db.execSQL(
                "CREATE TABLE IF NOT EXISTS `app_state` (" +
                    "`id` INTEGER NOT NULL, " +
                    "`current_workout_id` INTEGER, " +
                    "PRIMARY KEY(`id`), " +
                    "FOREIGN KEY(`current_workout_id`) REFERENCES `workout`(`id`) " +
                    "ON UPDATE NO ACTION ON DELETE SET NULL )",
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_app_state_current_workout_id` " +
                    "ON `app_state` (`current_workout_id`)",
            )
        }
    }

    val ALL: Array<Migration> = arrayOf(MIGRATION_1_2, MIGRATION_2_3)
}
