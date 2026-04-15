package com.vtp.todoo.presentation.todolist

import com.vtp.todoo.domain.model.SortOption
import com.vtp.todoo.domain.model.Todo

sealed interface TodoListAction {
    data object AddTodo : TodoListAction
    data class ToggleDone(val id: Long, val isDone: Boolean) : TodoListAction
    data class DeleteTodo(val todo: Todo) : TodoListAction
    data class UndoDelete(val todo: Todo) : TodoListAction
    data class SearchQueryChanged(val query: String) : TodoListAction
    data class SortChanged(val sortOption: SortOption) : TodoListAction
}
