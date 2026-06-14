package com.yonatan.rapsodogolf.data.repository

import com.yonatan.rapsodogolf.core.DispatcherProvider
import com.yonatan.rapsodogolf.core.SyncResult
import com.yonatan.rapsodogolf.core.toSyncErrorMessage
import com.yonatan.rapsodogolf.data.local.dao.GolfDao
import com.yonatan.rapsodogolf.data.mapper.toDetail
import com.yonatan.rapsodogolf.data.mapper.toEntity
import com.yonatan.rapsodogolf.data.mapper.toSummary
import com.yonatan.rapsodogolf.data.remote.GolfApiService
import com.yonatan.rapsodogolf.domain.model.PlayerDetail
import com.yonatan.rapsodogolf.domain.model.PlayerSummary
import com.yonatan.rapsodogolf.domain.repository.GolfRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import timber.log.Timber
import javax.inject.Inject

class GolfRepositoryImpl @Inject constructor(
    private val apiService: GolfApiService,
    private val golfDao: GolfDao,
    private val dispatcherProvider: DispatcherProvider
) : GolfRepository {

    override fun observePlayers(query: String, club: String?): Flow<List<PlayerSummary>> =
        golfDao.observePlayers(query.ifBlank { null }, club)
            .map { players -> players.map { it.toSummary() } }

    override fun observePlayerDetail(playerId: String): Flow<PlayerDetail?> =
        golfDao.observePlayer(playerId).map { it?.toDetail() }

    override fun observeClubFilters(): Flow<List<String>> = golfDao.observeClubs()

    override suspend fun refresh(): SyncResult = withContext(dispatcherProvider.io) {
        runCatching {
            val players = apiService.getPlayers().map { it.toEntity() }
            val shots = apiService.getShots()
                .filter { shot -> players.any { player -> player.id == shot.playerId } }
                .map { it.toEntity() }

            golfDao.replaceAll(players = players, shots = shots)
        }.fold(
            onSuccess = { SyncResult.Success },
            onFailure = { throwable ->
                Timber.w(throwable, "Golf data sync failed. Keeping last cached Room data.")
                SyncResult.Failure(
                    message = throwable.toSyncErrorMessage(),
                    cause = throwable
                )
            }
        )
    }
}
