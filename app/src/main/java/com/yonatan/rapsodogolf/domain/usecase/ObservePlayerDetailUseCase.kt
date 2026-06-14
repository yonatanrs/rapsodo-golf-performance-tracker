package com.yonatan.rapsodogolf.domain.usecase

import com.yonatan.rapsodogolf.domain.model.PlayerDetail
import com.yonatan.rapsodogolf.domain.repository.GolfRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObservePlayerDetailUseCase @Inject constructor(
    private val repository: GolfRepository
) {
    operator fun invoke(playerId: String): Flow<PlayerDetail?> = repository.observePlayerDetail(playerId)
}
