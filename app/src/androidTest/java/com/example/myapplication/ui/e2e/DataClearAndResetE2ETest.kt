package com.example.myapplication.ui.e2e

import android.content.Context
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import com.example.myapplication.support.TestAppContainer
import com.example.myapplication.support.seedWorkoutWithExercise
import com.example.myapplication.support.waitForNoText
import com.example.myapplication.support.waitForText
import com.example.myapplication.ui.navigation.AppNavHost
import com.example.myapplication.ui.theme.MyApplicationTheme
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class DataClearAndResetE2ETest {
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

    private fun setContent() {
        composeRule.setContent {
            MyApplicationTheme { AppNavHost(container = testContainer.container) }
        }
    }

    @Test
    fun deleteCompletedSessionFromListKeepsProgressAndBodyWeight() {
        val seeded = runBlocking {
            val container = testContainer.container
            val seeded = container.seedWorkoutWithExercise()
            val sessionId = container.workoutRepository.startWorkout(seeded.workoutId).getOrThrow()
            val exercise = container.workoutRepository.loadSession(sessionId)!!.exercises.first()
            container.workoutRepository.saveExerciseMax(sessionId, exercise.id, 40.0).getOrThrow()
            container.workoutRepository.saveBodyWeight(sessionId, 80.0, "2026-12-20").getOrThrow()
            container.workoutRepository.finishSession(sessionId).getOrThrow()
            seeded
        }
        setContent()

        composeRule.onNodeWithTag("nav_more").performClick()
        composeRule.onNodeWithText("Завершённые тренировки").performClick()
        composeRule.waitForText("A")
        composeRule.onNodeWithContentDescription("Меню тренировки A").performClick()
        composeRule.onNodeWithText("Удалить").performClick()
        composeRule.waitForText("Удалить тренировку?")
        composeRule.onNodeWithText("Удалить").performClick()
        composeRule.waitForText("Завершённых тренировок пока нет.")

        runBlocking {
            val container = testContainer.container
            assertTrue(container.historyRepository.observeCompletedSessions().first().isEmpty())
            val progress = container.progressionRepository.loadProgress(seeded.exerciseId)!!
            assertEquals(40.0, progress.currentMaxKg!!, 0.001)
            val bodyWeight = container.progressionRepository.observeBodyWeights().first().last!!
            assertEquals(80.0, bodyWeight.weightKg, 0.001)
        }
    }

    @Test
    fun dataScreenActionsClearOnlyTheirData() {
        val seeded = runBlocking {
            val container = testContainer.container
            val seeded = container.seedWorkoutWithExercise()
            val finished = container.workoutRepository.startWorkout(seeded.workoutId).getOrThrow()
            val exercise = container.workoutRepository.loadSession(finished)!!.exercises.first()
            container.workoutRepository.saveExerciseMax(finished, exercise.id, 40.0).getOrThrow()
            container.workoutRepository.saveBodyWeight(finished, 80.0, "2026-12-20").getOrThrow()
            container.workoutRepository.finishSession(finished).getOrThrow()
            container.workoutRepository.startWorkout(seeded.workoutId).getOrThrow()
            seeded
        }
        setContent()

        composeRule.onNodeWithTag("nav_more").performClick()
        composeRule.onNodeWithText("Данные").performClick()
        composeRule.waitForText("Очистить завершённые тренировки")

        composeRule.onNodeWithText("Очистить завершённые тренировки").performClick()
        composeRule.waitForText("Очистить завершённые тренировки?")
        composeRule.onNodeWithText("Очистить").performClick()
        composeRule.waitForNoText("Очистить завершённые тренировки?")
        runBlocking {
            val container = testContainer.container
            assertTrue(container.historyRepository.observeCompletedSessions().first().isEmpty())
            assertNotNull(container.workoutRepository.observeOpenSession().first())
            assertEquals(1, container.progressionRepository.observeBodyWeights().first().history.size)
        }

        composeRule.onNodeWithText("Очистить вес тела").performClick()
        composeRule.waitForText("Очистить вес тела?")
        composeRule.onNodeWithText("Очистить").performClick()
        composeRule.waitForNoText("Очистить вес тела?")
        runBlocking {
            assertNull(testContainer.container.progressionRepository.observeBodyWeights().first().last)
        }

        composeRule.onNodeWithText("Сбросить прогресс").performClick()
        composeRule.waitForText("Сбросить прогресс?")
        composeRule.onNodeWithText("Сбросить").performClick()
        composeRule.waitForNoText("Сбросить прогресс?")
        runBlocking {
            val progress = testContainer.container.progressionRepository
                .loadProgress(seeded.exerciseId)!!
            assertNull(progress.currentMaxKg)
        }
    }
}
