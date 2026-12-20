package com.example.myapplication.ui.e2e

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.LocalActivityResultRegistryOwner
import androidx.activity.result.ActivityResultRegistry
import androidx.activity.result.ActivityResultRegistryOwner
import androidx.activity.result.contract.ActivityResultContract
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.core.app.ActivityOptionsCompat
import androidx.test.core.app.ApplicationProvider
import com.example.myapplication.data.backup.BackupFormat
import com.example.myapplication.support.TestAppContainer
import com.example.myapplication.support.seedWorkoutWithExercise
import com.example.myapplication.support.waitForText
import com.example.myapplication.ui.navigation.AppNavHost
import com.example.myapplication.ui.theme.MyApplicationTheme
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import java.io.File

class JsonBackupE2ETest {
    @get:Rule
    val composeRule = createComposeRule()

    private lateinit var testContainer: TestAppContainer
    private lateinit var context: Context
    private lateinit var backupFile: File
    private lateinit var registry: FakeActivityResultRegistry
    private lateinit var registryOwner: FakeRegistryOwner

    private class FakeActivityResultRegistry : ActivityResultRegistry() {
        var nextUri: Uri? = null
        var launches = 0
        var lastInput: Any? = null

        override fun <I, O> onLaunch(
            requestCode: Int,
            contract: ActivityResultContract<I, O>,
            input: I,
            options: ActivityOptionsCompat?,
        ) {
            launches += 1
            lastInput = input
            val uri = nextUri
            if (uri == null) {
                dispatchResult(requestCode, Activity.RESULT_CANCELED, null)
            } else {
                dispatchResult(requestCode, Activity.RESULT_OK, Intent().setData(uri))
            }
        }
    }

    private class FakeRegistryOwner(
        override val activityResultRegistry: ActivityResultRegistry,
    ) : ActivityResultRegistryOwner

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        testContainer = TestAppContainer(context)
        backupFile = File(context.cacheDir, "workout-backup-e2e.json")
        backupFile.delete()
        registry = FakeActivityResultRegistry()
        registryOwner = FakeRegistryOwner(registry)
        registry.nextUri = Uri.fromFile(backupFile)
    }

    @After
    fun tearDown() {
        testContainer.close()
        backupFile.delete()
    }

    private fun setContent() {
        composeRule.setContent {
            CompositionLocalProvider(
                LocalActivityResultRegistryOwner provides registryOwner,
            ) {
                MyApplicationTheme { AppNavHost(container = testContainer.container) }
            }
        }
    }

    @Test
    fun exportsToSelectedDocumentAndImportsWithPreviewAndConfirmation() {
        runBlocking {
            val container = testContainer.container
            val seeded = container.seedWorkoutWithExercise()
            val sessionId = container.workoutRepository.startWorkout(seeded.workoutId).getOrThrow()
            val exercise = container.workoutRepository.loadSession(sessionId)!!.exercises.first()
            container.workoutRepository.saveExerciseMax(sessionId, exercise.id, 40.0).getOrThrow()
            container.workoutRepository.finishSession(sessionId).getOrThrow()
        }
        setContent()

        composeRule.onNodeWithTag("nav_more").performClick()
        composeRule.onNodeWithText("Данные").performClick()
        composeRule.waitForText("Экспортировать данные")

        composeRule.onNodeWithText("Экспортировать данные").performClick()
        composeRule.waitForText("Данные экспортированы")

        assertEquals(1, registry.launches)
        assertTrue(
            "Имя файла экспорта",
            Regex("workout-backup-\\d{8}-\\d{4}\\.json").matches(registry.lastInput as String),
        )
        assertTrue("Файл экспорта должен существовать", backupFile.isFile)
        val exported = BackupFormat.parseAndValidate(backupFile.readText())
        assertEquals(1, exported.tables.machine.size)
        assertEquals(1, exported.tables.session.size)
        assertEquals(1, exported.tables.exerciseMax.size)

        val extraMachineId = runBlocking {
            val id = testContainer.container.machineRepository
                .addMachine("Лишний", 0.0, null)
                .getOrThrow()
            assertEquals(2, testContainer.container.machineRepository.observeMachines().first().size)
            id
        }
        assertTrue(extraMachineId > 0)

        composeRule.onNodeWithText("Импортировать данные").performClick()
        composeRule.waitForText("Импортировать данные?")
        assertEquals(2, registry.launches)
        composeRule.onNodeWithText("Импортировать").performClick()
        composeRule.waitForText("Данные импортированы")

        runBlocking {
            val machines = testContainer.container.machineRepository.observeMachines().first()
            assertEquals(1, machines.size)
            assertEquals("Тренажёр", machines.single().name)
            val sessions = testContainer.container.historyRepository
                .observeCompletedSessions()
                .first()
            assertEquals(1, sessions.size)
        }
    }

    @Test
    fun importOfBrokenFileShowsRussianErrorAndKeepsData() {
        val seeded = runBlocking {
            val container = testContainer.container
            val seeded = container.seedWorkoutWithExercise()
            seeded
        }
        backupFile.writeText("{broken json")
        setContent()

        composeRule.onNodeWithTag("nav_more").performClick()
        composeRule.onNodeWithText("Данные").performClick()
        composeRule.waitForText("Импортировать данные")
        composeRule.onNodeWithText("Импортировать данные").performClick()
        composeRule.waitForText("Файл повреждён или не является резервной копией")
        composeRule.onNodeWithText("Импортировать данные?").assertDoesNotExist()

        runBlocking {
            val machines = testContainer.container.machineRepository.observeMachines().first()
            assertEquals(1, machines.size)
            assertEquals(seeded.machineId, machines.single().id)
        }
    }
}
