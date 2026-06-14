package com.yonatan.rapsodogolf.domain.usecase

import com.yonatan.rapsodogolf.domain.repository.GolfRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveClubFiltersUseCase @Inject constructor(
    private val repository: GolfRepository
) {
    operator fun invoke(): Flow<List<String>> = repository.observeClubFilters()
}
