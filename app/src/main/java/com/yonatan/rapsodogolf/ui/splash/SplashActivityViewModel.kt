package com.yonatan.rapsodogolf.ui.splash

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SplashActivityUiState(
    val isAnimationStarted: Boolean = false
)

class SplashActivityViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(SplashActivityUiState())
    val uiState: StateFlow<SplashActivityUiState> = _uiState.asStateFlow()

    private val _navigationEvent = MutableSharedFlow<Unit>(
        replay = 0,
        extraBufferCapacity = 1
    )
    val navigationEvent: SharedFlow<Unit> = _navigationEvent.asSharedFlow()

    init {
        startSplash()
    }

    private fun startSplash() {
        viewModelScope.launch {
            _uiState.update { currentState ->
                currentState.copy(isAnimationStarted = true)
            }

            delay(SPLASH_DURATION_MS)

            _navigationEvent.tryEmit(Unit)
        }
    }

    private companion object {
        const val SPLASH_DURATION_MS = 1_850L
    }
}
