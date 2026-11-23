package com.projectreport.savingstracker

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

/** The app's local database. Holds all tables. */
@Database(entities = [Challenge::class, Cell::class], version = 2, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {

    abstract fun challengeDao(): ChallengeDao

    abstract fun cellDao(): CellDao

    companion object {
        @Volatile
        private var instance: AppDatabase? = null

        /**
         * Returns the one shared database, creating it the first time.
         * While the app is in development, a version change wipes and rebuilds
         * the database instead of migrating the old data.
         */
        fun getInstance(context: Context): AppDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "savings_tracker.db"
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { instance = it }
            }
    }
}
