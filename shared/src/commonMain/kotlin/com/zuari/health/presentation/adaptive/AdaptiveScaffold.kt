package com.zuari.health.presentation.adaptive

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import cafe.adriel.voyager.navigator.tab.Tab
import cafe.adriel.voyager.navigator.tab.TabNavigator
import com.zuari.health.presentation.ZuariColors

enum class WindowWidthClass { Compact, Medium, Expanded }

@Composable
fun AdaptiveScaffold(
    tabs: List<Tab>,
    tabNavigator: TabNavigator,
    content: @Composable () -> Unit
) {
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val windowSize = when {
            maxWidth < 600.dp -> WindowWidthClass.Compact
            maxWidth < 840.dp -> WindowWidthClass.Medium
            else -> WindowWidthClass.Expanded
        }
        when (windowSize) {
            WindowWidthClass.Compact -> {
                Scaffold(
                    bottomBar = {
                        AppBottomNavigation(tabs = tabs, tabNavigator = tabNavigator)
                    }
                ) { padding ->
                    androidx.compose.foundation.layout.Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(padding)
                    ) {
                        content()
                    }
                }
            }
            WindowWidthClass.Medium, WindowWidthClass.Expanded -> {
                Row(modifier = Modifier.fillMaxSize()) {
                    AppNavigationRail(tabs = tabs, tabNavigator = tabNavigator)
                    androidx.compose.foundation.layout.Box(
                        modifier = Modifier.weight(1f).fillMaxSize()
                    ) {
                        content()
                    }
                }
            }
        }
    }
}

@Composable
private fun AppBottomNavigation(tabs: List<Tab>, tabNavigator: TabNavigator) {
    NavigationBar(
        containerColor = ZuariColors.Primary
    ) {
        tabs.forEach { tab ->
            val options = tab.options
            NavigationBarItem(
                selected = tabNavigator.current == tab,
                onClick = { tabNavigator.current = tab },
                icon = {
                    options.icon?.let {
                        androidx.compose.material3.Icon(it, contentDescription = options.title)
                    }
                },
                label = { Text(options.title) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = ZuariColors.Primary,
                    selectedTextColor = Color.White,
                    unselectedIconColor = Color.White.copy(alpha = 0.6f),
                    unselectedTextColor = Color.White.copy(alpha = 0.6f),
                    indicatorColor = Color.White
                )
            )
        }
    }
}

@Composable
private fun AppNavigationRail(tabs: List<Tab>, tabNavigator: TabNavigator) {
    NavigationRail(
        modifier = Modifier.padding(top = 8.dp),
        containerColor = ZuariColors.Primary
    ) {
        tabs.forEach { tab ->
            val options = tab.options
            NavigationRailItem(
                selected = tabNavigator.current == tab,
                onClick = { tabNavigator.current = tab },
                icon = {
                    options.icon?.let {
                        androidx.compose.material3.Icon(it, contentDescription = options.title)
                    }
                },
                label = { Text(options.title) },
                colors = NavigationRailItemDefaults.colors(
                    selectedIconColor = ZuariColors.Primary,
                    selectedTextColor = Color.White,
                    unselectedIconColor = Color.White.copy(alpha = 0.6f),
                    unselectedTextColor = Color.White.copy(alpha = 0.6f),
                    indicatorColor = Color.White
                )
            )
        }
    }
}
