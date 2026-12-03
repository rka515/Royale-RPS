package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "player_stats")
data class PlayerStatsEntity(
    @PrimaryKey val id: Int = 1,
    val totalMatches: Int = 0,
    val matchesWon: Int = 0,
    val totalRounds: Int = 0,
    val totalWins: Int = 0,
    val totalLosses: Int = 0,
    val totalDraws: Int = 0,
    val currentStreak: Int = 0,
    val bestStreak: Int = 0,
    val rockSelected: Int = 0,
    val paperSelected: Int = 0,
    val scissorsSelected: Int = 0,
    val rockWins: Int = 0,
    val paperWins: Int = 0,
    val scissorsWins: Int = 0,
    val comebackWins: Int = 0,
    val perfectWins: Int = 0,
    val tournamentsWon: Int = 0,
    val xpPoints: Int = 0
)

@Entity(tableName = "match_history")
data class MatchHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val mode: String,
    val playerScore: Int,
    val computerScore: Int,
    val draws: Int,
    val outcome: String,
    val timestamp: Long = System.currentTimeMillis(),
    val stageLabel: String? = null
)

@Entity(tableName = "friends_stats")
data class FriendsStatsEntity(
    @PrimaryKey val id: Int = 1,
    val totalMatches: Int = 0,
    val totalRounds: Int = 0,
    val player1Wins: Int = 0,
    val player2Wins: Int = 0,
    val totalDraws: Int = 0,
    val rockPlayed: Int = 0,
    val paperPlayed: Int = 0,
    val scissorsPlayed: Int = 0
)

@Entity(tableName = "friends_match_history")
data class FriendsMatchHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val player1Name: String,
    val player2Name: String,
    val player1Avatar: String,
    val player2Avatar: String,
    val formatLabel: String,
    val player1Score: Int,
    val player2Score: Int,
    val draws: Int,
    val winnerName: String,
    val timestamp: Long = System.currentTimeMillis()
)
