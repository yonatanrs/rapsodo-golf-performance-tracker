package com.yonatan.rapsodogolf.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.yonatan.rapsodogolf.data.local.entity.PlayerEntity
import com.yonatan.rapsodogolf.data.local.entity.PlayerWithShotsEntity
import com.yonatan.rapsodogolf.data.local.entity.ShotEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface GolfDao {
    @Transaction
    @Query(
        """
        SELECT * FROM players
        WHERE (:query IS NULL OR :query = '' OR name LIKE '%' || :query || '%' OR club LIKE '%' || :query || '%' OR country LIKE '%' || :query || '%')
          AND (:club IS NULL OR :club = '' OR club = :club)
        ORDER BY name ASC
        """
    )
    fun observePlayers(query: String?, club: String?): Flow<List<PlayerWithShotsEntity>>

    @Transaction
    @Query("SELECT * FROM players WHERE id = :playerId LIMIT 1")
    fun observePlayer(playerId: String): Flow<PlayerWithShotsEntity?>

    @Query("SELECT DISTINCT club FROM players WHERE club != '' ORDER BY club ASC")
    fun observeClubs(): Flow<List<String>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPlayers(players: List<PlayerEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertShots(shots: List<ShotEntity>)

    @Query("DELETE FROM shots")
    suspend fun clearShots()

    @Query("DELETE FROM players")
    suspend fun clearPlayers()

    @Transaction
    suspend fun replaceAll(players: List<PlayerEntity>, shots: List<ShotEntity>) {
        clearShots()
        clearPlayers()
        upsertPlayers(players)
        upsertShots(shots)
    }
}
