package com.example.myapplication.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import com.example.myapplication.support.TestAppContainer
import com.example.myapplication.support.seedWorkoutWithExercise
import com.example.myapplication.support.waitForNoText
import com.example.myapplication.support.waitForTag
import com.example.myapplication.support.waitForText
import com.example.myapplication.ui.theme.MyApplicationTheme
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class AppNavHostTest {
    @get:Rule
    val composeRule = createComposeRule()

    private lateinit var testContainer: TestAppContainer

    @Before
    fun setUp() {
        testContainer = TestAppContainer(ApplicationProvider.getApplicationContext())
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

    private fun leftOf(tag: String): Float =
        composeRule.onNodeWithTag(tag).fetchSemanticsNode().boundsInRoot.left

    private fun textLayout(tag: String, label: String): TextLayoutResult {
        val node = composeRule.onNode(
            hasText(label) and hasAnyAncestor(hasTestTag(tag)),
            useUnmergedTree = true,
        ).fetchSemanticsNode()
        val results = mutableListOf<TextLayoutResult>()
        node.config[SemanticsActions.GetTextLayoutResult].action?.invoke(results)
        return results.first()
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
    fun bottomNavigationHasR81Order() {
        setContent()

        assertTrue(leftOf("nav_today") < leftOf("nav_exercises"))
        assertTrue(leftOf("nav_exercises") < leftOf("nav_machines"))
        assertTrue(leftOf("nav_machines") < leftOf("nav_rules"))
        assertTrue(leftOf("nav_rules") < leftOf("nav_more"))
    }

    @Test
    fun bottomNavigationShowsIconsInsteadOfLetterStubs() {
        setContent()

        listOf("Т", "У", "С", "П", "Е").forEach { letter ->
            composeRule.onNodeWithText(letter).assertDoesNotExist()
        }
    }

    @Test
    fun bottomNavigationLabelsStaySingleLineAt100PercentAnd360dp() {
        composeRule.setContent {
            MyApplicationTheme {
                Box(modifier = Modifier.requiredWidth(360.dp)) {
                    AppNavHost(container = testContainer.container)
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
            assertEquals("$label: число строк", 1, layout.lineCount)
            assertTextFits(layout, maxLines = 1, label = label)
        }
    }

    @Test
    fun moreOpensCompletedWorkouts() {
        setContent()

        composeRule.onNodeWithTag("nav_more").performClick()
        composeRule.onNodeWithText("Завершённые тренировки").performClick()
        composeRule.onNodeWithText("Завершённых тренировок пока нет.").assertIsDisplayed()

        composeRule.onNodeWithContentDescription("Назад").performClick()
        composeRule.onNodeWithText("Завершённые тренировки").assertIsDisplayed()
    }

    @Test
    fun moreOpensProgress() {
        setContent()

        composeRule.onNodeWithTag("nav_more").performClick()
        composeRule.onNodeWithTag("more_progress").assertIsDisplayed().performClick()
        composeRule.onNodeWithText("Нужно хотя бы одно завершённое упражнение.")
            .assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Назад").performClick()
        composeRule.onNodeWithTag("more_completed").assertIsDisplayed()
        composeRule.onNodeWithTag("more_data").assertIsDisplayed()
    }

    @Test
    fun moreOpensDataAndNavigatesBack() {
        setContent()

        composeRule.onNodeWithTag("nav_more").performClick()
        composeRule.onNodeWithText("Данные").assertIsDisplayed().performClick()
        composeRule.onNodeWithText("Все данные хранятся на устройстве.").assertIsDisplayed()

        composeRule.onNodeWithContentDescription("Назад").performClick()
        composeRule.onNodeWithText("Прогресс").assertIsDisplayed()
    }

    @Test
    fun workoutExercisePickerAddsAndReturnsToWorkoutsAndPicker() {
        val (seeded, secondExerciseId) = runBlocking {
            val container = testContainer.container
            val seeded = container.seedWorkoutWithExercise()
            val secondId = container.exerciseRepository.addExercise(
                machineId = seeded.machineId,
                name = "Тяга",
                technique = null,
                restSeconds = 60,
                progressionRuleId = seeded.ruleId,
            ).getOrThrow()
            seeded to secondId
        }
        setContent()

        composeRule.waitForText("Начать тренировку")
        composeRule.onNodeWithText("Добавить упражнение").performClick()
        composeRule.waitForText("Выбрать упражнение")

        composeRule.onNodeWithTag("exercise_picker_row_${seeded.exerciseId}")
            .assertIsDisplayed()
            .performClick()
        composeRule.waitForText("Упражнение")
        composeRule.onNodeWithContentDescription("Назад").performClick()
        composeRule.waitForText("Выбрать упражнение")

        composeRule.onNodeWithTag("exercise_picker_row_${seeded.exerciseId}").performClick()
        composeRule.waitForText("Жим лёжа")
        composeRule.onNodeWithText("Сохранить").performClick()
        composeRule.waitForText("Выбрать упражнение")

        composeRule.onNodeWithContentDescription("Добавить упражнение «Тяга»").performClick()
        composeRule.waitForText("Добавить упражнение")
        composeRule.onNodeWithText("Выбрать упражнение").assertDoesNotExist()
        assertTrue(secondExerciseId > 0L)
    }

    @Test
    fun createMachineAfterSavedMachineOpensEmptyNewForm() {
        setContent()

        composeRule.onNodeWithTag("nav_machines").performClick()
        composeRule.waitForText("Создать тренажёр")
        composeRule.onNodeWithText("Создать тренажёр").performClick()
        composeRule.waitForText("Новый тренажёр")
        composeRule.onNodeWithText("Сохраните тренажёр, чтобы добавить ступени.")
            .performScrollTo()
            .assertIsDisplayed()
        composeRule.onNodeWithTag("machine_name_field").performTextInput("Жим Смита")
        composeRule.onNodeWithText("Сохранить").performScrollTo().performClick()
        composeRule.waitForText("Сетка пуста. Добавьте ступень — без неё расчёт веса недоступен.")

        composeRule.onNodeWithContentDescription("Назад").performClick()
        composeRule.waitForText("Создать тренажёр")
        composeRule.onNodeWithText("Создать тренажёр").performClick()
        composeRule.waitForText("Новый тренажёр")
        composeRule.onNodeWithText("Сохраните тренажёр, чтобы добавить ступени.")
            .performScrollTo()
            .assertIsDisplayed()
        composeRule.onNodeWithText("Жим Смита").assertDoesNotExist()
        composeRule.onNodeWithText("Удалить").assertDoesNotExist()

        composeRule.onNodeWithContentDescription("Назад").performClick()
        composeRule.waitForText("Жим Смита")
        composeRule.onNodeWithText("Жим Смита").performClick()
        composeRule.waitForText("Удалить")
        composeRule.onNodeWithTag("machine_name_field").assertTextContains("Жим Смита")
    }

    @Test
    fun newMachineStaysOnFormAndRepeatSaveReturnsToList() {
        setContent()

        composeRule.onNodeWithTag("nav_machines").performClick()
        composeRule.waitForText("Создать тренажёр")
        composeRule.onNodeWithText("Создать тренажёр").performClick()
        composeRule.waitForText("Новый тренажёр")
        composeRule.onNodeWithTag("machine_name_field").performTextInput("Жим Смита")
        composeRule.onNodeWithText("Сохранить").performScrollTo().performClick()
        composeRule.waitForText("Сетка пуста. Добавьте ступень — без неё расчёт веса недоступен.")
        composeRule.waitForNoText("Тренажёр создан", timeoutMillis = 7_000)
        composeRule.onNodeWithText("Удалить").assertIsDisplayed()

        composeRule.onNodeWithTag("new_weight_option_field")
            .performScrollTo()
            .performTextInput("20")
        composeRule.onNodeWithTag("new_weight_option_field").assertTextContains("20")
        composeRule.onNodeWithText("Добавить").performClick()
        composeRule.waitForTag("weight_option_field_1")

        composeRule.onNodeWithText("Сохранить").performScrollTo().performClick()
        composeRule.waitForText("Создать тренажёр")
        composeRule.waitForText("Жим Смита")
        composeRule.onNodeWithText("Сетка весов").assertDoesNotExist()
    }

    @Test
    fun editingExistingMachineReturnsToMachineList() {
        runBlocking {
            testContainer.container.machineRepository
                .addMachine("Жим Смита", 7.0, null)
                .getOrThrow()
        }
        setContent()

        composeRule.onNodeWithTag("nav_machines").performClick()
        composeRule.waitForText("Жим Смита")
        composeRule.onNodeWithText("Жим Смита").performClick()
        composeRule.waitForText("Удалить")
        composeRule.onNodeWithTag("machine_name_field")
            .performTextReplacement("Жим Смита 2")
        composeRule.onNodeWithText("Сохранить").performScrollTo().performClick()

        composeRule.waitForText("Создать тренажёр")
        composeRule.waitForText("Жим Смита 2")
        composeRule.onNodeWithText("Удалить").assertDoesNotExist()
    }

    @Test
    fun exerciseCreationAndEditFromExercisesReturnToList() {
        runBlocking {
            testContainer.container.machineRepository
                .addMachine("Жим Смита", 0.0, null)
                .getOrThrow()
        }
        setContent()

        composeRule.onNodeWithTag("nav_exercises").performClick()
        composeRule.waitForText("Создать упражнение")
        composeRule.onNodeWithText("Создать упражнение").performClick()
        composeRule.waitForText("Новое упражнение")
        composeRule.onAllNodes(hasSetTextAction())[0].performTextInput("Жим лёжа")
        composeRule.onNodeWithTag("exercise_machine_selector").performClick()
        composeRule.onNodeWithText("Жим Смита").performClick()
        composeRule.onNodeWithText("Сохранить").performScrollTo().performClick()

        composeRule.waitForText("Создать упражнение")
        composeRule.waitForText("Жим лёжа")
        composeRule.onNodeWithText("Новое упражнение").assertDoesNotExist()

        composeRule.onNodeWithText("Жим лёжа").performClick()
        composeRule.waitForText("Удалить")
        composeRule.onAllNodes(hasSetTextAction())[0].performTextReplacement("Тяга")
        composeRule.onNodeWithText("Сохранить").performScrollTo().performClick()

        composeRule.waitForText("Создать упражнение")
        composeRule.waitForText("Тяга")
        composeRule.onNodeWithText("Удалить").assertDoesNotExist()
    }

    @Test
    fun editingExerciseFromWorkoutReturnsToWorkouts() {
        runBlocking {
            testContainer.container.seedWorkoutWithExercise()
        }
        setContent()

        composeRule.waitForText("1. Жим лёжа")
        composeRule.onNodeWithContentDescription("Меню упражнения Жим лёжа").performClick()
        composeRule.waitForText("Редактировать")
        composeRule.onNodeWithText("Редактировать").performClick()
        composeRule.waitForText("Упражнение")
        composeRule.onAllNodes(hasSetTextAction())[0].performTextReplacement("Тяга")
        composeRule.onNodeWithText("Сохранить").performScrollTo().performClick()

        composeRule.waitForText("1. Тяга")
        composeRule.waitForText("Начать тренировку")
        composeRule.onNodeWithText("Упражнение").assertDoesNotExist()
    }

    @Test
    fun ruleCreateAndEditReturnToRuleList() {
        setContent()

        composeRule.onNodeWithTag("nav_rules").performClick()
        composeRule.waitForText("Создать правило")
        composeRule.onNodeWithText("Создать правило").performClick()
        composeRule.waitForText("Новое правило")
        composeRule.onAllNodes(hasSetTextAction())[0].performTextInput("Базовое")
        composeRule.onNodeWithText("Сохранить").performScrollTo().performClick()

        composeRule.waitForText("Создать правило")
        composeRule.waitForText("Базовое")
        composeRule.onNodeWithText("Новое правило").assertDoesNotExist()

        composeRule.onNodeWithText("Базовое").performClick()
        composeRule.waitForText("Удалить")
        composeRule.onAllNodes(hasSetTextAction())[0].performTextReplacement("Базовое 2")
        composeRule.onNodeWithText("Сохранить").performScrollTo().performClick()

        composeRule.waitForText("Создать правило")
        composeRule.waitForText("Базовое 2")
        composeRule.onNodeWithText("Удалить").assertDoesNotExist()
    }

    @Test
    fun sessionExercisePickerReturnsToPickerAndClosesAfterAdd() {
        val seeded = runBlocking {
            val container = testContainer.container
            val seeded = container.seedWorkoutWithExercise()
            container.exerciseRepository.addExercise(
                machineId = seeded.machineId,
                name = "Тяга",
                technique = null,
                restSeconds = 60,
                progressionRuleId = seeded.ruleId,
            ).getOrThrow()
            seeded
        }
        setContent()

        composeRule.waitForText("Начать тренировку")
        composeRule.onNodeWithText("Начать тренировку").performClick()
        composeRule.waitForText("Упражнение 1 из 1")
        composeRule.onNodeWithText("Добавить упражнение").performScrollTo().performClick()
        composeRule.waitForTag("session_exercise_picker_sheet")
        composeRule.waitForTag("exercise_picker_row_${seeded.exerciseId}")

        composeRule.onNodeWithTag("exercise_picker_row_${seeded.exerciseId}").performClick()
        composeRule.waitForText("Упражнение")
        composeRule.onNodeWithContentDescription("Назад").performClick()
        composeRule.waitForTag("session_exercise_picker_sheet")
        composeRule.waitForTag("exercise_picker_row_${seeded.exerciseId}")

        composeRule.onNodeWithTag("exercise_picker_row_${seeded.exerciseId}").performClick()
        composeRule.waitForText("Жим лёжа")
        composeRule.onNodeWithText("Сохранить").performClick()
        composeRule.waitForTag("session_exercise_picker_sheet")
        composeRule.waitForTag("exercise_picker_row_${seeded.exerciseId}")

        composeRule.onNodeWithContentDescription("Добавить упражнение «Тяга»").performClick()
        composeRule.waitForText("Упражнение 2 из 2")
        composeRule.onNodeWithTag("session_exercise_picker_sheet").assertDoesNotExist()
    }
}
