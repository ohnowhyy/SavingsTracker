package com.projectreport.savingstracker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import java.util.TimeZone

/**
 * Runs once at the reminder time. Checks the database, shows the reminder if it's needed,
 * and books tomorrow's. If there's nothing to remind about, it stops, and so does the daily chain.
 */
class ReminderWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val database = AppDatabase.getInstance(applicationContext)
        val challenge = database.challengeDao().getActiveChallenge()

        // No active challenge (abandoned, completed) or reminder switched off: nothing to do
        if (challenge == null || !challenge.reminderEnabled) return Result.success()

        val cells = database.cellDao().getCellsForChallenge(challenge.id)
        val now = System.currentTimeMillis()
        val timeZone = TimeZone.getDefault()

        // Past its last day: Home ends it the next time the app is opened, no reminder for it
        if (ProgressCalculator.daysLeft(challenge.createdAt, challenge.durationDays, now, timeZone) == 0) {
            return Result.success()
        }

        // Only nudge if nothing has been saved yet today
        if (!ProgressCalculator.tappedToday(cells, now, timeZone)) {
            val streak = ProgressCalculator.currentStreak(cells, now, timeZone)
            ReminderNotification.show(applicationContext, challenge.goalName, streak)
        }

        // Book tomorrow's reminder
        ReminderScheduler.scheduleNext(applicationContext, challenge.reminderMinutes)
        return Result.success()
    }
}
