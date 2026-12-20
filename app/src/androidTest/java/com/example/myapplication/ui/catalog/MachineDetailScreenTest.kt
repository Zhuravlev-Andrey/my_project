package com.example.myapplication.ui.catalog

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performImeAction
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.unit.dp
import com.example.myapplication.domain.catalog.WeightOption
import com.example.myapplication.ui.theme.MyApplicationTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.io.ByteArrayOutputStream

class MachineDetailScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    private fun createJpeg(): ByteArray {
        val bitmap = Bitmap.createBitmap(16, 12, Bitmap.Config.ARGB_8888)
        Canvas(bitmap).drawColor(Color.rgb(40, 90, 140))
        val output = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, 80, output)
        bitmap.recycle()
        return output.toByteArray()
    }

    private fun setContent(
        isNew: Boolean,
        weightOptions: List<WeightOption> = emptyList(),
        onUpdateWeight: (Long, String) -> Unit = { _, _ -> },
        form: MachineDetailFormState = MachineDetailFormState(name = "Жим Смита", baseWeight = "7"),
        onPickPhotoFromGallery: () -> Unit = {},
        onTakePhoto: () -> Unit = {},
        onDeletePhoto: () -> Unit = {},
    ) {
        composeRule.setContent {
            MyApplicationTheme {
                MachineDetailScreen(
                    isNew = isNew,
                    form = form,
                    weightOptions = weightOptions,
                    newWeight = "",
                    weightError = null,
                    message = null,
                    onMessageShown = {},
                    onBack = {},
                    onNameChange = {},
                    onBaseWeightChange = {},
                    onNoteChange = {},
                    onSave = {},
                    onNewWeightChange = {},
                    onAddWeight = {},
                    onUpdateWeight = onUpdateWeight,
                    onDeleteWeight = {},
                    onDeleteMachine = {},
                    onPickPhotoFromGallery = onPickPhotoFromGallery,
                    onTakePhoto = onTakePhoto,
                    onDeletePhoto = onDeletePhoto,
                )
            }
        }
    }

    @Test
    fun newMachineShowsNoDeleteAction() {
        setContent(isNew = true)

        composeRule.onNodeWithText("Удалить").assertDoesNotExist()
    }

    @Test
    fun existingMachineShowsDeleteAction() {
        setContent(isNew = false)

        composeRule.onNodeWithText("Удалить").assertIsDisplayed()
    }

    @Test
    fun newMachineShowsGridHint() {
        setContent(isNew = true)

        composeRule.onNodeWithText("Название").assertIsDisplayed()
        composeRule.onNodeWithText("Сохраните тренажёр, чтобы добавить ступени.").assertIsDisplayed()
    }

    @Test
    fun savedMachineShowsEmptyGridHint() {
        setContent(isNew = false)

        composeRule
            .onNodeWithText("Сетка пуста. Добавьте ступень — без неё расчёт веса недоступен.")
            .assertIsDisplayed()
    }

    @Test
    fun baseWeightIsOptionalInForm() {
        setContent(isNew = false)

        composeRule.onNodeWithText("Базовый вес, кг (необязательно)").assertIsDisplayed()
    }

    @Test
    fun stepHasNoOkAndNoManualReorderButtons() {
        setContent(
            isNew = false,
            weightOptions = listOf(WeightOption(id = 1, machineId = 1, valueKg = 20.0, position = 1)),
        )

        composeRule.onNodeWithText("OK").assertDoesNotExist()
        composeRule.onNodeWithText("Выше").assertDoesNotExist()
        composeRule.onNodeWithText("Ниже").assertDoesNotExist()
    }

    @Test
    fun stepValueSavesOnImeDone() {
        var updated: Pair<Long, String>? = null
        setContent(
            isNew = false,
            weightOptions = listOf(WeightOption(id = 1, machineId = 1, valueKg = 20.0, position = 1)),
            onUpdateWeight = { id, value -> updated = id to value },
        )
        composeRule.onNodeWithText("20").performClick()
        composeRule.onNodeWithText("20").performTextReplacement("22")
        composeRule.onNodeWithText("22").performImeAction()
        composeRule.waitForIdle()

        assertEquals(1L to "22", updated)
    }

    @Test
    fun stepValueSavesOnFocusLoss() {
        var updated: Pair<Long, String>? = null
        setContent(
            isNew = false,
            weightOptions = listOf(WeightOption(id = 1, machineId = 1, valueKg = 20.0, position = 1)),
            onUpdateWeight = { id, value -> updated = id to value },
        )
        val field = composeRule.onNodeWithText("20")
        field.performClick()
        field.performTextReplacement("22")
        composeRule.onNodeWithText("7").performClick()
        composeRule.waitForIdle()

        assertEquals(1L to "22", updated)
    }

    @Test
    fun weightStepDeleteIsAccessibleCircleIconInSameRowWithField() {
        setContent(
            isNew = false,
            weightOptions = listOf(WeightOption(id = 1, machineId = 1, valueKg = 20.0, position = 1)),
        )

        val field = composeRule.onNodeWithTag("weight_option_field_1")
            .fetchSemanticsNode().boundsInRoot
        val delete = composeRule.onNodeWithTag("weight_option_delete_1")
            .assertIsDisplayed()
            .assertHeightIsAtLeast(48.dp)
            .fetchSemanticsNode().boundsInRoot
        composeRule.onNodeWithContentDescription("Удалить ступень 1").assertIsDisplayed()
        assertTrue(delete.left >= field.right)
        assertTrue(delete.top < field.bottom && delete.bottom > field.top)
    }

    @Test
    fun photoBlockWithoutPhotoShowsOnlyAddAction() {
        setContent(isNew = false)

        composeRule.onNodeWithTag("machine_photo_block").assertIsDisplayed()
        composeRule.onNodeWithText("Добавить фото").assertIsDisplayed()
        composeRule.onNodeWithText("Заменить").assertDoesNotExist()
        composeRule.onNodeWithText("Удалить фото").assertDoesNotExist()
    }

    @Test
    fun photoBlockWithPhotoShowsReplaceAndDeleteOnly() {
        setContent(
            isNew = false,
            form = MachineDetailFormState(
                name = "Жим Смита",
                baseWeight = "7",
                photoJpeg = createJpeg(),
            ),
        )

        composeRule.onNodeWithText("Заменить").assertIsDisplayed()
        composeRule.onNodeWithText("Удалить фото").assertIsDisplayed()
        composeRule.onNodeWithText("Добавить фото").assertDoesNotExist()
    }

    @Test
    fun deletingPhotoReturnsBlockToAddOnlyState() {
        val jpeg = createJpeg()
        composeRule.setContent {
            var photo by remember { mutableStateOf<ByteArray?>(jpeg) }
            MyApplicationTheme {
                MachineDetailScreen(
                    isNew = false,
                    form = MachineDetailFormState(
                        name = "Жим Смита",
                        baseWeight = "7",
                        photoJpeg = photo,
                    ),
                    weightOptions = emptyList(),
                    newWeight = "",
                    weightError = null,
                    message = null,
                    onMessageShown = {},
                    onBack = {},
                    onNameChange = {},
                    onBaseWeightChange = {},
                    onNoteChange = {},
                    onSave = {},
                    onNewWeightChange = {},
                    onAddWeight = {},
                    onUpdateWeight = { _, _ -> },
                    onDeleteWeight = {},
                    onDeleteMachine = {},
                    onDeletePhoto = { photo = null },
                )
            }
        }

        composeRule.onNodeWithText("Удалить фото").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithText("Добавить фото").assertIsDisplayed()
        composeRule.onNodeWithText("Заменить").assertDoesNotExist()
        composeRule.onNodeWithText("Удалить фото").assertDoesNotExist()
    }

    @Test
    fun photoSourceDialogOffersCameraAndGallery() {
        var galleryCalls = 0
        var cameraCalls = 0
        setContent(
            isNew = false,
            onPickPhotoFromGallery = { galleryCalls += 1 },
            onTakePhoto = { cameraCalls += 1 },
        )

        composeRule.onNodeWithText("Добавить фото").performClick()
        composeRule.onNodeWithText("Источник фото").assertIsDisplayed()
        composeRule.onNodeWithText("Камера").assertIsDisplayed()
        composeRule.onNodeWithText("Галерея").performClick()
        composeRule.waitForIdle()
        assertEquals(1, galleryCalls)
        assertEquals(0, cameraCalls)

        composeRule.onNodeWithText("Добавить фото").performClick()
        composeRule.onNodeWithText("Камера").performClick()
        composeRule.waitForIdle()
        assertEquals(1, cameraCalls)
    }

    @Test
    fun addStepFieldAndButtonShareRow() {
        setContent(
            isNew = false,
            weightOptions = listOf(WeightOption(id = 1, machineId = 1, valueKg = 20.0, position = 1)),
        )

        val field = composeRule.onNodeWithTag("new_weight_option_field")
            .fetchSemanticsNode().boundsInRoot
        val add = composeRule.onNodeWithText("Добавить")
            .fetchSemanticsNode().boundsInRoot
        assertTrue(add.left >= field.right)
        assertTrue(add.top < field.bottom && add.bottom > field.top)
    }
}
