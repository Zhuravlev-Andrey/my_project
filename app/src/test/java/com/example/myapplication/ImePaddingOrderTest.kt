package com.example.myapplication

import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class ImePaddingOrderTest {
    private fun locate(vararg relative: String): File {
        val candidates = relative.flatMap { listOf(File(it), File("app/$it"), File("../$it")) }
        return candidates.firstOrNull { it.isFile }
            ?: error("Не найден файл: ${relative.joinToString(", ")}")
    }

    @Test
    fun imePaddingIsAppliedBeforeConsumingSystemInsets() {
        val source = locate(
            "src/main/java/com/example/myapplication/ui/navigation/AppNavHost.kt",
        ).readText()
        val imePadding = source.indexOf(".imePadding()")
        val consumeInnerPadding = source.indexOf(".consumeWindowInsets(innerPadding)")
        val consumeNavigationBars = source.indexOf(".consumeWindowInsets(WindowInsets.navigationBars)")
        assertTrue("imePadding() должен применяться в корне AppNavHost", imePadding >= 0)
        assertTrue(
            "consumeWindowInsets(innerPadding) должен идти после imePadding()",
            consumeInnerPadding > imePadding,
        )
        assertTrue(
            "consumeWindowInsets(WindowInsets.navigationBars) должен идти после imePadding()",
            consumeNavigationBars > imePadding,
        )
    }
}
