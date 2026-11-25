package com.projectreport.savingstracker

import java.util.TimeZone

/**
 * Works out the progress figures shown on the home screen.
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
}
