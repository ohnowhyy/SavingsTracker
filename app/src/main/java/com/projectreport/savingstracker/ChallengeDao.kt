package com.projectreport.savingstracker

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

/** The list of things the app can do with the challenges table. */
@Dao
interface ChallengeDao {

    /** Saves a new challenge and returns the id it was given. */
    @Insert
    suspend fun insert(challenge: Challenge): Long

    /** Returns the currently active challenge, or null if there isn't one. */
    @Query("SELECT * FROM challenges WHERE status = 'ACTIVE' LIMIT 1")
    suspend fun getActiveChallenge(): Challenge?
}