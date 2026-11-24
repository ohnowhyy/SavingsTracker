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
import androidx.core.view.isInvisible
import androidx.core.view.isVisible
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.card.MaterialCardView
import com.google.android.material.progressindicator.LinearProgressIndicator

/** Home screen: shows the active challenge grid and links to the other screens. */
class MainActivity : AppCompatActivity() {

    private val viewModel: HomeViewModel by viewModels()

    private val cellAdapter = CellAdapter { cell -> viewModel.toggleCell(cell) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            // Keep content clear of the system bars and the camera cutout
            val bars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout()
            )
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom)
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

        // Show the cells in a grid with 4 columns
        val recyclerCells = findViewById<RecyclerView>(R.id.recyclerCells)
        recyclerCells.layoutManager = GridLayoutManager(this, 4)
        recyclerCells.adapter = cellAdapter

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

    /** Shows the summary card and grid of the active challenge, or a message when there is none. */
    private fun showActiveChallenge(active: HomeViewModel.ActiveChallenge?) {
        val noChallengeText = findViewById<TextView>(R.id.textNoChallenge)
        val summaryCard = findViewById<MaterialCardView>(R.id.cardSummary)
        val recyclerCells = findViewById<RecyclerView>(R.id.recyclerCells)

        noChallengeText.isVisible = active == null
        summaryCard.isVisible = active != null
        recyclerCells.isInvisible = active == null

        if (active == null) {
            cellAdapter.submitList(emptyList())
            return
        }

        val challenge = active.challenge
        findViewById<TextView>(R.id.textGoalName).text = challenge.goalName
        findViewById<TextView>(R.id.textDaysLeft).text =
            if (active.daysLeft == 1) "1 day left" else "${active.daysLeft} days left"
        findViewById<TextView>(R.id.textSaved).text = "€${active.savedAmount} saved"
        findViewById<TextView>(R.id.textTarget).text = "of €${challenge.targetAmount}"

        // The bar runs from 0 to the target, so it fills up in euros
        val progress = findViewById<LinearProgressIndicator>(R.id.progressSaved)
        progress.max = challenge.targetAmount
        progress.setProgressCompat(active.savedAmount, true)

        cellAdapter.submitList(active.cells)
    }
}
