package com.vtp.todoo.navigation

import kotlinx.serialization.Serializable

@Serializable
object TodoList

@Serializable
data class TodoDetail(val todoId: Long)

@Serializable
object Settings
