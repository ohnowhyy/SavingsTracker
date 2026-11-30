package com.projectreport.savingstracker

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

/** The app's local database. Holds all tables. */
@Database(entities = [Challenge::class, Cell::class], version = 3, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {

    abstract fun challengeDao(): ChallengeDao

    abstract fun cellDao(): CellDao

    companion object {
        @Volatile
        private var instance: AppDatabase? = null

        /**
         * Version 2 to 3: adds the daily reminder to every challenge.
         * Existing challenges get 19:00 and the reminder switched on; nothing else changes.
         */
        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE challenges ADD COLUMN reminderMinutes INTEGER NOT NULL DEFAULT 1140")
                db.execSQL("ALTER TABLE challenges ADD COLUMN reminderEnabled INTEGER NOT NULL DEFAULT 1")
            }
        }

        /**
         * Returns the one shared database, creating it the first time.
         * When the version changes, the migrations update the existing data instead of wiping it.
         */
        fun getInstance(context: Context): AppDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "savings_tracker.db"
                )
                    .addMigrations(MIGRATION_2_3)
                    .build()
                    .also { instance = it }
            }
    }
}
