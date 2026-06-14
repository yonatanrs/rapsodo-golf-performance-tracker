package com.yonatan.rapsodogolf.ui.playerdetail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yonatan.rapsodogolf.core.SyncResult
import com.yonatan.rapsodogolf.domain.usecase.ObservePlayerDetailUseCase
import com.yonatan.rapsodogolf.domain.usecase.RefreshGolfDataUseCase
import com.yonatan.rapsodogolf.ui.model.PlayerDetailUi
import com.yonatan.rapsodogolf.ui.model.toUi
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class PlayerDetailUiState(
    val detail: PlayerDetailUi? = null,
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val errorMessage: String? = null
)

@HiltViewModel
class PlayerDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    observePlayerDetailUseCase: ObservePlayerDetailUseCase,
    private val refreshGolfDataUseCase: RefreshGolfDataUseCase
) : ViewModel() {

    private val playerId: String = checkNotNull(savedStateHandle["playerId"])
    private val _uiState = MutableStateFlow(PlayerDetailUiState())
    val uiState: StateFlow<PlayerDetailUiState> = _uiState.asStateFlow()

    private var refreshJob: Job? = null

    init {
        observePlayerDetailUseCase(playerId)
            .onEach { detail ->
                _uiState.update { currentState ->
                    currentState.copy(
                        detail = detail?.toUi(),
                        isLoading = false
                    )
                }
            }
            .launchIn(viewModelScope)
    }

    fun refresh() {
        if (refreshJob?.isActive == true) return

        refreshJob = viewModelScope.launch {
            _uiState.update { currentState ->
                currentState.copy(
                    isRefreshing = true,
                    errorMessage = null
                )
            }

            when (val result = refreshGolfDataUseCase()) {
                SyncResult.Success -> Unit
                is SyncResult.Failure -> {
                    _uiState.update { currentState ->
                        if (currentState.detail == null) {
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