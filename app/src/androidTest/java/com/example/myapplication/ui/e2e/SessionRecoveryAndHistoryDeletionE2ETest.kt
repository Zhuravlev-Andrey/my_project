package com.example.myapplication.ui.e2e

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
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

class SessionRecoveryAndHistoryDeletionE2ETest {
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
    fun openSessionCanBeContinuedAndFinished() {
        val seeded = runBlocking {
            testContainer.container.seedWorkoutWithExercise().also {
                testContainer.container.workoutRepository.startWorkout(it.workoutId).getOrThrow()
            }
        }
        setContent()

        composeRule.waitForText("Продолжить «A»")
        composeRule.onNodeWithText("Продолжить «A»").performClick()
        composeRule.waitForText("Упражнение 1 из 1")

        composeRule.onNodeWithText("Пропустить упражнение").performClick()
        composeRule.waitForTag("session_finish_bottom")
        composeRule.onNodeWithTag("session_finish_bottom").performClick()
        composeRule.waitForText("Завершить тренировку?")
        composeRule.onNodeWithText("Завершить").performClick()
        composeRule.waitForText("Записать вес тела после тренировки?")
        composeRule.onNodeWithTag("body_weight_skip").performClick()
        composeRule.waitForNoText("Упражнение 1 из 1")
        composeRule.waitForText("Начать тренировку")
        composeRule.onNodeWithText("Продолжить «A»").assertDoesNotExist()
        assert(seeded.workoutId > 0)
    }

    @Test
    fun deletingWorkoutRemovesItsUnfinishedSession() {
        runBlocking {
            val container = testContainer.container
            val seeded = container.seedWorkoutWithExercise()
            container.workoutRepository.startWorkout(seeded.workoutId).getOrThrow()
        }
        setContent()

        composeRule.waitForText("Продолжить «A»")
        composeRule.onNodeWithContentDescription("Меню тренировки").performClick()
        composeRule.waitForText("Удалить")
        composeRule.onNodeWithText("Удалить").performClick()
        composeRule.waitForText("Удалить тренировку?")
        composeRule.onNodeWithText("Удалить").performClick()
        composeRule.waitForText("Создать тренировку")
        composeRule.waitForNoText("Продолжить «A»")
    }

    @Test
    fun switchingToAnotherWorkoutStartsItInsteadOfContinuingPrevious() {
        runBlocking {
            val container = testContainer.container
            val first = container.seedWorkoutWithExercise("A")
            val secondWorkoutId = container.programRepository.createWorkout("B").getOrThrow()
            container.programRepository.addExercise(secondWorkoutId, first.exerciseId).getOrThrow()
            container.workoutRepository.startWorkout(first.workoutId).getOrThrow()
        }
        setContent()

        composeRule.waitForText("Продолжить «A»")
        composeRule.onNodeWithText("B").performClick()
        composeRule.waitForText("Начать тренировку")
        composeRule.onNodeWithText("Продолжить «A»").assertDoesNotExist()
        composeRule.onNodeWithText("Начать тренировку").performClick()
        composeRule.waitForText("Упражнение 1 из 1")
    }

    @Test
    fun deletingWorkoutKeepsCompletedSessionInHistory() {
        runBlocking {
            val container = testContainer.container
            val seeded = container.seedWorkoutWithExercise()
            val sessionId = container.workoutRepository.startWorkout(seeded.workoutId).getOrThrow()
            container.workoutRepository.finishSession(sessionId).getOrThrow()
        }
        setContent()

        composeRule.waitForText("Начать тренировку")
        composeRule.onNodeWithContentDescription("Меню тренировки").performClick()
        composeRule.waitForText("Переименовать")
        composeRule.onNodeWithText("Удалить").performClick()
        composeRule.waitForText("Удалить тренировку?")
        composeRule.onNodeWithText("Удалить").performClick()
        composeRule.waitForText("Создать тренировку")

        composeRule.onNodeWithTag("nav_more").performClick()
        composeRule.onNodeWithText("Завершённые тренировки").performClick()
        composeRule.waitForText("A")
        composeRule.onNodeWithText("A").assertIsDisplayed()
    }
}
