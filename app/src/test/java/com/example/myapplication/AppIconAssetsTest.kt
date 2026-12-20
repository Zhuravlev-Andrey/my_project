package com.example.myapplication

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.awt.image.BufferedImage
import java.io.File
import javax.imageio.ImageIO

class AppIconAssetsTest {
    private fun locate(vararg relative: String): File {
        val candidates = relative.flatMap { listOf(File(it), File("app/$it"), File("../$it")) }
        return candidates.firstOrNull { it.isFile }
            ?: error("Не найден файл: ${relative.joinToString(", ")}")
    }

    private val primaryRgb = 0x0061A4
    private val whiteRgb = 0xFFFFFF
    private val oldPurpleRgb = 0x6650A4
    private val legacyPurpleRgb = 0x7A67B3

    private fun readImage(path: String): BufferedImage =
        ImageIO.read(locate(path)) ?: error("Не удалось прочитать изображение: $path")

    private fun hasRgb(image: BufferedImage, rgb: Int): Boolean {
        for (y in 0 until image.height) {
            for (x in 0 until image.width) {
                val argb = image.getRGB(x, y)
                if (((argb ushr 16) and 0xFF) == ((rgb ushr 16) and 0xFF) &&
                    ((argb ushr 8) and 0xFF) == ((rgb ushr 8) and 0xFF) &&
                    (argb and 0xFF) == (rgb and 0xFF) &&
                    ((argb ushr 24) and 0xFF) > 0
                ) {
                    return true
                }
            }
        }
        return false
    }

    private fun assertPalette(path: String, image: BufferedImage) {
        assertTrue("$path должен содержать фон primary #0061A4", hasRgb(image, primaryRgb))
        assertTrue("$path должен содержать белый бренд-знак", hasRgb(image, whiteRgb))
        assertFalse("$path не должен содержать #6650A4", hasRgb(image, oldPurpleRgb))
        assertFalse("$path не должен содержать старый фиолетовый #7A67B3", hasRgb(image, legacyPurpleRgb))
    }

    @Test
    fun adaptiveIconUsesPrimaryBackground() {
        val background = locate("src/main/res/drawable/ic_launcher_background.xml").readText()
        assertTrue(
            "Фон adaptive-иконки должен быть #0061A4",
            background.contains("#0061A4", ignoreCase = true),
        )
        assertFalse(
            "Фон adaptive-иконки не должен содержать #6650A4",
            background.contains("#6650A4", ignoreCase = true),
        )

        val foreground = locate("src/main/res/drawable/ic_launcher_foreground.xml").readText()
        assertTrue(
            "Бренд-знак должен оставаться белым",
            foreground.contains("#FFFFFF", ignoreCase = true),
        )
        assertFalse(
            "Бренд-знак не должен содержать #6650A4",
            foreground.contains("#6650A4", ignoreCase = true),
        )

        listOf("ic_launcher.xml", "ic_launcher_round.xml").forEach { name ->
            val adaptive = locate("src/main/res/mipmap-anydpi-v26/$name").readText()
            assertTrue(
                "$name должен ссылаться на ic_launcher_background",
                adaptive.contains("@drawable/ic_launcher_background"),
            )
            assertTrue(
                "$name должен ссылаться на ic_launcher_foreground",
                adaptive.contains("@drawable/ic_launcher_foreground"),
            )
            assertTrue(
                "$name должен использовать foreground как monochrome",
                Regex("<monochrome\\b[^>]*@drawable/ic_launcher_foreground").containsMatchIn(adaptive),
            )
        }
    }

    @Test
    fun legacyIconsUsePrimaryPaletteAndExpectedSizes() {
        val densities = mapOf(
            "mdpi" to 48,
            "hdpi" to 72,
            "xhdpi" to 96,
            "xxhdpi" to 144,
            "xxxhdpi" to 192,
        )
        densities.forEach { (density, size) ->
            listOf("ic_launcher.png", "ic_launcher_round.png").forEach { name ->
                val path = "src/main/res/mipmap-$density/$name"
                val image = readImage(path)
                assertEquals("$path: ширина", size, image.width)
                assertEquals("$path: высота", size, image.height)
                assertPalette(path, image)
            }
        }
    }

    @Test
    fun storeAssetsUsePrimaryPaletteAndExpectedSizes() {
        val playIconPath = "docs/release/store-assets/play-icon-512.png"
        val playIcon = readImage(playIconPath)
        assertEquals("$playIconPath: ширина", 512, playIcon.width)
        assertEquals("$playIconPath: высота", 512, playIcon.height)
        assertTrue("$playIconPath должен быть RGBA", playIcon.colorModel.hasAlpha())
        assertPalette(playIconPath, playIcon)

        val featurePath = "docs/release/store-assets/feature-graphic-1024x500.png"
        val feature = readImage(featurePath)
        assertEquals("$featurePath: ширина", 1024, feature.width)
        assertEquals("$featurePath: высота", 500, feature.height)
        assertTrue("$featurePath должен быть RGBA", feature.colorModel.hasAlpha())
        assertPalette(featurePath, feature)
    }
}
