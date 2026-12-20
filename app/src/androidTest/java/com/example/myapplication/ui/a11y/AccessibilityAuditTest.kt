package com.example.myapplication.ui.a11y

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import com.example.myapplication.support.TestAppContainer
import com.example.myapplication.support.assertAccessibleClickTargets
import com.example.myapplication.support.assertAllContentDescriptionsNonBlank
import com.example.myapplication.support.assertNoContentDescriptionNodes
import com.example.myapplication.support.seedWorkoutWithExercise
import com.example.myapplication.support.waitForNoText
import com.example.myapplication.support.waitForText
import com.example.myapplication.ui.navigation.AppNavHost
import com.example.myapplication.ui.theme.MyApplicationTheme
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class AccessibilityAuditTest {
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
    fun workoutListDialogAndSessionHaveAccessibleTargets() {
        runBlocking { testContainer.container.seedWorkoutWithExercise() }
        setContent()

        composeRule.waitForText("Начать тренировку")
        composeRule.assertAccessibleClickTargets()

        composeRule.onNodeWithContentDescription("Меню тренировки").performClick()
        composeRule.waitForText("Переименовать")
        composeRule.assertAccessibleClickTargets()
        composeRule.onNodeWithText("Переименовать").performClick()
        composeRule.waitForText("Название")
        composeRule.assertAccessibleClickTargets()
        composeRule.onNodeWithText("Отмена").performClick()
        composeRule.waitForNoText("Название")

        composeRule.onNodeWithText("Начать тренировку").performClick()
        composeRule.waitForText("Упражнение 1 из 1")
        composeRule.assertAccessibleClickTargets()
    }

    @Test
    fun moreHistoryProgressAndDataHaveAccessibleTargets() {
        runBlocking {
            val container = testContainer.container
            val seeded = container.seedWorkoutWithExercise()
            val sessionId = container.workoutRepository.startWorkout(seeded.workoutId).getOrThrow()
            container.workoutRepository.finishSession(sessionId).getOrThrow()
        }
        setContent()

        composeRule.waitForText("Начать тренировку")
        composeRule.onNodeWithTag("nav_more").performClick()
        composeRule.waitForText("Завершённые тренировки")
        composeRule.assertAccessibleClickTargets()

        composeRule.onNodeWithText("Завершённые тренировки").performClick()
        composeRule.waitForText("A")
        composeRule.assertAccessibleClickTargets()

        composeRule.onNodeWithText("A").performClick()
        composeRule.waitForText("Жим лёжа")
        composeRule.assertAccessibleClickTargets()
        composeRule.onNodeWithContentDescription("Назад").performClick()
        composeRule.waitForText("Завершённые тренировки")
        composeRule.onNodeWithContentDescription("Назад").performClick()
        composeRule.waitForText("Прогресс")

        composeRule.onNodeWithText("Прогресс").performClick()
        composeRule.waitForText("Нужно хотя бы одно завершённое упражнение.")
        composeRule.assertAccessibleClickTargets()
        composeRule.onNodeWithContentDescription("Назад").performClick()
        composeRule.waitForText("Данные")
        composeRule.onNodeWithText("Данные").performClick()
        composeRule.waitForText("Все данные хранятся на устройстве.")
        composeRule.assertAccessibleClickTargets()
    }

    @Test
    fun iconButtonsHaveDescriptionsAndDecorativeIconsAreNotAnnounced() {
        runBlocking { testContainer.container.seedWorkoutWithExercise() }
        setContent()

        composeRule.waitForText("Начать тренировку")
        composeRule.onNodeWithContentDescription("Создать тренировку").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Меню тренировки").assertIsDisplayed()
        composeRule.assertAllContentDescriptionsNonBlank()

        composeRule.onNodeWithTag("nav_more").performClick()
        composeRule.waitForText("Завершённые тренировки")
        composeRule.assertNoContentDescriptionNodes()
    }

    @Test
    fun catalogListsAndFormHaveAccessibleTargets() {
        setContent()

        composeRule.waitForText("Создать тренировку")
        composeRule.onNodeWithTag("nav_machines").performClick()
        composeRule.waitForText("Создать тренажёр")
        composeRule.assertAccessibleClickTargets()
        composeRule.onNodeWithText("Создать тренажёр").performClick()
        composeRule.waitForText("Сохранить")
        composeRule.assertAccessibleClickTargets()
        composeRule.onNodeWithContentDescription("Назад").performClick()
        composeRule.waitForText("Создать тренажёр")

        composeRule.onNodeWithTag("nav_exercises").performClick()
        composeRule.waitForText("Создать упражнение")
        composeRule.assertAccessibleClickTargets()

        composeRule.onNodeWithTag("nav_rules").performClick()
        composeRule.waitForText("Создать правило")
        composeRule.assertAccessibleClickTargets()
    }
}
