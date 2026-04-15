package com.vtp.todoo.domain.model

data class Todo(
    val id: Long,
    val title: String,
    val description: String,
    val isDone: Boolean,
    val priority: Priority,
    val dueDate: Long? = null,
    val createdAt: Long
)
