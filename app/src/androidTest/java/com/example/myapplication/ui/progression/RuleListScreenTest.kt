package com.example.myapplication.ui.progression

import android.content.Context
import android.content.res.Configuration
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.test.core.app.ApplicationProvider
import com.example.myapplication.domain.catalog.ProgressionRuleRow
import com.example.myapplication.domain.catalog.ProgressionRuleSummary
import com.example.myapplication.domain.model.SetKind
import com.example.myapplication.ui.theme.MyApplicationTheme
import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import kotlin.math.abs

class RuleListScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    private fun setContent(rules: List<ProgressionRuleSummary> = emptyList()) {
        val base = ApplicationProvider.getApplicationContext<Context>()
        val config = Configuration(base.resources.configuration).apply {
            setLocale(Locale.forLanguageTag("ru"))
        }
        val ruContext = base.createConfigurationContext(config)
        composeRule.setContent {
            CompositionLocalProvider(LocalContext provides ruContext) {
                MyApplicationTheme {
                    RuleListScreen(
                        rules = rules,
                        onCreate = {},
                        onOpen = {},
                    )
                }
            }
        }
    }

    private fun rule(id: Long, setCount: Int) = ProgressionRuleSummary(
        id = id,
        name = "Правило $id",
        successesRequired = 2,
        rows = (1..setCount).map { number ->
            ProgressionRuleRow(
                setNumber = number,
                percent = 100.0,
                reps = 8,
                kind = if (number == 1) SetKind.CALCULATED else SetKind.REQUIRED,
            )
        },
    )

    @Test
    fun rootListHasNoBackAndHasCreateFab() {
        setContent()

        composeRule.onNodeWithContentDescription("Назад").assertDoesNotExist()
        composeRule.onNodeWithText("Создать правило").assertIsDisplayed()
    }

    @Test
    fun ruleSummariesUseCorrectPluralForms() {
        setContent(
            rules = listOf(
                rule(id = 1, setCount = 1),
                rule(id = 2, setCount = 2),
                rule(id = 3, setCount = 5),
                rule(id = 4, setCount = 11),
                rule(id = 5, setCount = 21),
            ),
        )

        listOf(
            "1 подход",
            "2 подхода",
            "5 подходов",
            "11 подходов",
            "21 подход",
        ).forEach { label ->
            composeRule.onNodeWithText(label).assertIsDisplayed()
        }
        composeRule.onAllNodesWithText("Полных тренировок для повышения: 2")
            .fetchSemanticsNodes()
            .let { assertEquals(5, it.size) }
    }

    @Test
    fun emptyDescriptionIsCenteredAndRewritten() {
        setContent()

        val text = "Здесь настраиваются правила прогрессии. Создайте первое правило, чтобы " +
            "упражнения подсказывали, когда повышать вес."
        val node = composeRule.onNodeWithText(text)
        node.assertIsDisplayed()
        val root = composeRule.onRoot().fetchSemanticsNode().boundsInRoot
        val bounds = node.fetchSemanticsNode().boundsInRoot
        assertTrue(abs(bounds.center.x - root.center.x) < 80f)
        assertTrue(abs(bounds.center.y - root.center.y) < 200f)
        assertTrue(bounds.top > root.height * 0.25f)
    }
}
