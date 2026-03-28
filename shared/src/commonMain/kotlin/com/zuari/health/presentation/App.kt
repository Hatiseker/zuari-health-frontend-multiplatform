package com.zuari.health.presentation

import androidx.compose.runtime.Composable
import cafe.adriel.voyager.navigator.tab.TabNavigator
import com.zuari.health.presentation.adaptive.AdaptiveScaffold
import com.zuari.health.presentation.tabs.PatientsTab
import com.zuari.health.presentation.tabs.SettingsTab

@Composable
fun App() {
    AppTheme {
        TabNavigator(PatientsTab) { tabNavigator ->
            AdaptiveScaffold(
                tabs = listOf(PatientsTab, SettingsTab),
                tabNavigator = tabNavigator
            ) {
                tabNavigator.current.Content()
            }
        }
    }
}
