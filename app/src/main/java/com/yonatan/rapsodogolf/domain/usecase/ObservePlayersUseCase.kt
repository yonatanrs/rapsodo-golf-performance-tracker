package com.yonatan.rapsodogolf.domain.usecase

import com.yonatan.rapsodogolf.domain.model.PlayerSummary
import com.yonatan.rapsodogolf.domain.repository.GolfRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObservePlayersUseCase @Inject constructor(
    private val repository: GolfRepository
) {
    operator fun invoke(query: String, club: String?): Flow<List<PlayerSummary>> =
        repository.observePlayers(query.trim(), club)
}
