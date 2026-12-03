package com.projectreport.savingstracker

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import java.util.TimeZone

/** Loads all challenges for the Statistics screen. The figures are worked out by StatisticsCalculator. */
class StatisticsViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AppDatabase.getInstance(application)

    private val _statistics = MutableLiveData<StatisticsCalculator.Statistics?>()

    /** The statistics, or null when there are no challenges at all yet. The screen observes this. */
    val statistics: LiveData<StatisticsCalculator.Statistics?> = _statistics

    /** Loads every challenge with its cells, oldest first, and works out the statistics. */
    fun load() {
        viewModelScope.launch {
            val challenges = database.challengeDao().getAllChallenges().map { challenge ->
                challenge to database.cellDao().getCellsForChallenge(challenge.id)
            }
            _statistics.value = StatisticsCalculator.summarize(challenges, TimeZone.getDefault())
        }
    }
}
