package com.projectreport.savingstracker

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import java.util.TimeZone

/**
 * Loads and holds the data for the home screen.
 * The screen only displays what this class provides.
 */
class HomeViewModel(application: Application) : AndroidViewModel(application) {

    /** The active challenge, its grid cells and the progress figures worked out from them. */
    data class ActiveChallenge(
        val challenge: Challenge,
        val cells: List<Cell>,
        val savedAmount: Int,
        val tappedCells: Int,
        val daysLeft: Int,
        val streak: Int,
        val tappedToday: Boolean
    )

    private val database = AppDatabase.getInstance(application)

    private val _activeChallenge = MutableLiveData<ActiveChallenge?>()

    /** The active challenge with its cells, or null when there is none. The screen observes this. */
    val activeChallenge: LiveData<ActiveChallenge?> = _activeChallenge

    /** Loads the active challenge and its cells from the database and works out the progress. */
    fun load() {
        viewModelScope.launch {
            val challenge = database.challengeDao().getActiveChallenge()
            if (challenge == null) {
                _activeChallenge.value = null
                return@launch
            }

            val cells = database.cellDao().getCellsForChallenge(challenge.id)
            val now = System.currentTimeMillis()
            val timeZone = TimeZone.getDefault()

            _activeChallenge.value = ActiveChallenge(
                challenge = challenge,
                cells = cells,
                savedAmount = ProgressCalculator.savedAmount(cells),
                tappedCells = ProgressCalculator.tappedCells(cells),
                daysLeft = ProgressCalculator.daysLeft(challenge.createdAt, challenge.durationDays, now, timeZone),
                streak = ProgressCalculator.currentStreak(cells, now, timeZone),
                tappedToday = ProgressCalculator.tappedToday(cells, now, timeZone)
            )
        }
    }

    /**
     * Marks a cell as saved, or unmarks it if it was already saved.
     * Records the time of the change, then reloads so the screen shows the new state.
     */
    fun toggleCell(cell: Cell) {
        viewModelScope.launch {
            val changed = cell.copy(
                isTapped = !cell.isTapped,
                changedAt = System.currentTimeMillis()
            )
            database.cellDao().update(changed)
            load()
        }
    }

    /**
     * Gives up the active challenge. It keeps its cells and moves to the archive
     * (status ABANDONED), and Home goes back to its empty state.
     */
    fun abandonChallenge() {
        val challenge = _activeChallenge.value?.challenge ?: return
        viewModelScope.launch {
            database.challengeDao().update(challenge.copy(status = ChallengeStatus.ABANDONED))
            load()
        }
    }
}
