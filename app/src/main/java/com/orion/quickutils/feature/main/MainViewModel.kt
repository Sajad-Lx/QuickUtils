package com.orion.quickutils.feature.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

class MainViewModel : ViewModel() {
    private val _fullScreen = MutableStateFlow(true)
    private val _standByClock = MutableStateFlow(false)
    private val _lockOnExit = MutableStateFlow(false)

    val uiState: StateFlow<MainScreenUiState> = combine(
        _fullScreen,
        _standByClock,
        _lockOnExit,
        MainScreenUiState::Success
    ).stateIn(
        scope = viewModelScope,
        initialValue = MainScreenUiState.Loading,
        started = SharingStarted.WhileSubscribed(5_000),
    )

    fun setFullScreen(enabled: Boolean) {
        _fullScreen.value = enabled
    }

    fun setStandByClock(enabled: Boolean) {
        _standByClock.value = enabled
    }

    fun setLockOnExit(enabled: Boolean) {
        _lockOnExit.value = enabled
    }
}

sealed interface MainScreenUiState {
    data object Loading : MainScreenUiState
    data class Success(
        val fullScreen: Boolean = false,
        val standByClock: Boolean = false,
        val lockOnExit: Boolean = false,
    ) : MainScreenUiState
}