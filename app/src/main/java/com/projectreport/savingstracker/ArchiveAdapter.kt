package com.projectreport.savingstracker

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView

/** Turns the list of past challenges into archive cards. */
class ArchiveAdapter :
    ListAdapter<ArchiveViewModel.ArchivedChallenge, ArchiveAdapter.ArchiveViewHolder>(ArchiveDiffCallback) {

    /** Keeps the views of one card, so they don't have to be looked up again on every scroll. */
    class ArchiveViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val goalNameText: TextView = view.findViewById(R.id.textGoalName)
        val detailsText: TextView = view.findViewById(R.id.textDetails)
        val resultText: TextView = view.findViewById(R.id.textResult)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ArchiveViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_archived_challenge, parent, false)
        return ArchiveViewHolder(view)
    }

    override fun onBindViewHolder(holder: ArchiveViewHolder, position: Int) {
        val item = getItem(position)
        val challenge = item.challenge

        holder.goalNameText.text = challenge.goalName
        holder.detailsText.text = "${challenge.durationDays} days · €${challenge.targetAmount} target"
        holder.resultText.text = resultLabel(challenge.status, item.percent)
    }

    /**
     * The text of the result pill. Completed challenges just show 100%;
     * the others say how they ended, so an abandoned challenge is never mistaken for a finished one.
     */
    private fun resultLabel(status: ChallengeStatus, percent: Int): String = when (status) {
        ChallengeStatus.COMPLETED -> "100%"
        ChallengeStatus.ABANDONED -> "Abandoned · $percent%"
        ChallengeStatus.ENDED -> "Time's up · $percent%"
        ChallengeStatus.ACTIVE -> "$percent%"
    }
}

/** Compares old and new lists, so only cards that actually changed are redrawn. */
private object ArchiveDiffCallback : DiffUtil.ItemCallback<ArchiveViewModel.ArchivedChallenge>() {
    override fun areItemsTheSame(
        oldItem: ArchiveViewModel.ArchivedChallenge,
        newItem: ArchiveViewModel.ArchivedChallenge
    ) = oldItem.challenge.id == newItem.challenge.id

    override fun areContentsTheSame(
        oldItem: ArchiveViewModel.ArchivedChallenge,
        newItem: ArchiveViewModel.ArchivedChallenge
    ) = oldItem == newItem
}
