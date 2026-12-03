package com.projectreport.savingstracker

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.TimeZone

/** Unit tests for ProgressCalculator: saved amount and completion, calendar days, days left and streaks. */
class ProgressCalculatorTest {

    // Fixed time zones, so the tests give the same result on any computer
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
    fun isComplete_onlyWhenEveryCellIsTapped() {
        assertFalse(ProgressCalculator.isComplete(listOf(cell(5, true), cell(10, false))))
        assertTrue(ProgressCalculator.isComplete(listOf(cell(5, true), cell(10, true))))
    }

    @Test
    fun isComplete_neverForAnEmptyGrid() {
        assertFalse(ProgressCalculator.isComplete(emptyList()))
    }

    @Test
    fun completionPercent_roundsDown() {
        assertEquals(87, ProgressCalculator.completionPercent(261, 300))
        // Almost done is not done: 99.7% shows as 99
        assertEquals(99, ProgressCalculator.completionPercent(299, 300))
    }

    @Test
    fun completionPercent_coversNothingAndEverything() {
        assertEquals(0, ProgressCalculator.completionPercent(0, 300))
        assertEquals(100, ProgressCalculator.completionPercent(300, 300))
    }

    @Test
    fun averagePercent_roundsDown() {
        // 100 + 40 + 80 + 0 = 220, divided by 4 = 55
        assertEquals(55, ProgressCalculator.averagePercent(listOf(100, 40, 80, 0)))
        // 33.5 rounds down to 33
        assertEquals(33, ProgressCalculator.averagePercent(listOf(33, 34)))
    }

    @Test
    fun averagePercent_isNullWithoutChallenges() {
        assertEquals(null, ProgressCalculator.averagePercent(emptyList()))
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

    /** Midday on day 10, used as "now" in the streak tests. */
    private val now = 10 * day + 12 * hour

    /** Builds a tapped cell that was tapped at the given time. */
    private fun tappedAt(time: Long) =
        Cell(challengeId = 1, position = 0, amount = 5, isTapped = true, changedAt = time)

    @Test
    fun streak_isZeroWithoutTaps() {
        assertEquals(0, ProgressCalculator.currentStreak(emptyList(), now, utc))
    }

    @Test
    fun streak_countsTodayAndConsecutiveDaysBefore() {
        // Tapped today (day 10), day 9 and day 8
        val cells = listOf(tappedAt(now), tappedAt(now - day), tappedAt(now - 2 * day))
        assertEquals(3, ProgressCalculator.currentStreak(cells, now, utc))
    }

    @Test
    fun streak_staysAliveWhenNothingTappedToday() {
        // Tapped yesterday and the day before, nothing yet today
        val cells = listOf(tappedAt(now - day), tappedAt(now - 2 * day))
        assertEquals(2, ProgressCalculator.currentStreak(cells, now, utc))
        assertFalse(ProgressCalculator.tappedToday(cells, now, utc))
    }

    @Test
    fun streak_isZeroWhenLastTapWasTwoDaysAgo() {
        val cells = listOf(tappedAt(now - 2 * day))
        assertEquals(0, ProgressCalculator.currentStreak(cells, now, utc))
    }

    @Test
    fun streak_stopsAtAGap() {
        // Today and yesterday, then a missed day, then three days ago
        val cells = listOf(tappedAt(now), tappedAt(now - day), tappedAt(now - 3 * day))
        assertEquals(2, ProgressCalculator.currentStreak(cells, now, utc))
    }

    @Test
    fun streak_countsSeveralTapsOnOneDayOnce() {
        val cells = listOf(tappedAt(now), tappedAt(now - hour), tappedAt(now - 2 * hour))
        assertEquals(1, ProgressCalculator.currentStreak(cells, now, utc))
        assertTrue(ProgressCalculator.tappedToday(cells, now, utc))
    }

    @Test
    fun streak_ignoresUntappedCells() {
        // A cell untapped today does not count as saving today
        val untapped = Cell(challengeId = 1, position = 1, amount = 5, isTapped = false, changedAt = now)
        val cells = listOf(untapped, tappedAt(now - day))
        assertEquals(1, ProgressCalculator.currentStreak(cells, now, utc))
        assertFalse(ProgressCalculator.tappedToday(cells, now, utc))
    }

    @Test
    fun daysWithSaving_countsEachDayOnce() {
        // Two taps on day 1, one on day 4; the untapped cell on day 3 doesn't count
        val untapped = Cell(challengeId = 1, position = 1, amount = 5, isTapped = false, changedAt = 3 * day)
        val cells = listOf(tappedAt(day), tappedAt(day + hour), tappedAt(4 * day), untapped)
        assertEquals(2, ProgressCalculator.daysWithSaving(cells, utc))
    }

    @Test
    fun longestStreak_findsTheLongestRun() {
        // Days 1, 2, 3, then a gap, then 5 and 6: the longest run is 3 days
        val cells = listOf(1, 2, 3, 5, 6).map { tappedAt(it * day) }
        assertEquals(3, ProgressCalculator.longestStreak(cells, utc))
    }

    @Test
    fun longestStreak_isOneForASingleDay() {
        val cells = listOf(tappedAt(day), tappedAt(day + hour))
        assertEquals(1, ProgressCalculator.longestStreak(cells, utc))
    }

    @Test
    fun longestStreak_isZeroWithoutTaps() {
        assertEquals(0, ProgressCalculator.longestStreak(emptyList(), utc))
    }
}
