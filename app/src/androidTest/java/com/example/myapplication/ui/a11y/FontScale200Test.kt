package com.example.myapplication.ui.a11y

import android.content.Context
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.Density
import androidx.test.core.app.ApplicationProvider
import com.example.myapplication.support.TestAppContainer
import com.example.myapplication.support.seedWorkoutWithExercise
import com.example.myapplication.support.waitForText
import com.example.myapplication.ui.navigation.AppNavHost
import com.example.myapplication.ui.theme.MyApplicationTheme
import kotlinx.coroutines.runBlocking
import org.junit.After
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

    @Test
    fun workoutListAndSessionRemainUsableAt200Percent() {
        runBlocking { testContainer.container.seedWorkoutWithExercise() }
        setContentAt200Percent()

        composeRule.waitForText("Начать тренировку")
        composeRule.onNodeWithText("Начать тренировку").assertIsDisplayed().performClick()
        composeRule.waitForText("Упражнение 1 из 1")
        composeRule.onNodeWithText("Жим лёжа").assertIsDisplayed()
        composeRule.onNodeWithTag("exercise_max_input").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Пропустить").performScrollTo().assertIsDisplayed()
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
        composeRule.onNodeWithText("Назад").performClick()
        composeRule.waitForText("Завершённые тренировки")
        composeRule.onNodeWithText("Назад").performClick()
        composeRule.waitForText("Прогресс")
        composeRule.onNodeWithText("Прогресс").assertIsDisplayed().performClick()
        composeRule.waitForText("Нужно хотя бы одно завершённое упражнение.")
        composeRule.onNodeWithText("Нужно хотя бы одно завершённое упражнение.").assertIsDisplayed()
        composeRule.onNodeWithText("Назад").performClick()
        composeRule.waitForText("Данные")
        composeRule.onNodeWithText("Данные").assertIsDisplayed().performClick()
        composeRule.waitForText("Все данные хранятся на устройстве.")
        composeRule.onNodeWithText("Все данные хранятся на устройстве.").assertIsDisplayed()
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
        composeRule.onNodeWithText("Сохранить").assertIsDisplayed()
        composeRule.onNodeWithText("Назад").performClick()
        composeRule.waitForText("Создать тренажёр")

        composeRule.onNodeWithTag("nav_exercises").performClick()
        composeRule.waitForText("Создать упражнение")
        composeRule.onNodeWithText("Создать упражнение").assertIsDisplayed()

        composeRule.onNodeWithTag("nav_rules").performClick()
        composeRule.waitForText("Создать правило")
        composeRule.onNodeWithText("Создать правило").assertIsDisplayed()
    }
}
