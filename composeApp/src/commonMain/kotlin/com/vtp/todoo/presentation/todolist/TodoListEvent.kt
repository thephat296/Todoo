package com.vtp.todoo.presentation.todolist

import com.vtp.todoo.domain.model.Todo

sealed interface TodoListEvent {
    data class ShowUndoSnackbar(val todo: Todo) : TodoListEvent
}
