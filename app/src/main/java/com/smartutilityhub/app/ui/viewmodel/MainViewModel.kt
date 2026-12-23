package com.smartutilityhub.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.smartutilityhub.app.data.preferences.ThemeMode
import com.smartutilityhub.app.data.preferences.UserPreferences
import com.smartutilityhub.app.data.repository.HubRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MainViewModel(private val repository: HubRepository) : ViewModel() {

    val preferences: StateFlow<UserPreferences> =
        repository.preferencesRepository.preferencesFlow.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = UserPreferences()
        )

    fun setThemeMode(mode: ThemeMode) = viewModelScope.launch {
        repository.preferencesRepository.setThemeMode(mode)
    }

    fun setDynamicColor(enabled: Boolean) = viewModelScope.launch {
        repository.preferencesRepository.setDynamicColor(enabled)
    }

    fun set24HourFormat(enabled: Boolean) = viewModelScope.launch {
        repository.preferencesRepository.set24HourFormat(enabled)
    }

    fun setShowSeconds(enabled: Boolean) = viewModelScope.launch {
        repository.preferencesRepository.setShowSeconds(enabled)
    }

    fun setHapticFeedback(enabled: Boolean) = viewModelScope.launch {
        repository.preferencesRepository.setHapticFeedback(enabled)
    }

    fun setUserName(name: String) = viewModelScope.launch {
        repository.preferencesRepository.setUserName(name)
    }

    fun clearAllNotes() = viewModelScope.launch {
        repository.clearAllNotes()
    }

    fun clearAllTodos() = viewModelScope.launch {
        repository.clearAllTodos()
    }

    fun clearCalcHistory() = viewModelScope.launch {
        repository.preferencesRepository.clearCalcHistory()
    }

    class Factory(private val repository: HubRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return MainViewModel(repository) as T
        }
    }
}
