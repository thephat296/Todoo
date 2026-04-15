package com.vtp.todoo.data.settings

import com.russhwolf.settings.Settings
import com.vtp.todoo.domain.model.Priority
import com.vtp.todoo.domain.model.SortOption
import com.vtp.todoo.domain.model.ThemeMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

private const val KEY_THEME_MODE = "theme_mode"
private const val KEY_DEFAULT_SORT = "default_sort"
private const val KEY_DEFAULT_PRIORITY = "default_priority"

class SettingsRepositoryImpl : SettingsRepository {

    private val settings = Settings()

    private val _themeMode = MutableStateFlow(
        ThemeMode.fromOrdinal(settings.getInt(KEY_THEME_MODE, ThemeMode.SYSTEM.ordinal))
    )
    override val themeMode: StateFlow<ThemeMode> = _themeMode.asStateFlow()

    private val _defaultSort = MutableStateFlow(
        SortOption.entries.getOrElse(settings.getInt(KEY_DEFAULT_SORT, 0)) { SortOption.CREATED_DATE }
    )
    override val defaultSort: StateFlow<SortOption> = _defaultSort.asStateFlow()

    private val _defaultPriority = MutableStateFlow(
        Priority.fromValue(settings.getInt(KEY_DEFAULT_PRIORITY, Priority.NONE.value))
    )
    override val defaultPriority: StateFlow<Priority> = _defaultPriority.asStateFlow()

    override fun setThemeMode(mode: ThemeMode) {
        settings.putInt(KEY_THEME_MODE, mode.ordinal)
        _themeMode.value = mode
    }

    override fun setDefaultSort(sort: SortOption) {
        settings.putInt(KEY_DEFAULT_SORT, sort.ordinal)
        _defaultSort.value = sort
    }

    override fun setDefaultPriority(priority: Priority) {
        settings.putInt(KEY_DEFAULT_PRIORITY, priority.value)
        _defaultPriority.value = priority
    }
}
