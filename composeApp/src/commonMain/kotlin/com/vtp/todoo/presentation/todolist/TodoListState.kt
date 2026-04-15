package com.vtp.todoo.presentation.todolist

import com.vtp.todoo.domain.model.SortOption
import com.vtp.todoo.domain.model.Todo

data class TodoListState(
    val todos: List<Todo> = emptyList(),
    val searchQuery: String = "",
    val sortOption: SortOption = SortOption.CREATED_DATE,
    val isLoading: Boolean = true
)
