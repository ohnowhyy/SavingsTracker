package com.projectreport.savingstracker

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.color.MaterialColors

/**
 * Turns a list of cells into grid views, one circle per cell.
 * [onCellClick] is called with the cell the user tapped.
 */
class CellAdapter(
    private val onCellClick: (Cell) -> Unit
) : ListAdapter<Cell, CellAdapter.CellViewHolder>(CellDiffCallback) {

    /** Keeps the views of one cell, so they don't have to be looked up again on every scroll. */
    class CellViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val amountText: TextView = view.findViewById(R.id.textAmount)
    }

    /** Creates a new, empty cell view when the grid needs one. */
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CellViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_cell, parent, false)
        return CellViewHolder(view)
    }

    /** Fills a cell view with the data of the cell at this position. */
    override fun onBindViewHolder(holder: CellViewHolder, position: Int) {
        val cell = getItem(position)
        val text = holder.amountText

        text.text = text.context.getString(R.string.common_euro_amount, cell.amount)

        // Tapped cells are filled with the theme's main colour, untapped ones stay grey
        if (cell.isTapped) {
            text.setBackgroundResource(R.drawable.bg_cell_tapped)
            text.setTextColor(MaterialColors.getColor(text, com.google.android.material.R.attr.colorOnPrimary))
        } else {
            text.setBackgroundResource(R.drawable.bg_cell)
            text.setTextColor(MaterialColors.getColor(text, com.google.android.material.R.attr.colorOnSurfaceVariant))
        }

        text.setOnClickListener { onCellClick(cell) }
    }
}

/** Compares old and new cell lists, so only cells that actually changed are redrawn. */
private object CellDiffCallback : DiffUtil.ItemCallback<Cell>() {
    override fun areItemsTheSame(oldItem: Cell, newItem: Cell) = oldItem.id == newItem.id
    override fun areContentsTheSame(oldItem: Cell, newItem: Cell) = oldItem == newItem
}
