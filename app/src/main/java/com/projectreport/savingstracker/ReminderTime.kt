package com.projectreport.savingstracker

import android.content.Context
import android.text.format.DateFormat
import com.google.android.material.timepicker.MaterialTimePicker
import com.google.android.material.timepicker.TimeFormat
import java.util.Calendar
import java.util.TimeZone

/** The daily reminder time, stored as minutes after midnight (19:00 = 1140). */
object ReminderTime {

    /** Pre-filled time for new challenges: 19:00. Keep in step with the column default in Challenge. */
    const val DEFAULT_MINUTES = 19 * 60

    /** The time as the phone shows times: "19:00", or "7:00 PM" on phones set to 12-hour time. */
    fun format(context: Context, minutes: Int): String {
        val calendar = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, minutes / 60)
            set(Calendar.MINUTE, minutes % 60)
        }
        return DateFormat.getTimeFormat(context).format(calendar.time)
    }

    /** A Material time picker that starts at the given time and follows the phone's 12/24-hour setting. */
    fun createPicker(context: Context, minutes: Int): MaterialTimePicker =
        MaterialTimePicker.Builder()
            .setTimeFormat(if (DateFormat.is24HourFormat(context)) TimeFormat.CLOCK_24H else TimeFormat.CLOCK_12H)
            .setHour(minutes / 60)
            .setMinute(minutes % 60)
            .setTitleText(context.getString(R.string.common_daily_reminder))
            .build()

    /** The time picked in the picker, in minutes after midnight. */
    fun minutesOf(picker: MaterialTimePicker): Int = picker.hour * 60 + picker.minute

    /**
     * How long until the reminder time next comes round, from now.
     * Today if that time is still ahead, otherwise tomorrow. Adding a calendar day
     * (not 24 hours) keeps it at the same clock time when daylight saving time starts or ends.
     */
    fun millisUntilNext(minutes: Int, now: Long, timeZone: TimeZone): Long {
        val next = Calendar.getInstance(timeZone).apply {
            timeInMillis = now
            set(Calendar.HOUR_OF_DAY, minutes / 60)
            set(Calendar.MINUTE, minutes % 60)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (timeInMillis <= now) add(Calendar.DAY_OF_YEAR, 1)
        }
        return next.timeInMillis - now
    }
}
