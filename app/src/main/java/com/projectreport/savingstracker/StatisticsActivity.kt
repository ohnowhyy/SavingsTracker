package com.projectreport.savingstracker

import android.os.Bundle
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import com.google.android.material.progressindicator.LinearProgressIndicator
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
    private fun showStatistics(statistics: StatisticsCalculator.Statistics?) {
        findViewById<View>(R.id.scrollStatistics).isVisible = statistics != null
        findViewById<View>(R.id.textStatisticsEmpty).isVisible = statistics == null
        if (statistics == null) return

        // Thousands separators in the phone's style, e.g. "€1,610"
        val total = NumberFormat.getIntegerInstance().format(statistics.totalSaved)
        findViewById<TextView>(R.id.textTotalSaved).text = getString(R.string.statistics_total, total)

        findViewById<TextView>(R.id.textBestStreak).text =
            resources.getQuantityString(R.plurals.common_days, statistics.bestStreak, statistics.bestStreak)

        // "–" until a challenge has finished, rather than a misleading 0%
        findViewById<TextView>(R.id.textAverage).text =
            statistics.averagePercent?.let { getString(R.string.common_percent, it) }
                ?: getString(R.string.statistics_no_average)

        showTrend(statistics)
    }

    /** One row per finished challenge, plus a note about the running one or a hint when there's nothing yet. */
    private fun showTrend(statistics: StatisticsCalculator.Statistics) {
        val rows = findViewById<LinearLayout>(R.id.layoutTrendRows)
        rows.removeAllViews()
        for (entry in statistics.trend) {
            val row = layoutInflater.inflate(R.layout.item_trend_row, rows, false)
            row.findViewById<TextView>(R.id.textTrendName).text = entry.goalName
            row.findViewById<LinearProgressIndicator>(R.id.progressTrend).progress = entry.percent
            row.findViewById<TextView>(R.id.textTrendPercent).text = getString(R.string.common_percent, entry.percent)
            rows.addView(row)
        }

        val note = when {
            statistics.trend.isEmpty() -> getString(R.string.statistics_trend_first)
            statistics.activeGoalName != null ->
                getString(R.string.statistics_trend_running, statistics.activeGoalName)
            else -> null
        }
        val noteText = findViewById<TextView>(R.id.textTrendNote)
        noteText.text = note
        noteText.isVisible = note != null
    }
}
