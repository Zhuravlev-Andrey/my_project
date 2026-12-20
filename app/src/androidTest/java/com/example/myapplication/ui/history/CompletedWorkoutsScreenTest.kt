package com.example.myapplication.ui.history

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.example.myapplication.domain.history.CompletedSessionSummary
import com.example.myapplication.ui.theme.MyApplicationTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test

class CompletedWorkoutsScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val sessions = listOf(
        CompletedSessionSummary(
            sessionId = 7,
            workoutName = "A",
            localDate = "2026-12-20",
            startedAt = 1000,
        ),
    )

    private fun setContent(
        sessionList: List<CompletedSessionSummary> = sessions,
        onDeleteSession: (Long) -> Unit = {},
    ) {
        composeRule.setContent {
            MyApplicationTheme {
                CompletedWorkoutsScreen(
                    sessions = sessionList,
                    message = null,
                    onMessageShown = {},
                    onDeleteSession = onDeleteSession,
                    onSessionClick = {},
                    onBack = {},
                )
            }
        }
    }

    @Test
    fun menuDeleteCanBeCancelled() {
        var deletedId: Long? = null
        setContent(onDeleteSession = { deletedId = it })

        composeRule.onNodeWithContentDescription("Меню тренировки A").performClick()
        composeRule.onNodeWithText("Удалить").performClick()
        composeRule.onNodeWithText("Удалить тренировку?").assertIsDisplayed()
        composeRule.onNodeWithText("Отмена").performClick()

        assertNull(deletedId)
        composeRule.onNodeWithText("Удалить тренировку?").assertDoesNotExist()
    }

    @Test
    fun menuDeleteConfirmsAndDeletesSession() {
        var deletedId: Long? = null
        setContent(onDeleteSession = { deletedId = it })

        composeRule.onNodeWithContentDescription("Меню тренировки A").performClick()
        composeRule.onNodeWithText("Удалить").performClick()
        composeRule.onNodeWithText("Удалить").performClick()

        assertEquals(7L, deletedId)
    }

    @Test
    fun emptyStateIsShown() {
        setContent(sessionList = emptyList())

        composeRule.onNodeWithText("Завершённых тренировок пока нет.").assertIsDisplayed()
    }
}
