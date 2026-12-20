package com.example.myapplication.di

import android.content.Context
import androidx.room.Room
import com.example.myapplication.data.backup.BackupFileStore
import com.example.myapplication.data.backup.BackupRepositoryImpl
import com.example.myapplication.data.catalog.AndroidMachinePhotoProcessor
import com.example.myapplication.data.catalog.ExerciseRepositoryImpl
import com.example.myapplication.data.catalog.MachineRepositoryImpl
import com.example.myapplication.data.catalog.ProgressionRuleRepositoryImpl
import com.example.myapplication.data.history.HistoryRepositoryImpl
import com.example.myapplication.data.local.AppDatabase
import com.example.myapplication.data.local.DatabaseMigrations
import com.example.myapplication.data.program.ProgramRepositoryImpl
import com.example.myapplication.data.progression.ProgressionRepositoryImpl
import com.example.myapplication.data.progression.SharedPreferencesRejectionStore
import com.example.myapplication.data.workout.WorkoutRepositoryImpl
import com.example.myapplication.domain.backup.BackupRepository
import com.example.myapplication.domain.catalog.ExerciseRepository
import com.example.myapplication.domain.catalog.MachinePhotoProcessor
import com.example.myapplication.domain.catalog.MachineRepository
import com.example.myapplication.domain.catalog.ProgressionRuleRepository
import com.example.myapplication.domain.history.HistoryRepository
import com.example.myapplication.domain.program.ProgramRepository
import com.example.myapplication.domain.progression.ProgressionRepository
import com.example.myapplication.domain.progression.RecommendationRejectionStore
import com.example.myapplication.domain.workout.WorkoutRepository

class AppContainer(
    context: Context,
    databaseOverride: AppDatabase? = null,
    rejectionStoreOverride: RecommendationRejectionStore? = null,
) {
    private val database: AppDatabase by lazy {
        databaseOverride ?: Room.databaseBuilder(
            context.applicationContext,
            AppDatabase::class.java,
            DATABASE_NAME,
        )
            .addMigrations(*DatabaseMigrations.ALL)
            .build()
    }

    val machineRepository: MachineRepository by lazy {
        MachineRepositoryImpl(database.machineDao())
    }

    val machinePhotoProcessor: MachinePhotoProcessor by lazy {
        AndroidMachinePhotoProcessor()
    }

    val exerciseRepository: ExerciseRepository by lazy {
        ExerciseRepositoryImpl(database.exerciseDao())
    }

    val progressionRuleRepository: ProgressionRuleRepository by lazy {
        ProgressionRuleRepositoryImpl(database.progressionRuleDao())
    }

    val programRepository: ProgramRepository by lazy {
        ProgramRepositoryImpl(database.programDao())
    }

    val workoutRepository: WorkoutRepository by lazy {
        WorkoutRepositoryImpl(
            workoutDao = database.workoutDao(),
            progressionRepository = progressionRepository,
        )
    }

    val historyRepository: HistoryRepository by lazy {
        HistoryRepositoryImpl(database.historyDao())
    }

    val backupRepository: BackupRepository by lazy {
        BackupRepositoryImpl(
            database = database,
            appVersionName = appVersionName(context),
            rejectionStore = rejectionStore,
        )
    }

    val backupFileStore by lazy {
        BackupFileStore(context.applicationContext.contentResolver)
    }

    private val rejectionStore by lazy {
        rejectionStoreOverride ?: SharedPreferencesRejectionStore(context)
    }

    val progressionRepository: ProgressionRepository by lazy {
        ProgressionRepositoryImpl(
            progressionDao = database.progressionDao(),
            historyRepository = historyRepository,
            rejectionStore = rejectionStore,
        )
    }

    @Suppress("DEPRECATION")
    private fun appVersionName(context: Context): String =
        runCatching {
            context.packageManager.getPackageInfo(context.packageName, 0).versionName
        }.getOrNull().orEmpty().ifEmpty { "1.0" }

    private companion object {
        const val DATABASE_NAME = "workout.db"
    }
}
