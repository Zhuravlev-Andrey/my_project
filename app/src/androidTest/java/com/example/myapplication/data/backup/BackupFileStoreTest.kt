package com.example.myapplication.data.backup

import android.content.Context
import android.net.Uri
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File

@RunWith(AndroidJUnit4::class)
class BackupFileStoreTest {
    @Test
    fun writesAndReadsUtf8JsonThroughContentResolverUri() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val file = File(context.cacheDir, "backup-store-test.json")
        file.delete()
        val uri = Uri.fromFile(file)
        val store = BackupFileStore(context.contentResolver)
        val json = """{"name":"Треня"}"""

        store.write(uri, json)

        assertEquals(json, store.read(uri))
        file.delete()
    }
}
