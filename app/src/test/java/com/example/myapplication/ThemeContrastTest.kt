package com.example.myapplication

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import com.example.myapplication.ui.theme.LightColorScheme
import com.example.myapplication.ui.theme.StatusAboveContainer
import com.example.myapplication.ui.theme.StatusAboveContent
import com.example.myapplication.ui.theme.StatusBelowContainer
import com.example.myapplication.ui.theme.StatusBelowContent
import com.example.myapplication.ui.theme.StatusCompletedContainer
import com.example.myapplication.ui.theme.StatusCompletedContent
import com.example.myapplication.ui.theme.StatusNormalContainer
import com.example.myapplication.ui.theme.StatusNormalContent
import com.example.myapplication.ui.theme.StatusSkippedContainer
import com.example.myapplication.ui.theme.StatusSkippedContent
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.max
import kotlin.math.min

class ThemeContrastTest {
    private val normalTextMinimum = 4.5
    private val largeTextAndUiMinimum = 3.0

    private fun contrast(foreground: Color, background: Color): Double {
        val first = foreground.luminance()
        val second = background.luminance()
        return (max(first, second) + 0.05) / (min(first, second) + 0.05)
    }

    private fun assertContrast(
        name: String,
        foreground: Color,
        background: Color,
        minimum: Double = normalTextMinimum,
    ) {
        val ratio = contrast(foreground, background)
        assertTrue(
            "$name: контраст ${"%.2f".format(ratio)}:1 ниже $minimum:1",
            ratio >= minimum,
        )
    }

    @Test
    fun semanticStatusPairsMeetWcagAa() {
        assertContrast("BELOW", StatusBelowContent, StatusBelowContainer)
        assertContrast("NORMAL", StatusNormalContent, StatusNormalContainer)
        assertContrast("ABOVE", StatusAboveContent, StatusAboveContainer)
        assertContrast("SKIPPED", StatusSkippedContent, StatusSkippedContainer)
        assertContrast("COMPLETED", StatusCompletedContent, StatusCompletedContainer)
    }

    @Test
    fun lightColorSchemeTextRolesMeetWcagAa() {
        val scheme = LightColorScheme
        assertContrast("primary/onPrimary", scheme.onPrimary, scheme.primary)
        assertContrast("secondary/onSecondary", scheme.onSecondary, scheme.secondary)
        assertContrast("tertiary/onTertiary", scheme.onTertiary, scheme.tertiary)
        assertContrast(
            "primaryContainer/onPrimaryContainer",
            scheme.onPrimaryContainer,
            scheme.primaryContainer,
        )
        assertContrast(
            "secondaryContainer/onSecondaryContainer",
            scheme.onSecondaryContainer,
            scheme.secondaryContainer,
        )
        assertContrast(
            "tertiaryContainer/onTertiaryContainer",
            scheme.onTertiaryContainer,
            scheme.tertiaryContainer,
        )
        assertContrast("background/onBackground", scheme.onBackground, scheme.background)
        assertContrast("surface/onSurface", scheme.onSurface, scheme.surface)
        assertContrast(
            "surfaceVariant/onSurfaceVariant",
            scheme.onSurfaceVariant,
            scheme.surfaceVariant,
        )
        assertContrast("error/onError", scheme.onError, scheme.error)
        assertContrast("errorContainer/onErrorContainer", scheme.onErrorContainer, scheme.errorContainer)
        assertContrast("primaryContainer/primary", scheme.primary, scheme.primaryContainer)
        assertContrast("secondaryContainer/secondary", scheme.secondary, scheme.secondaryContainer)
        assertContrast("tertiaryContainer/tertiary", scheme.tertiary, scheme.tertiaryContainer)
        assertContrast("errorContainer/error", scheme.error, scheme.errorContainer)
        assertContrast(
            "surfaceContainerHigh/onSurface",
            scheme.onSurface,
            scheme.surfaceContainerHigh,
        )
        assertContrast(
            "outline/surface",
            scheme.outline,
            scheme.surface,
            minimum = largeTextAndUiMinimum,
        )
    }
}
