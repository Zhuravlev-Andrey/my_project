package com.example.myapplication.data.local

import androidx.room.testing.MigrationTestHelper
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MigrationTest {
    @get:Rule
    val helper: MigrationTestHelper = MigrationTestHelper(
        InstrumentationRegistry.getInstrumentation(),
        AppDatabase::class.java,
    )

    @Test
    fun migrate1To2AddsSkipAndReplacementColumns() {
        helper.createDatabase(TEST_DB, 1).use { db ->
            db.execSQL(
                "INSERT INTO machine (id, name, base_weight_kg, note) VALUES (1, 'Жим', 7.0, NULL)",
            )
            db.execSQL(
                "INSERT INTO exercise (id, machine_id, name, technique, rest_seconds, " +
                    "progression_rule_id) VALUES (1, 1, 'Жим лёжа', NULL, 60, NULL)",
            )
            db.execSQL(
                "INSERT INTO plan (id, name, current_workout_id) VALUES (1, 'Фулбади', NULL)",
            )
            db.execSQL(
                "INSERT INTO workout (id, plan_id, name, position) VALUES (1, 1, 'A', 1)",
            )
            db.execSQL(
                "INSERT INTO session (id, workout_id, workout_name, started_at, finished_at, " +
                    "local_date) VALUES (1, 1, 'A', 1000, NULL, '2026-12-11')",
            )
            db.execSQL(
                "INSERT INTO session_exercise (id, session_id, exercise_id, position, " +
                    "exercise_name, description, status) VALUES (1, 1, 1, 1, 'Жим лёжа', NULL, NULL)",
            )
        }

        helper.runMigrationsAndValidate(
            TEST_DB,
            2,
            true,
            DatabaseMigrations.MIGRATION_1_2,
        ).use { db ->
            db.query("SELECT skipped, replaced_exercise_id FROM session_exercise WHERE id = 1")
                .use { cursor ->
                    cursor.moveToFirst()
                    assertEquals(0, cursor.getInt(0))
                    assertEquals(true, cursor.isNull(1))
                }
        }
    }

    @Test
    fun migrate2To3FlattensWorkoutsAndKeepsCatalog() {
        helper.createDatabase(TEST_DB, 2).use { db ->
            db.execSQL(
                "INSERT INTO machine (id, name, base_weight_kg, note) VALUES (1, 'Жим', 7.0, NULL)",
            )
            db.execSQL(
                "INSERT INTO exercise (id, machine_id, name, technique, rest_seconds, " +
                    "progression_rule_id) VALUES (1, 1, 'Жим лёжа', NULL, 60, NULL)",
            )
            db.execSQL(
                "INSERT INTO plan (id, name, current_workout_id) VALUES (1, 'Фулбади', NULL)",
            )
            db.execSQL(
                "INSERT INTO workout (id, plan_id, name, position) VALUES (1, 1, 'A', 1)",
            )
            db.execSQL(
                "INSERT INTO session (id, workout_id, workout_name, started_at, finished_at, " +
                    "local_date) VALUES (1, 1, 'A', 1000, NULL, '2026-12-11')",
            )
            db.execSQL(
                "INSERT INTO session_exercise (id, session_id, exercise_id, position, " +
                    "exercise_name, description, status) VALUES (1, 1, 1, 1, 'Жим лёжа', NULL, NULL)",
            )
            db.execSQL(
                "INSERT INTO session_set (id, session_exercise_id, set_number, kind, weight_kg, " +
                    "reps) VALUES (1, 1, 1, 'REQUIRED', 20.0, 8)",
            )
        }

        helper.runMigrationsAndValidate(
            TEST_DB,
            3,
            true,
            DatabaseMigrations.MIGRATION_2_3,
        ).use { db ->
            db.query("SELECT COUNT(*) FROM machine").use { cursor ->
                cursor.moveToFirst()
                assertEquals(1, cursor.getInt(0))
            }
            db.query("SELECT COUNT(*) FROM workout").use { cursor ->
                cursor.moveToFirst()
                assertEquals(0, cursor.getInt(0))
            }
            db.query("SELECT COUNT(*) FROM session").use { cursor ->
                cursor.moveToFirst()
                assertEquals(0, cursor.getInt(0))
            }
            db.query("SELECT COUNT(*) FROM app_state").use { cursor ->
                cursor.moveToFirst()
                assertEquals(0, cursor.getInt(0))
            }
        }
    }

    @Test
    fun migrate3To4StoresSingleTargetReps() {
        helper.createDatabase(TEST_DB, 3).use { db ->
            db.execSQL(
                "INSERT INTO machine (id, name, base_weight_kg, note) VALUES (1, 'Жим', 0.0, NULL)",
            )
            db.execSQL(
                "INSERT INTO exercise (id, machine_id, name, technique, rest_seconds, " +
                    "progression_rule_id) VALUES (1, 1, 'Жим лёжа', NULL, 60, 1)",
            )
            db.execSQL(
                "INSERT INTO progression_rule (id, name, successes_required) " +
                    "VALUES (1, 'Базовое', 2)",
            )
            db.execSQL(
                "INSERT INTO progression_rule_row (id, rule_id, set_number, percent, " +
                    "reps_min, reps_max, kind) VALUES (1, 1, 1, 100.0, 8, 10, 'CALCULATED')",
            )
            db.execSQL("INSERT INTO workout (id, name, position) VALUES (1, 'A', 1)")
            db.execSQL(
                "INSERT INTO session (id, workout_id, workout_name, started_at, finished_at, " +
                    "local_date) VALUES (1, 1, 'A', 1000, 2000, '2026-12-11')",
            )
            db.execSQL(
                "INSERT INTO session_exercise (id, session_id, exercise_id, position, " +
                    "exercise_name, description, status, skipped) " +
                    "VALUES (1, 1, 1, 1, 'Жим лёжа', NULL, 'ABOVE', 0)",
            )
            db.execSQL(
                "INSERT INTO session_set (id, session_exercise_id, progression_rule_row_id, " +
                    "set_number, kind, target_reps_min, target_reps_max, planned_percent, " +
                    "planned_weight_kg, weight_kg, reps) " +
                    "VALUES (1, 1, 1, 1, 'CALCULATED', 8, 10, 100.0, 100.0, 100.0, 9)",
            )
        }

        helper.runMigrationsAndValidate(
            TEST_DB,
            4,
            true,
            DatabaseMigrations.MIGRATION_3_4,
        ).use { db ->
            db.query("SELECT reps FROM progression_rule_row WHERE id = 1").use { cursor ->
                cursor.moveToFirst()
                assertEquals(8, cursor.getInt(0))
            }
            db.query(
                "SELECT target_reps, reps FROM session_set WHERE id = 1",
            ).use { cursor ->
                cursor.moveToFirst()
                assertEquals(8, cursor.getInt(0))
                assertEquals(9, cursor.getInt(1))
            }
        }
    }

    @Test
    fun migrate4To5KeepsSessionExerciseAndSet() {
        helper.createDatabase(TEST_DB, 4).use { db ->
            db.execSQL(
                "INSERT INTO machine (id, name, base_weight_kg, note) VALUES (1, 'Жим', 0.0, NULL)",
            )
            db.execSQL(
                "INSERT INTO exercise (id, machine_id, name, technique, rest_seconds, " +
                    "progression_rule_id) VALUES (1, 1, 'Жим лёжа', NULL, 60, NULL)",
            )
            db.execSQL("INSERT INTO workout (id, name, position) VALUES (1, 'A', 1)")
            db.execSQL(
                "INSERT INTO session (id, workout_id, workout_name, started_at, finished_at, " +
                    "local_date) VALUES (1, 1, 'A', 1000, 2000, '2026-12-18')",
            )
            db.execSQL(
                "INSERT INTO session_exercise (id, session_id, exercise_id, position, " +
                    "exercise_name, description, status, skipped) " +
                    "VALUES (1, 1, 1, 1, 'Жим лёжа', 'Описание', 'NORMAL', 0)",
            )
            db.execSQL(
                "INSERT INTO session_set (id, session_exercise_id, progression_rule_row_id, " +
                    "set_number, kind, target_reps, planned_percent, planned_weight_kg, " +
                    "weight_kg, reps) VALUES (1, 1, NULL, 1, 'REQUIRED', 8, 70.0, 70.0, 70.0, 8)",
            )
        }

        helper.runMigrationsAndValidate(
            TEST_DB,
            5,
            true,
            DatabaseMigrations.MIGRATION_4_5,
        ).use { db ->
            db.query(
                "SELECT workout_name, finished_at FROM session WHERE id = 1",
            ).use { cursor ->
                cursor.moveToFirst()
                assertEquals("A", cursor.getString(0))
                assertEquals(2000L, cursor.getLong(1))
            }
            db.query(
                "SELECT exercise_id, exercise_name, status FROM session_exercise WHERE id = 1",
            ).use { cursor ->
                cursor.moveToFirst()
                assertEquals(1L, cursor.getLong(0))
                assertEquals("Жим лёжа", cursor.getString(1))
                assertEquals("NORMAL", cursor.getString(2))
            }
            db.query(
                "SELECT weight_kg, reps FROM session_set WHERE id = 1",
            ).use { cursor ->
                cursor.moveToFirst()
                assertEquals(70.0, cursor.getDouble(0), 0.0001)
                assertEquals(8, cursor.getInt(1))
            }
        }
    }

    @Test
    fun migrate5To6DropsReplacedExerciseIdAndKeepsData() {
        helper.createDatabase(TEST_DB, 5).use { db ->
            db.execSQL(
                "INSERT INTO machine (id, name, base_weight_kg, note) VALUES (1, 'Жим', 0.0, NULL)",
            )
            db.execSQL(
                "INSERT INTO exercise (id, machine_id, name, technique, rest_seconds, " +
                    "progression_rule_id) VALUES (1, 1, 'Жим лёжа', NULL, 60, NULL)",
            )
            db.execSQL(
                "INSERT INTO exercise (id, machine_id, name, technique, rest_seconds, " +
                    "progression_rule_id) VALUES (2, 1, 'Тяга', NULL, 90, NULL)",
            )
            db.execSQL("INSERT INTO workout (id, name, position) VALUES (1, 'A', 1)")
            db.execSQL(
                "INSERT INTO session (id, workout_id, workout_name, started_at, finished_at, " +
                    "local_date) VALUES (1, 1, 'A', 1000, 2000, '2026-12-18')",
            )
            db.execSQL(
                "INSERT INTO session_exercise (id, session_id, exercise_id, " +
                    "replaced_exercise_id, position, exercise_name, description, status, skipped) " +
                    "VALUES (1, 1, 2, 1, 1, 'Тяга', 'Описание', 'NORMAL', 0)",
            )
            db.execSQL(
                "INSERT INTO session_set (id, session_exercise_id, progression_rule_row_id, " +
                    "set_number, kind, target_reps, planned_percent, planned_weight_kg, " +
                    "weight_kg, reps) VALUES (1, 1, NULL, 1, 'REQUIRED', 8, 70.0, 70.0, 70.0, 8)",
            )
        }

        helper.runMigrationsAndValidate(
            TEST_DB,
            6,
            true,
            DatabaseMigrations.MIGRATION_5_6,
        ).use { db ->
            val columns = mutableListOf<String>()
            db.query("PRAGMA table_info(`session_exercise`)").use { cursor ->
                val nameIndex = cursor.getColumnIndex("name")
                while (cursor.moveToNext()) {
                    columns += cursor.getString(nameIndex)
                }
            }
            assertFalse("replaced_exercise_id" in columns)
            db.query(
                "SELECT exercise_id, exercise_name, status, skipped " +
                    "FROM session_exercise WHERE id = 1",
            ).use { cursor ->
                cursor.moveToFirst()
                assertEquals(2L, cursor.getLong(0))
                assertEquals("Тяга", cursor.getString(1))
                assertEquals("NORMAL", cursor.getString(2))
                assertEquals(0, cursor.getInt(3))
            }
            db.query(
                "SELECT weight_kg, reps FROM session_set WHERE id = 1",
            ).use { cursor ->
                cursor.moveToFirst()
                assertEquals(70.0, cursor.getDouble(0), 0.0001)
                assertEquals(8, cursor.getInt(1))
            }
        }
    }

    @Test
    fun migrate6To7CreatesEmptyMachinePhotoAndKeepsData() {
        helper.createDatabase(TEST_DB, 6).use { db ->
            db.execSQL(
                "INSERT INTO machine (id, name, base_weight_kg, note) VALUES (1, 'Жим', 7.0, NULL)",
            )
            db.execSQL(
                "INSERT INTO weight_option (id, machine_id, value_kg, position) " +
                    "VALUES (1, 1, 20.0, 1)",
            )
        }

        helper.runMigrationsAndValidate(
            TEST_DB,
            7,
            true,
            DatabaseMigrations.MIGRATION_6_7,
        ).use { db ->
            db.query("SELECT name, base_weight_kg FROM machine WHERE id = 1").use { cursor ->
                cursor.moveToFirst()
                assertEquals("Жим", cursor.getString(0))
                assertEquals(7.0, cursor.getDouble(1), 0.0001)
            }
            db.query("SELECT value_kg FROM weight_option WHERE id = 1").use { cursor ->
                cursor.moveToFirst()
                assertEquals(20.0, cursor.getDouble(0), 0.0001)
            }
            db.query("SELECT COUNT(*) FROM machine_photo").use { cursor ->
                cursor.moveToFirst()
                assertEquals(0, cursor.getInt(0))
            }
        }
    }

    private companion object {
        const val TEST_DB = "migration-test"
    }
}
