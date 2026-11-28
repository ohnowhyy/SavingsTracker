package com.projectreport.savingstracker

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
    val status: ChallengeStatus = ChallengeStatus.ACTIVE
)
