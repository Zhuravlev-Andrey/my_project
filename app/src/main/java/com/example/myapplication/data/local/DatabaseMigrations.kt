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

    val MIGRATION_3_4 = object : Migration(3, 4) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL(
                "CREATE TABLE IF NOT EXISTS `progression_rule_row_tmp` (" +
                    "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                    "`rule_id` INTEGER NOT NULL, " +
                    "`set_number` INTEGER NOT NULL, " +
                    "`percent` REAL NOT NULL, " +
                    "`reps` INTEGER NOT NULL, " +
                    "`kind` TEXT NOT NULL)",
            )
            db.execSQL(
                "INSERT INTO `progression_rule_row_tmp` " +
                    "(`id`, `rule_id`, `set_number`, `percent`, `reps`, `kind`) " +
                    "SELECT `id`, `rule_id`, `set_number`, `percent`, `reps_min`, `kind` " +
                    "FROM `progression_rule_row`",
            )
            db.execSQL(
                "CREATE TABLE IF NOT EXISTS `session_set_tmp` (" +
                    "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                    "`session_exercise_id` INTEGER NOT NULL, " +
                    "`progression_rule_row_id` INTEGER, " +
                    "`set_number` INTEGER NOT NULL, " +
                    "`kind` TEXT NOT NULL, " +
                    "`target_reps` INTEGER, " +
                    "`planned_percent` REAL, " +
                    "`planned_weight_kg` REAL, " +
                    "`weight_kg` REAL NOT NULL, " +
                    "`reps` INTEGER NOT NULL)",
            )
            db.execSQL(
                "INSERT INTO `session_set_tmp` " +
                    "(`id`, `session_exercise_id`, `progression_rule_row_id`, `set_number`, " +
                    "`kind`, `target_reps`, `planned_percent`, `planned_weight_kg`, " +
                    "`weight_kg`, `reps`) " +
                    "SELECT `id`, `session_exercise_id`, `progression_rule_row_id`, `set_number`, " +
                    "`kind`, `target_reps_min`, `planned_percent`, `planned_weight_kg`, " +
                    "`weight_kg`, `reps` FROM `session_set`",
            )
            db.execSQL("DROP TABLE `session_set`")
            db.execSQL("DROP TABLE `progression_rule_row`")
            db.execSQL(
                "CREATE TABLE IF NOT EXISTS `progression_rule_row` (" +
                    "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                    "`rule_id` INTEGER NOT NULL, " +
                    "`set_number` INTEGER NOT NULL, " +
                    "`percent` REAL NOT NULL, " +
                    "`reps` INTEGER NOT NULL, " +
                    "`kind` TEXT NOT NULL, " +
                    "FOREIGN KEY(`rule_id`) REFERENCES `progression_rule`(`id`) " +
                    "ON UPDATE NO ACTION ON DELETE CASCADE )",
            )
            db.execSQL(
                "INSERT INTO `progression_rule_row` " +
                    "(`id`, `rule_id`, `set_number`, `percent`, `reps`, `kind`) " +
                    "SELECT `id`, `rule_id`, `set_number`, `percent`, `reps`, `kind` " +
                    "FROM `progression_rule_row_tmp`",
            )
            db.execSQL("DROP TABLE `progression_rule_row_tmp`")
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_progression_rule_row_rule_id` " +
                    "ON `progression_rule_row` (`rule_id`)",
            )
            db.execSQL(
                "CREATE UNIQUE INDEX IF NOT EXISTS " +
                    "`index_progression_rule_row_rule_id_set_number` " +
                    "ON `progression_rule_row` (`rule_id`, `set_number`)",
            )
            db.execSQL(
                "CREATE TABLE IF NOT EXISTS `session_set` (" +
                    "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                    "`session_exercise_id` INTEGER NOT NULL, " +
                    "`progression_rule_row_id` INTEGER, " +
                    "`set_number` INTEGER NOT NULL, " +
                    "`kind` TEXT NOT NULL, " +
                    "`target_reps` INTEGER, " +
                    "`planned_percent` REAL, " +
                    "`planned_weight_kg` REAL, " +
                    "`weight_kg` REAL NOT NULL, " +
                    "`reps` INTEGER NOT NULL, " +
                    "FOREIGN KEY(`session_exercise_id`) REFERENCES `session_exercise`(`id`) " +
                    "ON UPDATE NO ACTION ON DELETE CASCADE , " +
                    "FOREIGN KEY(`progression_rule_row_id`) REFERENCES `progression_rule_row`(`id`) " +
                    "ON UPDATE NO ACTION ON DELETE SET NULL )",
            )
            db.execSQL(
                "INSERT INTO `session_set` " +
                    "(`id`, `session_exercise_id`, `progression_rule_row_id`, `set_number`, " +
                    "`kind`, `target_reps`, `planned_percent`, `planned_weight_kg`, " +
                    "`weight_kg`, `reps`) " +
                    "SELECT `id`, `session_exercise_id`, `progression_rule_row_id`, `set_number`, " +
                    "`kind`, `target_reps`, `planned_percent`, `planned_weight_kg`, " +
                    "`weight_kg`, `reps` FROM `session_set_tmp`",
            )
            db.execSQL("DROP TABLE `session_set_tmp`")
            db.execSQL(
                "CREATE UNIQUE INDEX IF NOT EXISTS " +
                    "`index_session_set_session_exercise_id_set_number` " +
                    "ON `session_set` (`session_exercise_id`, `set_number`)",
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_session_set_progression_rule_row_id` " +
                    "ON `session_set` (`progression_rule_row_id`)",
            )
        }
    }

    val MIGRATION_4_5 = object : Migration(4, 5) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL(
                "CREATE TABLE IF NOT EXISTS `session_new` (" +
                    "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                    "`workout_id` INTEGER, " +
                    "`workout_name` TEXT NOT NULL, " +
                    "`started_at` INTEGER NOT NULL, " +
                    "`finished_at` INTEGER, " +
                    "`local_date` TEXT NOT NULL, " +
                    "FOREIGN KEY(`workout_id`) REFERENCES `workout`(`id`) " +
                    "ON UPDATE NO ACTION ON DELETE SET NULL )",
            )
            db.execSQL(
                "INSERT INTO `session_new` " +
                    "(`id`, `workout_id`, `workout_name`, `started_at`, `finished_at`, " +
                    "`local_date`) " +
                    "SELECT `id`, `workout_id`, `workout_name`, `started_at`, `finished_at`, " +
                    "`local_date` FROM `session`",
            )
            db.execSQL(
                "CREATE TABLE IF NOT EXISTS `session_exercise_new` (" +
                    "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                    "`session_id` INTEGER NOT NULL, " +
                    "`exercise_id` INTEGER, " +
                    "`replaced_exercise_id` INTEGER, " +
                    "`position` INTEGER NOT NULL, " +
                    "`exercise_name` TEXT NOT NULL, " +
                    "`description` TEXT, " +
                    "`status` TEXT, " +
                    "`skipped` INTEGER NOT NULL DEFAULT 0, " +
                    "FOREIGN KEY(`session_id`) REFERENCES `session`(`id`) " +
                    "ON UPDATE NO ACTION ON DELETE CASCADE , " +
                    "FOREIGN KEY(`exercise_id`) REFERENCES `exercise`(`id`) " +
                    "ON UPDATE NO ACTION ON DELETE SET NULL , " +
                    "FOREIGN KEY(`replaced_exercise_id`) REFERENCES `exercise`(`id`) " +
                    "ON UPDATE NO ACTION ON DELETE SET NULL )",
            )
            db.execSQL(
                "INSERT INTO `session_exercise_new` " +
                    "(`id`, `session_id`, `exercise_id`, `replaced_exercise_id`, `position`, " +
                    "`exercise_name`, `description`, `status`, `skipped`) " +
                    "SELECT `id`, `session_id`, `exercise_id`, `replaced_exercise_id`, " +
                    "`position`, `exercise_name`, `description`, `status`, `skipped` " +
                    "FROM `session_exercise`",
            )
            db.execSQL("DROP TABLE `session_exercise`")
            db.execSQL("DROP TABLE `session`")
            db.execSQL("ALTER TABLE `session_new` RENAME TO `session`")
            db.execSQL("ALTER TABLE `session_exercise_new` RENAME TO `session_exercise`")
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_session_workout_id` " +
                    "ON `session` (`workout_id`)",
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_session_local_date` " +
                    "ON `session` (`local_date`)",
            )
            db.execSQL(
                "CREATE UNIQUE INDEX IF NOT EXISTS " +
                    "`index_session_exercise_session_id_position` " +
                    "ON `session_exercise` (`session_id`, `position`)",
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_session_exercise_exercise_id` " +
                    "ON `session_exercise` (`exercise_id`)",
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_session_exercise_replaced_exercise_id` " +
                    "ON `session_exercise` (`replaced_exercise_id`)",
            )
        }
    }

    val MIGRATION_5_6 = object : Migration(5, 6) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL(
                "CREATE TABLE IF NOT EXISTS `session_exercise_new` (" +
                    "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                    "`session_id` INTEGER NOT NULL, " +
                    "`exercise_id` INTEGER, " +
                    "`position` INTEGER NOT NULL, " +
                    "`exercise_name` TEXT NOT NULL, " +
                    "`description` TEXT, " +
                    "`status` TEXT, " +
                    "`skipped` INTEGER NOT NULL DEFAULT 0, " +
                    "FOREIGN KEY(`session_id`) REFERENCES `session`(`id`) " +
                    "ON UPDATE NO ACTION ON DELETE CASCADE , " +
                    "FOREIGN KEY(`exercise_id`) REFERENCES `exercise`(`id`) " +
                    "ON UPDATE NO ACTION ON DELETE SET NULL )",
            )
            db.execSQL(
                "INSERT INTO `session_exercise_new` " +
                    "(`id`, `session_id`, `exercise_id`, `position`, `exercise_name`, " +
                    "`description`, `status`, `skipped`) " +
                    "SELECT `id`, `session_id`, `exercise_id`, `position`, `exercise_name`, " +
                    "`description`, `status`, `skipped` FROM `session_exercise`",
            )
            db.execSQL("DROP TABLE `session_exercise`")
            db.execSQL("ALTER TABLE `session_exercise_new` RENAME TO `session_exercise`")
            db.execSQL(
                "CREATE UNIQUE INDEX IF NOT EXISTS " +
                    "`index_session_exercise_session_id_position` " +
                    "ON `session_exercise` (`session_id`, `position`)",
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_session_exercise_exercise_id` " +
                    "ON `session_exercise` (`exercise_id`)",
            )
        }
    }

    val MIGRATION_6_7 = object : Migration(6, 7) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL(
                "CREATE TABLE IF NOT EXISTS `machine_photo` (" +
                    "`machine_id` INTEGER NOT NULL, " +
                    "`jpeg` BLOB NOT NULL, " +
                    "PRIMARY KEY(`machine_id`), " +
                    "FOREIGN KEY(`machine_id`) REFERENCES `machine`(`id`) " +
                    "ON UPDATE NO ACTION ON DELETE CASCADE )",
            )
        }
    }

    val ALL: Array<Migration> =
        arrayOf(
            MIGRATION_1_2,
            MIGRATION_2_3,
            MIGRATION_3_4,
            MIGRATION_4_5,
            MIGRATION_5_6,
            MIGRATION_6_7,
        )
}
