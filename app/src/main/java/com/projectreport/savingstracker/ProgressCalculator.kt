package com.projectreport.savingstracker

import java.util.TimeZone

/**
 * Works out progress figures from a challenge's cells: saved amount, completion, days left and streaks.
 * Used by Home, the Archive, Statistics and the daily reminder, so every screen counts the same way.
 * Pure Kotlin with no Android code, so it can be unit tested on the computer.
 */
object ProgressCalculator {

    private const val MILLIS_PER_DAY = 24 * 60 * 60 * 1000L

    /** Adds up the amounts of all tapped cells. */
    fun savedAmount(cells: List<Cell>): Int =
        cells.filter { it.isTapped }.sumOf { it.amount }

    /** Counts how many cells have been tapped. */
    fun tappedCells(cells: List<Cell>): Int =
        cells.count { it.isTapped }

    /** True when every cell of the grid has been tapped. */
    fun isComplete(cells: List<Cell>): Boolean =
        cells.isNotEmpty() && cells.all { it.isTapped }

    /**
     * How much of the target has been saved, as a whole percentage.
     * Rounded down, so an unfinished challenge never shows 100%.
     */
    fun completionPercent(savedAmount: Int, targetAmount: Int): Int =
        savedAmount * 100 / targetAmount

    /**
     * The average of the given completion percentages, rounded down like the percentages themselves.
     * Null when there are none, so the screen can show "–" instead of a misleading 0%.
     */
    fun averagePercent(percents: List<Int>): Int? =
        if (percents.isEmpty()) null else percents.sum() / percents.size

    /**
     * Turns a point in time into a calendar day number in the given time zone.
     * Two times on the same local date give the same number; the next date gives that number + 1.
     */
    fun dayNumber(millis: Long, timeZone: TimeZone): Long =
        (millis + timeZone.getOffset(millis)).floorDiv(MILLIS_PER_DAY)

    /**
     * How many days of the challenge are left, counting today.
     * The day the challenge was created is day 1, so a 10-day challenge
     * shows 10 days left on its first day and 1 on its last. Never below 0.
     */
    fun daysLeft(createdAt: Long, durationDays: Int, now: Long, timeZone: TimeZone): Int {
        val daysSinceStart = dayNumber(now, timeZone) - dayNumber(createdAt, timeZone)
        return (durationDays - daysSinceStart).toInt().coerceAtLeast(0)
    }

    /**
     * The calendar days on which at least one cell was tapped (and is still tapped).
     * Each cell only stores the time of its last change, so a cell that was untapped
     * and tapped again counts on the day of the newest tap.
     */
    private fun tapDays(cells: List<Cell>, timeZone: TimeZone): Set<Long> =
        cells.filter { it.isTapped }
            .mapNotNull { cell -> cell.changedAt?.let { dayNumber(it, timeZone) } }
            .toSet()

    /** True when at least one cell has been tapped today. */
    fun tappedToday(cells: List<Cell>, now: Long, timeZone: TimeZone): Boolean =
        dayNumber(now, timeZone) in tapDays(cells, timeZone)

    /**
     * The current streak: how many calendar days in a row have at least one tapped cell.
     * If nothing has been tapped today yet, the streak still counts from yesterday:
     * today is "at risk", but the streak isn't lost until the day is over.
     */
    fun currentStreak(cells: List<Cell>, now: Long, timeZone: TimeZone): Int {
        val days = tapDays(cells, timeZone)
        val today = dayNumber(now, timeZone)

        // Start counting from today if it has a tap, otherwise from yesterday
        var day = if (today in days) today else today - 1
        var streak = 0
        while (day in days) {
            streak++
            day--
        }
        return streak
    }

    /** How many different calendar days had at least one tapped cell. */
    fun daysWithSaving(cells: List<Cell>, timeZone: TimeZone): Int =
        tapDays(cells, timeZone).size

    /** The longest run of consecutive calendar days with at least one tapped cell. */
    fun longestStreak(cells: List<Cell>, timeZone: TimeZone): Int {
        var longest = 0
        var current = 0
        var previousDay: Long? = null

        for (day in tapDays(cells, timeZone).sorted()) {
            // A day right after the previous one continues the run, anything else starts a new one
            current = if (previousDay != null && day == previousDay + 1) current + 1 else 1
            longest = maxOf(longest, current)
            previousDay = day
        }
        return longest
    }
}
