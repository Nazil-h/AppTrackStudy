package com.apptrackstudy.domain.util

import com.apptrackstudy.domain.model.DailyActivity
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

object StreakCalculator {

    /**
     * Menghitung jumlah materi selesai hari ini dan streak belajar harian sekaligus dalam satu pass.
     * Menghindari konversi epoch -> LocalDate berulang untuk list yang sama.
     */
    fun calculateTodayAndStreak(
        doneAtTimestamps: List<Long>,
        zoneId: ZoneId = ZoneId.systemDefault(),
        currentDate: LocalDate = LocalDate.now(zoneId)
    ): Pair<Int, Int> {
        if (doneAtTimestamps.isEmpty()) return 0 to 0

        val distinctDates = HashSet<LocalDate>()
        var todayCount = 0

        for (timestamp in doneAtTimestamps) {
            val date = Instant.ofEpochMilli(timestamp).atZone(zoneId).toLocalDate()
            distinctDates.add(date)
            if (date == currentDate) {
                todayCount++
            }
        }

        val streak = computeStreakFromDates(distinctDates, currentDate)
        return todayCount to streak
    }

    /**
     * Menghitung streak belajar harian secara akurat berdasarkan daftar epoch timestamp (doneAt) dari Task.
     */
    fun calculateStreak(
        doneAtTimestamps: List<Long>,
        zoneId: ZoneId = ZoneId.systemDefault(),
        currentDate: LocalDate = LocalDate.now(zoneId)
    ): Int {
        if (doneAtTimestamps.isEmpty()) return 0

        val distinctDates = HashSet<LocalDate>(doneAtTimestamps.size)
        for (timestamp in doneAtTimestamps) {
            distinctDates.add(Instant.ofEpochMilli(timestamp).atZone(zoneId).toLocalDate())
        }

        return computeStreakFromDates(distinctDates, currentDate)
    }

    private fun computeStreakFromDates(
        distinctDates: Set<LocalDate>,
        currentDate: LocalDate
    ): Int {
        val yesterday = currentDate.minusDays(1)

        var checkDate = when {
            distinctDates.contains(currentDate) -> currentDate
            distinctDates.contains(yesterday) -> yesterday
            else -> return 0
        }

        var streak = 0
        while (distinctDates.contains(checkDate)) {
            streak++
            checkDate = checkDate.minusDays(1)
        }

        return streak
    }

    /**
     * Menghitung jumlah materi yang selesai pada tanggal tertentu (default hari ini).
     */
    fun countCompletedOnDate(
        doneAtTimestamps: List<Long>,
        zoneId: ZoneId = ZoneId.systemDefault(),
        targetDate: LocalDate = LocalDate.now(zoneId)
    ): Int {
        var count = 0
        for (timestamp in doneAtTimestamps) {
            if (Instant.ofEpochMilli(timestamp).atZone(zoneId).toLocalDate() == targetDate) {
                count++
            }
        }
        return count
    }

    /**
     * Menghasilkan daftar aktivitas penyelesaian materi untuk 7 hari terakhir (hari ini - 6 hari sampai hari ini).
     */
    fun getWeeklyActivities(
        doneAtTimestamps: List<Long>,
        zoneId: ZoneId = ZoneId.systemDefault(),
        currentDate: LocalDate = LocalDate.now(zoneId)
    ): List<DailyActivity> {
        val startDate = currentDate.minusDays(6)
        val countsByDate = HashMap<LocalDate, Int>(7)

        for (timestamp in doneAtTimestamps) {
            val date = Instant.ofEpochMilli(timestamp).atZone(zoneId).toLocalDate()
            if (!date.isBefore(startDate) && !date.isAfter(currentDate)) {
                countsByDate[date] = (countsByDate[date] ?: 0) + 1
            }
        }

        return (6 downTo 0).map { daysAgo ->
            val date = currentDate.minusDays(daysAgo.toLong())
            val dayLabel = when (date.dayOfWeek) {
                DayOfWeek.MONDAY -> "Sen"
                DayOfWeek.TUESDAY -> "Sel"
                DayOfWeek.WEDNESDAY -> "Rab"
                DayOfWeek.THURSDAY -> "Kam"
                DayOfWeek.FRIDAY -> "Jum"
                DayOfWeek.SATURDAY -> "Sab"
                DayOfWeek.SUNDAY -> "Min"
                else -> ""
            }
            DailyActivity(
                date = date,
                dayLabel = dayLabel,
                completedCount = countsByDate[date] ?: 0,
                isToday = daysAgo == 0
            )
        }
    }
}
