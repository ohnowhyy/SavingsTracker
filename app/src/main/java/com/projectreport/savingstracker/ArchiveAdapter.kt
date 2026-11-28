package com.projectreport.savingstracker

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/** Turns the list of past challenges into archive cards. */
class ArchiveAdapter :
    ListAdapter<ArchiveViewModel.ArchivedChallenge, ArchiveAdapter.ArchiveViewHolder>(ArchiveDiffCallback) {

    /** Keeps the views of one card, so they don't have to be looked up again on every scroll. */
    class ArchiveViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val goalNameText: TextView = view.findViewById(R.id.textGoalName)
        val detailsText: TextView = view.findViewById(R.id.textDetails)
        val resultText: TextView = view.findViewById(R.id.textResult)
        val habitText: TextView = view.findViewById(R.id.textHabit)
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
        // This line shares its row with the pill, so it may have to wrap even inside a piece
        holder.detailsText.text = joinWithDots("${challenge.durationDays} days", "€${challenge.targetAmount} target")
        holder.resultText.text = resultLabel(challenge.status, item.percent)
        holder.habitText.text = habitLine(item)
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

    /** When the challenge ran, and how consistently the user saved during it. */
    private fun habitLine(item: ArchiveViewModel.ArchivedChallenge): String {
        val dates = dateRange(item.challenge.createdAt, item.challenge.durationDays)
        if (item.daysWithSaving == 0) return joinUnbreakable(dates, "nothing saved")

        val streak = if (item.longestStreak == 1) "1 day" else "${item.longestStreak} days"
        return joinUnbreakable(
            dates,
            "saved on ${item.daysWithSaving} of ${item.challenge.durationDays} days",
            "best streak $streak"
        )
    }

    /**
     * Joins the pieces with " · ", so that a long line can only wrap between pieces,
     * never inside one (e.g. never leaving "days" alone on the next line).
     * Spaces inside each piece become non-breaking spaces, which look the same but never wrap.
     */
    private fun joinUnbreakable(vararg pieces: String): String =
        pieces.joinToString("\u00A0· ") { it.replace(' ', '\u00A0') }

    /**
     * Joins the pieces with " · ", keeping each dot on the same line as the word before it,
     * so a wrapped line never starts with a dot. Unlike joinUnbreakable, the text may still
     * wrap at any normal space: for narrow places, where even a single piece may not fit.
     */
    private fun joinWithDots(vararg pieces: String): String =
        pieces.joinToString("\u00A0· ")

    /** The first and last day of the challenge, e.g. "28 Nov – 7 Dec". */
    private fun dateRange(createdAt: Long, durationDays: Int): String {
        val format = SimpleDateFormat("d MMM", Locale.getDefault())
        val lastDay = Calendar.getInstance().apply {
            timeInMillis = createdAt
            add(Calendar.DAY_OF_YEAR, durationDays - 1)
        }
        return "${format.format(Date(createdAt))} – ${format.format(lastDay.time)}"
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
