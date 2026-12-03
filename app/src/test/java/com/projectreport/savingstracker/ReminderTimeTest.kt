package com.projectreport.savingstracker

import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.Calendar
import java.util.TimeZone

/** Unit tests for ReminderTime.millisUntilNext: when the next reminder is due. */
class ReminderTimeTest {

    // Fixed time zones, so the tests give the same result on any computer
    private val utc = TimeZone.getTimeZone("UTC")
    private val sofia = TimeZone.getTimeZone("Europe/Sofia")

    private val hour = 60 * 60 * 1000L
    private val sevenPm = 19 * 60

    /** A moment in time, given as a date and clock time in the given time zone. */
    private fun at(timeZone: TimeZone, year: Int, month: Int, day: Int, hourOfDay: Int, minute: Int = 0): Long =
        Calendar.getInstance(timeZone).apply {
            clear()
            set(year, month - 1, day, hourOfDay, minute)
        }.timeInMillis

    @Test
    fun laterToday_waitsUntilThen() {
        val now = at(utc, 2026, 11, 30, 10)
        assertEquals(9 * hour, ReminderTime.millisUntilNext(sevenPm, now, utc))
    }

    @Test
    fun alreadyPassedToday_waitsUntilTomorrow() {
        val now = at(utc, 2026, 11, 30, 20)
        assertEquals(23 * hour, ReminderTime.millisUntilNext(sevenPm, now, utc))
    }

    @Test
    fun exactlyNow_waitsAFullDay() {
        val now = at(utc, 2026, 11, 30, 19)
        assertEquals(24 * hour, ReminderTime.millisUntilNext(sevenPm, now, utc))
    }

    @Test
    fun minutesAreUsed() {
        val now = at(utc, 2026, 11, 30, 20, 0)
        assertEquals(30 * 60 * 1000L, ReminderTime.millisUntilNext(20 * 60 + 30, now, utc))
    }

    @Test
    fun daylightSavingStarts_stillSevenPm() {
        // Clocks go forward on 29 March 2026: the night is one hour shorter
        val now = at(sofia, 2026, 3, 28, 20)
        assertEquals(22 * hour, ReminderTime.millisUntilNext(sevenPm, now, sofia))
    }

    @Test
    fun daylightSavingEnds_stillSevenPm() {
        // Clocks go back on 25 October 2026: the night is one hour longer
        val now = at(sofia, 2026, 10, 24, 20)
        assertEquals(24 * hour, ReminderTime.millisUntilNext(sevenPm, now, sofia))
    }
}
