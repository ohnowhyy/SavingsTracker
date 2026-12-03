package com.projectreport.savingstracker

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.core.view.ViewCompat
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import androidx.core.view.isVisible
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
        val circle: View = view.findViewById(R.id.cellCircle)
        val checkIcon: ImageView = view.findViewById(R.id.imageCheck)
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
        val context = holder.itemView.context

        holder.amountText.text = context.getString(R.string.common_euro_amount, cell.amount)

        // Saved cells are filled with the theme's main colour and get a check mark,
        // so they can be told apart without relying on colour alone
        if (cell.isTapped) {
            holder.circle.setBackgroundResource(R.drawable.bg_cell_tapped)
            holder.amountText.setTextColor(
                MaterialColors.getColor(holder.amountText, com.google.android.material.R.attr.colorOnPrimary)
            )
            holder.checkIcon.isVisible = true
        } else {
            holder.circle.setBackgroundResource(R.drawable.bg_cell)
            holder.amountText.setTextColor(
                MaterialColors.getColor(holder.amountText, com.google.android.material.R.attr.colorOnSurfaceVariant)
            )
            holder.checkIcon.isVisible = false
        }

        // What screen readers announce for the circle, e.g. "€5, saved"…
        holder.circle.contentDescription = context.getString(
            if (cell.isTapped) R.string.home_cell_saved else R.string.home_cell_open,
            cell.amount
        )
        // …and what a double tap does: "Double-tap to mark as not saved"
        ViewCompat.replaceAccessibilityAction(
            holder.circle,
            AccessibilityNodeInfoCompat.AccessibilityActionCompat.ACTION_CLICK,
            context.getString(
                if (cell.isTapped) R.string.home_cell_action_unsave else R.string.home_cell_action_save
            ),
            null
        )

        holder.circle.setOnClickListener { onCellClick(cell) }
    }
}

/** Compares old and new cell lists, so only cells that actually changed are redrawn. */
private object CellDiffCallback : DiffUtil.ItemCallback<Cell>() {
    override fun areItemsTheSame(oldItem: Cell, newItem: Cell) = oldItem.id == newItem.id
    override fun areContentsTheSame(oldItem: Cell, newItem: Cell) = oldItem == newItem
}
