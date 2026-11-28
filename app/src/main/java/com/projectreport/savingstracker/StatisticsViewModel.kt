package com.projectreport.savingstracker

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import java.util.TimeZone

/** Loads all challenges and works out the lifetime statistics. */
class StatisticsViewModel(application: Application) : AndroidViewModel(application) {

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

    private val database = AppDatabase.getInstance(application)

    private val _statistics = MutableLiveData<Statistics?>()

    /** The statistics, or null when there are no challenges at all yet. The screen observes this. */
    val statistics: LiveData<Statistics?> = _statistics

    /** Goes through every challenge once and adds up the figures. */
    fun load() {
        viewModelScope.launch {
            val challenges = database.challengeDao().getAllChallenges()
            if (challenges.isEmpty()) {
                _statistics.value = null
                return@launch
            }

            val timeZone = TimeZone.getDefault()
            var totalSaved = 0
            var bestStreak = 0
            val trend = mutableListOf<TrendEntry>()
            var activeGoalName: String? = null

            for (challenge in challenges) {
                val cells = database.cellDao().getCellsForChallenge(challenge.id)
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

            _statistics.value = Statistics(
                totalSaved = totalSaved,
                bestStreak = bestStreak,
                averagePercent = ProgressCalculator.averagePercent(trend.map { it.percent }),
                trend = trend,
                activeGoalName = activeGoalName
            )
        }
    }
}
