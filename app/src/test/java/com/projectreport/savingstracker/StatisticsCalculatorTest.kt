package com.projectreport.savingstracker

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.TimeZone

/** Unit tests for StatisticsCalculator: which challenges count towards which statistic. */
class StatisticsCalculatorTest {

    // A fixed time zone, so the streaks give the same result on any computer
    private val utc = TimeZone.getTimeZone("UTC")
    private val day = 24 * 60 * 60 * 1000L

    /** A challenge for tests; only the name, target and status matter here. */
    private fun challenge(name: String, target: Int, status: ChallengeStatus) = Challenge(
        goalName = name,
        targetAmount = target,
        maxPerDay = target,
        durationDays = 10,
        distribution = Distribution.FIXED,
        createdAt = 0,
        status = status
    )

    /** A cell that was saved on the given day (day 0, 1, 2…). */
    private fun saved(amount: Int, onDay: Int) =
        Cell(challengeId = 0, position = 0, amount = amount, isTapped = true, changedAt = onDay * day)

    /** A cell that hasn't been saved yet. */
    private fun open(amount: Int) = Cell(challengeId = 0, position = 0, amount = amount)

    @Test
    fun noChallenges_noStatistics() {
        assertNull(StatisticsCalculator.summarise(emptyList(), utc))
    }

    @Test
    fun totalSaved_includesTheRunningChallenge() {
        val stats = StatisticsCalculator.summarise(
            listOf(
                challenge("Finished", 100, ChallengeStatus.COMPLETED) to listOf(saved(50, 0), saved(50, 1)),
                challenge("Running", 100, ChallengeStatus.ACTIVE) to listOf(saved(30, 5), open(70))
            ),
            utc
        )!!
        assertEquals(130, stats.totalSaved)
    }

    @Test
    fun bestStreak_includesTheRunningChallenge() {
        // Finished: 2 days in a row. Running: 3 days in a row
        val stats = StatisticsCalculator.summarise(
            listOf(
                challenge("Finished", 20, ChallengeStatus.ABANDONED) to
                    listOf(saved(5, 0), saved(5, 1), open(10)),
                challenge("Running", 30, ChallengeStatus.ACTIVE) to
                    listOf(saved(5, 10), saved(5, 11), saved(5, 12), open(15))
            ),
            utc
        )!!
        assertEquals(3, stats.bestStreak)
    }

    @Test
    fun averageAndTrend_leaveOutTheRunningChallenge() {
        // The running challenge is only at 10%; counting it would pull the average down to 55%
        val stats = StatisticsCalculator.summarise(
            listOf(
                challenge("Finished", 50, ChallengeStatus.COMPLETED) to listOf(saved(50, 0)),
                challenge("Running", 100, ChallengeStatus.ACTIVE) to listOf(saved(10, 5), open(90))
            ),
            utc
        )!!
        assertEquals(100, stats.averagePercent)
        assertEquals(listOf(StatisticsCalculator.TrendEntry("Finished", 100)), stats.trend)
        assertEquals("Running", stats.activeGoalName)
    }

    @Test
    fun trend_keepsTheOrderOldestFirst() {
        val stats = StatisticsCalculator.summarise(
            listOf(
                challenge("First", 100, ChallengeStatus.COMPLETED) to listOf(saved(100, 0)),
                challenge("Second", 100, ChallengeStatus.ABANDONED) to listOf(saved(40, 10), open(60)),
                challenge("Third", 100, ChallengeStatus.ENDED) to listOf(saved(80, 20), open(20))
            ),
            utc
        )!!
        assertEquals(listOf("First", "Second", "Third"), stats.trend.map { it.goalName })
        assertEquals(listOf(100, 40, 80), stats.trend.map { it.percent })
        assertEquals(73, stats.averagePercent) // 220 / 3, rounded down
    }

    @Test
    fun onlyARunningChallenge_hasNoAverageOrTrendYet() {
        val stats = StatisticsCalculator.summarise(
            listOf(challenge("Running", 100, ChallengeStatus.ACTIVE) to listOf(saved(25, 0), open(75))),
            utc
        )!!
        assertEquals(25, stats.totalSaved)
        assertNull(stats.averagePercent)
        assertTrue(stats.trend.isEmpty())
        assertEquals("Running", stats.activeGoalName)
    }
}
