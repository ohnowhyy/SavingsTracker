package com.projectreport.savingstracker

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

/** Home screen: shows the active challenge and links to the other screens. */
class MainActivity : AppCompatActivity() {

    private val viewModel: HomeViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        findViewById<Button>(R.id.buttonNewChallenge).setOnClickListener {
            startActivity(Intent(this, NewChallengeActivity::class.java))
        }
        findViewById<Button>(R.id.buttonArchive).setOnClickListener {
            startActivity(Intent(this, ArchiveActivity::class.java))
        }
        findViewById<Button>(R.id.buttonStatistics).setOnClickListener {
            startActivity(Intent(this, StatisticsActivity::class.java))
        }

        // Update the screen whenever the ViewModel has new data
        viewModel.activeChallenge.observe(this) { active ->
            showActiveChallenge(active)
        }
    }

    /** Runs every time the screen becomes visible, so it always shows fresh data. */
    override fun onResume() {
        super.onResume()
        viewModel.load()
    }

    /** Shows the active challenge, or a message when there is none. */
    private fun showActiveChallenge(active: HomeViewModel.ActiveChallenge?) {
        findViewById<TextView>(R.id.textActiveChallenge).text =
            if (active == null) {
                "No active challenge"
            } else {
                // Temporary list of cell amounts (replaced by the real grid later)
                val challenge = active.challenge
                val cells = active.cells
                "Active challenge: ${challenge.goalName} (€${challenge.targetAmount}, ${challenge.durationDays} days)\n" +
                    "${cells.size} cells, €${cells.sumOf { it.amount }} in total\n" +
                    cells.joinToString(", ") { "€${it.amount}" }
            }
    }
}
