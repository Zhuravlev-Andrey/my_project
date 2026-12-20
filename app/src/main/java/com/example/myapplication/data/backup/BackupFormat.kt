package com.example.myapplication.data.backup

import com.example.myapplication.domain.model.ExerciseStatus
import com.example.myapplication.domain.model.SetKind
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

class BackupValidationException(message: String) : IllegalArgumentException(message)

object BackupFormat {
    const val FORMAT_VERSION = 2
    const val MAX_PHOTO_BYTES = 2 * 1024 * 1024

    private val json = Json {
        prettyPrint = true
        encodeDefaults = true
        ignoreUnknownKeys = true
    }

    fun exportedAt(millis: Long): String =
        SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US)
            .apply { timeZone = TimeZone.getTimeZone("UTC") }
            .format(Date(millis))

    fun encode(file: BackupFile): String = json.encodeToString(file)

    fun parseAndValidate(text: String): BackupFile {
        val file = try {
            json.decodeFromString<BackupFile>(text)
        } catch (_: Exception) {
            throw BackupValidationException("Файл повреждён или не является резервной копией")
        }
        validate(file)
        return file
    }

    fun validate(file: BackupFile) {
        val version = file.formatVersion
        when {
            version > FORMAT_VERSION ->
                throw BackupValidationException("Файл создан более новой версией приложения")

            version != 1 && version != FORMAT_VERSION ->
                throw BackupValidationException("Неподдерживаемая версия файла")
        }

        val tables = file.tables
        validateIds("machine", tables.machine.map { it.id })
        validateIds("weight_option", tables.weightOption.map { it.id })
        validateIds("exercise", tables.exercise.map { it.id })
        validateIds("workout", tables.workout.map { it.id })
        validateIds("workout_exercise", tables.workoutExercise.map { it.id })
        validateIds("progression_rule", tables.progressionRule.map { it.id })
        validateIds("progression_rule_row", tables.progressionRuleRow.map { it.id })
        validateIds("exercise_max", tables.exerciseMax.map { it.id })
        validateIds("session", tables.session.map { it.id })
        validateIds("session_exercise", tables.sessionExercise.map { it.id })
        validateIds("session_set", tables.sessionSet.map { it.id })
        validateIds("body_weight", tables.bodyWeight.map { it.id })

        val photos = if (version == 1) {
            if (!tables.machinePhoto.isNullOrEmpty()) integrityError()
            emptyList()
        } else {
            tables.machinePhoto ?: integrityError()
        }
        validateIds("machine_photo", photos.map { it.machineId })
        photos.forEach { photo -> validatePhoto(photo) }

        val machineIds = tables.machine.map { it.id }.toSet()
        if (photos.any { it.machineId !in machineIds }) integrityError()
        val workoutIds = tables.workout.map { it.id }.toSet()
        val ruleIds = tables.progressionRule.map { it.id }.toSet()
        val ruleRowIds = tables.progressionRuleRow.map { it.id }.toSet()
        val exerciseIds = tables.exercise.map { it.id }.toSet()
        val sessionIds = tables.session.map { it.id }.toSet()
        val sessionExerciseIds = tables.sessionExercise.map { it.id }.toSet()

        if (tables.weightOption.any { it.machineId !in machineIds }) integrityError()
        if (tables.progressionRuleRow.any { it.ruleId !in ruleIds }) integrityError()
        if (tables.exercise.any { it.machineId !in machineIds }) integrityError()
        if (tables.exercise.any { it.progressionRuleId != null && it.progressionRuleId !in ruleIds }) {
            integrityError()
        }
        if (tables.workoutExercise.any { it.workoutId !in workoutIds || it.exerciseId !in exerciseIds }) {
            integrityError()
        }
        if (tables.session.any { it.workoutId != null && it.workoutId !in workoutIds }) integrityError()
        if (tables.sessionExercise.any {
                it.sessionId !in sessionIds ||
                    (it.exerciseId != null && it.exerciseId !in exerciseIds)
            }
        ) {
            integrityError()
        }
        if (tables.sessionSet.any {
                it.sessionExerciseId !in sessionExerciseIds ||
                    (it.progressionRuleRowId != null && it.progressionRuleRowId !in ruleRowIds)
            }
        ) {
            integrityError()
        }
        if (tables.exerciseMax.any { it.exerciseId !in exerciseIds }) integrityError()
        if (tables.bodyWeight.any { it.sessionId != null && it.sessionId !in sessionIds }) integrityError()

        if (tables.appState.size > 1) {
            throw BackupValidationException("Файл повреждён: некорректное состояние приложения")
        }
        tables.appState.firstOrNull()?.let { state ->
            if (state.id != 1L) {
                throw BackupValidationException("Файл повреждён: некорректное состояние приложения")
            }
            if (state.currentWorkoutId != null && state.currentWorkoutId !in workoutIds) {
                throw BackupValidationException("Файл повреждён: некорректное состояние приложения")
            }
        }

        val knownKinds = SetKind.entries.map { it.code }.toSet()
        if (tables.progressionRuleRow.any { it.kind !in knownKinds }) {
            throw BackupValidationException("Файл повреждён: неизвестная роль подхода")
        }
        if (tables.sessionSet.any { it.kind !in knownKinds }) {
            throw BackupValidationException("Файл повреждён: неизвестная роль подхода")
        }
        val knownStatuses = ExerciseStatus.entries.map { it.code }.toSet()
        if (tables.sessionExercise.any { it.status != null && it.status !in knownStatuses }) {
            throw BackupValidationException("Файл повреждён: неизвестный статус упражнения")
        }
    }

    fun totalRecords(tables: BackupTables): Int =
        tables.machine.size + tables.weightOption.size + tables.exercise.size +
            tables.workout.size + tables.appState.size + tables.workoutExercise.size +
            tables.progressionRule.size + tables.progressionRuleRow.size +
            tables.exerciseMax.size + tables.session.size + tables.sessionExercise.size +
            tables.sessionSet.size + tables.bodyWeight.size +
            tables.machinePhoto.orEmpty().size

    private fun validatePhoto(photo: MachinePhotoDto) {
        val bytes = try {
            photo.decodeJpeg()
        } catch (_: IllegalArgumentException) {
            throw BackupValidationException("Файл повреждён: некорректное фото")
        }
        if (bytes.isEmpty() || bytes.size > MAX_PHOTO_BYTES) {
            throw BackupValidationException("Файл повреждён: некорректное фото")
        }
    }

    private fun validateIds(table: String, ids: List<Long>) {
        if (ids.size != ids.toSet().size) {
            throw BackupValidationException("Файл повреждён: повторяющиеся идентификаторы ($table)")
        }
    }

    private fun integrityError(): Nothing {
        throw BackupValidationException("Файл повреждён: нарушена целостность данных")
    }
}
