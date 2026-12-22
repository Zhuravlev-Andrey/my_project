package com.example.myapplication.ui.a11y

import android.content.Context
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import com.example.myapplication.support.TestAppContainer
import com.example.myapplication.support.seedWorkoutWithExercise
import com.example.myapplication.support.waitForTag
import com.example.myapplication.support.waitForText
import com.example.myapplication.ui.navigation.AppNavHost
import com.example.myapplication.ui.theme.MyApplicationTheme
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class FontScale200Test {
    @get:Rule
    val composeRule = createComposeRule()

    private lateinit var testContainer: TestAppContainer

    @Before
    fun setUp() {
        testContainer = TestAppContainer(ApplicationProvider.getApplicationContext<Context>())
    }

    @After
    fun tearDown() {
        testContainer.close()
    }

    private fun setContentAt200Percent() {
        composeRule.setContent {
            val density = LocalDensity.current
            CompositionLocalProvider(
                LocalDensity provides Density(density = density.density, fontScale = 2f),
            ) {
                MyApplicationTheme { AppNavHost(container = testContainer.container) }
            }
        }
    }

    private fun textLayoutOfLabel(label: String): TextLayoutResult {
        val node = composeRule.onNodeWithText(label, useUnmergedTree = true)
            .fetchSemanticsNode()
        val results = mutableListOf<TextLayoutResult>()
        node.config[SemanticsActions.GetTextLayoutResult].action?.invoke(results)
        return results.first()
    }

    private fun textLayout(tag: String, label: String): TextLayoutResult {
        val node = composeRule.onNode(
            hasText(label) and hasAnyAncestor(hasTestTag(tag)),
            useUnmergedTree = true,
        ).fetchSemanticsNode()
        val results = mutableListOf<TextLayoutResult>()
        node.config[SemanticsActions.GetTextLayoutResult].action?.invoke(results)
        return results.first()
    }

    @Test
    fun bottomNavigationLabelsWrapAtMostTwoLinesAt200PercentAnd360dp() {
        composeRule.setContent {
            val density = LocalDensity.current
            CompositionLocalProvider(
                LocalDensity provides Density(density = density.density, fontScale = 2f),
            ) {
                MyApplicationTheme {
                    Box(modifier = Modifier.requiredWidth(360.dp)) {
                        AppNavHost(container = testContainer.container)
                    }
                }
            }
        }

        listOf(
            "nav_today" to "Тренировки",
            "nav_exercises" to "Упражнения",
            "nav_machines" to "Тренажёры",
            "nav_rules" to "Правила",
            "nav_more" to "Ещё",
        ).forEach { (tag, label) ->
            val layout = textLayout(tag, label)
            assertTextFits(layout, maxLines = 2, label = label)
        }
    }

    private fun assertTextFits(layout: TextLayoutResult, maxLines: Int, label: String) {
        assertTrue("$label: строк ${layout.lineCount}", layout.lineCount in 1..maxLines)
        assertFalse("$label: текст превысил maxLines", layout.didOverflowHeight)
        val maxWidth = layout.layoutInput.constraints.maxWidth.toFloat()
        for (line in 0 until layout.lineCount) {
            assertFalse("$label: строка $line обрезана", layout.isLineEllipsized(line))
            val lineWidth = layout.getLineRight(line) - layout.getLineLeft(line)
            assertTrue(
                "$label: строка $line шире $maxWidth ($lineWidth)",
                lineWidth <= maxWidth + 1f,
            )
        }
    }

    @Test
    fun workoutListAndSessionRemainUsableAt200Percent() {
        runBlocking { testContainer.container.seedWorkoutWithExercise() }
        setContentAt200Percent()

        composeRule.waitForText("Начать тренировку")
        composeRule.onNodeWithText("Начать тренировку").assertIsDisplayed().performClick()
        composeRule.waitForText("Упражнение 1 из 1")
        composeRule.onNodeWithText("Жим лёжа").assertIsDisplayed()
        composeRule.onNodeWithText("Макс. вес, кг").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("exercise_max_input").performScrollTo().assertIsDisplayed()
        val input = composeRule.onNodeWithTag("exercise_max_input")
            .fetchSemanticsNode().boundsInRoot
        val save = composeRule.onNodeWithTag("exercise_max_save")
            .fetchSemanticsNode().boundsInRoot
        assertTrue(save.top >= input.bottom)
        composeRule.onNodeWithText("Пропустить упражнение").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun moreHistoryProgressAndDataRemainUsableAt200Percent() {
        runBlocking {
            val container = testContainer.container
            val seeded = container.seedWorkoutWithExercise()
            val sessionId = container.workoutRepository.startWorkout(seeded.workoutId).getOrThrow()
            container.workoutRepository.finishSession(sessionId).getOrThrow()
        }
        setContentAt200Percent()

        composeRule.waitForText("Начать тренировку")
        composeRule.onNodeWithTag("nav_more").performClick()
        composeRule.waitForText("Завершённые тренировки")
        composeRule.onNodeWithText("Завершённые тренировки").assertIsDisplayed().performClick()
        composeRule.waitForText("A")
        composeRule.onNodeWithText("A").assertIsDisplayed().performClick()
        composeRule.waitForText("Жим лёжа")
        composeRule.onNodeWithText("Жим лёжа").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Назад").performClick()
        composeRule.waitForText("Завершённые тренировки")
        composeRule.onNodeWithContentDescription("Назад").performClick()
        composeRule.waitForText("Прогресс")
        composeRule.onNodeWithText("Прогресс").assertIsDisplayed().performClick()
        composeRule.waitForText("Нужно хотя бы одно завершённое упражнение.")
        composeRule.onNodeWithText("Нужно хотя бы одно завершённое упражнение.").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Назад").performClick()
        composeRule.waitForText("Данные")
        composeRule.onNodeWithText("Данные").assertIsDisplayed().performClick()
        composeRule.waitForText("Все данные хранятся на устройстве.")
        composeRule.onNodeWithText("Все данные хранятся на устройстве.").assertIsDisplayed()
    }

    @Test
    fun buttonLabelsAndExerciseCardFitAt200Percent() {
        runBlocking { testContainer.container.seedWorkoutWithExercise() }
        setContentAt200Percent()

        composeRule.waitForText("Начать тренировку")
        assertTextFits(textLayoutOfLabel("Начать тренировку"), maxLines = 2, label = "Начать тренировку")
        composeRule.onNodeWithText("Начать тренировку").performClick()
        composeRule.waitForText("Упражнение 1 из 1")

        composeRule.onNodeWithText("Жим лёжа").assertIsDisplayed()
        assertTextFits(textLayoutOfLabel("Жим лёжа"), maxLines = 2, label = "Жим лёжа")
        listOf("Завершить упражнение", "Добавить упражнение", "Пропустить упражнение").forEach { label ->
            composeRule.onNodeWithText(label).performScrollTo().assertIsDisplayed()
            assertTextFits(textLayoutOfLabel(label), maxLines = 4, label = label)
        }
    }

    @Test
    fun weightGridRemainsUsableAt200Percent() {
        runBlocking { testContainer.container.seedWorkoutWithExercise() }
        setContentAt200Percent()

        composeRule.onNodeWithTag("nav_machines").performClick()
        composeRule.waitForText("Создать тренажёр")
        composeRule.onNodeWithText("Тренажёр").performClick()
        composeRule.waitForText("Сетка весов")
        composeRule.waitForTag("weight_option_field_1")
        composeRule.onNodeWithTag("weight_option_field_1").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("weight_option_delete_1").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Удалить ступень 1").assertIsDisplayed()
        assertTextFits(textLayoutOfLabel("Сетка весов"), maxLines = 2, label = "Сетка весов")
    }

    @Test
    fun mainTabsAndCreateFormsRemainUsableAt200Percent() {
        setContentAt200Percent()

        composeRule.waitForText("Создать тренировку")
        composeRule.onNodeWithText("Создать тренировку").assertIsDisplayed()

        composeRule.onNodeWithTag("nav_machines").performClick()
        composeRule.waitForText("Создать тренажёр")
        composeRule.onNodeWithText("Создать тренажёр").assertIsDisplayed().performClick()
        composeRule.waitForText("Сохранить")
        composeRule.onNodeWithText("Сохранить").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Назад").performClick()
        composeRule.waitForText("Создать тренажёр")

        composeRule.onNodeWithTag("nav_exercises").performClick()
        composeRule.waitForText("Создать упражнение")
        composeRule.onNodeWithText("Создать упражнение").assertIsDisplayed()

        composeRule.onNodeWithTag("nav_rules").performClick()
        composeRule.waitForText("Создать правило")
        composeRule.onNodeWithText("Создать правило").assertIsDisplayed()
    }
}
