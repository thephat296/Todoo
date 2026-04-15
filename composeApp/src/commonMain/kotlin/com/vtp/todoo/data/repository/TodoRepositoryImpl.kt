package com.vtp.todoo.data.repository

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import app.cash.sqldelight.coroutines.mapToOneOrNull
import com.vtp.todoo.data.mapper.toDomain
import com.vtp.todoo.db.TodoDatabase
import com.vtp.todoo.domain.model.Priority
import com.vtp.todoo.domain.model.Todo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import com.vtp.todoo.util.currentTimeMillis
import kotlinx.coroutines.withContext

class TodoRepositoryImpl(private val db: TodoDatabase) : TodoRepository {

    private val q = db.todoEntityQueries

    override fun getTodos(): Flow<List<Todo>> =
        q.selectAll()
            .asFlow()
            .mapToList(Dispatchers.Default)
            .map { list -> list.map { it.toDomain() } }

    override fun getTodoById(id: Long): Flow<Todo?> =
        q.selectById(id)
            .asFlow()
            .mapToOneOrNull(Dispatchers.Default)
            .map { it?.toDomain() }

    override suspend fun addTodo(title: String, description: String, priority: Priority, dueDate: Long?): Long =
        withContext(Dispatchers.Default) {
            db.transactionWithResult {
                q.insert(title, description, priority.value.toLong(), dueDate, currentTimeMillis())
                q.selectLastInserted().executeAsOne()
            }
        }

    override suspend fun toggleDone(id: Long, isDone: Boolean) =
        withContext(Dispatchers.Default) {
            q.updateDone(isDone = if (isDone) 1L else 0L, id = id)
        }

    override suspend fun updateTodo(id: Long, title: String, description: String, priority: Priority, dueDate: Long?) =
        withContext(Dispatchers.Default) {
            q.updateTodo(
                title = title,
                description = description,
                priority = priority.value.toLong(),
                dueDate = dueDate,
                id = id
            )
        }

    override suspend fun deleteTodo(id: Long) =
        withContext(Dispatchers.Default) {
            q.delete(id)
        }

    override suspend fun reinsertTodo(todo: Todo) =
        withContext(Dispatchers.Default) {
            q.reinsert(
                id = todo.id,
                title = todo.title,
                description = todo.description,
                isDone = if (todo.isDone) 1L else 0L,
                priority = todo.priority.value.toLong(),
                dueDate = todo.dueDate,
                createdAt = todo.createdAt
            )
        }
}
