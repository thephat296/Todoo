package com.vtp.todoo.di

import com.vtp.todoo.data.repository.TodoRepository
import com.vtp.todoo.data.repository.TodoRepositoryImpl
import com.vtp.todoo.db.DatabaseDriverFactory
import com.vtp.todoo.db.TodoDatabase
import com.vtp.todoo.presentation.tododetail.TodoDetailViewModel
import com.vtp.todoo.presentation.todolist.TodoListViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val commonModule = module {
    single<TodoDatabase> {
        TodoDatabase(get<DatabaseDriverFactory>().createDriver())
    }
    single<TodoRepository> {
        TodoRepositoryImpl(get())
    }
    viewModel {
        TodoListViewModel(get())
    }
    viewModel { params ->
        TodoDetailViewModel(get(), params.get<Long>())
    }
}
