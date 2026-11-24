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
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView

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

    /** Shows the active challenge and its grid, or a message when there is none. */
    private fun showActiveChallenge(active: HomeViewModel.ActiveChallenge?) {
        val text = findViewById<TextView>(R.id.textActiveChallenge)
        val recyclerCells = findViewById<RecyclerView>(R.id.recyclerCells)

        if (active == null) {
            text.text = "No active challenge"
            recyclerCells.isInvisible = true
            cellAdapter.submitList(emptyList())
        } else {
            val challenge = active.challenge
            text.text = "${challenge.goalName}: €${challenge.targetAmount} in ${challenge.durationDays} days"
            recyclerCells.isInvisible = false
            cellAdapter.submitList(active.cells)
        }
    }
}
