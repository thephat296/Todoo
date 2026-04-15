package com.vtp.todoo.presentation.settings

import com.vtp.todoo.domain.model.Priority
import com.vtp.todoo.domain.model.SortOption
import com.vtp.todoo.domain.model.ThemeMode

sealed interface SettingsAction {
    data class ThemeModeChanged(val mode: ThemeMode) : SettingsAction
    data class DefaultSortChanged(val sort: SortOption) : SettingsAction
    data class DefaultPriorityChanged(val priority: Priority) : SettingsAction
}
