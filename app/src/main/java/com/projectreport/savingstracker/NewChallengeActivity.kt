package com.projectreport.savingstracker

import android.Manifest
import android.os.Build
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.NotificationManagerCompat
import androidx.core.view.children
import androidx.lifecycle.lifecycleScope
import androidx.room.withTransaction
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
import com.google.android.material.materialswitch.MaterialSwitch
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import com.google.android.material.timepicker.MaterialTimePicker
import kotlinx.coroutines.launch

/** Screen where the user sets up a new savings challenge. */
class NewChallengeActivity : AppCompatActivity() {

    // The chosen reminder time, in minutes after midnight
    private var reminderMinutes = ReminderTime.DEFAULT_MINUTES

    // Asks Android 13+ for permission to show notifications. Registered when the screen is created,
    // so the answer still arrives if the screen is rotated while Android's question is open.
    private val askForNotifications =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { allowed ->
            onNotificationAnswer(allowed)
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_new_challenge)
        findViewById<View>(R.id.main).padForSystemBars()

        // The back arrow in the app bar closes this screen and returns to Home
        findViewById<MaterialToolbar>(R.id.toolbar).setNavigationOnClickListener { finish() }

        // Screen readers name each chip's group too: "Duration, 30 days" instead of just "30 days"
        describeChips(R.id.chipGroupDuration, R.string.new_challenge_label_duration)
        describeChips(R.id.chipGroupDistribution, R.string.new_challenge_label_distribution)

        // Keep the chosen time when the screen is rotated
        reminderMinutes = savedInstanceState?.getInt(KEY_REMINDER_MINUTES) ?: ReminderTime.DEFAULT_MINUTES
        showReminderTime()

        // The time field is grayed out (and can't be tapped) while the reminder is switched off.
        // This also runs when Android restores the switch after a rotation.
        findViewById<MaterialSwitch>(R.id.switchReminder).setOnCheckedChangeListener { _, isChecked ->
            findViewById<TextInputLayout>(R.id.layoutReminder).isEnabled = isChecked
        }

        // Tapping the reminder field opens the time picker (only one at a time)
        findViewById<TextInputEditText>(R.id.inputReminder).setOnClickListener {
            if (supportFragmentManager.findFragmentByTag(PICKER_TAG) == null) {
                val picker = ReminderTime.createPicker(this, reminderMinutes)
                listenTo(picker)
                picker.show(supportFragmentManager, PICKER_TAG)
            }
        }

        // After a rotation, Android brings an open picker back by itself, but without its listener
        (supportFragmentManager.findFragmentByTag(PICKER_TAG) as? MaterialTimePicker)?.let { listenTo(it) }

        findViewById<Button>(R.id.buttonCreate).setOnClickListener {
            onCreateClicked()
        }
    }

    /** Keeps the chosen reminder time when the screen is rebuilt, e.g. after a rotation. */
    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt(KEY_REMINDER_MINUTES, reminderMinutes)
    }

    /** When the user presses OK in the picker, remember the time and show it in the field. */
    private fun listenTo(picker: MaterialTimePicker) {
        picker.addOnPositiveButtonClickListener {
            reminderMinutes = ReminderTime.minutesOf(picker)
            showReminderTime()
        }
    }

    /** Shows the chosen reminder time in the field. */
    private fun showReminderTime() {
        findViewById<TextInputEditText>(R.id.inputReminder)
            .setText(ReminderTime.format(this, reminderMinutes))
    }

    /** Reads the form, checks it, and saves the challenge and its grid if everything is valid. */
    private fun onCreateClicked() {
        // Read what the user typed
        val goalName = findViewById<TextInputEditText>(R.id.inputGoalName).text.toString()
        val targetText = findViewById<TextInputEditText>(R.id.inputTarget).text.toString()
        val maxPerDayText = findViewById<TextInputEditText>(R.id.inputMaxPerDay).text.toString()

        // Turn the selected duration chip into a number of days
        val durationDays = when (findViewById<ChipGroup>(R.id.chipGroupDuration).checkedChipId) {
            R.id.chip10 -> 10
            R.id.chip50 -> 50
            R.id.chip100 -> 100
            else -> 30
        }

        // Check the values
        val result = ChallengeValidator.validate(goalName, targetText, maxPerDayText, durationDays)

        // Show each problem under its field (null removes an old error)
        findViewById<TextInputLayout>(R.id.layoutGoalName).error = messageFor(result.goalNameError)
        findViewById<TextInputLayout>(R.id.layoutTarget).error = messageFor(result.targetError)
        findViewById<TextInputLayout>(R.id.layoutMaxPerDay).error = messageFor(result.maxPerDayError)

        if (!result.isValid) return

        // Turn the selected distribution chip into a Distribution value
        val distribution = when (findViewById<ChipGroup>(R.id.chipGroupDistribution).checkedChipId) {
            R.id.chipFixed -> Distribution.FIXED
            R.id.chipAscending -> Distribution.ASCENDING
            R.id.chipDescending -> Distribution.DESCENDING
            else -> Distribution.RANDOM
        }

        // Build the challenge from the form values
        val challenge = Challenge(
            goalName = goalName.trim(),
            targetAmount = targetText.toInt(),
            maxPerDay = maxPerDayText.toInt(),
            durationDays = durationDays,
            distribution = distribution,
            reminderMinutes = reminderMinutes,
            reminderEnabled = findViewById<MaterialSwitch>(R.id.switchReminder).isChecked
        )

        // Work out the amount for every cell of the grid
        val amounts = GridGenerator.generate(
            target = challenge.targetAmount,
            maxPerDay = challenge.maxPerDay,
            days = challenge.durationDays,
            distribution = challenge.distribution
        )

        // Ignore further taps while saving, so a double tap can't start a second save
        findViewById<Button>(R.id.buttonCreate).isEnabled = false

        // Save the challenge and its cells in the background, then go back to the home screen
        lifecycleScope.launch {
            val database = AppDatabase.getInstance(this@NewChallengeActivity)

            // Either both the challenge and all its cells are saved, or nothing is.
            // Only one challenge can be active, so nothing is saved if one already is.
            val saved = database.withTransaction {
                if (database.challengeDao().getActiveChallenge() != null) {
                    false
                } else {
                    val challengeId = database.challengeDao().insert(challenge)
                    val cells = amounts.mapIndexed { index, amount ->
                        Cell(challengeId = challengeId, position = index, amount = amount)
                    }
                    database.cellDao().insertAll(cells)
                    true
                }
            }

            val message = if (saved) R.string.new_challenge_created else R.string.new_challenge_already_active
            Toast.makeText(this@NewChallengeActivity, message, Toast.LENGTH_SHORT).show()

            when {
                // Nothing to remind about
                !saved || !challenge.reminderEnabled -> finish()

                // Notifications are allowed (always the case before Android 13, unless switched off)
                NotificationManagerCompat.from(this@NewChallengeActivity).areNotificationsEnabled() -> {
                    ReminderScheduler.schedule(this@NewChallengeActivity, challenge.reminderMinutes)
                    finish()
                }

                // Android 13+: ask now, right after the user chose a reminder. The answer arrives in onNotificationAnswer
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU ->
                    askForNotifications.launch(Manifest.permission.POST_NOTIFICATIONS)

                // Older Android with notifications switched off in settings: the reminder can't work
                else -> {
                    switchOffReminder()
                    finish()
                }
            }
        }
    }

    /** Gives every chip in a group a description that starts with the group's name. */
    private fun describeChips(groupId: Int, labelId: Int) {
        val group = findViewById<ChipGroup>(groupId)
        for (chip in group.children) {
            chip.contentDescription = getString(
                R.string.new_challenge_chip_description,
                getString(labelId),
                (chip as Chip).text
            )
        }
    }

    /** Turns a problem found by the validator into the message shown under its field. */
    private fun messageFor(error: ChallengeValidator.FieldError?): String? = when (error) {
        null -> null
        ChallengeValidator.FieldError.NameMissing -> getString(R.string.new_challenge_error_name)
        ChallengeValidator.FieldError.AmountMissing -> getString(R.string.new_challenge_error_amount)
        is ChallengeValidator.FieldError.TargetBelowDays ->
            getString(R.string.new_challenge_error_target_below_days, error.days)
        ChallengeValidator.FieldError.MaxNotPositive -> getString(R.string.new_challenge_error_max_zero)
        is ChallengeValidator.FieldError.MaxTooLow ->
            getString(R.string.new_challenge_error_max_too_low, error.days, error.maxPerDay, error.total)
    }

    /** Books the reminder if the user allowed notifications; otherwise saves it as off, so the bell shows it's off. */
    private fun onNotificationAnswer(allowed: Boolean) {
        lifecycleScope.launch {
            if (allowed) {
                val challenge = AppDatabase.getInstance(this@NewChallengeActivity).challengeDao().getActiveChallenge()
                if (challenge != null) {
                    ReminderScheduler.schedule(this@NewChallengeActivity, challenge.reminderMinutes)
                }
            } else {
                switchOffReminder()
            }
            finish()
        }
    }

    /** Saves the new challenge's reminder as off. The chosen time is kept for turning it on later. */
    private suspend fun switchOffReminder() {
        val dao = AppDatabase.getInstance(this).challengeDao()
        val challenge = dao.getActiveChallenge() ?: return
        dao.update(challenge.copy(reminderEnabled = false))
    }

    companion object {
        private const val KEY_REMINDER_MINUTES = "reminderMinutes"
        private const val PICKER_TAG = "reminderPicker"
    }
}
