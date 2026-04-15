package com.vtp.todoo.presentation.tododetail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vtp.todoo.data.repository.TodoRepository
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.take
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class TodoDetailViewModel(
    private val repository: TodoRepository,
    private val todoId: Long
) : ViewModel() {

    private val _state = MutableStateFlow(TodoDetailState())
    val state: StateFlow<TodoDetailState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            repository.getTodoById(todoId)
                .filterNotNull()
                .take(1)
                .collect { todo ->
                    _state.update {
                        it.copy(
                            id = todo.id,
                            title = todo.title,
                            description = todo.description,
                            isDone = todo.isDone,
                            priority = todo.priority,
                            dueDate = todo.dueDate,
                            isLoading = false
                        )
                    }
                }
        }
    }

    fun onAction(action: TodoDetailAction) {
        when (action) {
            is TodoDetailAction.TitleChanged ->
                _state.update { it.copy(title = action.title) }
            is TodoDetailAction.DescriptionChanged ->
                _state.update { it.copy(description = action.description) }
            is TodoDetailAction.PriorityChanged ->
                _state.update { it.copy(priority = action.priority) }
            is TodoDetailAction.DueDateChanged ->
                _state.update { it.copy(dueDate = action.dueDate) }
            is TodoDetailAction.Save -> {
                val s = _state.value
                if (!s.isLoading && s.id != -1L) {
                    viewModelScope.launch {
                        withContext(NonCancellable) {
                            repository.updateTodo(s.id, s.title, s.description, s.priority, s.dueDate)
                        }
                    }
                }
            }
        }
    }
}
