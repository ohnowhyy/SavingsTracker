package com.projectreport.savingstracker

import android.os.Bundle
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity

/** Statistics screen: shows lifetime totals across all challenges. */
class StatisticsActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_statistics)
        findViewById<View>(R.id.main).padForSystemBars(
            content = findViewById(R.id.content),
            bottomBar = findViewById(R.id.bottomNav)
        )
        setUpBottomNavigation(R.id.navStats)
    }
}
