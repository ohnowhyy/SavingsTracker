package com.projectreport.savingstracker

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update

/** The list of things the app can do with the challenges table. */
@Dao
interface ChallengeDao {

    /** Saves a new challenge and returns the id it was given. */
    @Insert
    suspend fun insert(challenge: Challenge): Long

    /** Returns the currently active challenge, or null if there isn't one. */
    @Query("SELECT * FROM challenges WHERE status = 'ACTIVE' LIMIT 1")
    suspend fun getActiveChallenge(): Challenge?

    /** Returns all completed, abandoned and ended challenges, newest first. */
    @Query("SELECT * FROM challenges WHERE status != 'ACTIVE' ORDER BY createdAt DESC")
    suspend fun getArchivedChallenges(): List<Challenge>

    /** Counts the completed, abandoned and ended challenges. */
    @Query("SELECT COUNT(*) FROM challenges WHERE status != 'ACTIVE'")
    suspend fun countArchivedChallenges(): Int

    /** Returns every challenge, active or not, oldest first. */
    @Query("SELECT * FROM challenges ORDER BY createdAt ASC")
    suspend fun getAllChallenges(): List<Challenge>

    /** Saves changes to an existing challenge, e.g. a new status. */
    @Update
    suspend fun update(challenge: Challenge)
}