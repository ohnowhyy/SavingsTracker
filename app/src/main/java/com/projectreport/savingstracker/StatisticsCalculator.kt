package com.projectreport.savingstracker

import java.util.TimeZone

/**
 * Works out the lifetime statistics from all challenges and their cells.
 * Pure logic with no database, so the rules can be unit tested.
 */
object StatisticsCalculator {

    /** One finished challenge in the completion trend. */
    data class TrendEntry(val goalName: String, val percent: Int)

    /** Everything the Statistics screen shows. */
    data class Statistics(
        val totalSaved: Int,
        val bestStreak: Int,
        /** Null while no challenge has finished yet. */
        val averagePercent: Int?,
        /** Finished challenges, oldest first. */
        val trend: List<TrendEntry>,
        /** The name of the running challenge, if there is one. */
        val activeGoalName: String?
    )

    /**
     * Combines all challenges, oldest first, each with its cells, into the lifetime figures.
     * The running challenge counts towards total saved and best streak (the money and the run are real),
     * but not towards the average and the trend, where an unfinished challenge would drag the result down.
     * Returns null when there are no challenges at all.
     */
    fun summarise(challenges: List<Pair<Challenge, List<Cell>>>, timeZone: TimeZone): Statistics? {
        if (challenges.isEmpty()) return null

        var totalSaved = 0
        var bestStreak = 0
        val trend = mutableListOf<TrendEntry>()
        var activeGoalName: String? = null

        for ((challenge, cells) in challenges) {
            val saved = ProgressCalculator.savedAmount(cells)

            // Every challenge counts towards the total and the best streak
            totalSaved += saved
            bestStreak = maxOf(bestStreak, ProgressCalculator.longestStreak(cells, timeZone))

            // Only finished challenges count towards the average and the trend
            if (challenge.status == ChallengeStatus.ACTIVE) {
                activeGoalName = challenge.goalName
            } else {
                val percent = ProgressCalculator.completionPercent(saved, challenge.targetAmount)
                trend += TrendEntry(challenge.goalName, percent)
            }
        }

        return Statistics(
            totalSaved = totalSaved,
            bestStreak = bestStreak,
            averagePercent = ProgressCalculator.averagePercent(trend.map { it.percent }),
            trend = trend,
            activeGoalName = activeGoalName
        )
    }
}
