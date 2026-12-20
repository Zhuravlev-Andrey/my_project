package com.example.myapplication.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.myapplication.data.local.dao.BackupDao
import com.example.myapplication.data.local.dao.ExerciseDao
import com.example.myapplication.data.local.dao.HistoryDao
import com.example.myapplication.data.local.dao.MachineDao
import com.example.myapplication.data.local.dao.ProgramDao
import com.example.myapplication.data.local.dao.ProgressionDao
import com.example.myapplication.data.local.dao.ProgressionRuleDao
import com.example.myapplication.data.local.dao.WorkoutDao
import com.example.myapplication.data.local.entity.BodyWeightEntity
import com.example.myapplication.data.local.entity.AppStateEntity
import com.example.myapplication.data.local.entity.ExerciseEntity
import com.example.myapplication.data.local.entity.ExerciseMaxEntity
import com.example.myapplication.data.local.entity.MachineEntity
import com.example.myapplication.data.local.entity.MachinePhotoEntity
import com.example.myapplication.data.local.entity.ProgressionRuleEntity
import com.example.myapplication.data.local.entity.ProgressionRuleRowEntity
import com.example.myapplication.data.local.entity.SessionEntity
import com.example.myapplication.data.local.entity.SessionExerciseEntity
import com.example.myapplication.data.local.entity.SessionSetEntity
import com.example.myapplication.data.local.entity.WeightOptionEntity
import com.example.myapplication.data.local.entity.WorkoutEntity
import com.example.myapplication.data.local.entity.WorkoutExerciseEntity

const val APP_DATABASE_VERSION = 7

@Database(
    entities = [
        MachineEntity::class,
        MachinePhotoEntity::class,
        WeightOptionEntity::class,
        ExerciseEntity::class,
        WorkoutEntity::class,
        AppStateEntity::class,
        WorkoutExerciseEntity::class,
        ProgressionRuleEntity::class,
        ProgressionRuleRowEntity::class,
        ExerciseMaxEntity::class,
        SessionEntity::class,
        SessionExerciseEntity::class,
        SessionSetEntity::class,
        BodyWeightEntity::class,
    ],
    version = APP_DATABASE_VERSION,
    exportSchema = true,
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun machineDao(): MachineDao
    abstract fun exerciseDao(): ExerciseDao
    abstract fun progressionRuleDao(): ProgressionRuleDao
    abstract fun progressionDao(): ProgressionDao
    abstract fun programDao(): ProgramDao
    abstract fun workoutDao(): WorkoutDao
    abstract fun historyDao(): HistoryDao
    abstract fun backupDao(): BackupDao
}
