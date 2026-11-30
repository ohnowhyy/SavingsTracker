package com.projectreport.savingstracker

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.View
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.NotificationManagerCompat
import androidx.core.view.isVisible
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.card.MaterialCardView
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.progressindicator.LinearProgressIndicator
import com.google.android.material.timepicker.MaterialTimePicker

/** Home screen: shows the active challenge grid, or an invitation to start one. */
class MainActivity : AppCompatActivity() {

    private val viewModel: HomeViewModel by viewModels()

    private val cellAdapter = CellAdapter { cell -> viewModel.toggleCell(cell) }

    /** The dialog currently on screen, if any, so it can be closed when the screen is destroyed. */
    private var dialog: AlertDialog? = null

    // Asks Android 13+ for permission to show notifications when the user turns the reminder on
    private val askForNotifications =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { allowed ->
            val minutes = viewModel.pendingReminderMinutes
            viewModel.pendingReminderMinutes = null
            if (allowed && minutes != null) saveReminder(minutes) else onNotificationsDenied()
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        findViewById<View>(R.id.main).padForSystemBars(
            content = findViewById(R.id.content),
            bottomBar = findViewById(R.id.bottomNav)
        )
        setUpBottomNavigation(R.id.navHome)

        // The app bar actions: the reminder bell, and Abandon in the ⋮ menu
        findViewById<MaterialToolbar>(R.id.toolbar).setOnMenuItemClickListener { item ->
            when (item.itemId) {
                R.id.actionReminder -> {
                    showReminderDialog()
                    true
                }
                R.id.actionAbandon -> {
                    confirmAbandon()
                    true
                }
                else -> false
            }
        }

        // After a rotation, Android brings an open time picker back by itself, but without its listener
        (supportFragmentManager.findFragmentByTag(REMINDER_PICKER_TAG) as? MaterialTimePicker)
            ?.let { listenTo(it) }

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

        // The bell and Abandon only make sense while a challenge is active
        val menu = findViewById<MaterialToolbar>(R.id.toolbar).menu
        val reminderItem = menu.findItem(R.id.actionReminder)
        reminderItem.isVisible = active != null
        menu.findItem(R.id.actionAbandon).isVisible = active != null

        if (active == null) {
            cellAdapter.submitList(emptyList())
            return
        }

        // Bell or crossed-out bell. The title is what screen readers announce
        // and what appears when the icon is long-pressed.
        val challenge = active.challenge
        if (challenge.reminderEnabled) {
            reminderItem.setIcon(R.drawable.ic_reminder_on)
            reminderItem.title = "Reminder on at ${ReminderTime.format(this, challenge.reminderMinutes)}"
        } else {
            reminderItem.setIcon(R.drawable.ic_reminder_off)
            reminderItem.title = "Reminder off"
        }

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

    /** Shows whether the reminder is on and at what time, with buttons to change it. */
    private fun showReminderDialog() {
        val challenge = viewModel.activeChallenge.value?.challenge ?: return
        val time = ReminderTime.format(this, challenge.reminderMinutes)
        val builder = MaterialAlertDialogBuilder(this)

        if (challenge.reminderEnabled) {
            builder.setTitle("Daily reminder at $time")
                .setMessage("You'll get a nudge at this time on days you haven't saved anything yet.")
                .setPositiveButton("Change time") { _, _ -> pickReminderTime(challenge.reminderMinutes) }
                .setNegativeButton("Turn off") { _, _ ->
                    viewModel.turnOffReminder()
                    Toast.makeText(this, "Reminder turned off", Toast.LENGTH_SHORT).show()
                }
                .setNeutralButton("Close", null)
        } else {
            // Turning it on goes through the picker, so the user always sees and confirms the time
            builder.setTitle("Daily reminder is off")
                .setMessage("Turn it on to get a nudge on days you haven't saved anything yet.")
                .setPositiveButton("Turn on") { _, _ -> pickReminderTime(challenge.reminderMinutes) }
                .setNegativeButton("Close", null)
        }
        dialog = builder.show()
    }

    /** Opens the time picker at the given time (only one at a time). */
    private fun pickReminderTime(minutes: Int) {
        if (supportFragmentManager.findFragmentByTag(REMINDER_PICKER_TAG) != null) return
        val picker = ReminderTime.createPicker(this, minutes)
        listenTo(picker)
        picker.show(supportFragmentManager, REMINDER_PICKER_TAG)
    }

    /** When the user presses OK in the picker, save the time, but only once notifications are allowed. */
    private fun listenTo(picker: MaterialTimePicker) {
        picker.addOnPositiveButtonClickListener {
            val minutes = ReminderTime.minutesOf(picker)
            when {
                NotificationManagerCompat.from(this).areNotificationsEnabled() -> saveReminder(minutes)

                // Android 13+: ask first; the answer arrives in askForNotifications
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU -> {
                    viewModel.pendingReminderMinutes = minutes
                    askForNotifications.launch(Manifest.permission.POST_NOTIFICATIONS)
                }

                // Older Android with notifications switched off in settings
                else -> showNotificationsOffDialog()
            }
        }
    }

    /** Saves the time, switches the reminder on and confirms it. */
    private fun saveReminder(minutes: Int) {
        viewModel.setReminder(minutes)
        Toast.makeText(this, "Reminder set for ${ReminderTime.format(this, minutes)}", Toast.LENGTH_SHORT).show()
    }

    /**
     * The user refused notifications. Right after a first "Don't allow", a short note is enough.
     * Once Android won't ask anymore, the only way is the app's settings, so offer to open them.
     */
    private fun onNotificationsDenied() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            shouldShowRequestPermissionRationale(Manifest.permission.POST_NOTIFICATIONS)
        ) {
            Toast.makeText(this, "Without notifications, the reminder can't be shown", Toast.LENGTH_SHORT).show()
        } else {
            showNotificationsOffDialog()
        }
    }

    /** Explains why the reminder can't work and offers to open the app's notification settings. */
    private fun showNotificationsOffDialog() {
        dialog = MaterialAlertDialogBuilder(this)
            .setTitle("Notifications are off")
            .setMessage(
                "Savings Tracker isn't allowed to show notifications, so the reminder can't appear. " +
                    "You can allow them in the app's settings."
            )
            .setNegativeButton("Not now", null)
            .setPositiveButton("Open settings") { _, _ -> openNotificationSettings() }
            .show()
    }

    /** Opens this app's notification settings (on Android 7, the general app info page). */
    private fun openNotificationSettings() {
        val intent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                .putExtra(Settings.EXTRA_APP_PACKAGE, packageName)
        } else {
            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", packageName, null))
        }
        startActivity(intent)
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

    companion object {
        private const val REMINDER_PICKER_TAG = "reminderPicker"
    }
}
