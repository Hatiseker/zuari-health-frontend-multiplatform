package com.zuari.health.presentation.patients.list

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cafe.adriel.voyager.core.screen.Screen
import cafe.adriel.voyager.koin.koinScreenModel
import cafe.adriel.voyager.navigator.LocalNavigator
import cafe.adriel.voyager.navigator.currentOrThrow
import com.zuari.health.domain.model.Patient
import com.zuari.health.presentation.ZuariColors
import com.zuari.health.presentation.ZuariShapes
import com.zuari.health.presentation.components.LoadingScreen
import com.zuari.health.presentation.mvi.MVICompose
import com.zuari.health.presentation.patients.detail.PatientDetailScreen
import com.zuari.health.presentation.patients.intake.PatientIntakeScreen
import com.zuari.health.presentation.medicaltests.PatientMedicalTestsScreen
import com.zuari.health.presentation.importtests.ImportMedicalTestsScreen
import kotlinx.coroutines.launch

class PatientListScreen : Screen {
    @Composable
    override fun Content() {
        val navigator = LocalNavigator.currentOrThrow
        val screenModel = koinScreenModel<PatientListScreenModel>()
        val snackbarHostState = remember { SnackbarHostState() }
        val scope = rememberCoroutineScope()

        MVICompose(
            store = screenModel,
            onEffect = { effect ->
                when (effect) {
                    is PatientListEffect.NavigateToDetail ->
                        navigator.push(PatientDetailScreen(effect.patientId))
                    is PatientListEffect.NavigateToMedicalTests ->
                        navigator.push(PatientMedicalTestsScreen(effect.patientId))
                    is PatientListEffect.NavigateToImport ->
                        navigator.push(ImportMedicalTestsScreen(effect.patientId))
                    is PatientListEffect.NavigateToAddPatient ->
                        navigator.push(PatientIntakeScreen())
                    is PatientListEffect.ShowError ->
                        scope.launch { snackbarHostState.showSnackbar(effect.message) }
                    is PatientListEffect.ShowToast ->
                        scope.launch { snackbarHostState.showSnackbar(effect.message) }
                }
            }
        ) { state ->
            PatientListContent(
                state = state,
                snackbarHostState = snackbarHostState,
                onIntent = screenModel::dispatch
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PatientListContent(
    state: PatientListState,
    snackbarHostState: SnackbarHostState,
    onIntent: (PatientListIntent) -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Patients",
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 18.sp,
                        color = ZuariColors.PrimaryDark
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = ZuariColors.PrimaryContainer
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { onIntent(PatientListIntent.AddPatientClicked) },
                containerColor = ZuariColors.Primary,
                contentColor = Color.White,
                shape = ZuariShapes.buttonShape
            ) {
                Text("+", fontSize = 22.sp, fontWeight = FontWeight.Light)
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = ZuariColors.Background
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Search bar
            SearchInputRow(
                query = state.searchQuery,
                onQueryChange = { onIntent(PatientListIntent.SearchQueryChanged(it)) }
            )

            when {
                state.isLoading -> LoadingScreen()
                state.error != null && state.patients.isEmpty() -> Box(
                    Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(state.error, color = ZuariColors.SevereText, fontSize = 14.sp)
                        Spacer(Modifier.height(12.dp))
                        Button(
                            onClick = { onIntent(PatientListIntent.LoadPatients) },
                            shape = ZuariShapes.buttonShape,
                            colors = ButtonDefaults.buttonColors(containerColor = ZuariColors.Primary, contentColor = Color.White)
                        ) { Text("Retry") }
                    }
                }
                else -> PullToRefreshBox(
                    isRefreshing = state.isRefreshing,
                    onRefresh = { onIntent(PatientListIntent.RefreshPatients) },
                    modifier = Modifier.fillMaxSize()
                ) {
                    if (state.filteredPatients.isEmpty()) {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text(
                                if (state.searchQuery.isBlank()) "No patients yet. Tap + to add."
                                else "No patients found for \"${state.searchQuery}\"",
                                color = ZuariColors.SecondaryText,
                                fontSize = 14.sp
                            )
                        }
                    } else {
                        PatientTable(
                            patients = state.filteredPatients,
                            onOpen = { onIntent(PatientListIntent.PatientClicked(it)) },
                            onMedicalTests = { onIntent(PatientListIntent.OpenMedicalTestsClicked(it)) },
                            onImport = { onIntent(PatientListIntent.ImportClicked(it)) },
                            onDelete = { onIntent(PatientListIntent.DeletePatientClicked(it.id)) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchInputRow(query: String, onQueryChange: (String) -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(ZuariShapes.inputShape)
            .background(ZuariColors.Surface)
            .padding(horizontal = 14.dp, vertical = 10.dp)
    ) {
        if (query.isEmpty()) {
            Text(
                "Search patients…",
                color = ZuariColors.SecondaryText,
                fontSize = 14.sp
            )
        }
        BasicTextField(
            value = query,
            onValueChange = onQueryChange,
            textStyle = TextStyle(color = ZuariColors.PrimaryDark, fontSize = 14.sp),
            cursorBrush = SolidColor(ZuariColors.Primary),
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun PatientTable(
    patients: List<Patient>,
    onOpen: (Patient) -> Unit,
    onMedicalTests: (Patient) -> Unit,
    onImport: (Patient) -> Unit,
    onDelete: (Patient) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = ZuariShapes.cardShape,
        colors = CardDefaults.cardColors(containerColor = ZuariColors.Surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = BorderStroke(1.dp, ZuariColors.BorderGray)
    ) {
        Column {
            // Table header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFFf9fafb))
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Patient", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = ZuariColors.SecondaryText, modifier = Modifier.weight(2f))
                Text("DOB", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = ZuariColors.SecondaryText, modifier = Modifier.weight(1f))
                Text("Gender", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = ZuariColors.SecondaryText, modifier = Modifier.weight(1f))
                Text("Actions", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = ZuariColors.SecondaryText, modifier = Modifier.weight(2.5f))
            }

            // Divider
            Box(Modifier.fillMaxWidth().height(1.dp).background(ZuariColors.BorderGray))

            // Rows
            LazyColumn {
                items(patients, key = { it.id }) { patient ->
                    PatientRow(
                        patient = patient,
                        onClick = { onOpen(patient) },
                        onMedicalTests = { onMedicalTests(patient) },
                        onImport = { onImport(patient) },
                        onDelete = { onDelete(patient) }
                    )
                    Box(Modifier.fillMaxWidth().height(1.dp).background(ZuariColors.BorderGray))
                }
            }
        }
    }
}

@Composable
private fun PatientRow(
    patient: Patient,
    onClick: () -> Unit,
    onMedicalTests: () -> Unit,
    onImport: () -> Unit,
    onDelete: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Avatar + Name column
        Row(
            modifier = Modifier.weight(2f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            PatientAvatar(patient = patient)
            Column {
                Text(
                    text = patient.fullName,
                    fontWeight = FontWeight.Medium,
                    fontSize = 14.sp,
                    color = ZuariColors.PrimaryDark
                )
                patient.age?.let {
                    Text(
                        text = "$it yrs",
                        fontSize = 12.sp,
                        color = ZuariColors.SecondaryText
                    )
                }
            }
        }

        // DOB
        Text(
            text = patient.dateOfBirth?.toString() ?: "—",
            fontSize = 13.sp,
            color = ZuariColors.BodyText,
            modifier = Modifier.weight(1f)
        )

        // Gender
        Text(
            text = patient.gender?.replaceFirstChar { it.uppercase() } ?: "—",
            fontSize = 13.sp,
            color = ZuariColors.BodyText,
            modifier = Modifier.weight(1f)
        )

        // Actions
        Row(
            modifier = Modifier.weight(2.5f),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            SmallActionButton(label = "Open", onClick = onClick)
            SmallActionButton(label = "Tests", onClick = onMedicalTests)
            SmallActionButton(label = "Import", onClick = onImport)
            SmallActionButton(
                label = "Delete",
                onClick = onDelete,
                containerColor = Color(0xFFfee2e2),
                contentColor = ZuariColors.SevereText
            )
        }
    }
}

@Composable
private fun PatientAvatar(patient: Patient) {
    val initials = buildString {
        patient.firstName.firstOrNull()?.let { append(it.uppercaseChar()) }
        patient.lastName.firstOrNull()?.let { append(it.uppercaseChar()) }
        if (isEmpty()) append("?")
    }
    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(ZuariColors.PrimaryContainer),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = initials,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            color = ZuariColors.Primary
        )
    }
}

@Composable
private fun SmallActionButton(
    label: String,
    onClick: () -> Unit,
    containerColor: Color = ZuariColors.Surface,
    contentColor: Color = ZuariColors.Primary
) {
    OutlinedButton(
        onClick = onClick,
        shape = ZuariShapes.chipShape,
        border = BorderStroke(1.dp, ZuariColors.BorderGray),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = containerColor,
            contentColor = contentColor
        ),
        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
        modifier = Modifier.height(28.dp)
    ) {
        Text(label, fontSize = 11.sp, fontWeight = FontWeight.Medium)
    }
}
