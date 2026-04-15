package com.vtp.todoo

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.vtp.todoo.navigation.Settings
import com.vtp.todoo.navigation.TodoDetail
import com.vtp.todoo.navigation.TodoList
import com.vtp.todoo.presentation.settings.SettingsScreen
import com.vtp.todoo.presentation.settings.SettingsViewModel
import com.vtp.todoo.presentation.tododetail.TodoDetailScreen
import com.vtp.todoo.presentation.todolist.TodoListScreen
import com.vtp.todoo.ui.theme.TodooTheme
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun App() {
    // SettingsViewModel lives at the App level so theme changes propagate immediately
    val settingsViewModel: SettingsViewModel = koinViewModel()
    val settingsState by settingsViewModel.state.collectAsStateWithLifecycle()

    TodooTheme(themeMode = settingsState.themeMode) {
        val navController = rememberNavController()
        NavHost(
            navController = navController,
            startDestination = TodoList
        ) {
            composable<TodoList> {
                TodoListScreen(
                    onNavigateToDetail = { todoId ->
                        navController.navigate(TodoDetail(todoId))
                    },
                    onNavigateToSettings = {
                        navController.navigate(Settings)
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
            composable<Settings> {
                SettingsScreen(
                    onNavigateBack = { navController.popBackStack() }
                )
            }
        }
    }
}
