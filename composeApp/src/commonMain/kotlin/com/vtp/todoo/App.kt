package com.vtp.todoo

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.vtp.todoo.navigation.TodoDetail
import com.vtp.todoo.navigation.TodoList
import com.vtp.todoo.presentation.tododetail.TodoDetailScreen
import com.vtp.todoo.presentation.todolist.TodoListScreen
import com.vtp.todoo.ui.theme.TodooTheme

@Composable
fun App() {
    TodooTheme {
        val navController = rememberNavController()
        NavHost(
            navController = navController,
            startDestination = TodoList
        ) {
            composable<TodoList> {
                TodoListScreen(
                    onNavigateToDetail = { todoId ->
                        navController.navigate(TodoDetail(todoId))
                    }
                )
            }
            composable<TodoDetail> { backStackEntry ->
                val route = backStackEntry.toRoute<TodoDetail>()
                TodoDetailScreen(
                    todoId = route.todoId,
                    onNavigateBack = { navController.popBackStack() }
                )
            }
        }
    }
}
