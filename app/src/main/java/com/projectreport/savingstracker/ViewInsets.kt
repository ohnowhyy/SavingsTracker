package com.projectreport.savingstracker

import android.view.View
import androidx.core.graphics.Insets
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

/** The space taken by the status bar, the navigation bar and the camera cutout on each side. */
private fun WindowInsetsCompat.systemBarsAndCutout(): Insets =
    getInsets(WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout())

/**
 * Pads this view so its content stays clear of the system bars and the camera cutout.
 * For screens without a bottom navigation bar. The app draws edge to edge, so every
 * screen's root view needs this.
 */
fun View.padForSystemBars() {
    ViewCompat.setOnApplyWindowInsetsListener(this) { view, insets ->
        val bars = insets.systemBarsAndCutout()
        view.setPadding(bars.left, bars.top, bars.right, bars.bottom)
        // Everything is handled here, so views inside don't add the same padding again
        WindowInsetsCompat.CONSUMED
    }
}

/**
 * For screens with a bottom navigation bar: [content] is padded at the top and sides,
 * [bottomBar] at the sides and bottom. The bar's background reaches the screen edges,
 * while its icons stay clear of the system bars and the camera cutout.
 */
fun View.padForSystemBars(content: View, bottomBar: View) {
    ViewCompat.setOnApplyWindowInsetsListener(this) { _, insets ->
        val bars = insets.systemBarsAndCutout()
        content.setPadding(bars.left, bars.top, bars.right, 0)
        bottomBar.setPadding(bars.left, 0, bars.right, bars.bottom)
        // Everything is handled here, so views inside don't add the same padding again
        WindowInsetsCompat.CONSUMED
    }
}
