package com.example.myapplication.data.backup

import android.graphics.BitmapFactory
import com.example.myapplication.data.local.APP_DATABASE_VERSION
import com.example.myapplication.data.local.AppDatabase
import com.example.myapplication.domain.backup.BackupPreview
import com.example.myapplication.domain.backup.BackupRepository
import com.example.myapplication.domain.progression.RecommendationRejectionStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class BackupRepositoryImpl(
    private val database: AppDatabase,
    private val appVersionName: String,
    private val rejectionStore: RecommendationRejectionStore,
    private val clock: () -> Long = { System.currentTimeMillis() },
) : BackupRepository {

    override suspend fun exportToJson(): Result<String> = runCatching {
        withContext(Dispatchers.IO) {
            val dao = database.backupDao()
            val file = BackupFile(
                formatVersion = BackupFormat.FORMAT_VERSION,
                exportedAt = BackupFormat.exportedAt(clock()),
                appVersionName = appVersionName,
                dbSchemaVersion = APP_DATABASE_VERSION,
                tables = BackupTables(
                    machine = dao.getMachines().map { it.toDto() },
                    weightOption = dao.getWeightOptions().map { it.toDto() },
                    exercise = dao.getExercises().map { it.toDto() },
                    workout = dao.getWorkouts().map { it.toDto() },
                    appState = dao.getAppStates().map { it.toDto() },
                    workoutExercise = dao.getWorkoutExercises().map { it.toDto() },
                    progressionRule = dao.getProgressionRules().map { it.toDto() },
                    progressionRuleRow = dao.getProgressionRuleRows().map { it.toDto() },
                    exerciseMax = dao.getExerciseMaxes().map { it.toDto() },
                    session = dao.getSessions().map { it.toDto() },
                    sessionExercise = dao.getSessionExercises().map { it.toDto() },
                    sessionSet = dao.getSessionSets().map { it.toDto() },
                    bodyWeight = dao.getBodyWeights().map { it.toDto() },
                    machinePhoto = dao.getMachinePhotos().map { it.toDto() },
                ),
            )
            BackupFormat.encode(file)
        }
    }

    override suspend fun previewImport(json: String): Result<BackupPreview> = runCatching {
        withContext(Dispatchers.IO) {
            val file = BackupFormat.parseAndValidate(json)
            validateDecodablePhotos(file.tables)
            BackupPreview(totalRecords = BackupFormat.totalRecords(file.tables))
        }
    }

    override suspend fun importFromJson(json: String): Result<Unit> = runCatching {
        withContext(Dispatchers.IO) {
            val tables = BackupFormat.parseAndValidate(json).tables
            validateDecodablePhotos(tables)
            database.backupDao().replaceAll(
                machines = tables.machine.map { it.toEntity() },
                weightOptions = tables.weightOption.map { it.toEntity() },
                exercises = tables.exercise.map { it.toEntity() },
                workouts = tables.workout.map { it.toEntity() },
                appStates = tables.appState.map { it.toEntity() },
                workoutExercises = tables.workoutExercise.map { it.toEntity() },
                progressionRules = tables.progressionRule.map { it.toEntity() },
                progressionRuleRows = tables.progressionRuleRow.map { it.toEntity() },
                exerciseMaxes = tables.exerciseMax.map { it.toEntity() },
                sessions = tables.session.map { it.toEntity() },
                sessionExercises = tables.sessionExercise.map { it.toEntity() },
                sessionSets = tables.sessionSet.map { it.toEntity() },
                bodyWeights = tables.bodyWeight.map { it.toEntity() },
                machinePhotos = tables.machinePhoto.orEmpty().map { it.toEntity() },
            )
            runCatching { rejectionStore.clearAll() }
            Unit
        }
    }

    private fun validateDecodablePhotos(tables: BackupTables) {
        tables.machinePhoto.orEmpty().forEach { photo ->
            val bytes = photo.decodeJpeg()
            val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size, options)
            if (options.outWidth <= 0 || options.outHeight <= 0) {
                throw BackupValidationException("Файл повреждён: некорректное фото")
            }
        }
    }
}
