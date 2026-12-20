package com.example.myapplication

import com.example.myapplication.data.backup.AppStateDto
import com.example.myapplication.data.backup.BackupFormat
import com.example.myapplication.data.backup.BackupFileNames
import com.example.myapplication.data.backup.BackupValidationException
import com.example.myapplication.data.backup.MachinePhotoDto
import kotlin.io.encoding.Base64
import kotlin.io.encoding.ExperimentalEncodingApi
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

class BackupFormatTest {
    private val referenceJson = """
        {
          "formatVersion": 1,
          "exportedAt": "2026-12-20T12:00:00Z",
          "appVersionName": "1.0",
          "dbSchemaVersion": 6,
          "tables": {
            "machine": [
              {"id": 1, "name": "Жим", "baseWeightKg": 0.0, "note": null}
            ],
            "weight_option": [
              {"id": 1, "machineId": 1, "valueKg": 40.0, "position": 1}
            ],
            "exercise": [
              {
                "id": 1,
                "machineId": 1,
                "name": "Жим лёжа",
                "technique": null,
                "restSeconds": 60,
                "progressionRuleId": 1
              }
            ],
            "workout": [
              {"id": 1, "name": "A", "position": 1}
            ],
            "app_state": [
              {"id": 1, "currentWorkoutId": 1}
            ],
            "workout_exercise": [
              {"id": 1, "workoutId": 1, "exerciseId": 1, "position": 1}
            ],
            "progression_rule": [
              {"id": 1, "name": "Базовое", "successesRequired": 2}
            ],
            "progression_rule_row": [
              {"id": 1, "ruleId": 1, "setNumber": 1, "percent": 100.0, "reps": 8, "kind": "CALCULATED"}
            ],
            "exercise_max": [
              {"id": 1, "exerciseId": 1, "weightKg": 40.0, "gridPosition": 2, "setOn": 2000}
            ],
            "session": [
              {
                "id": 1,
                "workoutId": 1,
                "workoutName": "A",
                "startedAt": 1000,
                "finishedAt": 2000,
                "localDate": "2026-12-20"
              }
            ],
            "session_exercise": [
              {
                "id": 1,
                "sessionId": 1,
                "exerciseId": 1,
                "position": 1,
                "exerciseName": "Жим лёжа",
                "description": null,
                "status": "NORMAL",
                "skipped": false
              }
            ],
            "session_set": [
              {
                "id": 1,
                "sessionExerciseId": 1,
                "progressionRuleRowId": 1,
                "setNumber": 1,
                "kind": "CALCULATED",
                "targetReps": 8,
                "plannedPercent": 100.0,
                "plannedWeightKg": 40.0,
                "weightKg": 40.0,
                "reps": 8
              }
            ],
            "body_weight": [
              {"id": 1, "sessionId": 1, "weightKg": 80.0, "localDate": "2026-12-20"}
            ]
          }
        }
    """.trimIndent()

    private fun v2JsonWithPhoto(jpegBase64: String = "AQID"): String =
        referenceJson
            .replace("\"formatVersion\": 1", "\"formatVersion\": 2")
            .replace(
                "\"body_weight\": [",
                "\"machine_photo\": [{\"machineId\": 1, \"jpegBase64\": \"$jpegBase64\"}],\n" +
                    "            \"body_weight\": [",
            )

    private fun assertValidationError(expectedMessage: String? = null, block: () -> Unit) {
        try {
            block()
            fail("Ожидалась ошибка валидации")
        } catch (error: BackupValidationException) {
            if (expectedMessage != null) {
                assertEquals(expectedMessage, error.message)
            }
        }
    }

    @Test
    fun parsesAndEncodesReferenceV1JsonWithoutPhotos() {
        val file = BackupFormat.parseAndValidate(referenceJson)
        val encoded = BackupFormat.encode(file)

        assertEquals(1, file.formatVersion)
        assertEquals("2026-12-20T12:00:00Z", file.exportedAt)
        assertEquals("1.0", file.appVersionName)
        assertEquals(6, file.dbSchemaVersion)
        assertEquals(13, BackupFormat.totalRecords(file.tables))
        assertEquals(file, BackupFormat.parseAndValidate(encoded))
        assertTrue(encoded.contains("\"baseWeightKg\""))
        assertTrue(encoded.contains("\"progressionRuleId\""))
        assertTrue(encoded.contains("\"weight_option\""))
        assertTrue(encoded.contains("\"workout_exercise\""))
    }

    @Test
    fun parsesAndEncodesV2JsonWithPhotoAndCountsPhotoRecord() {
        val file = BackupFormat.parseAndValidate(v2JsonWithPhoto())
        val encoded = BackupFormat.encode(file)

        assertEquals(2, file.formatVersion)
        assertEquals(1, file.tables.machinePhoto?.size)
        assertEquals("AQID", file.tables.machinePhoto?.single()?.jpegBase64)
        assertEquals(14, BackupFormat.totalRecords(file.tables))
        assertEquals(file, BackupFormat.parseAndValidate(encoded))
        assertTrue(encoded.contains("\"machine_photo\""))
        assertTrue(encoded.contains("\"jpegBase64\""))
    }

    @Test
    fun v2RequiresMachinePhotoListAndV1RejectsNonEmptyList() {
        val v2WithoutList = referenceJson.replace("\"formatVersion\": 1", "\"formatVersion\": 2")
        assertValidationError("Файл повреждён: нарушена целостность данных") {
            BackupFormat.parseAndValidate(v2WithoutList)
        }
        val v1WithList = v2JsonWithPhoto().replace("\"formatVersion\": 2", "\"formatVersion\": 1")
        assertValidationError("Файл повреждён: нарушена целостность данных") {
            BackupFormat.parseAndValidate(v1WithList)
        }
    }

    @Test
    fun rejectsInvalidPhotoBase64ForeignKeyDuplicateAndTooLargePhoto() {
        assertValidationError("Файл повреждён: некорректное фото") {
            BackupFormat.parseAndValidate(v2JsonWithPhoto("%%%"))
        }
        val file = BackupFormat.parseAndValidate(v2JsonWithPhoto())
        val missingMachine = file.copy(
            tables = file.tables.copy(
                machinePhoto = listOf(MachinePhotoDto(machineId = 99, jpegBase64 = "AQID")),
            ),
        )
        assertValidationError("Файл повреждён: нарушена целостность данных") {
            BackupFormat.parseAndValidate(BackupFormat.encode(missingMachine))
        }
        val duplicate = file.copy(
            tables = file.tables.copy(
                machinePhoto = listOf(
                    MachinePhotoDto(machineId = 1, jpegBase64 = "AQID"),
                    MachinePhotoDto(machineId = 1, jpegBase64 = "AQID"),
                ),
            ),
        )
        assertValidationError("Файл повреждён: повторяющиеся идентификаторы (machine_photo)") {
            BackupFormat.parseAndValidate(BackupFormat.encode(duplicate))
        }
    }

    @OptIn(ExperimentalEncodingApi::class)
    @Test
    fun rejectsPhotoLargerThanTwoMegabytes() {
        val tooLarge = Base64.Default.encode(ByteArray(BackupFormat.MAX_PHOTO_BYTES + 1))
        assertValidationError("Файл повреждён: некорректное фото") {
            BackupFormat.parseAndValidate(
                v2JsonWithPhoto(tooLarge),
            )
        }
    }

    @Test
    fun rejectsBrokenJson() {
        assertValidationError("Файл повреждён или не является резервной копией") {
            BackupFormat.parseAndValidate("{not json")
        }
    }

    @Test
    fun rejectsFileWithoutTables() {
        assertValidationError("Файл повреждён или не является резервной копией") {
            BackupFormat.parseAndValidate(
                """{"formatVersion":1,"exportedAt":"x","appVersionName":"1.0","dbSchemaVersion":6,"tables":{}}""",
            )
        }
    }

    @Test
    fun rejectsNewerFormatVersionWithSpecialMessage() {
        val newer = referenceJson.replace("\"formatVersion\": 1", "\"formatVersion\": 3")
        assertValidationError("Файл создан более новой версией приложения") {
            BackupFormat.parseAndValidate(newer)
        }
    }

    @Test
    fun rejectsUnsupportedOldFormatVersion() {
        val old = referenceJson.replace("\"formatVersion\": 1", "\"formatVersion\": 0")
        assertValidationError("Неподдерживаемая версия файла") {
            BackupFormat.parseAndValidate(old)
        }
    }

    @Test
    fun rejectsBrokenForeignKeys() {
        val file = BackupFormat.parseAndValidate(referenceJson)
        val broken = file.copy(
            tables = file.tables.copy(
                exercise = file.tables.exercise.map { it.copy(machineId = 99) },
            ),
        )
        assertValidationError("Файл повреждён: нарушена целостность данных") {
            BackupFormat.parseAndValidate(BackupFormat.encode(broken))
        }
    }

    @Test
    fun rejectsInvalidAppState() {
        val file = BackupFormat.parseAndValidate(referenceJson)
        val wrongId = file.copy(
            tables = file.tables.copy(
                appState = listOf(AppStateDto(id = 2, currentWorkoutId = 1)),
            ),
        )
        assertValidationError("Файл повреждён: некорректное состояние приложения") {
            BackupFormat.parseAndValidate(BackupFormat.encode(wrongId))
        }

        val danglingWorkout = file.copy(
            tables = file.tables.copy(
                appState = listOf(AppStateDto(id = 1, currentWorkoutId = 99)),
            ),
        )
        assertValidationError("Файл повреждён: некорректное состояние приложения") {
            BackupFormat.parseAndValidate(BackupFormat.encode(danglingWorkout))
        }

        val twoRows = file.copy(
            tables = file.tables.copy(
                appState = listOf(
                    AppStateDto(id = 1, currentWorkoutId = 1),
                    AppStateDto(id = 1, currentWorkoutId = 1),
                ),
            ),
        )
        assertValidationError("Файл повреждён: некорректное состояние приложения") {
            BackupFormat.parseAndValidate(BackupFormat.encode(twoRows))
        }
    }

    @Test
    fun rejectsUnknownSetKind() {
        val file = BackupFormat.parseAndValidate(referenceJson)
        val broken = file.copy(
            tables = file.tables.copy(
                progressionRuleRow = file.tables.progressionRuleRow.map {
                    it.copy(kind = "UNKNOWN")
                },
            ),
        )
        assertValidationError("Файл повреждён: неизвестная роль подхода") {
            BackupFormat.parseAndValidate(BackupFormat.encode(broken))
        }
    }

    @Test
    fun defaultFileNameHasTimestampPattern() {
        val name = BackupFileNames.defaultName(0L)
        assertTrue(Regex("workout-backup-\\d{8}-\\d{4}\\.json").matches(name))
    }

    @Test
    fun exportedAtIsUtcIso8601() {
        assertEquals("1970-01-01T00:00:00Z", BackupFormat.exportedAt(0L))
    }
}
