package com.vtp.todoo.data.repository

import com.vtp.todoo.domain.model.Priority
import com.vtp.todoo.domain.model.Todo
import kotlinx.coroutines.flow.Flow

interface TodoRepository {
    fun getTodos(): Flow<List<Todo>>
    fun getTodoById(id: Long): Flow<Todo?>
    suspend fun addTodo(title: String, description: String, priority: Priority = Priority.NONE, dueDate: Long? = null): Long
    suspend fun toggleDone(id: Long, isDone: Boolean)
    suspend fun updateTodo(id: Long, title: String, description: String, priority: Priority, dueDate: Long?)
    suspend fun deleteTodo(id: Long)
    suspend fun reinsertTodo(todo: Todo)
}
