package com.example.myapplication

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.w3c.dom.Element
import java.io.File
import javax.xml.parsers.DocumentBuilderFactory

class ManifestPolicyTest {
    private fun locate(vararg relative: String): File {
        val candidates = relative.flatMap { listOf(File(it), File("app/$it"), File("../$it")) }
        return candidates.firstOrNull { it.isFile }
            ?: error("Не найден файл: ${relative.joinToString(", ")}")
    }

    private fun manifest(): String = locate("src/main/AndroidManifest.xml").readText()

    private fun parseXml(xml: String) = DocumentBuilderFactory.newInstance()
        .apply { isNamespaceAware = true }
        .newDocumentBuilder()
        .parse(xml.byteInputStream())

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

    @Test
    fun noPermissionsDeclared() {
        val manifest = manifest()
        assertFalse(
            "Приложение офлайн и не должно запрашивать разрешения",
            manifest.contains("<uses-permission"),
        )
    }

    @Test
    fun onlyLauncherActivityIsExported() {
        val document = parseXml(manifest())
        val androidNs = "http://schemas.android.com/apk/res/android"
        val activities = document.getElementsByTagName("activity")
        assertTrue("Ожидался только один activity", activities.length == 1)
        val activity = activities.item(0) as Element
        assertTrue(
            "Activity должна быть MainActivity",
            activity.getAttributeNS(androidNs, "name").endsWith("MainActivity"),
        )
        assertTrue(
            "MainActivity должна быть exported=true для лаунчера",
            activity.getAttributeNS(androidNs, "exported") == "true",
        )
        val actions = activity.getElementsByTagName("action")
        val categories = activity.getElementsByTagName("category")
        assertTrue(
            "MainActivity должна иметь MAIN",
            (0 until actions.length).any { index ->
                val element = actions.item(index) as Element
                element.getAttributeNS(androidNs, "name") == "android.intent.action.MAIN"
            },
        )
        assertTrue(
            "MainActivity должна иметь LAUNCHER",
            (0 until categories.length).any { index ->
                val element = categories.item(index) as Element
                element.getAttributeNS(androidNs, "name") == "android.intent.category.LAUNCHER"
            },
        )
        listOf("service", "receiver").forEach { tag ->
            assertTrue(
                "Экспортированные $tag не ожидаются",
                document.getElementsByTagName(tag).length == 0,
            )
        }
    }

    @Test
    fun onlyNonExportedFileProviderDeclaredForMachinePhotos() {
        val document = parseXml(manifest())
        val androidNs = "http://schemas.android.com/apk/res/android"
        val providers = document.getElementsByTagName("provider")
        assertTrue("Ожидался ровно один provider", providers.length == 1)
        val provider = providers.item(0) as Element
        assertTrue(
            "Provider должен быть FileProvider",
            provider.getAttributeNS(androidNs, "name") == "androidx.core.content.FileProvider",
        )
        assertTrue(
            "Provider должен быть неэкспортирован",
            provider.getAttributeNS(androidNs, "exported") == "false",
        )
        assertTrue(
            "Provider должен выдавать временный доступ к URI",
            provider.getAttributeNS(androidNs, "grantUriPermissions") == "true",
        )
        assertTrue(
            "Authority должна оканчиваться на .fileprovider",
            provider.getAttributeNS(androidNs, "authorities").endsWith(".fileprovider"),
        )
        val metaData = provider.getElementsByTagName("meta-data")
        assertTrue("Ожидался meta-data с путями", metaData.length == 1)
        val pathsResource = (metaData.item(0) as Element).getAttributeNS(androidNs, "resource")
        assertTrue("Ожидался @xml/file_paths", pathsResource == "@xml/file_paths")
    }

    @Test
    fun fileProviderExposesOnlyMachinePhotoCachePath() {
        val paths = parseXml(locate("src/main/res/xml/file_paths.xml").readText())
        listOf("files-path", "external-path", "external-files-path", "external-cache-path", "root-path")
            .forEach { tag ->
                assertTrue(
                    "FileProvider не должен отдавать $tag",
                    paths.getElementsByTagName(tag).length == 0,
                )
            }
        val cachePaths = paths.getElementsByTagName("cache-path")
        assertTrue("Ожидался один cache-path", cachePaths.length == 1)
        val cachePath = cachePaths.item(0) as Element
        assertEquals("machine_photo_cache", cachePath.getAttribute("name"))
        assertEquals("machine_photos/", cachePath.getAttribute("path"))
    }

    @Test
    fun dataExtractionRulesExcludeAllDomainsForCloudAndTransfer() {
        val rules = parseXml(
            locate("src/main/res/xml/data_extraction_rules.xml").readText(),
        )
        val requiredDomains = setOf("root", "file", "database", "sharedpref", "external")
        listOf("cloud-backup", "device-transfer").forEach { sectionName ->
            val sections = rules.getElementsByTagName(sectionName)
            assertTrue("Ожидался раздел $sectionName", sections.length == 1)
            val section = sections.item(0) as Element
            val excludeNodes = section.getElementsByTagName("exclude")
            val excludedDomains = (0 until excludeNodes.length).map { index ->
                val element = excludeNodes.item(index) as Element
                val domain = element.getAttribute("domain")
                assertTrue(
                    "Исключение $sectionName должно исключать весь домен $domain",
                    element.getAttribute("path") == ".",
                )
                domain
            }.toSet()
            assertTrue(
                "$sectionName должен исключать домены $requiredDomains, " +
                    "исключены: $excludedDomains",
                excludedDomains.containsAll(requiredDomains),
            )
            assertTrue(
                "$sectionName не должен содержать include",
                section.getElementsByTagName("include").length == 0,
            )
        }
    }

    @Test
    fun noNetworkOrAnalyticsDependencies() {
        val dependencies = locate("gradle/libs.versions.toml").readText().lowercase()
        val forbidden = listOf(
            "retrofit",
            "okhttp",
            "ktor",
            "volley",
            "firebase",
            "crashlytics",
            "appsflyer",
            "sentry",
            "amplitude",
            "mixpanel",
            "google-analytics",
            "play-services-analytics",
        )
        forbidden.forEach { name ->
            assertFalse(
                "Сетевая/аналитическая зависимость не допустима: $name",
                dependencies.contains(name),
            )
        }
    }
}
