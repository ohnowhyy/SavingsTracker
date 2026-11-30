package com.projectreport.savingstracker

import android.content.Context
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import java.util.TimeZone
import java.util.concurrent.TimeUnit

/** Books and cancels the daily reminder with WorkManager. There's only ever one booked at a time. */
object ReminderScheduler {

    // One named job: booking again replaces it instead of adding a second reminder
    private const val WORK_NAME = "daily reminder"

    /** Books the next reminder at the given time, replacing any booked one. Used when the time is set or changed. */
    fun schedule(context: Context, minutes: Int) {
        enqueue(context, minutes, ExistingWorkPolicy.REPLACE)
    }

    /**
     * Books tomorrow's reminder from inside the running worker. A job can't replace itself
     * while it's still running, so the new one is queued to start after it finishes.
     */
    fun scheduleNext(context: Context, minutes: Int) {
        enqueue(context, minutes, ExistingWorkPolicy.APPEND_OR_REPLACE)
    }

    /** Cancels the booked reminder, if there is one. */
    fun cancel(context: Context) {
        WorkManager.getInstance(context).cancelUniqueWork(WORK_NAME)
    }

    private fun enqueue(context: Context, minutes: Int, policy: ExistingWorkPolicy) {
        val delay = ReminderTime.millisUntilNext(minutes, System.currentTimeMillis(), TimeZone.getDefault())
        val request = OneTimeWorkRequestBuilder<ReminderWorker>()
            .setInitialDelay(delay, TimeUnit.MILLISECONDS)
            .build()
        WorkManager.getInstance(context).enqueueUniqueWork(WORK_NAME, policy, request)
    }
}
