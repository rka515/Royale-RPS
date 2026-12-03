package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface GameStatsDao {
    @Query("SELECT * FROM player_stats WHERE id = 1")
    fun observeStats(): Flow<PlayerStatsEntity?>

    @Query("SELECT * FROM player_stats WHERE id = 1")
    suspend fun getStatsOnce(): PlayerStatsEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertStats(stats: PlayerStatsEntity)

    @Query("DELETE FROM player_stats")
    suspend fun clearStats()

    @Query("SELECT * FROM match_history ORDER BY timestamp DESC LIMIT 25")
    fun observeRecentMatches(): Flow<List<MatchHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMatch(match: MatchHistoryEntity)

    @Query("DELETE FROM match_history")
    suspend fun clearHistory()

    @Query("SELECT * FROM friends_stats WHERE id = 1")
    fun observeFriendsStats(): Flow<FriendsStatsEntity?>

    @Query("SELECT * FROM friends_stats WHERE id = 1")
    suspend fun getFriendsStatsOnce(): FriendsStatsEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertFriendsStats(stats: FriendsStatsEntity)

    @Query("DELETE FROM friends_stats")
    suspend fun clearFriendsStats()

    @Query("SELECT * FROM friends_match_history ORDER BY timestamp DESC LIMIT 25")
    fun observeFriendsMatches(): Flow<List<FriendsMatchHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFriendsMatch(match: FriendsMatchHistoryEntity)

    @Query("DELETE FROM friends_match_history")
    suspend fun clearFriendsHistory()
}
