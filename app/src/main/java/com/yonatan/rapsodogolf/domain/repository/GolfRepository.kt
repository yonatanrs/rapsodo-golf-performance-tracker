package com.yonatan.rapsodogolf.domain.repository

import com.yonatan.rapsodogolf.core.SyncResult
import com.yonatan.rapsodogolf.domain.model.PlayerDetail
import com.yonatan.rapsodogolf.domain.model.PlayerSummary
import kotlinx.coroutines.flow.Flow

interface GolfRepository {
    fun observePlayers(query: String, club: String?): Flow<List<PlayerSummary>>
    fun observePlayerDetail(playerId: String): Flow<PlayerDetail?>
    fun observeClubFilters(): Flow<List<String>>
    suspend fun refresh(): SyncResult
}
