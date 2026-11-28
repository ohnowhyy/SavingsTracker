package com.projectreport.savingstracker

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.card.MaterialCardView
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.progressindicator.LinearProgressIndicator

/** Home screen: shows the active challenge grid, or an invitation to start one. */
class MainActivity : AppCompatActivity() {

    private val viewModel: HomeViewModel by viewModels()

    private val cellAdapter = CellAdapter { cell -> viewModel.toggleCell(cell) }

    /** The dialog currently on screen, if any, so it can be closed when the screen is destroyed. */
    private var dialog: AlertDialog? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        findViewById<View>(R.id.main).padForSystemBars(
            content = findViewById(R.id.content),
            bottomBar = findViewById(R.id.bottomNav)
        )
        setUpBottomNavigation(R.id.navHome)

        // The ⋮ menu in the app bar
        findViewById<MaterialToolbar>(R.id.toolbar).setOnMenuItemClickListener { item ->
            when (item.itemId) {
                R.id.actionAbandon -> {
                    confirmAbandon()
                    true
                }
                else -> false
            }
        }

        // The empty state's button is the only way to start a challenge,
        // so a second one can't be started while one is active
        findViewById<Button>(R.id.buttonStartChallenge).setOnClickListener {
            startActivity(Intent(this, NewChallengeActivity::class.java))
        }

        // 4 columns on phones in portrait, 8 on wider screens (see res/values-w600dp/integers.xml)
        val columns = resources.getInteger(R.integer.grid_columns)

        // Dashed preview circles for the empty state (3 rows)
        val recyclerPlaceholder = findViewById<RecyclerView>(R.id.recyclerPlaceholder)
        recyclerPlaceholder.layoutManager = GridLayoutManager(this, columns)
        recyclerPlaceholder.adapter = PlaceholderCellAdapter(columns * 3)

        // Show the cells in a grid
        val recyclerCells = findViewById<RecyclerView>(R.id.recyclerCells)
        recyclerCells.layoutManager = GridLayoutManager(this, columns)
        recyclerCells.adapter = cellAdapter

        // Update the screen whenever the ViewModel has new data
        viewModel.activeChallenge.observe(this) { active ->
            showActiveChallenge(active)
        }

        // Celebrate when the last cell is tapped
        viewModel.completedChallenge.observe(this) { completed ->
            if (completed != null) showCompletionDialog(completed)
        }

        // Show the result when a challenge has passed its end date
        viewModel.endedChallenge.observe(this) { ended ->
            if (ended != null) showEndedDialog(ended)
        }

        // Returning users get a different invitation than first-time users
        viewModel.hasPastChallenges.observe(this) { hasPast ->
            findViewById<TextView>(R.id.textEmptyMessage).text =
                if (hasPast) {
                    "Ready for the next one? Start a new challenge, or look back at how you did in the Archive."
                } else {
                    "Set a savings target, pick a duration, and the app builds your grid. " +
                        "Tap a cell each day to mark what you have put aside."
                }
            findViewById<Button>(R.id.buttonStartChallenge).text =
                if (hasPast) "Start a new challenge" else "Start your first challenge"
        }
    }

    /** Runs every time the screen becomes visible, so it always shows fresh data. */
    override fun onResume() {
        super.onResume()
        viewModel.load()
    }

    /** Shows the summary card and grid of the active challenge, or the empty state when there is none. */
    private fun showActiveChallenge(active: HomeViewModel.ActiveChallenge?) {
        findViewById<View>(R.id.layoutEmptyState).isVisible = active == null
        findViewById<MaterialCardView>(R.id.cardSummary).isVisible = active != null
        findViewById<RecyclerView>(R.id.recyclerCells).isVisible = active != null

        // Abandoning only makes sense while a challenge is active
        findViewById<MaterialToolbar>(R.id.toolbar).menu
            .findItem(R.id.actionAbandon).isVisible = active != null

        if (active == null) {
            cellAdapter.submitList(emptyList())
            return
        }

        val challenge = active.challenge
        findViewById<TextView>(R.id.textGoalName).text = challenge.goalName
        findViewById<TextView>(R.id.textDaysLeft).text =
            if (active.daysLeft == 1) "Last day" else "${active.daysLeft} days left"
        findViewById<TextView>(R.id.textSaved).text = "€${active.savedAmount} saved"
        findViewById<TextView>(R.id.textTarget).text = "of €${challenge.targetAmount}"
        findViewById<TextView>(R.id.textCells).text = "${active.tappedCells} of ${active.cells.size} cells"

        // The streak, with a nudge when nothing has been saved yet today
        findViewById<TextView>(R.id.textStreak).text = when {
            active.streak == 0 -> "Start your streak today"
            active.tappedToday -> "${active.streak} day streak"
            else -> "${active.streak} day streak · save today to keep it"
        }

        // The bar runs from 0 to the target, so it fills up in euros
        val progress = findViewById<LinearProgressIndicator>(R.id.progressSaved)
        progress.max = challenge.targetAmount
        progress.setProgressCompat(active.savedAmount, true)

        cellAdapter.submitList(active.cells)
    }

    /** Asks the user to confirm before abandoning, because it can't be undone. */
    private fun confirmAbandon() {
        val active = viewModel.activeChallenge.value ?: return
        dialog = MaterialAlertDialogBuilder(this)
            .setTitle("Abandon ${active.challenge.goalName}?")
            .setMessage(
                "It moves to your archive with €${active.savedAmount} of " +
                    "€${active.challenge.targetAmount} saved. This can't be undone."
            )
            .setNegativeButton("Cancel", null)
            .setPositiveButton("Abandon") { _, _ -> viewModel.abandonChallenge() }
            .show()
    }

    /** Celebrates a completed challenge, with a way to undo a mistaken last tap. */
    private fun showCompletionDialog(completed: HomeViewModel.CompletedChallenge) {
        dialog = MaterialAlertDialogBuilder(this)
            .setTitle("You did it!")
            .setMessage(
                "${completed.challenge.goalName}: €${completed.savedAmount} saved. " +
                    "You'll find it in your archive."
            )
            .setCancelable(false)
            .setNegativeButton("Undo") { _, _ -> viewModel.undoCompletion() }
            .setPositiveButton("Done") { _, _ -> viewModel.completionSeen() }
            .show()
    }

    /** Shows the result of a challenge that ran out of time, as a result rather than a failure. */
    private fun showEndedDialog(ended: HomeViewModel.EndedChallenge) {
        dialog = MaterialAlertDialogBuilder(this)
            .setTitle("Time's up for ${ended.challenge.goalName}")
            .setMessage(
                "You saved €${ended.savedAmount} of €${ended.challenge.targetAmount} " +
                    "(${ended.percent}%). You'll find it in your archive."
            )
            .setCancelable(false)
            .setPositiveButton("OK") { _, _ -> viewModel.endSeen() }
            .show()
    }

    /** Closes any open dialog so it doesn't outlive the screen (e.g. on rotation). */
    override fun onDestroy() {
        dialog?.dismiss()
        super.onDestroy()
    }
}
