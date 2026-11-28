package com.projectreport.savingstracker

import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import java.text.NumberFormat

/** Statistics screen: lifetime totals across all challenges. */
class StatisticsActivity : AppCompatActivity() {

    private val viewModel: StatisticsViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_statistics)
        findViewById<View>(R.id.main).padForSystemBars(
            content = findViewById(R.id.content),
            bottomBar = findViewById(R.id.bottomNav)
        )
        setUpBottomNavigation(R.id.navStats)

        viewModel.statistics.observe(this) { statistics ->
            showStatistics(statistics)
        }
    }

    /** Runs every time the screen becomes visible, so the numbers are always up to date. */
    override fun onResume() {
        super.onResume()
        viewModel.load()
    }

    /** Fills in the tiles, or shows the message when there are no challenges yet. */
    private fun showStatistics(statistics: StatisticsViewModel.Statistics?) {
        findViewById<View>(R.id.scrollStatistics).isVisible = statistics != null
        findViewById<View>(R.id.textStatisticsEmpty).isVisible = statistics == null
        if (statistics == null) return

        // Thousands separators in the phone's style, e.g. "€1,610"
        val total = NumberFormat.getIntegerInstance().format(statistics.totalSaved)
        findViewById<TextView>(R.id.textTotalSaved).text = "€$total"

        findViewById<TextView>(R.id.textBestStreak).text =
            if (statistics.bestStreak == 1) "1 day" else "${statistics.bestStreak} days"

        // "–" until a challenge has finished, rather than a misleading 0%
        findViewById<TextView>(R.id.textAverage).text =
            statistics.averagePercent?.let { "$it%" } ?: "–"
    }
}
