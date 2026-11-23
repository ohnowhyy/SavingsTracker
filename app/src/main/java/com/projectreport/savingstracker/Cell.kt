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
    val challengeId: Long,
    val position: Int,
    val amount: Int,
    val isTapped: Boolean = false,
    val changedAt: Long? = null
)
