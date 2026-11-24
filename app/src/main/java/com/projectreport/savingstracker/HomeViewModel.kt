package com.projectreport.savingstracker

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch

/**
 * Loads and holds the data for the home screen.
 * The screen only displays what this class provides.
 */
class HomeViewModel(application: Application) : AndroidViewModel(application) {

    /** The active challenge together with its grid cells. */
    data class ActiveChallenge(val challenge: Challenge, val cells: List<Cell>)

    private val database = AppDatabase.getInstance(application)

    private val _activeChallenge = MutableLiveData<ActiveChallenge?>()

    /** The active challenge with its cells, or null when there is none. The screen observes this. */
    val activeChallenge: LiveData<ActiveChallenge?> = _activeChallenge

    /** Loads the active challenge and its cells from the database. */
    fun load() {
        viewModelScope.launch {
            val challenge = database.challengeDao().getActiveChallenge()
            _activeChallenge.value =
                if (challenge == null) null
                else ActiveChallenge(challenge, database.cellDao().getCellsForChallenge(challenge.id))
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
}
