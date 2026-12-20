package com.example.myapplication.domain.progression

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

sealed interface ProgressPeriod {
    data object Last30Days : ProgressPeriod

    data class Month(val yearMonth: String) : ProgressPeriod

    data object AllTime : ProgressPeriod
}

object ProgressPeriodFilter {
    private const val DATE_PATTERN = "yyyy-MM-dd"
    private const val WINDOW_DAYS = 30

    fun filterMaxHistory(
        entries: List<MaxEntry>,
        period: ProgressPeriod,
        nowMillis: Long,
    ): List<MaxEntry> = entries.filter { matches(localDate(it.setOn), period, nowMillis) }

    fun filterChartPoints(
        points: List<ChartPoint>,
        period: ProgressPeriod,
        nowMillis: Long,
    ): List<ChartPoint> = points.filter { matches(it.localDate, period, nowMillis) }

    fun filterBodyWeight(
        entries: List<BodyWeightEntry>,
        period: ProgressPeriod,
        nowMillis: Long,
    ): List<BodyWeightEntry> = entries.filter { matches(it.localDate, period, nowMillis) }

    fun maxHistoryMonths(entries: List<MaxEntry>): List<String> =
        entries.map { localDate(it.setOn).take(7) }.distinct().sortedDescending()

    fun bodyWeightMonths(entries: List<BodyWeightEntry>): List<String> =
        entries.map { it.localDate.take(7) }.distinct().sortedDescending()

    fun bodyWeightChartPoints(entries: List<BodyWeightEntry>): List<ChartPoint> =
        entries.asReversed().map { ChartPoint(localDate = it.localDate, weightKg = it.weightKg) }

    private fun matches(localDate: String, period: ProgressPeriod, nowMillis: Long): Boolean =
        when (period) {
            ProgressPeriod.AllTime -> true
            ProgressPeriod.Last30Days -> localDate >= thresholdDate(nowMillis)
            is ProgressPeriod.Month -> localDate.startsWith(period.yearMonth)
        }

    private fun thresholdDate(nowMillis: Long): String {
        val calendar = Calendar.getInstance().apply {
            timeInMillis = nowMillis
            add(Calendar.DAY_OF_YEAR, -(WINDOW_DAYS - 1))
        }
        return SimpleDateFormat(DATE_PATTERN, Locale.US).format(calendar.time)
    }

    private fun localDate(timestamp: Long): String =
        SimpleDateFormat(DATE_PATTERN, Locale.US).format(Date(timestamp))
}
