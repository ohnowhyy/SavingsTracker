package com.projectreport.savingstracker

import android.content.Context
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

    /** Creates a new, empty card view when the list needs one. */
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ArchiveViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_archived_challenge, parent, false)
        return ArchiveViewHolder(view)
    }

    /** Fills a card with the past challenge at this position. */
    override fun onBindViewHolder(holder: ArchiveViewHolder, position: Int) {
        val item = getItem(position)
        val challenge = item.challenge
        // The card's context, to read texts from strings.xml
        val context = holder.itemView.context

        holder.goalNameText.text = challenge.goalName
        // This line shares its row with the pill, so it may have to wrap even inside a piece
        holder.detailsText.text = joinWithDots(
            days(context, challenge.durationDays),
            context.getString(R.string.archive_details_target, challenge.targetAmount)
        )
        holder.resultText.text = resultLabel(context, challenge.status, item.percent)
        holder.habitText.text = habitLine(context, item)
    }

    /**
     * The text of the result pill. Completed challenges just show 100%;
     * the others say how they ended, so an abandoned challenge is never mistaken for a completed one.
     * The archive never contains an ACTIVE challenge; it is listed only so every status is covered.
     */
    private fun resultLabel(context: Context, status: ChallengeStatus, percent: Int): String = when (status) {
        ChallengeStatus.COMPLETED, ChallengeStatus.ACTIVE -> context.getString(R.string.common_percent, percent)
        ChallengeStatus.ABANDONED -> context.getString(R.string.archive_result_abandoned, percent)
        ChallengeStatus.ENDED -> context.getString(R.string.archive_result_ended, percent)
    }

    /** When the challenge ran, and how consistently the user saved during it. */
    private fun habitLine(context: Context, item: ArchiveViewModel.ArchivedChallenge): String {
        val dates = dateRange(context, item.challenge.createdAt, item.challenge.durationDays)
        if (item.daysWithSaving == 0) {
            return joinUnbreakable(dates, context.getString(R.string.archive_nothing_saved))
        }

        return joinUnbreakable(
            dates,
            context.getString(R.string.archive_saved_on_days, item.daysWithSaving, item.challenge.durationDays),
            context.getString(R.string.archive_best_streak, days(context, item.longestStreak))
        )
    }

    /** "1 day" or "9 days", with the right plural. */
    private fun days(context: Context, count: Int): String =
        context.resources.getQuantityString(R.plurals.common_days, count, count)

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
    private fun dateRange(context: Context, createdAt: Long, durationDays: Int): String {
        val format = SimpleDateFormat("d MMM", Locale.getDefault())
        val lastDay = Calendar.getInstance().apply {
            timeInMillis = createdAt
            add(Calendar.DAY_OF_YEAR, durationDays - 1)
        }
        return context.getString(R.string.archive_date_range, format.format(Date(createdAt)), format.format(lastDay.time))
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
