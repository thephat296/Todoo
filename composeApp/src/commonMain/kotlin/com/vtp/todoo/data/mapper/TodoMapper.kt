package com.vtp.todoo.data.mapper

import com.vtp.todoo.db.TodoEntity
import com.vtp.todoo.domain.model.Priority
import com.vtp.todoo.domain.model.Todo

fun TodoEntity.toDomain(): Todo = Todo(
    id = id,
    title = title,
    description = description,
    isDone = isDone != 0L,
    priority = Priority.fromValue(priority.toInt()),
    dueDate = dueDate,
    createdAt = createdAt
)
