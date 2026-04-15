package com.vtp.todoo.presentation.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vtp.todoo.data.settings.SettingsRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

class SettingsViewModel(private val repository: SettingsRepository) : ViewModel() {

    val state: StateFlow<SettingsState> = combine(
        repository.themeMode,
        repository.defaultSort,
        repository.defaultPriority
    ) { theme, sort, priority ->
        SettingsState(themeMode = theme, defaultSort = sort, defaultPriority = priority)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = SettingsState(
            themeMode = repository.themeMode.value,
            defaultSort = repository.defaultSort.value,
            defaultPriority = repository.defaultPriority.value
        )
    )

    fun onAction(action: SettingsAction) {
        when (action) {
            is SettingsAction.ThemeModeChanged -> repository.setThemeMode(action.mode)
            is SettingsAction.DefaultSortChanged -> repository.setDefaultSort(action.sort)
            is SettingsAction.DefaultPriorityChanged -> repository.setDefaultPriority(action.priority)
        }
    }
}
