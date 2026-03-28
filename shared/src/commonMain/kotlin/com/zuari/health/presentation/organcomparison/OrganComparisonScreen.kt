package com.zuari.health.presentation.organcomparison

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
import com.zuari.health.domain.model.OrganComparison
import com.zuari.health.domain.model.OrganTestComparison
import com.zuari.health.presentation.ZuariColors
import com.zuari.health.presentation.ZuariShapes
import com.zuari.health.presentation.components.LoadingScreen
import com.zuari.health.presentation.doctors.OrganDoctorsScreen
import com.zuari.health.presentation.mvi.MVICompose
import kotlinx.coroutines.launch
import org.koin.core.parameter.parametersOf

data class OrganComparisonScreen(val patientId: String, val organ: String) : Screen {
    @Composable
    override fun Content() {
        val navigator = LocalNavigator.currentOrThrow
        val screenModel = koinScreenModel<OrganComparisonScreenModel> { parametersOf(patientId, organ) }
        val snackbarHostState = remember { SnackbarHostState() }
        val scope = rememberCoroutineScope()

        MVICompose(
            store = screenModel,
            onEffect = { effect ->
                when (effect) {
                    OrganComparisonEffect.NavigateBack -> navigator.pop()
                    is OrganComparisonEffect.NavigateToDoctors ->
                        navigator.push(OrganDoctorsScreen(effect.organ))
                    is OrganComparisonEffect.ShowError ->
                        scope.launch { snackbarHostState.showSnackbar(effect.message) }
                }
            }
        ) { state ->
            OrganComparisonContent(
                state = state,
                snackbarHostState = snackbarHostState,
                onIntent = screenModel::dispatch
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun OrganComparisonContent(
    state: OrganComparisonState,
    snackbarHostState: SnackbarHostState,
    onIntent: (OrganComparisonIntent) -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "${state.selectedOrgan.replaceFirstChar { it.uppercase() }} Comparison",
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 18.sp,
                        color = ZuariColors.PrimaryDark
                    )
                },
                navigationIcon = {
                    TextButton(onClick = { onIntent(OrganComparisonIntent.NavigateBack) }) {
                        Text("Back", color = ZuariColors.Primary)
                    }
                },
                actions = {
                    TextButton(onClick = { onIntent(OrganComparisonIntent.NavigateToDoctors(state.selectedOrgan)) }) {
                        Text("Find Doctors", color = ZuariColors.Primary)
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
            state.error != null -> Box(
                Modifier.fillMaxSize().padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(state.error, style = MaterialTheme.typography.bodyMedium, color = ZuariColors.SevereText)
                    Spacer(Modifier.height(12.dp))
                    Button(
                        onClick = { onIntent(OrganComparisonIntent.Load) },
                        shape = ZuariShapes.buttonShape,
                        colors = ButtonDefaults.buttonColors(containerColor = ZuariColors.Primary, contentColor = androidx.compose.ui.graphics.Color.White)
                    ) { Text("Retry") }
                }
            }
            state.comparison == null -> Box(
                Modifier.fillMaxSize().padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Text("No comparison data available.", style = MaterialTheme.typography.bodyMedium, color = ZuariColors.SecondaryText)
            }
            else -> OrganComparisonTable(
                comparison = state.comparison,
                modifier = Modifier.padding(padding)
            )
        }
    }
}

@Composable
private fun OrganComparisonTable(
    comparison: OrganComparison,
    modifier: Modifier = Modifier
) {
    if (comparison.tests.isEmpty()) {
        Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("No tests found for ${comparison.organ}.", style = MaterialTheme.typography.bodyMedium, color = ZuariColors.SecondaryText)
        }
        return
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = ZuariShapes.cardShape,
                colors = CardDefaults.cardColors(containerColor = ZuariColors.PrimaryContainer),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Row(modifier = Modifier.padding(12.dp).fillMaxWidth()) {
                    Text("Test", style = MaterialTheme.typography.labelMedium, color = ZuariColors.PrimaryDark, modifier = Modifier.weight(2f))
                    Text("Value", style = MaterialTheme.typography.labelMedium, color = ZuariColors.PrimaryDark, modifier = Modifier.weight(1f))
                    Text("Normal Range", style = MaterialTheme.typography.labelMedium, color = ZuariColors.PrimaryDark, modifier = Modifier.weight(1.5f))
                    Text("Status", style = MaterialTheme.typography.labelMedium, color = ZuariColors.PrimaryDark, modifier = Modifier.weight(1f))
                }
            }
        }
        items(comparison.tests) { test ->
            TestComparisonRow(test)
        }
    }
}

@Composable
private fun TestComparisonRow(test: OrganTestComparison) {
    // Use dark-shade text tokens — vivid indicator colors (NormalGreen #22c55e = 2.2:1,
    // BorderlineYellow #eab308 = 2.1:1, HighRiskRed #ef4444 = 3.7:1) all fail WCAG AA
    // on the white Surface card.  Dark variants below all pass ≥ 4.5:1 on white.
    val statusColor = when (test.status?.lowercase()) {
        "normal"                      -> ZuariColors.NormalTestText   // green-800 #166534 — 6.7:1 ✓
        "high", "critical", "at_risk" -> ZuariColors.SevereText       // red-700   #b91c1c — 6.7:1 ✓
        "borderline", "moderate"      -> ZuariColors.MildText         // amber-800 #854d0e — 7.6:1 ✓
        else                          -> ZuariColors.SecondaryText
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = ZuariShapes.smallCardShape,
        colors = CardDefaults.cardColors(containerColor = ZuariColors.Surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = BorderStroke(1.dp, ZuariColors.BorderGray)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = test.testName,
                    style = MaterialTheme.typography.bodySmall,
                    color = ZuariColors.PrimaryDark,
                    modifier = Modifier.weight(2f)
                )
                Text(
                    text = test.patientValue ?: "-",
                    style = MaterialTheme.typography.bodySmall,
                    color = ZuariColors.BodyText,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = test.normalRange ?: "-",
                    style = MaterialTheme.typography.bodySmall,
                    color = ZuariColors.SecondaryText,
                    modifier = Modifier.weight(1.5f)
                )
                Text(
                    text = test.status ?: "-",
                    style = MaterialTheme.typography.labelSmall,
                    color = statusColor,
                    modifier = Modifier.weight(1f)
                )
            }
            if (!test.recommendation.isNullOrBlank()) {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = test.recommendation,
                    style = MaterialTheme.typography.bodySmall,
                    color = ZuariColors.SecondaryText
                )
            }
        }
    }
}
