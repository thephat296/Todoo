package com.vtp.todoo.presentation.settings

import com.vtp.todoo.domain.model.Priority
import com.vtp.todoo.domain.model.SortOption
import com.vtp.todoo.domain.model.ThemeMode

data class SettingsState(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val defaultSort: SortOption = SortOption.CREATED_DATE,
    val defaultPriority: Priority = Priority.NONE
)
