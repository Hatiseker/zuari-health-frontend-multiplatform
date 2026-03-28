package com.zuari.health.presentation.importtests

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.unit.dp
import cafe.adriel.voyager.core.screen.Screen
import cafe.adriel.voyager.koin.koinScreenModel
import cafe.adriel.voyager.navigator.LocalNavigator
import cafe.adriel.voyager.navigator.currentOrThrow
import com.zuari.health.core.platform.FilePickerButton
import com.zuari.health.domain.model.PatientMedicalTest
import com.zuari.health.presentation.ZuariColors
import com.zuari.health.presentation.ZuariShapes
import com.zuari.health.presentation.components.SectionCard
import com.zuari.health.presentation.mvi.MVICompose
import kotlinx.coroutines.launch
import org.koin.core.parameter.parametersOf

data class ImportMedicalTestsScreen(val patientId: String) : Screen {
    @Composable
    override fun Content() {
        val navigator = LocalNavigator.currentOrThrow
        val screenModel = koinScreenModel<ImportMedicalTestsScreenModel> { parametersOf(patientId) }
        val snackbarHostState = remember { SnackbarHostState() }
        val scope = rememberCoroutineScope()

        MVICompose(
            store = screenModel,
            onEffect = { effect ->
                when (effect) {
                    ImportMedicalTestsEffect.NavigateBack -> navigator.pop()
                    is ImportMedicalTestsEffect.ShowError ->
                        scope.launch { snackbarHostState.showSnackbar(effect.message) }
                }
            }
        ) { state ->
            ImportMedicalTestsContent(
                state = state,
                snackbarHostState = snackbarHostState,
                onIntent = screenModel::dispatch
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ImportMedicalTestsContent(
    state: ImportMedicalTestsState,
    snackbarHostState: SnackbarHostState,
    onIntent: (ImportMedicalTestsIntent) -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Import Medical Tests") },
                navigationIcon = {
                    TextButton(onClick = { onIntent(ImportMedicalTestsIntent.NavigateBack) }) {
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
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            when (state.step) {
                ImportStep.SELECT_FILE -> SelectFileStep(state = state, onIntent = onIntent)
                ImportStep.PREVIEW -> PreviewStep(state = state, onIntent = onIntent)
                ImportStep.CONFIRMED -> ConfirmedStep(onIntent = onIntent)
            }
        }
    }
}

@Composable
private fun SelectFileStep(
    state: ImportMedicalTestsState,
    onIntent: (ImportMedicalTestsIntent) -> Unit
) {
    SectionCard(title = "Step 1: Select File") {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                "Upload a PDF or Excel file containing medical test results.",
                style = MaterialTheme.typography.bodyMedium,
                color = ZuariColors.BodyText
            )
            state.selectedFilename?.let {
                Text("Selected: $it", style = MaterialTheme.typography.bodySmall, color = ZuariColors.SecondaryText)
            }
            state.error?.let {
                Text(it, style = MaterialTheme.typography.bodySmall, color = ZuariColors.SevereText)
            }
            if (state.isLoading) {
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = ZuariColors.Primary)
                }
            } else {
                FilePickerButton(
                    label = "Select File (PDF/Excel)",
                    accept = ".pdf,.xlsx,.xls,.csv",
                    onResult = { bytes, filename ->
                        if (bytes != null && filename != null) {
                            onIntent(ImportMedicalTestsIntent.FileSelected(bytes, filename))
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun PreviewStep(
    state: ImportMedicalTestsState,
    onIntent: (ImportMedicalTestsIntent) -> Unit
) {
    val preview = state.preview ?: return
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        SectionCard(title = "Step 2: Preview (${preview.rows.size} rows)") {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                preview.rows.take(10).forEach { row ->
                    PreviewRow(row)
                }
                if (preview.rows.size > 10) {
                    Text(
                        "…and ${preview.rows.size - 10} more rows",
                        style = MaterialTheme.typography.bodySmall,
                        color = ZuariColors.SecondaryText
                    )
                }
            }
        }

        if (state.isLoading) {
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = ZuariColors.Primary)
            }
        } else {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = { onIntent(ImportMedicalTestsIntent.Reset) },
                    modifier = Modifier.weight(1f),
                    shape = ZuariShapes.buttonShape,
                    border = BorderStroke(1.dp, ZuariColors.BorderGray)
                ) { Text("Start Over", color = ZuariColors.SecondaryText) }
                Button(
                    onClick = { onIntent(ImportMedicalTestsIntent.ConfirmImport) },
                    modifier = Modifier.weight(1f),
                    enabled = preview.rows.isNotEmpty(),
                    shape = ZuariShapes.buttonShape,
                    colors = ButtonDefaults.buttonColors(containerColor = ZuariColors.Primary, contentColor = androidx.compose.ui.graphics.Color.White)
                ) { Text("Import ${preview.rows.size} Tests") }
            }
        }
    }
}

@Composable
private fun PreviewRow(test: PatientMedicalTest) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = ZuariShapes.smallCardShape,
        colors = CardDefaults.cardColors(containerColor = ZuariColors.Surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = BorderStroke(1.dp, ZuariColors.BorderGray)
    ) {
        Row(
            modifier = Modifier.padding(8.dp).fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(test.testName, style = MaterialTheme.typography.bodySmall, color = ZuariColors.PrimaryDark)
                if (!test.organ.isNullOrBlank()) {
                    Text(test.organ, style = MaterialTheme.typography.labelSmall, color = ZuariColors.SecondaryText)
                }
            }
            Column(horizontalAlignment = Alignment.End) {
                if (!test.testResult.isNullOrBlank()) {
                    Text(
                        "${test.testResult}${if (!test.testUnit.isNullOrBlank()) " ${test.testUnit}" else ""}",
                        style = MaterialTheme.typography.bodySmall,
                        color = ZuariColors.PrimaryDark
                    )
                }
                if (!test.testReferenceRange.isNullOrBlank()) {
                    Text(
                        "Ref: ${test.testReferenceRange}",
                        style = MaterialTheme.typography.labelSmall,
                        color = ZuariColors.SecondaryText
                    )
                }
            }
        }
    }
}

@Composable
private fun ConfirmedStep(onIntent: (ImportMedicalTestsIntent) -> Unit) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("Import Successful!", style = MaterialTheme.typography.headlineSmall, color = ZuariColors.PrimaryDark)
            Text(
                "Medical tests have been imported successfully.",
                style = MaterialTheme.typography.bodyMedium,
                color = ZuariColors.BodyText
            )
            Button(
                onClick = { onIntent(ImportMedicalTestsIntent.NavigateBack) },
                shape = ZuariShapes.buttonShape,
                colors = ButtonDefaults.buttonColors(containerColor = ZuariColors.Primary, contentColor = androidx.compose.ui.graphics.Color.White)
            ) {
                Text("Done")
            }
        }
    }
}
