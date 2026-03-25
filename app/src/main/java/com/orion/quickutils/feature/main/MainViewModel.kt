package com.orion.quickutils.feature.main

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class MainViewModel : ViewModel() {
    private val _isFullScreen = MutableStateFlow(true)
    val isFullScreen: StateFlow<Boolean> = _isFullScreen.asStateFlow()

    fun setFullScreen(enabled: Boolean) {
        _isFullScreen.value = enabled
    }
}