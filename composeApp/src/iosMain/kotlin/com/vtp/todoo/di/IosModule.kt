package com.vtp.todoo.di

import com.vtp.todoo.db.DatabaseDriverFactory
import org.koin.dsl.module

val iosModule = module {
    single { DatabaseDriverFactory() }
}
