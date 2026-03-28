package com.zuari.health.presentation.aianalysis

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cafe.adriel.voyager.core.screen.Screen
import cafe.adriel.voyager.koin.koinScreenModel
import cafe.adriel.voyager.navigator.LocalNavigator
import cafe.adriel.voyager.navigator.currentOrThrow
import com.zuari.health.domain.model.AiAnalysisResult
import com.zuari.health.presentation.ZuariColors
import com.zuari.health.presentation.ZuariShapes
import com.zuari.health.presentation.components.SectionCard
import com.zuari.health.presentation.mvi.MVICompose
import kotlinx.coroutines.launch
import org.koin.core.parameter.parametersOf

data class PatientAiAnalysisScreen(val patientId: String) : Screen {
    @Composable
    override fun Content() {
        val navigator = LocalNavigator.currentOrThrow
        val screenModel = koinScreenModel<PatientAiAnalysisScreenModel> { parametersOf(patientId) }
        val snackbarHostState = remember { SnackbarHostState() }
        val scope = rememberCoroutineScope()

        MVICompose(
            store = screenModel,
            onEffect = { effect ->
                when (effect) {
                    PatientAiAnalysisEffect.NavigateBack -> navigator.pop()
                    is PatientAiAnalysisEffect.ShowError ->
                        scope.launch { snackbarHostState.showSnackbar(effect.message) }
                }
            }
        ) { state ->
            PatientAiAnalysisContent(
                state = state,
                snackbarHostState = snackbarHostState,
                onIntent = screenModel::dispatch
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PatientAiAnalysisContent(
    state: PatientAiAnalysisState,
    snackbarHostState: SnackbarHostState,
    onIntent: (PatientAiAnalysisIntent) -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "AI Analysis",
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 18.sp,
                        color = ZuariColors.PrimaryDark
                    )
                },
                navigationIcon = {
                    TextButton(onClick = { onIntent(PatientAiAnalysisIntent.NavigateBack) }) {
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
            state.isRunningAnalysis -> Box(
                Modifier.fillMaxSize().padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    CircularProgressIndicator(color = ZuariColors.Primary)
                    Text("Running AI analysis...", style = MaterialTheme.typography.bodyMedium, color = ZuariColors.BodyText)
                }
            }
            state.result != null -> AnalysisResultView(
                result = state.result,
                modifier = Modifier.padding(padding),
                onRunAgain = { onIntent(PatientAiAnalysisIntent.RunAnalysis) }
            )
            else -> EmptyAnalysisView(
                error = state.error,
                modifier = Modifier.padding(padding),
                onRun = { onIntent(PatientAiAnalysisIntent.RunAnalysis) }
            )
        }
    }
}

@Composable
private fun EmptyAnalysisView(
    error: String?,
    modifier: Modifier = Modifier,
    onRun: () -> Unit
) {
    Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.padding(32.dp)
        ) {
            Text(
                "AI Health Analysis",
                style = MaterialTheme.typography.headlineSmall,
                color = ZuariColors.PrimaryDark
            )
            Text(
                "Run AI analysis to get a comprehensive health overview, risk flags, recommended tests, and doctor referral suggestions based on the patient's medical history.",
                style = MaterialTheme.typography.bodyMedium,
                color = ZuariColors.BodyText
            )
            error?.let {
                Text(it, style = MaterialTheme.typography.bodySmall, color = ZuariColors.SevereText)
            }
            Button(
                onClick = onRun,
                modifier = Modifier.fillMaxWidth(),
                shape = ZuariShapes.buttonShape,
                colors = ButtonDefaults.buttonColors(containerColor = ZuariColors.Primary, contentColor = androidx.compose.ui.graphics.Color.White)
            ) {
                Text("Run Analysis")
            }
        }
    }
}

@Composable
private fun AnalysisResultView(
    result: AiAnalysisResult,
    modifier: Modifier = Modifier,
    onRunAgain: () -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Triage level badge
        result.triageLevel?.let { triage ->
            // Use dark-shade text colors — the vivid dot colors (HighRiskRed, AtRiskOrange,
            // BorderlineYellow, NormalGreen) fail contrast on the white SectionCard surface.
            // e.g. BorderlineYellow on white is only 2.1:1 (nearly invisible).
            val triageColor = when (triage.lowercase()) {
                "critical", "immediate" -> ZuariColors.SevereText     // #b91c1c — 6.7:1 on white ✓
                "urgent"               -> ZuariColors.ModerateText    // #9a3412 — 9.5:1 on white ✓
                "semi-urgent"          -> ZuariColors.MildText        // #854d0e — 7.6:1 on white ✓
                else                   -> ZuariColors.NormalTestText  // #166534 — 6.7:1 on white ✓
            }
            SectionCard(title = "Triage Level") {
                Text(
                    text = triage.replaceFirstChar { it.uppercase() },
                    style = MaterialTheme.typography.titleMedium,
                    color = triageColor
                )
            }
        }

        // Overview
        result.healthStatusOverview?.let { overview ->
            SectionCard(title = "Health Status Overview") {
                Text(overview, style = MaterialTheme.typography.bodyMedium, color = ZuariColors.BodyText)
            }
        }

        // Risk flags
        if (result.riskFlags.isNotEmpty()) {
            SectionCard(title = "Risk Flags") {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    result.riskFlags.forEach { flag ->
                        Text(
                            text = "• $flag",
                            style = MaterialTheme.typography.bodySmall,
                            color = ZuariColors.SevereText
                        )
                    }
                }
            }
        }

        // Recommended tests
        if (result.recommendedTests.isNotEmpty()) {
            SectionCard(title = "Recommended Tests") {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    result.recommendedTests.forEach { test ->
                        Text("• $test", style = MaterialTheme.typography.bodySmall, color = ZuariColors.BodyText)
                    }
                }
            }
        }

        // Possible differentials
        if (result.possibleDifferentials.isNotEmpty()) {
            SectionCard(title = "Possible Differentials") {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    result.possibleDifferentials.forEach { diff ->
                        Text("• $diff", style = MaterialTheme.typography.bodySmall, color = ZuariColors.BodyText)
                    }
                }
            }
        }

        // Medication considerations
        if (result.medicationConsiderations.isNotEmpty()) {
            SectionCard(title = "Medication Considerations") {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    result.medicationConsiderations.forEach { med ->
                        Text("• $med", style = MaterialTheme.typography.bodySmall, color = ZuariColors.BodyText)
                    }
                }
            }
        }

        // Referral recommendations
        if (result.referralRecommendations.isNotEmpty()) {
            SectionCard(title = "Referral Recommendations") {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    result.referralRecommendations.forEach { ref ->
                        Text("• $ref", style = MaterialTheme.typography.bodySmall, color = ZuariColors.BodyText)
                    }
                }
            }
        }

        // Disclaimer
        result.disclaimer?.let { disclaimer ->
            SectionCard(title = "Disclaimer") {
                Text(
                    disclaimer,
                    style = MaterialTheme.typography.bodySmall,
                    color = ZuariColors.SecondaryText
                )
            }
        }

        Button(
            onClick = onRunAgain,
            modifier = Modifier.fillMaxWidth(),
            shape = ZuariShapes.buttonShape,
            colors = ButtonDefaults.buttonColors(containerColor = ZuariColors.Primary, contentColor = androidx.compose.ui.graphics.Color.White)
        ) { Text("Run Analysis Again") }

        Spacer(Modifier.height(16.dp))
    }
}
