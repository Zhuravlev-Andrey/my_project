package com.example.myapplication.data.backup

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
import com.example.myapplication.domain.model.ExerciseStatus
import com.example.myapplication.domain.model.SetKind
import kotlin.io.encoding.Base64
import kotlin.io.encoding.ExperimentalEncodingApi

fun MachineEntity.toDto() = MachineDto(id, name, baseWeightKg, note)
fun MachineDto.toEntity() = MachineEntity(id, name, baseWeightKg, note)

@OptIn(ExperimentalEncodingApi::class)
fun MachinePhotoEntity.toDto() = MachinePhotoDto(
    machineId = machineId,
    jpegBase64 = Base64.Default.encode(jpeg),
)

fun MachinePhotoDto.toEntity() = MachinePhotoEntity(
    machineId = machineId,
    jpeg = decodeJpeg(),
)

@OptIn(ExperimentalEncodingApi::class)
internal fun MachinePhotoDto.decodeJpeg(): ByteArray = Base64.Default.decode(jpegBase64)

fun WeightOptionEntity.toDto() = WeightOptionDto(id, machineId, valueKg, position)
fun WeightOptionDto.toEntity() = WeightOptionEntity(id, machineId, valueKg, position)

fun ExerciseEntity.toDto() = ExerciseDto(id, machineId, name, technique, restSeconds, progressionRuleId)
fun ExerciseDto.toEntity() = ExerciseEntity(id, machineId, name, technique, restSeconds, progressionRuleId)

fun WorkoutEntity.toDto() = WorkoutDto(id, name, position)
fun WorkoutDto.toEntity() = WorkoutEntity(id, name, position)

fun AppStateEntity.toDto() = AppStateDto(id, currentWorkoutId)
fun AppStateDto.toEntity() = AppStateEntity(id, currentWorkoutId)

fun WorkoutExerciseEntity.toDto() = WorkoutExerciseDto(id, workoutId, exerciseId, position)
fun WorkoutExerciseDto.toEntity() = WorkoutExerciseEntity(id, workoutId, exerciseId, position)

fun ProgressionRuleEntity.toDto() = ProgressionRuleDto(id, name, successesRequired)
fun ProgressionRuleDto.toEntity() = ProgressionRuleEntity(id, name, successesRequired)

fun ProgressionRuleRowEntity.toDto() = ProgressionRuleRowDto(
    id = id,
    ruleId = ruleId,
    setNumber = setNumber,
    percent = percent,
    reps = reps,
    kind = kind.code,
)
fun ProgressionRuleRowDto.toEntity() = ProgressionRuleRowEntity(
    id = id,
    ruleId = ruleId,
    setNumber = setNumber,
    percent = percent,
    reps = reps,
    kind = SetKind.fromCode(kind),
)

fun ExerciseMaxEntity.toDto() = ExerciseMaxDto(id, exerciseId, weightKg, gridPosition, setOn)
fun ExerciseMaxDto.toEntity() = ExerciseMaxEntity(id, exerciseId, weightKg, gridPosition, setOn)

fun SessionEntity.toDto() = SessionDto(
    id = id,
    workoutId = workoutId,
    workoutName = workoutName,
    startedAt = startedAt,
    finishedAt = finishedAt,
    localDate = localDate,
)
fun SessionDto.toEntity() = SessionEntity(
    id = id,
    workoutId = workoutId,
    workoutName = workoutName,
    startedAt = startedAt,
    finishedAt = finishedAt,
    localDate = localDate,
)

fun SessionExerciseEntity.toDto() = SessionExerciseDto(
    id = id,
    sessionId = sessionId,
    exerciseId = exerciseId,
    position = position,
    exerciseName = exerciseName,
    description = description,
    status = status?.code,
    skipped = skipped,
)
fun SessionExerciseDto.toEntity() = SessionExerciseEntity(
    id = id,
    sessionId = sessionId,
    exerciseId = exerciseId,
    position = position,
    exerciseName = exerciseName,
    description = description,
    status = status?.let(ExerciseStatus::fromCode),
    skipped = skipped,
)

fun SessionSetEntity.toDto() = SessionSetDto(
    id = id,
    sessionExerciseId = sessionExerciseId,
    progressionRuleRowId = progressionRuleRowId,
    setNumber = setNumber,
    kind = kind.code,
    targetReps = targetReps,
    plannedPercent = plannedPercent,
    plannedWeightKg = plannedWeightKg,
    weightKg = weightKg,
    reps = reps,
)
fun SessionSetDto.toEntity() = SessionSetEntity(
    id = id,
    sessionExerciseId = sessionExerciseId,
    progressionRuleRowId = progressionRuleRowId,
    setNumber = setNumber,
    kind = SetKind.fromCode(kind),
    targetReps = targetReps,
    plannedPercent = plannedPercent,
    plannedWeightKg = plannedWeightKg,
    weightKg = weightKg,
    reps = reps,
)

fun BodyWeightEntity.toDto() = BodyWeightDto(id, sessionId, weightKg, localDate)
fun BodyWeightDto.toEntity() = BodyWeightEntity(id, sessionId, weightKg, localDate)
