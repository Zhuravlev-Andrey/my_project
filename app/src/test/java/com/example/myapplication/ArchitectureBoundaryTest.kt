package com.example.myapplication

import org.junit.Assert.fail
import org.junit.Test
import java.io.File

class ArchitectureBoundaryTest {
    private fun packageDir(): File {
        val candidates = listOf(
            File("src/main/java/com/example/myapplication"),
            File("app/src/main/java/com/example/myapplication"),
        )
        return candidates.firstOrNull { it.isDirectory }
            ?: error("Не найден каталог исходников com.example.myapplication")
    }

    private fun sourcesIn(relative: String): List<File> {
        val dir = File(packageDir(), relative)
        if (!dir.isDirectory) return emptyList()
        return dir.walkTopDown()
            .filter { it.isFile && it.extension == "kt" }
            .toList()
    }

    private fun importsOf(file: File): List<String> =
        file.readLines()
            .map(String::trim)
            .filter { it.startsWith("import ") }
            .map { it.removePrefix("import ").substringBefore(" as ").trim() }

    @Test
    fun domainDoesNotDependOnAndroidRoomOrData() {
        val forbidden = listOf(
            "android.",
            "androidx.",
            "com.example.myapplication.data.",
        )
        sourcesIn("domain").forEach { file ->
            importsOf(file).forEach { import ->
                if (forbidden.any(import::startsWith)) {
                    fail("${file.path}: domain не должен импортировать $import")
                }
            }
        }
    }

    @Test
    fun uiDoesNotDependOnDataLocal() {
        sourcesIn("ui").forEach { file ->
            importsOf(file).forEach { import ->
                if (import.startsWith("com.example.myapplication.data.local.")) {
                    fail("${file.path}: ui не должен импортировать $import")
                }
            }
        }
    }
}
