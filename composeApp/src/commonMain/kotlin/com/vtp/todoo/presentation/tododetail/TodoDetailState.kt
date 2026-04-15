package com.vtp.todoo.presentation.tododetail

import com.vtp.todoo.domain.model.Priority

data class TodoDetailState(
    val id: Long = -1L,
    val title: String = "",
    val description: String = "",
    val isDone: Boolean = false,
    val priority: Priority = Priority.NONE,
    val dueDate: Long? = null,
    val isLoading: Boolean = true
)
