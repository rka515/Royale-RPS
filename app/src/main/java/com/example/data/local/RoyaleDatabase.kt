package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        PlayerStatsEntity::class,
        MatchHistoryEntity::class,
        FriendsStatsEntity::class,
        FriendsMatchHistoryEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class RoyaleDatabase : RoomDatabase() {
    abstract fun gameStatsDao(): GameStatsDao

    companion object {
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `friends_stats` (
                        `id` INTEGER NOT NULL,
                        `totalMatches` INTEGER NOT NULL,
                        `totalRounds` INTEGER NOT NULL,
                        `player1Wins` INTEGER NOT NULL,
                        `player2Wins` INTEGER NOT NULL,
                        `totalDraws` INTEGER NOT NULL,
                        `rockPlayed` INTEGER NOT NULL,
                        `paperPlayed` INTEGER NOT NULL,
                        `scissorsPlayed` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `friends_match_history` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `player1Name` TEXT NOT NULL,
                        `player2Name` TEXT NOT NULL,
                        `player1Avatar` TEXT NOT NULL,
                        `player2Avatar` TEXT NOT NULL,
                        `formatLabel` TEXT NOT NULL,
                        `player1Score` INTEGER NOT NULL,
                        `player2Score` INTEGER NOT NULL,
                        `draws` INTEGER NOT NULL,
                        `winnerName` TEXT NOT NULL,
                        `timestamp` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        @Volatile
        private var INSTANCE: RoyaleDatabase? = null

        fun getInstance(context: Context): RoyaleDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    RoyaleDatabase::class.java,
                    "royale_rps.db"
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
