package com.example.myapplication.domain.backup

data class BackupPreview(
    val totalRecords: Int,
)

interface BackupRepository {
    suspend fun exportToJson(): Result<String>

    suspend fun previewImport(json: String): Result<BackupPreview>

    suspend fun importFromJson(json: String): Result<Unit>
}
