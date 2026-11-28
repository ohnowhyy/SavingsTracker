package com.projectreport.savingstracker

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch

/** Loads and holds the past challenges shown on the Archive screen. */
class ArchiveViewModel(application: Application) : AndroidViewModel(application) {

    /** One past challenge with its cells and the result worked out from them. */
    data class ArchivedChallenge(
        val challenge: Challenge,
        val cells: List<Cell>,
        val savedAmount: Int,
        val percent: Int
    )

    private val database = AppDatabase.getInstance(application)

    private val _challenges = MutableLiveData<List<ArchivedChallenge>>()

    /** All past challenges, newest first. The screen observes this. */
    val challenges: LiveData<List<ArchivedChallenge>> = _challenges

    /** Loads all past challenges and their cells from the database. */
    fun load() {
        viewModelScope.launch {
            _challenges.value = database.challengeDao().getArchivedChallenges().map { challenge ->
                val cells = database.cellDao().getCellsForChallenge(challenge.id)
                val saved = ProgressCalculator.savedAmount(cells)
                ArchivedChallenge(
                    challenge = challenge,
                    cells = cells,
                    savedAmount = saved,
                    percent = ProgressCalculator.completionPercent(saved, challenge.targetAmount)
                )
            }
        }
    }
}
