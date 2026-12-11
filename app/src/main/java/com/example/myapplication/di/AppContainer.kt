package com.example.myapplication.di

import android.content.Context
import androidx.room.Room
import com.example.myapplication.data.catalog.ExerciseRepositoryImpl
import com.example.myapplication.data.catalog.MachineRepositoryImpl
import com.example.myapplication.data.catalog.ProgressionRuleRepositoryImpl
import com.example.myapplication.data.local.AppDatabase
import com.example.myapplication.data.local.DatabaseMigrations
import com.example.myapplication.domain.catalog.ExerciseRepository
import com.example.myapplication.domain.catalog.MachineRepository
import com.example.myapplication.domain.catalog.ProgressionRuleRepository

class AppContainer(context: Context) {
    private val database: AppDatabase by lazy {
        Room.databaseBuilder(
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

    val exerciseRepository: ExerciseRepository by lazy {
        ExerciseRepositoryImpl(database.exerciseDao())
    }

    val progressionRuleRepository: ProgressionRuleRepository by lazy {
        ProgressionRuleRepositoryImpl(database.progressionRuleDao())
    }

    private companion object {
        const val DATABASE_NAME = "workout.db"
    }
}
