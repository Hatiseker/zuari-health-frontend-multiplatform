package com.zuari.health

import androidx.compose.ui.window.ComposeUIViewController
import com.zuari.health.presentation.App

/** Entry point called from Swift ContentView */
fun MainViewController() = ComposeUIViewController {
    App()
}
