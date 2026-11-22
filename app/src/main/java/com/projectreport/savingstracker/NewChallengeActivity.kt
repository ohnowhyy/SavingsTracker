package com.projectreport.savingstracker

import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.google.android.material.chip.ChipGroup
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import kotlinx.coroutines.launch

/** Screen where the user sets up a new savings challenge. */
class NewChallengeActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_new_challenge)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        findViewById<Button>(R.id.buttonCreate).setOnClickListener {
            onCreateClicked()
        }
    }

    /** Reads the form, checks it, and saves the challenge if everything is valid. */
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

        // Show each error under its field (null removes an old error)
        findViewById<TextInputLayout>(R.id.layoutGoalName).error = result.goalNameError
        findViewById<TextInputLayout>(R.id.layoutTarget).error = result.targetError
        findViewById<TextInputLayout>(R.id.layoutMaxPerDay).error = result.maxPerDayError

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
            distribution = distribution
        )

        // Save it in the background, then go back to the home screen
        lifecycleScope.launch {
            AppDatabase.getInstance(this@NewChallengeActivity).challengeDao().insert(challenge)
            Toast.makeText(this@NewChallengeActivity, "Challenge created", Toast.LENGTH_SHORT).show()
            finish()
        }
    }
}