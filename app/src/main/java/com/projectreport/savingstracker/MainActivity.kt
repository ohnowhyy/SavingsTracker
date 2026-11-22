package com.projectreport.savingstracker

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch

/** Home screen: shows the active challenge and links to the other screens. */
class MainActivity : AppCompatActivity() {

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
    }

    /** Runs every time the screen becomes visible, so it always shows fresh data. */
    override fun onResume() {
        super.onResume()
        lifecycleScope.launch {
            val active = AppDatabase.getInstance(this@MainActivity)
                .challengeDao()
                .getActiveChallenge()

            findViewById<TextView>(R.id.textActiveChallenge).text =
                if (active == null) "No active challenge"
                else "Active challenge: ${active.goalName} (€${active.targetAmount}, ${active.durationDays} days)"
        }
    }
}