package com.vtp.todoo.domain.model

enum class ThemeMode {
    SYSTEM, DARK, LIGHT;

    companion object {
        fun fromOrdinal(ordinal: Int): ThemeMode = entries.getOrElse(ordinal) { SYSTEM }
    }
}
