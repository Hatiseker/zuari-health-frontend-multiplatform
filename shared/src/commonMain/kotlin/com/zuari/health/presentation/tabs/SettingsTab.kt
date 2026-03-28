package com.zuari.health.presentation.tabs

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import cafe.adriel.voyager.navigator.tab.Tab
import cafe.adriel.voyager.navigator.tab.TabOptions
import com.zuari.health.presentation.settings.SettingsScreen

object SettingsTab : Tab {
    override val options: TabOptions
        @Composable
        get() = remember {
            TabOptions(
                index = 1u,
                title = "Settings"
            )
        }

    @Composable
    override fun Content() {
        SettingsScreen().Content()
    }
}
