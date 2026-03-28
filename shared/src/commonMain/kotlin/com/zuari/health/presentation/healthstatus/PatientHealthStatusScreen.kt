package com.zuari.health.presentation.healthstatus

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cafe.adriel.voyager.core.screen.Screen
import cafe.adriel.voyager.koin.koinScreenModel
import cafe.adriel.voyager.navigator.LocalNavigator
import cafe.adriel.voyager.navigator.currentOrThrow
import com.zuari.health.domain.model.AnalyzedTest
import com.zuari.health.domain.model.OrganHealthStatus
import com.zuari.health.domain.model.OrganStatus
import com.zuari.health.presentation.ZuariColors
import com.zuari.health.presentation.ZuariShapes
import com.zuari.health.presentation.components.LoadingScreen
import com.zuari.health.presentation.components.SeverityBadge
import com.zuari.health.presentation.components.StatusChip
import com.zuari.health.presentation.components.TestSeverityLevel
import com.zuari.health.presentation.components.HealthIndexBadge
import com.zuari.health.presentation.components.toRowBgColor
import com.zuari.health.presentation.components.toSeverityLevel
import com.zuari.health.presentation.organcomparison.OrganComparisonScreen
import com.zuari.health.presentation.mvi.MVICompose
import com.zuari.health.presentation.toColor
import kotlinx.coroutines.launch
import org.koin.core.parameter.parametersOf

data class PatientHealthStatusScreen(val patientId: String) : Screen {
    @Composable
    override fun Content() {
        val navigator = LocalNavigator.currentOrThrow
        val screenModel = koinScreenModel<PatientHealthStatusScreenModel> { parametersOf(patientId) }
        val snackbarHostState = remember { SnackbarHostState() }
        val scope = rememberCoroutineScope()

        MVICompose(
            store = screenModel,
            onEffect = { effect ->
                when (effect) {
                    PatientHealthStatusEffect.NavigateBack -> navigator.pop()
                    is PatientHealthStatusEffect.NavigateToOrganComparison ->
                        navigator.push(OrganComparisonScreen(effect.patientId, effect.organ))
                    is PatientHealthStatusEffect.ShowError ->
                        scope.launch { snackbarHostState.showSnackbar(effect.message) }
                }
            }
        ) { state ->
            PatientHealthStatusContent(
                state = state,
                snackbarHostState = snackbarHostState,
                onIntent = screenModel::dispatch
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PatientHealthStatusContent(
    state: PatientHealthStatusState,
    snackbarHostState: SnackbarHostState,
    onIntent: (PatientHealthStatusIntent) -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Health Status", fontWeight = FontWeight.SemiBold) },
                navigationIcon = {
                    TextButton(onClick = { onIntent(PatientHealthStatusIntent.NavigateBack) }) {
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
        when {
            state.isLoading -> LoadingScreen()
            state.error != null && state.organStatuses.isEmpty() -> Box(
                Modifier.fillMaxSize().padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(state.error, color = ZuariColors.SevereText, fontSize = 14.sp)
                    Spacer(Modifier.height(12.dp))
                    Button(
                        onClick = { onIntent(PatientHealthStatusIntent.Load) },
                        shape = ZuariShapes.buttonShape,
                        colors = ButtonDefaults.buttonColors(containerColor = ZuariColors.Primary, contentColor = Color.White)
                    ) { Text("Retry") }
                }
            }
            state.organStatuses.isEmpty() -> Box(
                Modifier.fillMaxSize().padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "No health status data available.",
                    color = ZuariColors.SecondaryText,
                    fontSize = 14.sp
                )
            }
            else -> LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Header section
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            "Health Status (by Organ)",
                            fontSize = 22.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = ZuariColors.PrimaryDark
                        )
                        Text(
                            "Organs coloured based on overall status. Tap an organ card for details.",
                            fontSize = 13.sp,
                            color = ZuariColors.SecondaryText
                        )
                    }
                }
                // Organ cards
                items(state.organStatuses, key = { it.organ }) { organStatus ->
                    OrganHealthCard(
                        organStatus = organStatus,
                        isExpanded = organStatus.organ in state.expandedOrgans,
                        onToggle = { onIntent(PatientHealthStatusIntent.ToggleOrganExpanded(organStatus.organ)) },
                        onShowAllTests = { onIntent(PatientHealthStatusIntent.ShowOrganDetail(organStatus)) },
                        onCompare = { onIntent(PatientHealthStatusIntent.NavigateToOrganComparison(organStatus.organ)) }
                    )
                }
                item { Spacer(Modifier.height(8.dp)) }
            }
        }
    }

    // "View all tests" modal dialog
    state.detailOrgan?.let { organ ->
        AllTestsDialog(
            organStatus = organ,
            onDismiss = { onIntent(PatientHealthStatusIntent.DismissDetail) },
            onCompare = {
                onIntent(PatientHealthStatusIntent.DismissDetail)
                onIntent(PatientHealthStatusIntent.NavigateToOrganComparison(organ.organ))
            }
        )
    }
}

@Composable
private fun OrganHealthCard(
    organStatus: OrganHealthStatus,
    isExpanded: Boolean,
    onToggle: () -> Unit,
    onShowAllTests: () -> Unit,
    onCompare: () -> Unit
) {
    val statusColor = organStatus.status.toColor()

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = ZuariShapes.smallCardShape,
        colors = CardDefaults.cardColors(containerColor = ZuariColors.Surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = BorderStroke(1.dp, ZuariColors.BorderGray)
    ) {
        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
            // Collapsed header — always visible
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onToggle),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Status dot
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .clip(CircleShape)
                            .background(statusColor)
                    )
                    Text(
                        text = organStatus.organ.replaceFirstChar { it.uppercase() },
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp,
                        color = ZuariColors.PrimaryDark
                    )
                }
                // Details / Hide toggle button
                OutlinedButton(
                    onClick = onToggle,
                    shape = ZuariShapes.chipShape,
                    border = BorderStroke(1.dp, ZuariColors.BorderGray),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = Color(0xFFe5e7eb),
                        contentColor = ZuariColors.PrimaryDark
                    ),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                    modifier = Modifier.height(28.dp)
                ) {
                    Text(
                        if (isExpanded) "Hide" else "Details",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            // Expanded details
            if (isExpanded) {
                Spacer(Modifier.height(10.dp))

                // Health index
                if (organStatus.healthIndex > 0.0) {
                    HealthIndexBadge(index = organStatus.healthIndex)
                    Spacer(Modifier.height(8.dp))
                }

                // Summary
                organStatus.summary?.let { summary ->
                    Text(
                        text = summary,
                        fontSize = 13.sp,
                        color = ZuariColors.BodyText,
                        lineHeight = 18.sp
                    )
                    Spacer(Modifier.height(10.dp))
                }

                // Top abnormal tests
                if (organStatus.topAbnormalTests.isNotEmpty()) {
                    Text(
                        "Key abnormal tests",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = ZuariColors.PrimaryDark
                    )
                    Spacer(Modifier.height(4.dp))
                    organStatus.topAbnormalTests.forEach { test ->
                        AbnormalTestRow(test)
                    }
                    Spacer(Modifier.height(10.dp))
                }

                // "View all tests" button
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = onShowAllTests,
                        shape = ZuariShapes.chipShape,
                        border = BorderStroke(1.dp, Color(0xFF2563eb)),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = Color(0xFFeff6ff),
                            contentColor = Color(0xFF1d4ed8)
                        ),
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                        modifier = Modifier.height(30.dp)
                    ) {
                        Text("View all tests for this organ", fontSize = 12.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun AbnormalTestRow(test: AnalyzedTest) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = test.testName,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = ZuariColors.PrimaryDark,
            modifier = Modifier.weight(2f)
        )
        Text(
            text = test.testResult ?: "—",
            fontSize = 12.sp,
            color = ZuariColors.BodyText,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = test.referenceRange?.let { "Range: $it" } ?: "",
            fontSize = 12.sp,
            color = ZuariColors.SecondaryText,
            modifier = Modifier.weight(1.5f)
        )
        if (!test.severity.isNullOrBlank()) {
            SeverityBadge(severity = test.severity)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AllTestsDialog(
    organStatus: OrganHealthStatus,
    onDismiss: () -> Unit,
    onCompare: () -> Unit
) {
    // Local severity filter state
    var severityFilter by remember {
        mutableStateOf(
            mapOf(
                "SEVERE" to true,
                "MODERATE" to true,
                "MILD" to true,
                "NORMAL" to true,
                "UNKNOWN" to true
            )
        )
    }

    val filteredTests = organStatus.allTests.filter { test ->
        val level = test.severity?.uppercase() ?: "UNKNOWN"
        severityFilter[level] ?: true
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = ZuariShapes.cardShape,
        containerColor = ZuariColors.Surface,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "All tests for ${organStatus.organ.replaceFirstChar { it.uppercase() }}",
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 16.sp,
                    color = ZuariColors.PrimaryDark
                )
                StatusChip(status = organStatus.status)
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Severity filter row
                Text(
                    "Show:",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = ZuariColors.PrimaryDark
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    listOf("SEVERE", "MODERATE", "MILD", "NORMAL", "UNKNOWN").forEach { level ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(ZuariShapes.chipShape)
                                .background(Color(0xFFf9fafb))
                                .clickable {
                                    severityFilter = severityFilter.toMutableMap().also {
                                        it[level] = !(it[level] ?: true)
                                    }
                                }
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Checkbox(
                                checked = severityFilter[level] ?: true,
                                onCheckedChange = { checked ->
                                    severityFilter = severityFilter.toMutableMap().also {
                                        it[level] = checked
                                    }
                                },
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(level, fontSize = 11.sp, color = ZuariColors.PrimaryDark)
                        }
                    }
                }

                Spacer(Modifier.height(4.dp))

                if (filteredTests.isEmpty()) {
                    Text(
                        "No tests match the selected filters.",
                        fontSize = 13.sp,
                        color = ZuariColors.SecondaryText
                    )
                } else {
                    // Table header
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFFf9fafb))
                            .padding(horizontal = 6.dp, vertical = 4.dp)
                    ) {
                        Text("Test", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(2f), color = ZuariColors.PrimaryDark)
                        Text("Result", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f), color = ZuariColors.PrimaryDark)
                        Text("Range", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1.5f), color = ZuariColors.PrimaryDark)
                        Text("Severity", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f), color = ZuariColors.PrimaryDark)
                        Text("Date", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f), color = ZuariColors.PrimaryDark)
                    }

                    // Table rows
                    filteredTests.forEach { test ->
                        val rowBg = test.severity?.toSeverityLevel()?.toRowBgColor() ?: Color.Transparent
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(rowBg)
                                .padding(horizontal = 6.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(test.testName, fontSize = 11.sp, modifier = Modifier.weight(2f), color = ZuariColors.PrimaryDark)
                            Text(test.testResult ?: "—", fontSize = 11.sp, modifier = Modifier.weight(1f), color = ZuariColors.BodyText)
                            Text(test.referenceRange ?: "—", fontSize = 11.sp, modifier = Modifier.weight(1.5f), color = ZuariColors.SecondaryText)
                            Box(modifier = Modifier.weight(1f)) {
                                if (!test.severity.isNullOrBlank()) {
                                    SeverityBadge(severity = test.severity)
                                } else {
                                    Text("—", fontSize = 11.sp, color = ZuariColors.SecondaryText)
                                }
                            }
                            Text(test.reportDate ?: "—", fontSize = 10.sp, modifier = Modifier.weight(1f), color = ZuariColors.SecondaryText)
                        }
                        Box(
                            Modifier
                                .fillMaxWidth()
                                .height(1.dp)
                                .background(ZuariColors.BorderGray)
                        )
                    }
                }
            }
        },
        confirmButton = {
            OutlinedButton(
                onClick = onCompare,
                shape = ZuariShapes.buttonShape,
                border = BorderStroke(1.dp, ZuariColors.BorderGray)
            ) { Text("Compare", color = ZuariColors.Primary) }
        },
        dismissButton = {
            Button(
                onClick = onDismiss,
                shape = ZuariShapes.buttonShape,
                colors = ButtonDefaults.buttonColors(containerColor = ZuariColors.Primary, contentColor = Color.White)
            ) { Text("Close") }
        }
    )
}
