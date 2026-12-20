package com.example.myapplication

import com.example.myapplication.domain.progression.BodyWeightEntry
import com.example.myapplication.domain.progression.ChartPoint
import com.example.myapplication.domain.progression.MaxEntry
import com.example.myapplication.domain.progression.ProgressPeriod
import com.example.myapplication.domain.progression.ProgressPeriodFilter
import java.text.SimpleDateFormat
import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ProgressPeriodFilterTest {
    private val nowMillis: Long =
        SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).parse("2026-12-20 12:00")!!.time

    private fun millis(date: String): Long =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(date)!!.time

    private fun max(id: Long, date: String, weight: Double = 100.0) =
        MaxEntry(id = id, weightKg = weight, gridPosition = id.toInt(), setOn = millis(date))

    private fun point(date: String) = ChartPoint(localDate = date, weightKg = 100.0)

    private fun weight(date: String) = BodyWeightEntry(weightKg = 80.0, localDate = date)

    @Test
    fun last30DaysIncludesBoundaryAndExcludesOlderEntries() {
        val entries = listOf(
            max(1, "2026-11-20"),
            max(2, "2026-11-21"),
            max(3, "2026-12-20"),
        )

        val filtered = ProgressPeriodFilter.filterMaxHistory(
            entries,
            ProgressPeriod.Last30Days,
            nowMillis,
        )

        assertEquals(listOf(2L, 3L), filtered.map { it.id })
    }

    @Test
    fun monthFiltersByYearMonth() {
        val entries = listOf(
            weight("2026-10-31"),
            weight("2026-11-01"),
            weight("2026-11-30"),
            weight("2026-12-01"),
        )

        val filtered = ProgressPeriodFilter.filterBodyWeight(
            entries,
            ProgressPeriod.Month("2026-11"),
            nowMillis,
        )

        assertEquals(listOf("2026-11-01", "2026-11-30"), filtered.map { it.localDate })
    }

    @Test
    fun allTimeKeepsEverything() {
        val entries = listOf(point("2020-01-01"), point("2026-12-20"))

        val filtered = ProgressPeriodFilter.filterChartPoints(
            entries,
            ProgressPeriod.AllTime,
            nowMillis,
        )

        assertEquals(entries, filtered)
    }

    @Test
    fun bodyWeightChartPointsAreChronologicalOldestFirst() {
        val newestFirst = listOf(
            BodyWeightEntry(weightKg = 81.0, localDate = "2026-12-15"),
            BodyWeightEntry(weightKg = 80.0, localDate = "2026-12-01"),
        )

        val points = ProgressPeriodFilter.bodyWeightChartPoints(newestFirst)

        assertEquals(listOf("2026-12-01", "2026-12-15"), points.map { it.localDate })
        assertEquals(listOf(80.0, 81.0), points.map { it.weightKg })
    }

    @Test
    fun availableMonthsAreDistinctAndNewestFirst() {
        val maxEntries = listOf(
            max(1, "2026-10-05"),
            max(2, "2026-12-15"),
            max(3, "2026-10-20"),
            max(4, "2026-11-10"),
        )
        val weights = listOf(
            weight("2026-09-01"),
            weight("2026-12-15"),
            weight("2026-12-01"),
            weight("2026-09-20"),
        )

        assertEquals(
            listOf("2026-12", "2026-11", "2026-10"),
            ProgressPeriodFilter.maxHistoryMonths(maxEntries),
        )
        assertEquals(
            listOf("2026-12", "2026-09"),
            ProgressPeriodFilter.bodyWeightMonths(weights),
        )
        assertTrue(ProgressPeriodFilter.maxHistoryMonths(emptyList()).isEmpty())
    }
}
