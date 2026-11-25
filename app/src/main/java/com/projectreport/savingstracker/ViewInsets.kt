package com.projectreport.savingstracker

import android.view.View
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding

/**
 * Pads this view so its content stays clear of the status bar, the navigation bar
 * and the camera cutout. Called on the root view of every screen, because the app
 * draws edge to edge (behind the system bars).
 *
 * If the screen has a [bottomBar], the bar reaches down behind the system navigation bar
 * and only its contents are lifted above it, as Material recommends.
 */
fun View.padForSystemBars(bottomBar: View? = null) {
    ViewCompat.setOnApplyWindowInsetsListener(this) { view, insets ->
        val bars = insets.getInsets(
            WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout()
        )
        if (bottomBar == null) {
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom)
        } else {
            view.setPadding(bars.left, bars.top, bars.right, 0)
            bottomBar.updatePadding(bottom = bars.bottom)
        }
        // Everything is handled here, so views inside don't add the same padding again
        WindowInsetsCompat.CONSUMED
    }
}
