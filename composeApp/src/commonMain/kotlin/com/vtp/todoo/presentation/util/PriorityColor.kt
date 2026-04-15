package com.vtp.todoo.presentation.util

import androidx.compose.ui.graphics.Color
import com.vtp.todoo.domain.model.Priority

fun Priority.toColor(): Color = when (this) {
    Priority.NONE -> Color(0xFF6B6B9E)
    Priority.LOW -> Color(0xFF4DD68C)
    Priority.MEDIUM -> Color(0xFFFFB74D)
    Priority.HIGH -> Color(0xFFFF7597)
}

fun Priority.containerColor(): Color = when (this) {
    Priority.NONE -> Color(0x226B6B9E)
    Priority.LOW -> Color(0x224DD68C)
    Priority.MEDIUM -> Color(0x22FFB74D)
    Priority.HIGH -> Color(0x22FF7597)
}

fun Priority.label(): String = when (this) {
    Priority.NONE -> "None"
    Priority.LOW -> "Low"
    Priority.MEDIUM -> "Med"
    Priority.HIGH -> "High"
}
