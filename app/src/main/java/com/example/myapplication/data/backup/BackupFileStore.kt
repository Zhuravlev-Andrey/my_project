package com.example.myapplication.data.backup

import android.content.ContentResolver
import android.net.Uri
import java.io.IOException

class BackupFileStore(
    private val contentResolver: ContentResolver,
) {
    fun write(uri: Uri, json: String) {
        val stream = contentResolver.openOutputStream(uri, "wt")
            ?: throw IOException("Не удалось открыть файл для записи")
        stream.use { it.write(json.toByteArray(Charsets.UTF_8)) }
    }

    fun read(uri: Uri): String {
        val stream = contentResolver.openInputStream(uri)
            ?: throw IOException("Не удалось открыть файл для чтения")
        return stream.use { it.readBytes().toString(Charsets.UTF_8) }
    }
}
