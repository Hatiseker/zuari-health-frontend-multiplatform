package com.zuari.health.web

import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.window.ComposeViewport
import com.zuari.health.core.di.initKoin
import com.zuari.health.presentation.App
import kotlinx.browser.document

@OptIn(ExperimentalComposeUiApi::class)
fun main() {
    initKoin()

    val body = document.body ?: return
    ComposeViewport(body) {
        App()
    }
}
