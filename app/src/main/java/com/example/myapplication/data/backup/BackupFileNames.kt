package com.example.myapplication.data.backup

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object BackupFileNames {
    fun defaultName(millis: Long = System.currentTimeMillis()): String =
        "workout-backup-" +
            SimpleDateFormat("yyyyMMdd-HHmm", Locale.US).format(Date(millis)) +
            ".json"
}
