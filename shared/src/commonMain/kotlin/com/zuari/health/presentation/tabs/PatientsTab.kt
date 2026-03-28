package com.zuari.health.presentation.tabs

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import cafe.adriel.voyager.navigator.Navigator
import cafe.adriel.voyager.navigator.tab.Tab
import cafe.adriel.voyager.navigator.tab.TabOptions
import cafe.adriel.voyager.transitions.SlideTransition
import com.zuari.health.presentation.patients.list.PatientListScreen

object PatientsTab : Tab {
    override val options: TabOptions
        @Composable
        get() = remember {
            TabOptions(
                index = 0u,
                title = "Patients"
            )
        }

    @Composable
    override fun Content() {
        Navigator(PatientListScreen()) { navigator ->
            SlideTransition(navigator)
        }
    }
}
