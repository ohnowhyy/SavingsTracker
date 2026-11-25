package com.projectreport.savingstracker

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

/**
 * Shows a fixed number of empty, dashed circles: a preview of what a grid looks like,
 * used in the Home empty state. Purely decorative, so the cells hold no data.
 */
class PlaceholderCellAdapter(
    private val count: Int
) : RecyclerView.Adapter<PlaceholderCellAdapter.PlaceholderViewHolder>() {

    class PlaceholderViewHolder(view: View) : RecyclerView.ViewHolder(view)

    /** Creates one dashed circle, reusing the normal cell layout so sizes match the real grid. */
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PlaceholderViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_cell, parent, false)
        view.findViewById<TextView>(R.id.textAmount).setBackgroundResource(R.drawable.bg_cell_placeholder)
        return PlaceholderViewHolder(view)
    }

    /** Nothing to fill in: every placeholder looks the same. */
    override fun onBindViewHolder(holder: PlaceholderViewHolder, position: Int) = Unit

    override fun getItemCount() = count
}
