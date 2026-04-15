package com.vtp.todoo.presentation.todolist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vtp.todoo.data.repository.TodoRepository
import com.vtp.todoo.data.settings.SettingsRepository
import com.vtp.todoo.domain.model.SortOption
import com.vtp.todoo.domain.model.Todo
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.transformLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class TodoListViewModel(
    private val repository: TodoRepository,
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    private val _allTodos = MutableStateFlow<List<Todo>>(emptyList())
    private val _searchQuery = MutableStateFlow("")
    // Initialise sort from the persisted setting so the list opens with the user's preference
    private val _sortOption = MutableStateFlow(settingsRepository.defaultSort.value)

    private val _state = MutableStateFlow(
        TodoListState(sortOption = settingsRepository.defaultSort.value)
    )
    val state: StateFlow<TodoListState> = _state.asStateFlow()

    private val _navigationEvent = Channel<Long>(Channel.BUFFERED)
    val navigationEvent = _navigationEvent.receiveAsFlow()

    private val _events = Channel<TodoListEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    init {
        viewModelScope.launch {
            repository.getTodos()
                .catch { _state.update { it.copy(isLoading = false) } }
                .collect { todos ->
                    _allTodos.value = todos
                }
        }

        viewModelScope.launch {
            combine(
                _allTodos,
                // Emit blank queries immediately (initial load + clear), debounce only typed text.
                _searchQuery.transformLatest { query ->
                    if (query.isBlank()) emit(query) else {
                        kotlinx.coroutines.delay(300)
                        emit(query)
                    }
                },
                _sortOption
            ) { todos, query, sort ->
                val filtered = if (query.isBlank()) todos
                else todos.filter { todo ->
                    todo.title.contains(query, ignoreCase = true) ||
                        todo.description.contains(query, ignoreCase = true)
                }
                val sorted = when (sort) {
                    SortOption.CREATED_DATE -> filtered.sortedByDescending { it.createdAt }
                    SortOption.PRIORITY -> filtered.sortedByDescending { it.priority.value }
                    SortOption.DUE_DATE -> filtered.sortedWith(
                        compareBy<Todo> { it.dueDate == null }
                            .thenBy { it.dueDate }
                    )
                    SortOption.ALPHABETICAL -> filtered.sortedBy {
                        it.title.lowercase().ifBlank { "\uFFFF" }
                    }
                }
                sorted
            }.collect { sortedTodos ->
                _state.update {
                    it.copy(
                        todos = sortedTodos,
                        isLoading = false
                    )
                }
            }
        }
    }

    fun onAction(action: TodoListAction) {
        when (action) {
            is TodoListAction.AddTodo -> viewModelScope.launch {
                val newId = repository.addTodo("", "")
                _navigationEvent.send(newId)
            }
            is TodoListAction.ToggleDone -> viewModelScope.launch {
                repository.toggleDone(action.id, action.isDone)
            }
            is TodoListAction.DeleteTodo -> viewModelScope.launch {
                repository.deleteTodo(action.todo.id)
                _events.send(TodoListEvent.ShowUndoSnackbar(action.todo))
            }
            is TodoListAction.UndoDelete -> viewModelScope.launch {
                repository.reinsertTodo(action.todo)
            }
            is TodoListAction.SearchQueryChanged -> {
                _searchQuery.value = action.query
                _state.update { it.copy(searchQuery = action.query) }
            }
            is TodoListAction.SortChanged -> {
                _sortOption.value = action.sortOption
                _state.update { it.copy(sortOption = action.sortOption) }
            }
        }
    }
}
