package com.vtp.todoo

import androidx.compose.ui.window.ComposeUIViewController
import com.vtp.todoo.di.commonModule
import com.vtp.todoo.di.iosModule
import org.koin.core.context.startKoin

fun MainViewController() = ComposeUIViewController { App() }

fun setupKoin() {
    startKoin {
        modules(iosModule, commonModule)
    }
}
