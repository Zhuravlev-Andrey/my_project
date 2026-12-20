package com.example.myapplication.support

import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.junit4.ComposeTestRule
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import org.junit.Assert.assertTrue

fun ComposeTestRule.assertAccessibleClickTargets(minSize: Dp = 48.dp) {
    val nodes = onAllNodes(hasClickAction()).fetchSemanticsNodes()
    assertTrue("Ожидались кликабельные элементы", nodes.isNotEmpty())
    val tolerance = 0.5.dp
    nodes.forEach { node ->
        val density = node.layoutInfo.density
        val bounds = node.touchBoundsInRoot
        val width = with(density) { bounds.width.toDp() }
        val height = with(density) { bounds.height.toDp() }
        assertTrue(
            "Цель касания меньше ${minSize.value} dp: ${width.value}×${height.value} dp; " +
                "узел=${node.config}",
            width + tolerance >= minSize && height + tolerance >= minSize,
        )
        if (!node.config.contains(SemanticsActions.SetText)) {
            val texts = node.config.getOrNull(SemanticsProperties.Text).orEmpty().map { it.text }
            val descriptions = node.config.getOrNull(SemanticsProperties.ContentDescription).orEmpty()
            val hasLabel = texts.any { it.isNotBlank() } || descriptions.any { it.isNotBlank() }
            assertTrue("Кликабельный элемент без подписи: ${node.config}", hasLabel)
            val onlySymbols = texts.isNotEmpty() &&
                texts.all { text -> text.isNotBlank() && text.none { it.isLetterOrDigit() } }
            if (onlySymbols) {
                assertTrue(
                    "Иконочное действие без contentDescription: ${node.config}",
                    descriptions.any { it.isNotBlank() },
                )
            }
        }
    }
}


fun ComposeTestRule.assertAllContentDescriptionsNonBlank() {
    val nodes = onAllNodes(
        SemanticsMatcher.keyIsDefined(SemanticsProperties.ContentDescription),
        useUnmergedTree = true,
    ).fetchSemanticsNodes()
    nodes.forEach { node ->
        val descriptions = node.config
            .getOrNull(SemanticsProperties.ContentDescription)
            .orEmpty()
        assertTrue("Пустой contentDescription: ${node.config}", descriptions.all { it.isNotBlank() })
    }
}

fun ComposeTestRule.assertNoContentDescriptionNodes() {
    val count = onAllNodes(hasContentDescription("", substring = true), useUnmergedTree = true)
        .fetchSemanticsNodes().size
    assertTrue("Ожидались только декоративные иконки без озвучивания, найдено: $count", count == 0)
}
