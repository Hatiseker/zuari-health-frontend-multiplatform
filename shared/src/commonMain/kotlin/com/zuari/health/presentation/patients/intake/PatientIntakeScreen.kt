package com.zuari.health.presentation.patients.intake

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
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
import com.zuari.health.core.platform.FilePickerButton
import com.zuari.health.domain.model.VitalType
import com.zuari.health.presentation.ZuariColors
import com.zuari.health.presentation.ZuariShapes
import com.zuari.health.presentation.components.SectionCard
import com.zuari.health.presentation.mvi.MVICompose
import com.zuari.health.presentation.patients.detail.PatientDetailScreen
import kotlinx.coroutines.launch

class PatientIntakeScreen : Screen {
    @Composable
    override fun Content() {
        val navigator = LocalNavigator.currentOrThrow
        val screenModel = koinScreenModel<PatientIntakeScreenModel>()
        val snackbarHostState = remember { SnackbarHostState() }
        val scope = rememberCoroutineScope()

        MVICompose(
            store = screenModel,
            onEffect = { effect ->
                when (effect) {
                    is PatientIntakeEffect.NavigateBack -> navigator.pop()
                    is PatientIntakeEffect.NavigateToDetail -> {
                        navigator.pop()
                        navigator.push(PatientDetailScreen(effect.patientId))
                    }
                    is PatientIntakeEffect.ShowError ->
                        scope.launch { snackbarHostState.showSnackbar(effect.message) }
                }
            }
        ) { state ->
            PatientIntakeContent(
                state = state,
                snackbarHostState = snackbarHostState,
                onIntent = screenModel::dispatch
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PatientIntakeContent(
    state: PatientIntakeState,
    snackbarHostState: SnackbarHostState,
    onIntent: (PatientIntakeIntent) -> Unit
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
                        "New Patient",
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 18.sp,
                        color = ZuariColors.PrimaryDark
                    )
                },
                navigationIcon = {
                    TextButton(onClick = { onIntent(PatientIntakeIntent.NavigateBack) }) {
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
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            val isExpanded = maxWidth >= 840.dp
            if (isExpanded) {
                // Two-column layout
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Left column — demographics + history + address + contact + photo
                    Column(
                        modifier = Modifier
                            .weight(2f)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        PersonalInfoCard(state, onIntent, fieldColors)
                        MedicalHistoryCard(state, onIntent, fieldColors)
                        AddressCard(state, onIntent, fieldColors)
                        ContactCard(state, onIntent, fieldColors)
                        PhotoCard(state, onIntent)
                        Spacer(Modifier.height(80.dp))
                    }
                    // Right column — vitals
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        VitalsCard(state, onIntent, fieldColors)
                        Spacer(Modifier.height(80.dp))
                    }
                }
            } else {
                // Single-column layout
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    PersonalInfoCard(state, onIntent, fieldColors)
                    MedicalHistoryCard(state, onIntent, fieldColors)
                    AddressCard(state, onIntent, fieldColors)
                    ContactCard(state, onIntent, fieldColors)
                    PhotoCard(state, onIntent)
                    VitalsCard(state, onIntent, fieldColors)
                    Spacer(Modifier.height(80.dp))
                }
            }

            // Sticky bottom submit bar
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                if (state.isSubmitting) {
                    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = ZuariColors.Primary)
                    }
                } else {
                    Button(
                        onClick = { onIntent(PatientIntakeIntent.Submit) },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = state.isValid,
                        shape = ZuariShapes.buttonShape,
                        colors = ButtonDefaults.buttonColors(containerColor = ZuariColors.Primary, contentColor = Color.White)
                    ) {
                        Text("Submit & Register Patient", fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}

@Composable
private fun PersonalInfoCard(
    state: PatientIntakeState,
    onIntent: (PatientIntakeIntent) -> Unit,
    fieldColors: androidx.compose.material3.TextFieldColors
) {
    SectionCard(title = "Patient Details") {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = state.firstName,
                    onValueChange = { onIntent(PatientIntakeIntent.FirstNameChanged(it)) },
                    label = { Text("First Name *") },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    shape = ZuariShapes.inputShape,
                    colors = fieldColors
                )
                OutlinedTextField(
                    value = state.lastName,
                    onValueChange = { onIntent(PatientIntakeIntent.LastNameChanged(it)) },
                    label = { Text("Last Name *") },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    shape = ZuariShapes.inputShape,
                    colors = fieldColors
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = state.dateOfBirth,
                    onValueChange = { onIntent(PatientIntakeIntent.DateOfBirthChanged(it)) },
                    label = { Text("Date of Birth (YYYY-MM-DD)") },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    shape = ZuariShapes.inputShape,
                    colors = fieldColors
                )
                OutlinedTextField(
                    value = state.gender,
                    onValueChange = { onIntent(PatientIntakeIntent.GenderChanged(it)) },
                    label = { Text("Gender") },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    shape = ZuariShapes.inputShape,
                    colors = fieldColors
                )
            }
            OutlinedTextField(
                value = state.bloodGroup,
                onValueChange = { onIntent(PatientIntakeIntent.BloodGroupChanged(it)) },
                label = { Text("Blood Group") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = ZuariShapes.inputShape,
                colors = fieldColors
            )
        }
    }
}

@Composable
private fun MedicalHistoryCard(
    state: PatientIntakeState,
    onIntent: (PatientIntakeIntent) -> Unit,
    fieldColors: androidx.compose.material3.TextFieldColors
) {
    SectionCard(title = "Medical History") {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedTextField(
                value = state.ethnicity,
                onValueChange = { onIntent(PatientIntakeIntent.EthnicityChanged(it)) },
                label = { Text("Ethnicity") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = ZuariShapes.inputShape,
                colors = fieldColors
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = state.smokingStatus,
                    onValueChange = { onIntent(PatientIntakeIntent.SmokingStatusChanged(it)) },
                    label = { Text("Smoking") },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    shape = ZuariShapes.inputShape,
                    colors = fieldColors
                )
                OutlinedTextField(
                    value = state.alcoholUse,
                    onValueChange = { onIntent(PatientIntakeIntent.AlcoholUseChanged(it)) },
                    label = { Text("Alcohol Use") },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    shape = ZuariShapes.inputShape,
                    colors = fieldColors
                )
            }
            OutlinedTextField(
                value = state.lmpDate,
                onValueChange = { onIntent(PatientIntakeIntent.LmpDateChanged(it)) },
                label = { Text("LMP Date (YYYY-MM-DD)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = ZuariShapes.inputShape,
                colors = fieldColors
            )
            OutlinedTextField(
                value = state.otherHistoryNotes,
                onValueChange = { onIntent(PatientIntakeIntent.OtherHistoryChanged(it)) },
                label = { Text("Other History Notes") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 2,
                shape = ZuariShapes.inputShape,
                colors = fieldColors
            )
        }
    }
}

@Composable
private fun AddressCard(
    state: PatientIntakeState,
    onIntent: (PatientIntakeIntent) -> Unit,
    fieldColors: androidx.compose.material3.TextFieldColors
) {
    SectionCard(title = "Address") {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedTextField(
                value = state.address1,
                onValueChange = { onIntent(PatientIntakeIntent.Address1Changed(it)) },
                label = { Text("Address Line 1") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = ZuariShapes.inputShape,
                colors = fieldColors
            )
            OutlinedTextField(
                value = state.address2,
                onValueChange = { onIntent(PatientIntakeIntent.Address2Changed(it)) },
                label = { Text("Address Line 2") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = ZuariShapes.inputShape,
                colors = fieldColors
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = state.city,
                    onValueChange = { onIntent(PatientIntakeIntent.CityChanged(it)) },
                    label = { Text("City") },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    shape = ZuariShapes.inputShape,
                    colors = fieldColors
                )
                OutlinedTextField(
                    value = state.state,
                    onValueChange = { onIntent(PatientIntakeIntent.StateChanged(it)) },
                    label = { Text("State") },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    shape = ZuariShapes.inputShape,
                    colors = fieldColors
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = state.postalCode,
                    onValueChange = { onIntent(PatientIntakeIntent.PostalCodeChanged(it)) },
                    label = { Text("Postal Code") },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    shape = ZuariShapes.inputShape,
                    colors = fieldColors
                )
                OutlinedTextField(
                    value = state.country,
                    onValueChange = { onIntent(PatientIntakeIntent.CountryChanged(it)) },
                    label = { Text("Country") },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    shape = ZuariShapes.inputShape,
                    colors = fieldColors
                )
            }
        }
    }
}

@Composable
private fun ContactCard(
    state: PatientIntakeState,
    onIntent: (PatientIntakeIntent) -> Unit,
    fieldColors: androidx.compose.material3.TextFieldColors
) {
    SectionCard(title = "Contact") {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedTextField(
                value = state.phone,
                onValueChange = { onIntent(PatientIntakeIntent.PhoneChanged(it)) },
                label = { Text("Phone") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = ZuariShapes.inputShape,
                colors = fieldColors
            )
            OutlinedTextField(
                value = state.email,
                onValueChange = { onIntent(PatientIntakeIntent.EmailChanged(it)) },
                label = { Text("Email") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = ZuariShapes.inputShape,
                colors = fieldColors
            )
        }
    }
}

@Composable
private fun PhotoCard(
    state: PatientIntakeState,
    onIntent: (PatientIntakeIntent) -> Unit
) {
    SectionCard(title = "Photo") {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            if (state.photoFilename != null) {
                Text(
                    "Selected: ${state.photoFilename}",
                    fontSize = 13.sp,
                    color = ZuariColors.SecondaryText
                )
            }
            FilePickerButton(
                label = "Upload Photo",
                accept = "image/*",
                onResult = { bytes, filename ->
                    if (bytes != null && filename != null) {
                        onIntent(PatientIntakeIntent.PhotoSelected(bytes, filename))
                    }
                }
            )
        }
    }
}

@Composable
private fun VitalsCard(
    state: PatientIntakeState,
    onIntent: (PatientIntakeIntent) -> Unit,
    fieldColors: androidx.compose.material3.TextFieldColors
) {
    SectionCard(title = "Baseline Vitals") {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            val numericVitals = listOf(
                VitalType.HEIGHT, VitalType.WEIGHT,
                VitalType.BP_SYSTOLIC, VitalType.BP_DIASTOLIC,
                VitalType.PULSE, VitalType.TEMP, VitalType.SPO2,
                VitalType.SUGAR_RANDOM, VitalType.SUGAR_FASTING,
                VitalType.RESP_RATE, VitalType.PAIN_SCORE
            )
            numericVitals.chunked(2).forEach { pair ->
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    pair.forEach { type ->
                        OutlinedTextField(
                            value = state.vitals[type] ?: "",
                            onValueChange = { onIntent(PatientIntakeIntent.VitalChanged(type, it)) },
                            label = { Text(type.displayName, maxLines = 1) },
                            modifier = Modifier.weight(1f),
                            singleLine = true,
                            shape = ZuariShapes.inputShape,
                            colors = fieldColors
                        )
                    }
                    if (pair.size == 1) Spacer(Modifier.weight(1f))
                }
            }
            listOf(VitalType.BLOOD_GROUP, VitalType.CAP_REFILL, VitalType.OXYGEN_DEVICE).forEach { type ->
                OutlinedTextField(
                    value = state.vitals[type] ?: "",
                    onValueChange = { onIntent(PatientIntakeIntent.VitalChanged(type, it)) },
                    label = { Text(type.displayName) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = ZuariShapes.inputShape,
                    colors = fieldColors
                )
            }
        }
    }
}
