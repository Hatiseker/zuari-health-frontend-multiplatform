package com.zuari.health.presentation.medicaltests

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.foundation.BorderStroke
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.unit.dp
import cafe.adriel.voyager.core.screen.Screen
import cafe.adriel.voyager.koin.koinScreenModel
import cafe.adriel.voyager.navigator.LocalNavigator
import cafe.adriel.voyager.navigator.currentOrThrow
import com.zuari.health.domain.model.PatientMedicalTest
import com.zuari.health.presentation.ZuariColors
import com.zuari.health.presentation.ZuariShapes
import com.zuari.health.presentation.components.LoadingScreen
import com.zuari.health.presentation.importtests.ImportMedicalTestsScreen
import com.zuari.health.presentation.mvi.MVICompose
import kotlinx.coroutines.launch
import org.koin.core.parameter.parametersOf

data class PatientMedicalTestsScreen(val patientId: String) : Screen {
    @Composable
    override fun Content() {
        val navigator = LocalNavigator.currentOrThrow
        val screenModel = koinScreenModel<PatientMedicalTestsScreenModel> { parametersOf(patientId) }
        val snackbarHostState = remember { SnackbarHostState() }
        val scope = rememberCoroutineScope()

        MVICompose(
            store = screenModel,
            onEffect = { effect ->
                when (effect) {
                    PatientMedicalTestsEffect.NavigateBack -> navigator.pop()
                    is PatientMedicalTestsEffect.NavigateToImport ->
                        navigator.push(ImportMedicalTestsScreen(effect.patientId))
                    is PatientMedicalTestsEffect.ShowError ->
                        scope.launch { snackbarHostState.showSnackbar(effect.message) }
                    is PatientMedicalTestsEffect.ShowToast ->
                        scope.launch { snackbarHostState.showSnackbar(effect.message) }
                }
            }
        ) { state ->
            PatientMedicalTestsContent(
                state = state,
                snackbarHostState = snackbarHostState,
                onIntent = screenModel::dispatch
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PatientMedicalTestsContent(
    state: PatientMedicalTestsState,
    snackbarHostState: SnackbarHostState,
    onIntent: (PatientMedicalTestsIntent) -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Medical Tests",
                        color = ZuariColors.PrimaryDark
                    )
                },
                navigationIcon = {
                    TextButton(onClick = { onIntent(PatientMedicalTestsIntent.NavigateBack) }) {
                        Text("Back", color = ZuariColors.Primary)
                    }
                },
                actions = {
                    TextButton(onClick = { onIntent(PatientMedicalTestsIntent.NavigateToImport) }) {
                        Text("Import", color = ZuariColors.Primary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = ZuariColors.PrimaryContainer
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { onIntent(PatientMedicalTestsIntent.AddTestClicked) },
                containerColor = ZuariColors.Primary,
                contentColor = androidx.compose.ui.graphics.Color.White,
                shape = ZuariShapes.buttonShape
            ) {
                Text("+", style = MaterialTheme.typography.headlineSmall)
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = ZuariColors.Background
    ) { padding ->
        when {
            state.isLoading -> LoadingScreen()
            state.error != null && state.tests.isEmpty() -> Box(
                Modifier.fillMaxSize().padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(state.error, style = MaterialTheme.typography.bodyMedium)
                    Spacer(Modifier.height(12.dp))
                    Button(
                        onClick = { onIntent(PatientMedicalTestsIntent.Load) },
                        colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                            containerColor = ZuariColors.Primary, contentColor = Color.White
                        )
                    ) { Text("Retry") }
                }
            }
            state.tests.isEmpty() -> Box(
                Modifier.fillMaxSize().padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Text("No tests yet. Tap + to add.", style = MaterialTheme.typography.bodyMedium)
            }
            else -> LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(state.tests, key = { it.id }) { test ->
                    MedicalTestCard(
                        test = test,
                        onEdit = { onIntent(PatientMedicalTestsIntent.EditTestClicked(test)) },
                        onDelete = { onIntent(PatientMedicalTestsIntent.DeleteTestClicked(test.id)) }
                    )
                }
            }
        }
    }

    if (state.showDialog) {
        TestFormDialog(state = state, onIntent = onIntent)
    }
}

@Composable
private fun MedicalTestCard(
    test: PatientMedicalTest,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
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
                    Text(
                        text = test.testName,
                        style = MaterialTheme.typography.titleSmall,
                        color = ZuariColors.PrimaryDark
                    )
                    if (!test.organ.isNullOrBlank()) {
                        Text(
                            text = "${test.organ}${if (!test.category.isNullOrBlank()) " · ${test.category}" else ""}",
                            style = MaterialTheme.typography.bodySmall,
                            color = ZuariColors.SecondaryText
                        )
                    }
                }
                test.reportDate?.let {
                    Text(
                        text = it.toString(),
                        style = MaterialTheme.typography.bodySmall,
                        color = ZuariColors.SecondaryText
                    )
                }
            }
            if (!test.testResult.isNullOrBlank()) {
                Spacer(Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(text = test.testResult, style = MaterialTheme.typography.bodyMedium, color = ZuariColors.PrimaryDark)
                    if (!test.testUnit.isNullOrBlank()) {
                        Text(text = test.testUnit, style = MaterialTheme.typography.bodySmall, color = ZuariColors.SecondaryText)
                    }
                    if (!test.testReferenceRange.isNullOrBlank()) {
                        Text(text = "(Ref: ${test.testReferenceRange})", style = MaterialTheme.typography.bodySmall, color = ZuariColors.SecondaryText)
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = onEdit,
                    modifier = Modifier.weight(1f),
                    shape = ZuariShapes.chipShape,
                    border = BorderStroke(1.dp, ZuariColors.BorderGray),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                ) { Text("Edit", style = MaterialTheme.typography.labelSmall, color = ZuariColors.Primary) }
                OutlinedButton(
                    onClick = onDelete,
                    modifier = Modifier.weight(1f),
                    shape = ZuariShapes.chipShape,
                    border = BorderStroke(1.dp, ZuariColors.BorderGray),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                ) { Text("Delete", style = MaterialTheme.typography.labelSmall, color = ZuariColors.SevereText) }
            }
        }
    }
}

@Composable
private fun TestFormDialog(
    state: PatientMedicalTestsState,
    onIntent: (PatientMedicalTestsIntent) -> Unit
) {
    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = ZuariColors.Primary,
        unfocusedBorderColor = ZuariColors.BorderGray,
        focusedLabelColor = ZuariColors.Primary,
        unfocusedLabelColor = ZuariColors.SecondaryText,
        cursorColor = ZuariColors.Primary
    )
    AlertDialog(
        onDismissRequest = { onIntent(PatientMedicalTestsIntent.DismissDialog) },
        shape = ZuariShapes.cardShape,
        containerColor = ZuariColors.Surface,
        title = { Text(if (state.editingTestId != null) "Edit Test" else "Add Test", color = ZuariColors.PrimaryDark) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = state.formTestName,
                    onValueChange = { onIntent(PatientMedicalTestsIntent.FormTestNameChanged(it)) },
                    label = { Text("Test Name *") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = ZuariShapes.inputShape,
                    colors = fieldColors
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = state.formTestResult,
                        onValueChange = { onIntent(PatientMedicalTestsIntent.FormTestResultChanged(it)) },
                        label = { Text("Result") },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        shape = ZuariShapes.inputShape,
                        colors = fieldColors
                    )
                    OutlinedTextField(
                        value = state.formTestUnit,
                        onValueChange = { onIntent(PatientMedicalTestsIntent.FormTestUnitChanged(it)) },
                        label = { Text("Unit") },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        shape = ZuariShapes.inputShape,
                        colors = fieldColors
                    )
                }
                OutlinedTextField(
                    value = state.formTestReferenceRange,
                    onValueChange = { onIntent(PatientMedicalTestsIntent.FormTestReferenceRangeChanged(it)) },
                    label = { Text("Reference Range") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = ZuariShapes.inputShape,
                    colors = fieldColors
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = state.formOrgan,
                        onValueChange = { onIntent(PatientMedicalTestsIntent.FormOrganChanged(it)) },
                        label = { Text("Organ") },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        shape = ZuariShapes.inputShape,
                        colors = fieldColors
                    )
                    OutlinedTextField(
                        value = state.formCategory,
                        onValueChange = { onIntent(PatientMedicalTestsIntent.FormCategoryChanged(it)) },
                        label = { Text("Category") },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        shape = ZuariShapes.inputShape,
                        colors = fieldColors
                    )
                }
                OutlinedTextField(
                    value = state.formMedicalBranch,
                    onValueChange = { onIntent(PatientMedicalTestsIntent.FormMedicalBranchChanged(it)) },
                    label = { Text("Medical Branch") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = ZuariShapes.inputShape,
                    colors = fieldColors
                )
                OutlinedTextField(
                    value = state.formReportDate,
                    onValueChange = { onIntent(PatientMedicalTestsIntent.FormReportDateChanged(it)) },
                    label = { Text("Report Date (YYYY-MM-DD)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = ZuariShapes.inputShape,
                    colors = fieldColors
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = state.formTestingLab,
                        onValueChange = { onIntent(PatientMedicalTestsIntent.FormTestingLabChanged(it)) },
                        label = { Text("Testing Lab") },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        shape = ZuariShapes.inputShape,
                        colors = fieldColors
                    )
                    OutlinedTextField(
                        value = state.formReferringDr,
                        onValueChange = { onIntent(PatientMedicalTestsIntent.FormReferringDrChanged(it)) },
                        label = { Text("Referring Doctor") },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        shape = ZuariShapes.inputShape,
                        colors = fieldColors
                    )
                }
                OutlinedTextField(
                    value = state.formTestFinding,
                    onValueChange = { onIntent(PatientMedicalTestsIntent.FormTestFindingChanged(it)) },
                    label = { Text("Finding") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2,
                    shape = ZuariShapes.inputShape,
                    colors = fieldColors
                )
                OutlinedTextField(
                    value = state.formTestOpinion,
                    onValueChange = { onIntent(PatientMedicalTestsIntent.FormTestOpinionChanged(it)) },
                    label = { Text("Opinion") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2,
                    shape = ZuariShapes.inputShape,
                    colors = fieldColors
                )
            }
        },
        confirmButton = {
            if (state.isSaving) {
                CircularProgressIndicator()
            } else {
                Button(
                    onClick = { onIntent(PatientMedicalTestsIntent.SaveTest) },
                    shape = ZuariShapes.buttonShape,
                    colors = androidx.compose.material3.ButtonDefaults.buttonColors(containerColor = ZuariColors.Primary, contentColor = Color.White)
                ) {
                    Text("Save")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = { onIntent(PatientMedicalTestsIntent.DismissDialog) }) {
                Text("Cancel")
            }
        }
    )
}
