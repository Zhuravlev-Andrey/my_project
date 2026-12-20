package com.example.myapplication.ui.catalog

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import com.example.myapplication.domain.catalog.Machine
import com.example.myapplication.ui.theme.MyApplicationTheme
import org.junit.Rule
import org.junit.Test
import java.io.ByteArrayOutputStream

class MachineListScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    private fun setContent(uiState: MachineListUiState) {
        composeRule.setContent {
            MyApplicationTheme {
                MachineListScreen(
                    uiState = uiState,
                    message = null,
                    onMessageShown = {},
                    onMachineClick = {},
                    onAddClick = {},
                )
            }
        }
    }

    @Test
    fun emptyStateShowsHint() {
        setContent(MachineListUiState.Empty)

        composeRule
            .onNodeWithText(
                "Здесь хранятся тренажёры и их сетки весов. Добавьте первый тренажёр, чтобы " +
                    "создавать упражнения.",
            )
            .assertIsDisplayed()
    }

    @Test
    fun contentStateShowsMachineWithoutBaseWeight() {
        setContent(
            MachineListUiState.Content(
                listOf(
                    Machine(id = 1, name = "Жим Смита", baseWeightKg = 7.0, note = "настройка сиденья"),
                ),
            ),
        )

        composeRule.onNodeWithText("Жим Смита").assertIsDisplayed()
        composeRule.onNodeWithText("настройка сиденья").assertIsDisplayed()
        composeRule.onNodeWithText("база 7 кг").assertDoesNotExist()
    }

    @Test
    fun addButtonIsShown() {
        setContent(MachineListUiState.Empty)

        composeRule.onNodeWithText("Создать тренажёр").assertIsDisplayed()
    }

    private fun createJpeg(): ByteArray {
        val bitmap = Bitmap.createBitmap(16, 12, Bitmap.Config.ARGB_8888)
        Canvas(bitmap).drawColor(Color.rgb(40, 90, 140))
        val output = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, 80, output)
        bitmap.recycle()
        return output.toByteArray()
    }

    @Test
    fun showsPhotoThumbnailWhenMachineHasPhoto() {
        setContent(
            MachineListUiState.Content(
                machines = listOf(Machine(id = 1, name = "Жим Смита", baseWeightKg = 7.0, note = null)),
                photos = mapOf(1L to createJpeg()),
            ),
        )

        composeRule.onNodeWithTag("machine_list_photo_1", useUnmergedTree = true)
            .assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Фото тренажёра Жим Смита").assertIsDisplayed()
    }

    @Test
    fun hidesPhotoThumbnailWhenMachineHasNoPhoto() {
        setContent(
            MachineListUiState.Content(
                machines = listOf(Machine(id = 1, name = "Жим Смита", baseWeightKg = 7.0, note = null)),
            ),
        )

        composeRule.onNodeWithTag("machine_list_photo_1", useUnmergedTree = true)
            .assertDoesNotExist()
    }

    @Test
    fun listHasNoInlineDelete() {
        setContent(
            MachineListUiState.Content(
                listOf(Machine(id = 1, name = "Жим Смита", baseWeightKg = 7.0, note = null)),
            ),
        )

        composeRule.onNodeWithText("Удалить").assertDoesNotExist()
    }
}
