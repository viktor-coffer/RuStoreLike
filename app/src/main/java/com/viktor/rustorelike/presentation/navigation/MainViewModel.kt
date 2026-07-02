package com.viktor.rustorelike.presentation.navigation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.viktor.rustorelike.data.prefs.PreferenceRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(
    private val preferenceRepository: PreferenceRepository,
) : ViewModel() {

    val isFirstLaunchFlow: StateFlow<Boolean?> =
        preferenceRepository.isFirstLaunchFlow.stateIn(
            viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            null,
        )

    fun setFirstLaunchDone() = viewModelScope.launch { preferenceRepository.setFirstLaunchDone() }
}