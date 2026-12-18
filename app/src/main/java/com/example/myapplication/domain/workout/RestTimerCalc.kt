package com.example.myapplication.domain.workout

import kotlin.math.ceil

fun remainingRestSeconds(nowMillis: Long, startedAt: Long, totalSeconds: Int): Int {
    if (totalSeconds <= 0) return 0
    val elapsedSeconds = (nowMillis - startedAt) / 1000.0
    return ceil(totalSeconds - elapsedSeconds).toInt().coerceAtLeast(0)
}
