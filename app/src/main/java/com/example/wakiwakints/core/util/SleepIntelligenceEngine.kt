package com.example.wakiwakints.core.util

import android.app.usage.UsageStatsManager
import android.content.Context
import java.util.*
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SleepIntelligenceEngine @Inject constructor(
    private val context: Context
) {
    fun getLastActivityTimestamp(): Long {
        val usageStatsManager = context.getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager
        val calendar = Calendar.getInstance()
        val endTime = calendar.timeInMillis
        calendar.add(Calendar.DAY_OF_YEAR, -1)
        val startTime = calendar.timeInMillis

        val stats = usageStatsManager.queryUsageStats(
            UsageStatsManager.INTERVAL_DAILY,
            startTime,
            endTime
        )

        return stats?.maxByOrNull { it.lastTimeUsed }?.lastTimeUsed ?: System.currentTimeMillis()
    }

    fun calculateSmartAlarmTime(lastActivity: Long, averageSleepHours: Double): Long {
        val cycleDurationMs = (1.5 * 60 * 60 * 1000).toLong()
        val averageSleepMs = (averageSleepHours * 60 * 60 * 1000).toLong()
        
        val numberOfCycles = Math.round(averageSleepMs.toDouble() / cycleDurationMs)
        val optimalSleepDuration = numberOfCycles * cycleDurationMs

        return lastActivity + optimalSleepDuration
    }
}