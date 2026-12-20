package com.example.myapplication.domain.catalog

interface MachinePhotoProcessor {
    suspend fun process(raw: ByteArray): Result<ByteArray>
}
