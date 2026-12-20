package com.example.myapplication.ui.a11y

import android.content.Context
import android.content.res.Configuration
import androidx.test.core.app.ApplicationProvider
import com.example.myapplication.R
import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Test

class PluralStringsTest {
    private val resources = ApplicationProvider.getApplicationContext<Context>().let { base ->
        val config = Configuration(base.resources.configuration).apply {
            setLocale(Locale.forLanguageTag("ru"))
        }
        base.createConfigurationContext(config).resources
    }

    @Test
    fun setCountUsesRussianForms() {
        assertForms(
            pluralId = R.plurals.set_count,
            expected = mapOf(
                1 to "1 подход",
                2 to "2 подхода",
                5 to "5 подходов",
                11 to "11 подходов",
                21 to "21 подход",
            ),
        )
    }

    @Test
    fun repCountUsesRussianForms() {
        assertForms(
            pluralId = R.plurals.rep_count,
            expected = mapOf(
                1 to "1 повтор",
                2 to "2 повтора",
                5 to "5 повторов",
                11 to "11 повторов",
                21 to "21 повтор",
            ),
        )
    }

    @Test
    fun exerciseCountUsesRussianForms() {
        assertForms(
            pluralId = R.plurals.exercise_count,
            expected = mapOf(
                1 to "1 упражнение",
                2 to "2 упражнения",
                5 to "5 упражнений",
                11 to "11 упражнений",
                21 to "21 упражнение",
            ),
        )
    }

    @Test
    fun dayCountUsesRussianForms() {
        assertForms(
            pluralId = R.plurals.day_count,
            expected = mapOf(
                1 to "1 день",
                2 to "2 дня",
                5 to "5 дней",
                11 to "11 дней",
                21 to "21 день",
            ),
        )
    }

    private fun assertForms(pluralId: Int, expected: Map<Int, String>) {
        expected.forEach { (count, text) ->
            assertEquals(text, resources.getQuantityString(pluralId, count, count))
        }
    }
}
