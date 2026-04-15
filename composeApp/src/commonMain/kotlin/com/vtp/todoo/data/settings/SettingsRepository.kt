package com.vtp.todoo.data.settings

import com.vtp.todoo.domain.model.Priority
import com.vtp.todoo.domain.model.SortOption
import com.vtp.todoo.domain.model.ThemeMode
import kotlinx.coroutines.flow.StateFlow

interface SettingsRepository {
    val themeMode: StateFlow<ThemeMode>
    val defaultSort: StateFlow<SortOption>
    val defaultPriority: StateFlow<Priority>

    fun setThemeMode(mode: ThemeMode)
    fun setDefaultSort(sort: SortOption)
    fun setDefaultPriority(priority: Priority)
}
