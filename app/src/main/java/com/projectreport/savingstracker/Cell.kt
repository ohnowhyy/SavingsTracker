package com.projectreport.savingstracker

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * One cell of a challenge grid, stored as one row in the "cells" table.
 * Each cell belongs to one challenge and holds one amount in whole euros.
 */
@Entity(
    tableName = "cells",
    foreignKeys = [
        ForeignKey(
            entity = Challenge::class,
            parentColumns = ["id"],
            childColumns = ["challengeId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("challengeId")]
)
data class Cell(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    /** The challenge this cell belongs to. Deleting the challenge deletes its cells too. */
    val challengeId: Long,
    /** Place in the grid, from 0; the grid is shown in this order. */
    val position: Int,
    val amount: Int,
    /** True once the user has marked this amount as saved. */
    val isTapped: Boolean = false,
    /**
     * When the cell was last tapped or untapped (milliseconds), or null if never.
     * Streaks and "saved today" are worked out from these times.
     */
    val changedAt: Long? = null
)
