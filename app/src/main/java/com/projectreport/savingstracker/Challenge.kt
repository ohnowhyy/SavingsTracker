package com.projectreport.savingstracker

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

/** How the cell amounts are spread across the grid. */
enum class Distribution {
    /** Random amounts between €1 and the daily maximum. */
    RANDOM,

    /** The same amount in every cell (give or take €1 when the target doesn't divide evenly). */
    FIXED,

    /** Small amounts first, growing to larger ones. */
    ASCENDING,

    /** Large amounts first, shrinking to smaller ones. */
    DESCENDING
}

/** Where a challenge is in its life. Only one challenge can be ACTIVE at a time. */
enum class ChallengeStatus {
    /** Running: shown on Home. */
    ACTIVE,

    /** Every cell was saved. */
    COMPLETED,

    /** The user gave up before the end. */
    ABANDONED,

    /** The time ran out before every cell was saved. */
    ENDED
}

/**
 * One savings challenge, stored as one row in the "challenges" table.
 * Amounts are whole euros.
 */
@Entity(tableName = "challenges")
data class Challenge(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    /** What the user is saving for, e.g. "Holiday Fund". */
    val goalName: String,
    /** The total to save; the cell amounts add up to exactly this. */
    val targetAmount: Int,
    /** The largest amount a single cell may have: what the user can afford on one day. */
    val maxPerDay: Int,
    /** Number of days, and so of cells: 10, 30, 50 or 100. */
    val durationDays: Int,
    val distribution: Distribution,
    /** When the challenge was created (milliseconds). That calendar day is day 1. */
    val createdAt: Long = System.currentTimeMillis(),
    val status: ChallengeStatus = ChallengeStatus.ACTIVE,
    // Daily reminder, added in database version 3 (see the migration in AppDatabase).
    // The column defaults must match the migration: 1140 = 19:00, 1 = on.
    @ColumnInfo(defaultValue = "1140") val reminderMinutes: Int = ReminderTime.DEFAULT_MINUTES,
    @ColumnInfo(defaultValue = "1") val reminderEnabled: Boolean = true
)
