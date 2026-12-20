package com.example.myapplication.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.example.myapplication.data.local.entity.AppStateEntity
import com.example.myapplication.data.local.entity.BodyWeightEntity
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

@Dao
abstract class BackupDao {
    @Query("SELECT * FROM machine ORDER BY id")
    abstract suspend fun getMachines(): List<MachineEntity>

    @Query("SELECT * FROM weight_option ORDER BY id")
    abstract suspend fun getWeightOptions(): List<WeightOptionEntity>

    @Query("SELECT * FROM exercise ORDER BY id")
    abstract suspend fun getExercises(): List<ExerciseEntity>

    @Query("SELECT * FROM workout ORDER BY id")
    abstract suspend fun getWorkouts(): List<WorkoutEntity>

    @Query("SELECT * FROM app_state ORDER BY id")
    abstract suspend fun getAppStates(): List<AppStateEntity>

    @Query("SELECT * FROM workout_exercise ORDER BY id")
    abstract suspend fun getWorkoutExercises(): List<WorkoutExerciseEntity>

    @Query("SELECT * FROM progression_rule ORDER BY id")
    abstract suspend fun getProgressionRules(): List<ProgressionRuleEntity>

    @Query("SELECT * FROM progression_rule_row ORDER BY id")
    abstract suspend fun getProgressionRuleRows(): List<ProgressionRuleRowEntity>

    @Query("SELECT * FROM exercise_max ORDER BY id")
    abstract suspend fun getExerciseMaxes(): List<ExerciseMaxEntity>

    @Query("SELECT * FROM session ORDER BY id")
    abstract suspend fun getSessions(): List<SessionEntity>

    @Query("SELECT * FROM session_exercise ORDER BY id")
    abstract suspend fun getSessionExercises(): List<SessionExerciseEntity>

    @Query("SELECT * FROM session_set ORDER BY id")
    abstract suspend fun getSessionSets(): List<SessionSetEntity>

    @Query("SELECT * FROM body_weight ORDER BY id")
    abstract suspend fun getBodyWeights(): List<BodyWeightEntity>

    @Query("SELECT * FROM machine_photo ORDER BY machine_id")
    abstract suspend fun getMachinePhotos(): List<MachinePhotoEntity>

    @Query("DELETE FROM machine_photo")
    protected abstract suspend fun deleteMachinePhotos()

    @Query("DELETE FROM body_weight")
    protected abstract suspend fun deleteBodyWeights()

    @Query("DELETE FROM session_set")
    protected abstract suspend fun deleteSessionSets()

    @Query("DELETE FROM session_exercise")
    protected abstract suspend fun deleteSessionExercises()

    @Query("DELETE FROM session")
    protected abstract suspend fun deleteSessions()

    @Query("DELETE FROM exercise_max")
    protected abstract suspend fun deleteExerciseMaxes()

    @Query("DELETE FROM workout_exercise")
    protected abstract suspend fun deleteWorkoutExercises()

    @Query("DELETE FROM app_state")
    protected abstract suspend fun deleteAppStates()

    @Query("DELETE FROM exercise")
    protected abstract suspend fun deleteExercises()

    @Query("DELETE FROM weight_option")
    protected abstract suspend fun deleteWeightOptions()

    @Query("DELETE FROM progression_rule_row")
    protected abstract suspend fun deleteProgressionRuleRows()

    @Query("DELETE FROM progression_rule")
    protected abstract suspend fun deleteProgressionRules()

    @Query("DELETE FROM machine")
    protected abstract suspend fun deleteMachines()

    @Query("DELETE FROM workout")
    protected abstract suspend fun deleteWorkouts()

    @Insert(onConflict = OnConflictStrategy.ABORT)
    protected abstract suspend fun insertMachines(items: List<MachineEntity>)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    protected abstract suspend fun insertWeightOptions(items: List<WeightOptionEntity>)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    protected abstract suspend fun insertExercises(items: List<ExerciseEntity>)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    protected abstract suspend fun insertWorkouts(items: List<WorkoutEntity>)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    protected abstract suspend fun insertAppStates(items: List<AppStateEntity>)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    protected abstract suspend fun insertWorkoutExercises(items: List<WorkoutExerciseEntity>)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    protected abstract suspend fun insertProgressionRules(items: List<ProgressionRuleEntity>)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    protected abstract suspend fun insertProgressionRuleRows(items: List<ProgressionRuleRowEntity>)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    protected abstract suspend fun insertExerciseMaxes(items: List<ExerciseMaxEntity>)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    protected abstract suspend fun insertSessions(items: List<SessionEntity>)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    protected abstract suspend fun insertSessionExercises(items: List<SessionExerciseEntity>)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    protected abstract suspend fun insertSessionSets(items: List<SessionSetEntity>)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    protected abstract suspend fun insertBodyWeights(items: List<BodyWeightEntity>)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    protected abstract suspend fun insertMachinePhotos(items: List<MachinePhotoEntity>)

    @Query(
        "DELETE FROM sqlite_sequence WHERE name IN (" +
            "'machine', 'weight_option', 'exercise', 'workout', 'workout_exercise', " +
            "'progression_rule', 'progression_rule_row', 'exercise_max', 'session', " +
            "'session_exercise', 'session_set', 'body_weight')",
    )
    protected abstract suspend fun resetSequences()

    @Transaction
    open suspend fun replaceAll(
        machines: List<MachineEntity>,
        weightOptions: List<WeightOptionEntity>,
        exercises: List<ExerciseEntity>,
        workouts: List<WorkoutEntity>,
        appStates: List<AppStateEntity>,
        workoutExercises: List<WorkoutExerciseEntity>,
        progressionRules: List<ProgressionRuleEntity>,
        progressionRuleRows: List<ProgressionRuleRowEntity>,
        exerciseMaxes: List<ExerciseMaxEntity>,
        sessions: List<SessionEntity>,
        sessionExercises: List<SessionExerciseEntity>,
        sessionSets: List<SessionSetEntity>,
        bodyWeights: List<BodyWeightEntity>,
        machinePhotos: List<MachinePhotoEntity> = emptyList(),
    ) {
        deleteBodyWeights()
        deleteSessionSets()
        deleteSessionExercises()
        deleteSessions()
        deleteExerciseMaxes()
        deleteWorkoutExercises()
        deleteAppStates()
        deleteExercises()
        deleteWeightOptions()
        deleteProgressionRuleRows()
        deleteProgressionRules()
        deleteMachinePhotos()
        deleteMachines()
        deleteWorkouts()

        insertMachines(machines)
        insertMachinePhotos(machinePhotos)
        insertProgressionRules(progressionRules)
        insertProgressionRuleRows(progressionRuleRows)
        insertWeightOptions(weightOptions)
        insertExercises(exercises)
        insertWorkouts(workouts)
        insertAppStates(appStates)
        insertWorkoutExercises(workoutExercises)
        insertSessions(sessions)
        insertSessionExercises(sessionExercises)
        insertSessionSets(sessionSets)
        insertExerciseMaxes(exerciseMaxes)
        insertBodyWeights(bodyWeights)
        resetSequences()
    }
}
