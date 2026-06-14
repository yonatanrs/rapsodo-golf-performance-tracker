package com.yonatan.rapsodogolf.ui.playerlist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yonatan.rapsodogolf.core.SyncResult
import com.yonatan.rapsodogolf.core.network.NetworkMonitor
import com.yonatan.rapsodogolf.domain.usecase.ObserveClubFiltersUseCase
import com.yonatan.rapsodogolf.domain.usecase.ObservePlayersUseCase
import com.yonatan.rapsodogolf.domain.usecase.RefreshGolfDataUseCase
import com.yonatan.rapsodogolf.ui.model.PlayerSummaryUi
import com.yonatan.rapsodogolf.ui.model.toUi
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class PlayerListUiState(
    val players: List<PlayerSummaryUi> = emptyList(),
    val clubs: List<String> = emptyList(),
    val query: String = "",
    val selectedClub: String? = null,
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val isOffline: Boolean = false,
    val errorMessage: String? = null
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class PlayerListViewModel @Inject constructor(
    private val observePlayersUseCase: ObservePlayersUseCase,
    observeClubFiltersUseCase: ObserveClubFiltersUseCase,
    private val refreshGolfDataUseCase: RefreshGolfDataUseCase,
    networkMonitor: NetworkMonitor
) : ViewModel() {

    private val query = MutableStateFlow("")
    private val selectedClub = MutableStateFlow<String?>(null)
    private var refreshJob: Job? = null

    private val _uiState = MutableStateFlow(PlayerListUiState())
    val uiState: StateFlow<PlayerListUiState> = _uiState.asStateFlow()

    init {
        observePlayerList()
        observeClubFilters(observeClubFiltersUseCase)
        observeNetwork(networkMonitor)
        refresh()
    }

    private fun observePlayerList() {
        combine(query, selectedClub) { currentQuery, currentClub ->
            currentQuery to currentClub
        }
            .distinctUntilChanged()
            .flatMapLatest { (currentQuery, currentClub) ->
                observePlayersUseCase(currentQuery, currentClub)
            }
            .onEach { players ->
                _uiState.update { currentState ->
                    currentState.copy(
                        players = players.map { player -> player.toUi() },
                        query = query.value,
                        selectedClub = selectedClub.value,
                        isLoading = false
                    )
                }
            }
            .launchIn(viewModelScope)
    }

    private fun observeClubFilters(
        observeClubFiltersUseCase: ObserveClubFiltersUseCase
    ) {
        observeClubFiltersUseCase()
            .onEach { clubs ->
                _uiState.update { currentState ->
                    currentState.copy(clubs = clubs)
                }
            }
            .launchIn(viewModelScope)
    }

    private fun observeNetwork(
        networkMonitor: NetworkMonitor
    ) {
        networkMonitor.isOnline
            .distinctUntilChanged()
            .onEach { online ->
                _uiState.update { currentState ->
                    currentState.copy(isOffline = !online)
                }

                if (online) {
                    refresh(silent = true)
                }
            }
            .launchIn(viewModelScope)
    }

    fun onQueryChange(value: String) {
        query.value = value
        _uiState.update { currentState ->
            currentState.copy(query = value)
        }
    }

    fun onClubSelected(value: String?) {
        selectedClub.value = value
        _uiState.update { currentState ->
            currentState.copy(selectedClub = value)
        }
    }

    fun refresh(silent: Boolean = false) {
        if (refreshJob?.isActive == true) return

        refreshJob = viewModelScope.launch {
            _uiState.update { currentState ->
                currentState.copy(
                    isRefreshing = !silent,
                    errorMessage = null
                )
            }

            when (val result = refreshGolfDataUseCase()) {
                SyncResult.Success -> Unit
                is SyncResult.Failure -> {
                    _uiState.update { currentState ->
                        if (currentState.players.isEmpty()) {
                            currentState.copy(errorMessage = result.message)
                        } else {
                            currentState
                        }
                    }
                }
            }

            _uiState.update { currentState ->
                currentState.copy(
                    isRefreshing = false,
                    isLoading = false
                )
            }
        }
    }

    fun clearError() {
        _uiState.update { currentState ->
            currentState.copy(errorMessage = null)
        }
    }
}