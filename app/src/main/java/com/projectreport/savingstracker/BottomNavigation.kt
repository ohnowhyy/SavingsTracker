package com.projectreport.savingstracker

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.bottomnavigation.BottomNavigationView

/**
 * Connects the bottom navigation bar of a top-level screen (Home, Archive or Statistics).
 * [currentItemId] is this screen's own item in the bar.
 *
 * Home is always the base screen. Archive and Statistics are opened on top of Home,
 * and switching between them replaces one with the other, so back always returns to Home.
 */
fun AppCompatActivity.setUpBottomNavigation(currentItemId: Int) {
    val bottomNav = findViewById<BottomNavigationView>(R.id.bottomNav)
    bottomNav.selectedItemId = currentItemId

    // Tapping the screen you're already on does nothing (without this, Material would
    // treat it as a new selection: Home would close itself, Archive would reopen)
    bottomNav.setOnItemReselectedListener { }

    bottomNav.setOnItemSelectedListener { item ->
        when (item.itemId) {
            // Home is always underneath, so closing this screen reveals it
            R.id.navHome -> finish()
            R.id.navArchive -> startActivity(Intent(this, ArchiveActivity::class.java))
            R.id.navStats -> startActivity(Intent(this, StatisticsActivity::class.java))
        }

        // Archive and Statistics replace each other instead of piling up on top of Home
        if (currentItemId != R.id.navHome && item.itemId != R.id.navHome) {
            finish()
        }

        // Keep this screen's own item highlighted; the screen that opens highlights its own
        false
    }
}
