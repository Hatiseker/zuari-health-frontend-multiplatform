package com.zuari.health.desktop

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import com.zuari.health.core.di.initKoin
import com.zuari.health.presentation.App

fun main() {
    initKoin()

    application {
        Window(
            onCloseRequest = ::exitApplication,
            title = "Zuari Health"
        ) {
            App()
        }
    }
}
