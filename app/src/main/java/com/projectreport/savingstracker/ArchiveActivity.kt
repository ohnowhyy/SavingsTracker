package com.projectreport.savingstracker

import android.os.Bundle
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity

/** Archive screen: lists completed and abandoned challenges. */
class ArchiveActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_archive)
        findViewById<View>(R.id.main).padForSystemBars(
            content = findViewById(R.id.content),
            bottomBar = findViewById(R.id.bottomNav)
        )
        setUpBottomNavigation(R.id.navArchive)
    }
}
