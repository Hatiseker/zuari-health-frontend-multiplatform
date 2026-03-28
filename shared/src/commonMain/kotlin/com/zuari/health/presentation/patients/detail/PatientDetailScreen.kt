package com.zuari.health.presentation.patients.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.OutlinedButton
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
import com.zuari.health.domain.model.Patient
import com.zuari.health.domain.model.PatientContact
import com.zuari.health.domain.model.VitalType
import com.zuari.health.domain.model.VitalsData
import com.zuari.health.presentation.ZuariColors
import com.zuari.health.presentation.ZuariShapes
import com.zuari.health.presentation.components.LoadingScreen
import com.zuari.health.presentation.components.SectionCard
import com.zuari.health.presentation.components.VitalBadge
import com.zuari.health.presentation.medicaltests.PatientMedicalTestsScreen
import com.zuari.health.presentation.healthstatus.PatientHealthStatusScreen
import com.zuari.health.presentation.aianalysis.PatientAiAnalysisScreen
import com.zuari.health.presentation.mvi.MVICompose
import kotlinx.coroutines.launch
import org.koin.core.parameter.parametersOf

data class PatientDetailScreen(val patientId: String) : Screen {
    @Composable
    override fun Content() {
        val navigator = LocalNavigator.currentOrThrow
        val screenModel = koinScreenModel<PatientDetailScreenModel> { parametersOf(patientId) }
        val snackbarHostState = remember { SnackbarHostState() }
        val scope = rememberCoroutineScope()

        MVICompose(
            store = screenModel,
            onEffect = { effect ->
                when (effect) {
                    PatientDetailEffect.NavigateBack -> navigator.pop()
                    is PatientDetailEffect.NavigateToMedicalTests ->
                        navigator.push(PatientMedicalTestsScreen(effect.patientId))
                    is PatientDetailEffect.NavigateToHealthStatus ->
                        navigator.push(PatientHealthStatusScreen(effect.patientId))
                    is PatientDetailEffect.NavigateToAiAnalysis ->
                        navigator.push(PatientAiAnalysisScreen(effect.patientId))
                    is PatientDetailEffect.ShowError ->
                        scope.launch { snackbarHostState.showSnackbar(effect.message) }
                    is PatientDetailEffect.ShowToast ->
                        scope.launch { snackbarHostState.showSnackbar(effect.message) }
                }
            }
        ) { state ->
            PatientDetailContent(
                state = state,
                snackbarHostState = snackbarHostState,
                onIntent = screenModel::dispatch
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PatientDetailContent(
    state: PatientDetailState,
    snackbarHostState: SnackbarHostState,
    onIntent: (PatientDetailIntent) -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        state.patient?.fullName ?: "Patient Detail",
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 18.sp,
                        color = ZuariColors.PrimaryDark
                    )
                },
                navigationIcon = {
                    TextButton(onClick = { onIntent(PatientDetailIntent.NavigateBack) }) {
                        Text("Back", color = ZuariColors.Primary)
                    }
                },
                actions = {
                    if (!state.isEditing) {
                        TextButton(onClick = { onIntent(PatientDetailIntent.StartEditing) }) {
                            Text("Edit", color = ZuariColors.Primary)
                        }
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
        when {
            state.isLoading -> LoadingScreen()
            state.error != null && state.patient == null -> Box(
                Modifier.fillMaxSize().padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(state.error, color = ZuariColors.SevereText, fontSize = 14.sp)
                    Spacer(Modifier.height(12.dp))
                    Button(
                        onClick = { onIntent(PatientDetailIntent.Load) },
                        shape = ZuariShapes.buttonShape,
                        colors = ButtonDefaults.buttonColors(containerColor = ZuariColors.Primary, contentColor = Color.White)
                    ) { Text("Retry") }
                }
            }
            state.isEditing -> EditView(
                state = state,
                modifier = Modifier.padding(padding),
                onIntent = onIntent
            )
            else -> DetailView(
                state = state,
                modifier = Modifier.padding(padding),
                onIntent = onIntent
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DetailView(
    state: PatientDetailState,
    modifier: Modifier = Modifier,
    onIntent: (PatientDetailIntent) -> Unit
) {
    val patient = state.patient ?: return

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Navigation action buttons row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = { onIntent(PatientDetailIntent.NavigateToMedicalTests) },
                modifier = Modifier.weight(1f),
                shape = ZuariShapes.buttonShape,
                colors = ButtonDefaults.buttonColors(containerColor = ZuariColors.Primary, contentColor = Color.White)
            ) { Text("Medical Tests", fontSize = 13.sp) }
            Button(
                onClick = { onIntent(PatientDetailIntent.NavigateToHealthStatus) },
                modifier = Modifier.weight(1f),
                shape = ZuariShapes.buttonShape,
                colors = ButtonDefaults.buttonColors(containerColor = ZuariColors.Primary, contentColor = Color.White)
            ) { Text("Health Status", fontSize = 13.sp) }
            Button(
                onClick = { onIntent(PatientDetailIntent.NavigateToAiAnalysis) },
                modifier = Modifier.weight(1f),
                shape = ZuariShapes.buttonShape,
                colors = ButtonDefaults.buttonColors(containerColor = ZuariColors.Primary, contentColor = Color.White)
            ) { Text("AI Analysis", fontSize = 13.sp) }
        }

        // Personal Information card
        SectionCard(title = "Personal Information") {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                InfoRow("Name", patient.fullName)
                patient.dateOfBirth?.let { InfoRow("Date of Birth", it.toString()) }
                patient.age?.let { InfoRow("Age", "$it years") }
                patient.gender?.let { InfoRow("Gender", it.replaceFirstChar { c -> c.uppercase() }) }
                patient.bloodGroup?.let { InfoRow("Blood Group", it) }
                patient.ethnicity?.let { InfoRow("Ethnicity", it) }
                patient.smokingStatus?.let { InfoRow("Smoking", it) }
                patient.alcoholUse?.let { InfoRow("Alcohol Use", it) }
            }
        }

        // Contact & Address card
        state.contact?.let { contact ->
            SectionCard(title = "Contact & Address") {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    contact.phone?.let { InfoRow("Phone", it) }
                    contact.email?.let { InfoRow("Email", it) }
                    val addressParts = listOfNotNull(
                        contact.address1, contact.address2,
                        contact.city, contact.state, contact.postalCode, contact.country
                    )
                    if (addressParts.isNotEmpty()) {
                        InfoRow("Address", addressParts.joinToString(", "))
                    }
                }
            }
        }

        // Baseline Vitals card — vitals shown as badge chips
        state.vitals?.let { vitals ->
            if (vitals.isNotEmpty()) {
                SectionCard(title = "Baseline Vitals") {
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(
                            VitalType.HEIGHT, VitalType.WEIGHT, VitalType.BMI,
                            VitalType.BP_SYSTOLIC, VitalType.BP_DIASTOLIC,
                            VitalType.PULSE, VitalType.TEMP, VitalType.SPO2,
                            VitalType.SUGAR_RANDOM, VitalType.SUGAR_FASTING,
                            VitalType.BLOOD_GROUP, VitalType.RESP_RATE,
                            VitalType.PAIN_SCORE, VitalType.CAP_REFILL, VitalType.OXYGEN_DEVICE
                        ).forEach { type ->
                            vitals[type]?.let { datum ->
                                VitalBadge(
                                    label = type.displayName.substringBefore(" (").substringBefore(":"),
                                    value = datum.displayValue
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun EditView(
    state: PatientDetailState,
    modifier: Modifier = Modifier,
    onIntent: (PatientDetailIntent) -> Unit
) {
    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = ZuariColors.Primary,
        unfocusedBorderColor = ZuariColors.BorderGray,
        focusedLabelColor = ZuariColors.Primary,
        unfocusedLabelColor = ZuariColors.SecondaryText,
        cursorColor = ZuariColors.Primary
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        SectionCard(title = "Edit Patient") {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = state.editFirstName,
                        onValueChange = { onIntent(PatientDetailIntent.EditFirstNameChanged(it)) },
                        label = { Text("First Name *") },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        shape = ZuariShapes.inputShape,
                        colors = fieldColors
                    )
                    OutlinedTextField(
                        value = state.editLastName,
                        onValueChange = { onIntent(PatientDetailIntent.EditLastNameChanged(it)) },
                        label = { Text("Last Name *") },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        shape = ZuariShapes.inputShape,
                        colors = fieldColors
                    )
                }
                OutlinedTextField(
                    value = state.editDateOfBirth,
                    onValueChange = { onIntent(PatientDetailIntent.EditDobChanged(it)) },
                    label = { Text("Date of Birth (YYYY-MM-DD)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = ZuariShapes.inputShape,
                    colors = fieldColors
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = state.editGender,
                        onValueChange = { onIntent(PatientDetailIntent.EditGenderChanged(it)) },
                        label = { Text("Gender") },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        shape = ZuariShapes.inputShape,
                        colors = fieldColors
                    )
                    OutlinedTextField(
                        value = state.editBloodGroup,
                        onValueChange = { onIntent(PatientDetailIntent.EditBloodGroupChanged(it)) },
                        label = { Text("Blood Group") },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        shape = ZuariShapes.inputShape,
                        colors = fieldColors
                    )
                }
            }
        }

        if (state.isSaving) {
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = ZuariColors.Primary)
            }
        } else {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(
                    onClick = { onIntent(PatientDetailIntent.CancelEditing) },
                    modifier = Modifier.weight(1f),
                    shape = ZuariShapes.buttonShape
                ) { Text("Cancel", color = ZuariColors.SecondaryText) }
                Button(
                    onClick = { onIntent(PatientDetailIntent.SaveChanges) },
                    modifier = Modifier.weight(1f),
                    shape = ZuariShapes.buttonShape,
                    colors = ButtonDefaults.buttonColors(containerColor = ZuariColors.Primary, contentColor = Color.White)
                ) { Text("Save") }
            }
        }

        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = label,
            fontSize = 13.sp,
            color = ZuariColors.SecondaryText,
            modifier = Modifier.weight(0.4f)
        )
        Text(
            text = value,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            color = ZuariColors.PrimaryDark,
            modifier = Modifier.weight(0.6f)
        )
    }
}
