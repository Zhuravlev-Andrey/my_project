package com.example.myapplication.data.backup

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.myapplication.data.local.AppDatabase
import com.example.myapplication.data.local.entity.MachineEntity
import com.example.myapplication.domain.progression.RecommendationRejectionStore
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class BackupRepositoryTest {
    private lateinit var database: AppDatabase
    private lateinit var rejectionStore: FakeRejectionStore
    private lateinit var repository: BackupRepositoryImpl

    private class FakeRejectionStore : RecommendationRejectionStore {
        private val rejected = mutableMapOf<Long, Long>()
        var clearCalls = 0

        override fun lastRejectedAt(exerciseId: Long): Long? = rejected[exerciseId]

        override fun markRejected(exerciseId: Long, atMillis: Long) {
            rejected[exerciseId] = atMillis
        }

        override fun clearAll() {
            clearCalls += 1
            rejected.clear()
        }
    }

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).build()
        rejectionStore = FakeRejectionStore()
        repository = BackupRepositoryImpl(
            database = database,
            appVersionName = "1.0",
            rejectionStore = rejectionStore,
            clock = { FIXED_MILLIS },
        )
    }

    @After
    fun tearDown() {
        database.close()
    }

    private fun seedAllTables() {
        val db = database.openHelper.writableDatabase
        db.execSQL(
            "INSERT INTO machine (id, name, base_weight_kg, note) " +
                "VALUES (1, 'Жим', 0, NULL)",
        )
        db.execSQL(
            "INSERT INTO progression_rule (id, name, successes_required) " +
                "VALUES (1, 'Базовое', 2)",
        )
        db.execSQL(
            "INSERT INTO progression_rule_row (id, rule_id, set_number, percent, reps, kind) " +
                "VALUES (1, 1, 1, 100.0, 8, 'CALCULATED')",
        )
        db.execSQL(
            "INSERT INTO weight_option (id, machine_id, value_kg, position) " +
                "VALUES (1, 1, 40.0, 1)",
        )
        db.execSQL(
            "INSERT INTO exercise (id, machine_id, name, technique, rest_seconds, " +
                "progression_rule_id) VALUES (1, 1, 'Жим лёжа', 'Техника', 60, 1)",
        )
        db.execSQL("INSERT INTO workout (id, name, position) VALUES (1, 'A', 1)")
        db.execSQL("INSERT INTO app_state (id, current_workout_id) VALUES (1, 1)")
        db.execSQL(
            "INSERT INTO workout_exercise (id, workout_id, exercise_id, position) " +
                "VALUES (1, 1, 1, 1)",
        )
        db.execSQL(
            "INSERT INTO session (id, workout_id, workout_name, started_at, finished_at, " +
                "local_date) VALUES (1, 1, 'A', 1000, 2000, '2026-12-20')",
        )
        db.execSQL(
            "INSERT INTO session_exercise (id, session_id, exercise_id, position, " +
                "exercise_name, description, status, skipped) " +
                "VALUES (1, 1, 1, 1, 'Жим лёжа', NULL, 'NORMAL', 0)",
        )
        db.execSQL(
            "INSERT INTO session_set (id, session_exercise_id, progression_rule_row_id, " +
                "set_number, kind, target_reps, planned_percent, planned_weight_kg, " +
                "weight_kg, reps) VALUES (1, 1, 1, 1, 'CALCULATED', 8, 100.0, 40.0, 40.0, 8)",
        )
        db.execSQL(
            "INSERT INTO exercise_max (id, exercise_id, weight_kg, grid_position, set_on) " +
                "VALUES (1, 1, 40.0, 1, 2000)",
        )
        db.execSQL(
            "INSERT INTO body_weight (id, session_id, weight_kg, local_date) " +
                "VALUES (1, 1, 80.0, '2026-12-20')",
        )
    }

    @Test
    fun exportContainsAllTablesAndImportReplacesDataAtomically() = runBlocking {
        seedAllTables()
        val exported = repository.exportToJson().getOrThrow()
        val file = BackupFormat.parseAndValidate(exported)

        assertEquals(1, file.formatVersion)
        assertEquals("2026-12-20T12:00:00Z", file.exportedAt)
        assertEquals("1.0", file.appVersionName)
        assertEquals(6, file.dbSchemaVersion)
        assertEquals(1, file.tables.machine.size)
        assertEquals(1, file.tables.weightOption.size)
        assertEquals(1, file.tables.exercise.size)
        assertEquals(1, file.tables.workout.size)
        assertEquals(1, file.tables.appState.size)
        assertEquals(1, file.tables.workoutExercise.size)
        assertEquals(1, file.tables.progressionRule.size)
        assertEquals(1, file.tables.progressionRuleRow.size)
        assertEquals(1, file.tables.exerciseMax.size)
        assertEquals(1, file.tables.session.size)
        assertEquals(1, file.tables.sessionExercise.size)
        assertEquals(1, file.tables.sessionSet.size)
        assertEquals(1, file.tables.bodyWeight.size)

        val db = database.openHelper.writableDatabase
        db.execSQL("UPDATE machine SET name = 'Изменено' WHERE id = 1")
        db.execSQL(
            "INSERT INTO body_weight (id, session_id, weight_kg, local_date) " +
                "VALUES (2, 1, 81.0, '2026-12-21')",
        )
        rejectionStore.markRejected(1, 1000)

        val preview = repository.previewImport(exported).getOrThrow()
        assertEquals(13, preview.totalRecords)

        repository.importFromJson(exported).getOrThrow()

        val dao = database.backupDao()
        assertEquals("Жим", dao.getMachines().single().name)
        assertEquals(1, dao.getBodyWeights().size)
        assertNull(rejectionStore.lastRejectedAt(1))
        assertEquals(1, rejectionStore.clearCalls)

        val newId = database.machineDao().insert(
            MachineEntity(name = "Новый", baseWeightKg = 0.0),
        )
        assertTrue("Новый id должен быть больше импортированного", newId > 1)
    }

    @Test
    fun importRollsBackOnConstraintFailure() = runBlocking {
        database.openHelper.writableDatabase.execSQL(
            "INSERT INTO machine (id, name, base_weight_kg, note) " +
                "VALUES (1, 'Исходный', 0, NULL)",
        )
        rejectionStore.markRejected(1, 1000)
        val backup = BackupFile(
            formatVersion = BackupFormat.FORMAT_VERSION,
            exportedAt = "2026-12-20T12:00:00Z",
            appVersionName = "1.0",
            dbSchemaVersion = 6,
            tables = BackupTables(
                machine = listOf(
                    MachineDto(id = 5, name = "Новый", baseWeightKg = 0.0, note = null),
                ),
                weightOption = emptyList(),
                exercise = emptyList(),
                workout = emptyList(),
                appState = emptyList(),
                workoutExercise = emptyList(),
                progressionRule = listOf(
                    ProgressionRuleDto(id = 1, name = "Дубль", successesRequired = 1),
                    ProgressionRuleDto(id = 2, name = "Дубль", successesRequired = 1),
                ),
                progressionRuleRow = emptyList(),
                exerciseMax = emptyList(),
                session = emptyList(),
                sessionExercise = emptyList(),
                sessionSet = emptyList(),
                bodyWeight = emptyList(),
            ),
        )

        val result = repository.importFromJson(BackupFormat.encode(backup))

        assertTrue(result.isFailure)
        assertEquals(
            "Исходный",
            database.backupDao().getMachines().single().name,
        )
        assertEquals(1, database.backupDao().getMachines().single().id)
        assertEquals(0, rejectionStore.clearCalls)
        assertEquals(1000L, rejectionStore.lastRejectedAt(1))
    }

    private companion object {
        const val FIXED_MILLIS = 1_797_768_000_000L
    }
}
