package com.projectreport.savingstracker

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update

/** The list of things the app can do with the cells table. */
@Dao
interface CellDao {

    /** Saves all cells of a new grid in one go. */
    @Insert
    suspend fun insertAll(cells: List<Cell>)

    /** Returns the cells of one challenge, in grid order. */
    @Query("SELECT * FROM cells WHERE challengeId = :challengeId ORDER BY position")
    suspend fun getCellsForChallenge(challengeId: Long): List<Cell>

    /** Saves the changed state of one cell. */
    @Update
    suspend fun update(cell: Cell)
}
