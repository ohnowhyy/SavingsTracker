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

    private val _hasPastChallenges = MutableLiveData<Boolean>()

    /** True once the archive has at least one challenge, so Home can greet returning users differently. */
    val hasPastChallenges: LiveData<Boolean> = _hasPastChallenges

    /** What the celebration dialog needs, plus the tapped cell so the last tap can be undone. */
    data class CompletedChallenge(
        val challenge: Challenge,
        val savedAmount: Int,
        val cellBeforeLastTap: Cell
    )

    private val _completedChallenge = MutableLiveData<CompletedChallenge?>()

    /**
     * Set when the last cell is tapped, so the screen can celebrate.
     * Cleared once the user closes the dialog, so it shows only once
     * (but comes back if the screen rotates while it's open).
     */
    val completedChallenge: LiveData<CompletedChallenge?> = _completedChallenge

    /** What the "Time's up" dialog needs. */
    data class EndedChallenge(
        val challenge: Challenge,
        val savedAmount: Int,
        val percent: Int
    )

    private val _endedChallenge = MutableLiveData<EndedChallenge?>()

    /**
     * Set when an unfinished challenge passes its last day, so the screen can show
     * the result. Cleared once the user closes the dialog, like completedChallenge.
     */
    val endedChallenge: LiveData<EndedChallenge?> = _endedChallenge

    /**
     * A time the user picked while Android was asking for notification permission.
     * Kept here (not in the screen) so it survives a rotation while Android's question is open.
     */
    var pendingReminderMinutes: Int? = null

    /** Loads the active challenge and its cells from the database and works out the progress. */
    fun load() {
        viewModelScope.launch {
            val challenge = database.challengeDao().getActiveChallenge()
            if (challenge == null) {
                showNoActiveChallenge()
                return@launch
            }

            val cells = database.cellDao().getCellsForChallenge(challenge.id)
            val now = System.currentTimeMillis()
            val timeZone = TimeZone.getDefault()
            val savedAmount = ProgressCalculator.savedAmount(cells)
            val daysLeft = ProgressCalculator.daysLeft(challenge.createdAt, challenge.durationDays, now, timeZone)

            // Once the last day is over, an unfinished challenge ends and moves to the archive
            if (daysLeft == 0) {
                database.challengeDao().update(challenge.copy(status = ChallengeStatus.ENDED))
                _endedChallenge.value = EndedChallenge(
                    challenge = challenge,
                    savedAmount = savedAmount,
                    percent = ProgressCalculator.completionPercent(savedAmount, challenge.targetAmount)
                )
                showNoActiveChallenge()
                return@launch
            }

            _activeChallenge.value = ActiveChallenge(
                challenge = challenge,
                cells = cells,
                savedAmount = savedAmount,
                tappedCells = ProgressCalculator.tappedCells(cells),
                daysLeft = daysLeft,
                streak = ProgressCalculator.currentStreak(cells, now, timeZone),
                tappedToday = ProgressCalculator.tappedToday(cells, now, timeZone)
            )
        }
    }

    /** Switches Home to its empty state, and checks whether the user has finished challenges before. */
    private suspend fun showNoActiveChallenge() {
        _hasPastChallenges.value = database.challengeDao().countArchivedChallenges() > 0
        _activeChallenge.value = null
    }

    /**
     * Marks a cell as saved, or unmarks it if it was already saved.
     * Records the time of the change. If that was the last open cell,
     * the challenge is complete. Then reloads so the screen shows the new state.
     */
    fun toggleCell(cell: Cell) {
        viewModelScope.launch {
            val changed = cell.copy(
                isTapped = !cell.isTapped,
                changedAt = System.currentTimeMillis()
            )
            database.cellDao().update(changed)

            // Tapping the last open cell completes the challenge
            val challenge = _activeChallenge.value?.challenge
            val cells = database.cellDao().getCellsForChallenge(changed.challengeId)
            if (challenge != null && ProgressCalculator.isComplete(cells)) {
                database.challengeDao().update(challenge.copy(status = ChallengeStatus.COMPLETED))
                _completedChallenge.value = CompletedChallenge(
                    challenge = challenge,
                    savedAmount = ProgressCalculator.savedAmount(cells),
                    cellBeforeLastTap = cell
                )
            }
            load()
        }
    }

    /** The user closed the celebration dialog with Done. */
    fun completionSeen() {
        _completedChallenge.value = null
    }

    /** The user closed the "Time's up" dialog. */
    fun endSeen() {
        _endedChallenge.value = null
    }

    /**
     * The last tap was a mistake: put that cell back exactly as it was
     * and make the challenge active again.
     */
    fun undoCompletion() {
        val completed = _completedChallenge.value ?: return
        _completedChallenge.value = null
        viewModelScope.launch {
            database.challengeDao().update(completed.challenge.copy(status = ChallengeStatus.ACTIVE))
            database.cellDao().update(completed.cellBeforeLastTap)
            load()
        }
    }

    /**
     * Gives up the active challenge. It keeps its cells and moves to the archive
     * (status ABANDONED), and Home goes back to its empty state. The daily reminder
     * stops by itself: the next ReminderWorker run finds no active challenge.
     */
    fun abandonChallenge() {
        val challenge = _activeChallenge.value?.challenge ?: return
        viewModelScope.launch {
            database.challengeDao().update(challenge.copy(status = ChallengeStatus.ABANDONED))
            load()
        }
    }

    /**
     * Sets the reminder time and switches the reminder on.
     * Used both for changing the time and for turning the reminder back on.
     */
    fun setReminder(minutes: Int) {
        val challenge = _activeChallenge.value?.challenge ?: return
        viewModelScope.launch {
            database.challengeDao().update(
                challenge.copy(reminderMinutes = minutes, reminderEnabled = true)
            )
            ReminderScheduler.schedule(getApplication(), minutes)
            load()
        }
    }

    /** Switches the reminder off. The time is kept, so turning it back on starts from it. */
    fun turnOffReminder() {
        val challenge = _activeChallenge.value?.challenge ?: return
        viewModelScope.launch {
            database.challengeDao().update(challenge.copy(reminderEnabled = false))
            ReminderScheduler.cancel(getApplication())
            load()
        }
    }
}
