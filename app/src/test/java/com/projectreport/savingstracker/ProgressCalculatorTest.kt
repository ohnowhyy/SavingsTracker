package com.projectreport.savingstracker

import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.TimeZone

/** Unit tests for ProgressCalculator: saved amount, calendar days and days left. */
class ProgressCalculatorTest {

    private val utc = TimeZone.getTimeZone("UTC")
    private val sofia = TimeZone.getTimeZone("Europe/Sofia")

    private val hour = 60 * 60 * 1000L
    private val day = 24 * hour

    /** Builds a cell for tests; only the amount and tapped state matter here. */
    private fun cell(amount: Int, tapped: Boolean) =
        Cell(challengeId = 1, position = 0, amount = amount, isTapped = tapped)

    @Test
    fun savedAmount_addsOnlyTappedCells() {
        val cells = listOf(cell(5, true), cell(10, false), cell(7, true))
        assertEquals(12, ProgressCalculator.savedAmount(cells))
    }

    @Test
    fun savedAmount_isZeroWhenNothingTapped() {
        val cells = listOf(cell(5, false), cell(10, false))
        assertEquals(0, ProgressCalculator.savedAmount(cells))
    }

    @Test
    fun tappedCells_countsOnlyTappedCells() {
        val cells = listOf(cell(5, true), cell(10, false), cell(7, true))
        assertEquals(2, ProgressCalculator.tappedCells(cells))
    }

    @Test
    fun dayNumber_sameDateGivesSameNumber() {
        // 00:30 and 23:30 on the same UTC date
        assertEquals(
            ProgressCalculator.dayNumber(30 * 60 * 1000L, utc),
            ProgressCalculator.dayNumber(23 * hour + 30 * 60 * 1000L, utc)
        )
    }

    @Test
    fun dayNumber_usesLocalTimeZone() {
        // 22:30 UTC on 1 January 1970 is already 00:30 on 2 January in Sofia (UTC+2)
        val time = 22 * hour + 30 * 60 * 1000L
        assertEquals(0L, ProgressCalculator.dayNumber(time, utc))
        assertEquals(1L, ProgressCalculator.dayNumber(time, sofia))
    }

    @Test
    fun daysLeft_firstDayCountsToday() {
        // Created and checked on the same day: all 10 days are left
        assertEquals(10, ProgressCalculator.daysLeft(0L, 10, 5 * hour, utc))
    }

    @Test
    fun daysLeft_lastDayIsOne() {
        // Day 10 of a 10-day challenge
        assertEquals(1, ProgressCalculator.daysLeft(0L, 10, 9 * day + 23 * hour, utc))
    }

    @Test
    fun daysLeft_neverBelowZero() {
        // Long after the challenge should have ended
        assertEquals(0, ProgressCalculator.daysLeft(0L, 10, 40 * day, utc))
    }

    @Test
    fun daysLeft_changesAtMidnightNotAfter24Hours() {
        // Created at 23:00, checked one hour later just after midnight: already day 2
        assertEquals(9, ProgressCalculator.daysLeft(23 * hour, 10, 24 * hour + 5 * 60 * 1000L, utc))
    }
}
