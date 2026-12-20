package com.example.myapplication.ui.e2e

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextReplacement
import androidx.test.core.app.ApplicationProvider
import com.example.myapplication.support.TestAppContainer
import com.example.myapplication.support.seedWorkoutWithExercise
import com.example.myapplication.support.waitForNoText
import com.example.myapplication.support.waitForTag
import com.example.myapplication.support.waitForText
import com.example.myapplication.ui.navigation.AppNavHost
import com.example.myapplication.ui.theme.MyApplicationTheme
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class WorkoutCycleE2ETest {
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

    @Test
    fun finishingWorkoutSelectsNextCurrentWorkoutAndShowsItsExercises() {
        runBlocking {
            val container = testContainer.container
            val seeded = container.seedWorkoutWithExercise("A")
            val secondWorkoutId = container.programRepository.createWorkout("B").getOrThrow()
            val secondExerciseId = container.exerciseRepository.addExercise(
                machineId = seeded.machineId,
                name = "Тяга",
                technique = null,
                restSeconds = 60,
                progressionRuleId = seeded.ruleId,
            ).getOrThrow()
            container.programRepository.addExercise(secondWorkoutId, secondExerciseId).getOrThrow()
        }
        composeRule.setContent {
            MyApplicationTheme { AppNavHost(container = testContainer.container) }
        }

        composeRule.waitForText("Начать тренировку")
        composeRule.onNodeWithText("Начать тренировку").performClick()
        composeRule.waitForText("Упражнение 1 из 1")
        composeRule.waitForText("Жим лёжа")

        composeRule.onNodeWithTag("session_finish_top").performClick()
        composeRule.waitForText("Завершить тренировку?")
        composeRule.onNodeWithText("Завершить").performClick()
        composeRule.waitForText("Записать вес тела после тренировки?")
        composeRule.onNodeWithTag("body_weight_skip").performClick()

        composeRule.waitForText("1. Тяга")
        composeRule.onNodeWithText("1. Тяга").assertIsDisplayed()
    }

    @Test
    fun fullWorkoutCycleUpdatesHistoryAndProgress() {
        runBlocking { testContainer.container.seedWorkoutWithExercise() }
        composeRule.setContent {
            MyApplicationTheme { AppNavHost(container = testContainer.container) }
        }

        composeRule.waitForText("Начать тренировку")
        composeRule.onNodeWithText("Начать тренировку").performClick()
        composeRule.waitForText("Упражнение 1 из 1")
        composeRule.waitForText("Жим лёжа")

        composeRule.onNodeWithTag("exercise_max_input").performTextReplacement("40")
        composeRule.onNodeWithTag("exercise_max_save").performClick()
        composeRule.waitForText("Изменить максимальный вес")

        composeRule.onNodeWithTag("set_weight_1").performTextReplacement("40")
        composeRule.onNodeWithTag("set_reps_1").performTextReplacement("8")
        composeRule.onNodeWithText("Сохранить").performClick()
        composeRule.waitForText("Пропустить отдых")
        composeRule.onNodeWithText("Пропустить отдых").performClick()
        composeRule.waitForNoText("Отдых:")

        composeRule.onNodeWithText("Завершить упражнение").performScrollTo().performClick()
        composeRule.waitForTag("session_finish_bottom")
        composeRule.waitForNoText("Максимальный вес сохранён")
        composeRule.onNodeWithTag("session_finish_bottom").assertIsDisplayed().performClick()
        composeRule.waitForText("Завершить тренировку?")
        composeRule.onNodeWithText("Завершить").performClick()
        composeRule.waitForText("Записать вес тела после тренировки?")
        composeRule.onNodeWithTag("body_weight_input").performTextReplacement("80")
        composeRule.onNodeWithTag("body_weight_save").performClick()
        composeRule.waitForNoText("Упражнение 1 из 1")

        composeRule.onNodeWithTag("nav_more").performClick()
        composeRule.onNodeWithText("Завершённые тренировки").performClick()
        composeRule.waitForText("A")
        composeRule.onNodeWithText("A").assertIsDisplayed().performClick()
        composeRule.waitForText("Жим лёжа")
        composeRule.onNodeWithContentDescription("Назад").performClick()
        composeRule.waitForText("Завершённые тренировки")
        composeRule.onNodeWithContentDescription("Назад").performClick()
        composeRule.waitForText("Прогресс")
        composeRule.onNodeWithText("Прогресс").performClick()
        composeRule.waitForText("Текущий максимум: 40 кг")
        composeRule.onNodeWithText("Текущий максимум: 40 кг").assertIsDisplayed()
        composeRule.onNodeWithText("Вес тела").performClick()
        composeRule.waitForText("Последний: 80 кг")
        composeRule.onNodeWithText("Последний: 80 кг").assertIsDisplayed()
    }
}
