package com.yonatan.rapsodogolf.domain.usecase

import com.yonatan.rapsodogolf.core.SyncResult
import com.yonatan.rapsodogolf.domain.repository.GolfRepository
import javax.inject.Inject

class RefreshGolfDataUseCase @Inject constructor(
    private val repository: GolfRepository
) {
    suspend operator fun invoke(): SyncResult = repository.refresh()
}
