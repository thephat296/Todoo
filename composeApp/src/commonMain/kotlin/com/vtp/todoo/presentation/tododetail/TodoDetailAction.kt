package com.vtp.todoo.presentation.tododetail

import com.vtp.todoo.domain.model.Priority

sealed interface TodoDetailAction {
    data class TitleChanged(val title: String) : TodoDetailAction
    data class DescriptionChanged(val description: String) : TodoDetailAction
    data class PriorityChanged(val priority: Priority) : TodoDetailAction
    data class DueDateChanged(val dueDate: Long?) : TodoDetailAction
    data object Save : TodoDetailAction
}
