package com.zuari.health.presentation.doctors

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cafe.adriel.voyager.core.screen.Screen
import cafe.adriel.voyager.koin.koinScreenModel
import cafe.adriel.voyager.navigator.LocalNavigator
import cafe.adriel.voyager.navigator.currentOrThrow
import com.zuari.health.domain.model.DoctorSuggestion
import com.zuari.health.domain.model.MedicalSystem
import com.zuari.health.presentation.toColor
import com.zuari.health.presentation.toContainerColor
import com.zuari.health.presentation.ZuariColors
import com.zuari.health.presentation.ZuariShapes
import com.zuari.health.presentation.components.LoadingScreen
import com.zuari.health.presentation.mvi.MVICompose
import kotlinx.coroutines.launch
import org.koin.core.parameter.parametersOf

data class OrganDoctorsScreen(val organ: String) : Screen {
    @Composable
    override fun Content() {
        val navigator = LocalNavigator.currentOrThrow
        val screenModel = koinScreenModel<OrganDoctorsScreenModel> { parametersOf(organ) }
        val snackbarHostState = remember { SnackbarHostState() }
        val scope = rememberCoroutineScope()

        MVICompose(
            store = screenModel,
            onEffect = { effect ->
                when (effect) {
                    OrganDoctorsEffect.NavigateBack -> navigator.pop()
                    is OrganDoctorsEffect.ShowError ->
                        scope.launch { snackbarHostState.showSnackbar(effect.message) }
                }
            }
        ) { state ->
            OrganDoctorsContent(
                state = state,
                snackbarHostState = snackbarHostState,
                onIntent = screenModel::dispatch
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun OrganDoctorsContent(
    state: OrganDoctorsState,
    snackbarHostState: SnackbarHostState,
    onIntent: (OrganDoctorsIntent) -> Unit
) {
    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = ZuariColors.Primary,
        unfocusedBorderColor = ZuariColors.BorderGray,
        focusedLabelColor = ZuariColors.Primary,
        unfocusedLabelColor = ZuariColors.SecondaryText,
        cursorColor = ZuariColors.Primary
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Suggested Doctors — ${state.organ.replaceFirstChar { it.uppercase() }}",
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 18.sp,
                        color = ZuariColors.PrimaryDark
                    )
                },
                navigationIcon = {
                    TextButton(onClick = { onIntent(OrganDoctorsIntent.NavigateBack) }) {
                        Text("Back", color = ZuariColors.Primary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = ZuariColors.PrimaryContainer
                )
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = ZuariColors.Background
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Filter row
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                androidx.compose.foundation.lazy.LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    item {
                        FilterChip(
                            selected = state.systemFilter == null,
                            onClick = { onIntent(OrganDoctorsIntent.SystemFilterChanged(null)) },
                            label = { Text("All") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = ZuariColors.PrimaryContainer,
                                selectedLabelColor = ZuariColors.PrimaryDark
                            )
                        )
                    }
                    items(MedicalSystem.entries) { system ->
                        FilterChip(
                            selected = state.systemFilter == system,
                            onClick = { onIntent(OrganDoctorsIntent.SystemFilterChanged(system)) },
                            label = { Text(system.name) },
                            colors = FilterChipDefaults.filterChipColors(
                                // Use the light pastel as background so the dark label text
                                // (toColor) has sufficient contrast — was using toColor() as
                                // background which created dark-on-dark for several systems.
                                selectedContainerColor = system.toContainerColor(),
                                selectedLabelColor = system.toColor(),
                            )
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = state.locationQuery,
                    onValueChange = { onIntent(OrganDoctorsIntent.LocationQueryChanged(it)) },
                    label = { Text("Filter by location") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = ZuariShapes.inputShape,
                    colors = fieldColors
                )
            }

            when {
                state.isLoading -> LoadingScreen()
                state.error != null && state.allDoctors.isEmpty() -> Box(
                    Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(state.error, style = MaterialTheme.typography.bodyMedium, color = ZuariColors.SevereText)
                        Spacer(Modifier.height(12.dp))
                        Button(
                            onClick = { onIntent(OrganDoctorsIntent.Load) },
                            shape = ZuariShapes.buttonShape,
                            colors = ButtonDefaults.buttonColors(containerColor = ZuariColors.Primary, contentColor = Color.White)
                        ) { Text("Retry") }
                    }
                }
                state.filteredDoctors.isEmpty() -> Box(
                    Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No doctors found.", style = MaterialTheme.typography.bodyMedium, color = ZuariColors.SecondaryText)
                }
                else -> {
                    val grouped = state.filteredDoctors.groupBy { it.system }
                    LazyColumn(
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        grouped.forEach { (system, doctors) ->
                            item(key = "header_$system") {
                                Text(
                                    text = system.name,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = system.toColor(),
                                    modifier = Modifier.padding(vertical = 4.dp)
                                )
                            }
                            items(doctors, key = { "${system}_${it.name}" }) { doctor ->
                                DoctorCard(doctor)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DoctorCard(doctor: DoctorSuggestion) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = ZuariShapes.cardShape,
        colors = CardDefaults.cardColors(containerColor = ZuariColors.Surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = BorderStroke(1.dp, ZuariColors.BorderGray)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(doctor.name, style = MaterialTheme.typography.titleSmall, color = ZuariColors.PrimaryDark)
                    doctor.speciality?.let {
                        Text(it, style = MaterialTheme.typography.bodySmall, color = ZuariColors.SecondaryText)
                    }
                }
                doctor.experienceYears?.let {
                    Text(
                        text = "${it}y exp",
                        style = MaterialTheme.typography.labelSmall,
                        color = ZuariColors.SecondaryText
                    )
                }
            }

            val locationParts = listOfNotNull(doctor.city, doctor.state, doctor.country)
            if (locationParts.isNotEmpty()) {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = locationParts.joinToString(", "),
                    style = MaterialTheme.typography.bodySmall,
                    color = ZuariColors.SecondaryText
                )
            }

            doctor.hospitalOrClinic?.let {
                Text(it, style = MaterialTheme.typography.bodySmall, color = ZuariColors.SecondaryText)
            }

            val contactParts = listOfNotNull(
                doctor.email?.let { "Email: $it" },
                doctor.phoneNumber?.let { "Phone: $it" }
            )
            if (contactParts.isNotEmpty()) {
                Spacer(Modifier.height(4.dp))
                contactParts.forEach { contact ->
                    Text(contact, style = MaterialTheme.typography.bodySmall, color = ZuariColors.BodyText)
                }
            }

            doctor.ratingText?.let {
                Spacer(Modifier.height(4.dp))
                // NormalGreen (#22c55e) on white Surface is only 2.2:1 — fail.
                // NormalTestText (#166534, green-800) gives 6.7:1 — pass.
                Text(it, style = MaterialTheme.typography.bodySmall, color = ZuariColors.NormalTestText)
            }
        }
    }
}
