package com.example.myapplication

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class ManifestPolicyTest {
    private fun locate(vararg relative: String): File {
        val candidates = relative.flatMap { listOf(File(it), File("app/$it")) }
        return candidates.firstOrNull { it.isFile }
            ?: error("Не найден файл: ${relative.joinToString(", ")}")
    }

    private fun manifest(): String = locate("src/main/AndroidManifest.xml").readText()

    @Test
    fun noInternetPermission() {
        assertFalse(
            "Приложение должно быть офлайн: разрешение INTERNET не запрашивается",
            manifest().contains("android.permission.INTERNET"),
        )
    }

    @Test
    fun backupDisabled() {
        val manifest = manifest()
        assertTrue("allowBackup должен быть false", manifest.contains("android:allowBackup=\"false\""))
        assertTrue(
            "fullBackupContent должен быть false",
            manifest.contains("android:fullBackupContent=\"false\""),
        )
        assertTrue(
            "Должны быть подключены dataExtractionRules",
            manifest.contains("android:dataExtractionRules="),
        )
    }

    @Test
    fun lightThemeOnly() {
        val theme = locate(
            "src/main/java/com/example/myapplication/ui/theme/Theme.kt",
        ).readText()
        assertFalse("Тёмная тема вне MVP: darkColorScheme не используется", theme.contains("darkColorScheme"))
    }

    @Test
    fun platformVersions() {
        val build = locate("build.gradle.kts").readText()
        assertTrue("minSdk должен быть 24", build.contains("minSdk = 24"))
        assertTrue("targetSdk должен быть 37", build.contains("targetSdk = 37"))
    }
}
