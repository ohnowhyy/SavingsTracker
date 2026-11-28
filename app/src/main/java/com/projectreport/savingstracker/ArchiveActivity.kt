package com.projectreport.savingstracker

import android.os.Bundle
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

/** Archive screen: lists completed, abandoned and ended challenges. */
class ArchiveActivity : AppCompatActivity() {

    private val viewModel: ArchiveViewModel by viewModels()

    private val archiveAdapter = ArchiveAdapter()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_archive)
        findViewById<View>(R.id.main).padForSystemBars(
            content = findViewById(R.id.content),
            bottomBar = findViewById(R.id.bottomNav)
        )
        setUpBottomNavigation(R.id.navArchive)

        // One card per past challenge, in a simple vertical list
        val recyclerArchive = findViewById<RecyclerView>(R.id.recyclerArchive)
        recyclerArchive.layoutManager = LinearLayoutManager(this)
        recyclerArchive.adapter = archiveAdapter

        // Show the list, or the message when there's nothing in the archive yet
        viewModel.challenges.observe(this) { challenges ->
            archiveAdapter.submitList(challenges)
            recyclerArchive.isVisible = challenges.isNotEmpty()
            findViewById<View>(R.id.textArchiveEmpty).isVisible = challenges.isEmpty()
        }
    }

    /** Runs every time the screen becomes visible, so a challenge that just ended shows up. */
    override fun onResume() {
        super.onResume()
        viewModel.load()
    }
}
