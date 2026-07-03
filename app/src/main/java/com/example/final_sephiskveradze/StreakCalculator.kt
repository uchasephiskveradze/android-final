package com.example.final_sephiskveradze

import com.example.final_sephiskveradze.data.BrushingSession
import java.util.Calendar
import java.util.concurrent.TimeUnit

data class StreakStats(
    val currentStreak: Int = 0,
    val bestWeekCompleted: Int = 0,
    val completedDaysLast28: Set<Long> = emptySet()
)

enum class SessionFilter { ALL, COMPLETED, INCOMPLETE }

object StreakCalculator {

    fun calculate(sessions: List<BrushingSession>): StreakStats {
        val completedDays = sessions
            .filter { it.completed }
            .map { dayStart(it.startTime) }
            .toSet()

        return StreakStats(
            currentStreak = currentStreak(completedDays),
            bestWeekCompleted = bestWeekCount(completedDays),
            completedDaysLast28 = completedDays.filterLast28Days()
        )
    }

    private fun currentStreak(completedDays: Set<Long>): Int {
        if (completedDays.isEmpty()) return 0
        val today = dayStart(System.currentTimeMillis())
        val yesterday = today - TimeUnit.DAYS.toMillis(1)
        var cursor = if (completedDays.contains(today)) today else if (completedDays.contains(yesterday)) yesterday else return 0
        var streak = 0
        while (completedDays.contains(cursor)) {
            streak++
            cursor -= TimeUnit.DAYS.toMillis(1)
        }
        return streak
    }

    private fun bestWeekCount(completedDays: Set<Long>): Int {
        if (completedDays.isEmpty()) return 0
        val sorted = completedDays.sorted()
        var best = 0
        var windowStart = 0
        for (windowEnd in sorted.indices) {
            while (sorted[windowEnd] - sorted[windowStart] > TimeUnit.DAYS.toMillis(6)) {
                windowStart++
            }
            best = maxOf(best, windowEnd - windowStart + 1)
        }
        return best
    }

    private fun Set<Long>.filterLast28Days(): Set<Long> {
        val cutoff = dayStart(System.currentTimeMillis()) - TimeUnit.DAYS.toMillis(27)
        return filter { it >= cutoff }.toSet()
    }

    fun dayStart(millis: Long): Long {
        val cal = Calendar.getInstance().apply {
            timeInMillis = millis
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return cal.timeInMillis
    }
}
