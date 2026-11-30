package com.projectreport.savingstracker

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

/** How the cell amounts are spread across the grid. */
enum class Distribution { RANDOM, FIXED, ASCENDING, DESCENDING }

/** Where a challenge is in its life. */
enum class ChallengeStatus { ACTIVE, COMPLETED, ABANDONED, ENDED }

/**
 * One savings challenge, stored as one row in the "challenges" table.
 * Amounts are whole euros.
 */
@Entity(tableName = "challenges")
data class Challenge(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val goalName: String,
    val targetAmount: Int,
    val maxPerDay: Int,
    val durationDays: Int,
    val distribution: Distribution,
    val createdAt: Long = System.currentTimeMillis(),
    val status: ChallengeStatus = ChallengeStatus.ACTIVE,
    // Daily reminder, added in database version 3 (see the migration in AppDatabase).
    // The column defaults must match the migration: 1140 = 19:00, 1 = on.
    @ColumnInfo(defaultValue = "1140") val reminderMinutes: Int = ReminderTime.DEFAULT_MINUTES,
    @ColumnInfo(defaultValue = "1") val reminderEnabled: Boolean = true
)
