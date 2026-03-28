package com.zuari.health.presentation.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zuari.health.domain.model.OrganStatus
import com.zuari.health.presentation.ZuariColors
import com.zuari.health.presentation.ZuariShapes
import com.zuari.health.presentation.displayLabel
import com.zuari.health.presentation.toChipTextColor
import com.zuari.health.presentation.toColor
import com.zuari.health.presentation.toContainerColor

// ─── Loading / Error ──────────────────────────────────────────────────────────

@Composable
fun LoadingScreen(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator(color = ZuariColors.Primary)
    }
}

@Composable
fun ErrorScreen(message: String, onRetry: (() -> Unit)? = null, modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = message,
                color = ZuariColors.SevereText,
                fontSize = 14.sp
            )
            if (onRetry != null) {
                Spacer(Modifier.height(12.dp))
                Button(
                    onClick = onRetry,
                    shape = ZuariShapes.buttonShape,
                    colors = ButtonDefaults.buttonColors(containerColor = ZuariColors.Primary, contentColor = Color.White)
                ) { Text("Retry") }
            }
        }
    }
}

// ─── Section Card ─────────────────────────────────────────────────────────────

@Composable
fun SectionCard(
    title: String,
    modifier: Modifier = Modifier,
    action: @Composable (() -> Unit)? = null,
    content: @Composable () -> Unit
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = ZuariShapes.cardShape,
        colors = CardDefaults.cardColors(containerColor = ZuariColors.Surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        border = BorderStroke(1.dp, ZuariColors.BorderGray)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            if (action != null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = title,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = ZuariColors.PrimaryDark
                    )
                    action()
                }
            } else {
                Text(
                    text = title,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = ZuariColors.PrimaryDark
                )
            }
            Spacer(Modifier.height(12.dp))
            content()
        }
    }
}

// ─── Status Chip ──────────────────────────────────────────────────────────────

@Composable
fun StatusChip(status: OrganStatus, modifier: Modifier = Modifier) {
    // toChipTextColor() returns a dark-shade variant that passes WCAG AA (≥ 4.5:1)
    // against the pastel toContainerColor() background.  toColor() (the vivid shade)
    // is intentionally kept for status dots/icons, not for text on pastels.
    val textColor = status.toChipTextColor()
    val bgColor = status.toContainerColor()
    Box(
        modifier = modifier
            .clip(ZuariShapes.chipShape)
            .background(bgColor)
            .padding(horizontal = 10.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = status.displayLabel(),
            color = textColor,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

// ─── Vital Badge ──────────────────────────────────────────────────────────────
// Matches the frontend's VitalChip: dark bg, white text, pill shape

@Composable
fun VitalBadge(label: String, value: String, unit: String = "", modifier: Modifier = Modifier) {
    if (value.isBlank()) return
    Box(
        modifier = modifier
            .clip(ZuariShapes.chipShape)
            .background(ZuariColors.Primary)
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = "$label:",
                color = Color(0xFF94a3b8),  // slate-400
                fontSize = 13.sp
            )
            Text(
                text = if (unit.isNotBlank()) "$value $unit" else value,
                color = Color.White,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

// ─── Vital Badges Row ─────────────────────────────────────────────────────────

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun VitalBadgesRow(vitals: List<Pair<String, Pair<String, String>>>, modifier: Modifier = Modifier) {
    // vitals: list of (label, (value, unit))
    FlowRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        vitals.forEach { (label, valueUnit) ->
            VitalBadge(label = label, value = valueUnit.first, unit = valueUnit.second)
        }
    }
}

// ─── Severity Badge ───────────────────────────────────────────────────────────

enum class TestSeverityLevel { SEVERE, MODERATE, MILD, NORMAL, UNKNOWN }

fun String.toSeverityLevel(): TestSeverityLevel = when (this.uppercase()) {
    "SEVERE"   -> TestSeverityLevel.SEVERE
    "MODERATE" -> TestSeverityLevel.MODERATE
    "MILD"     -> TestSeverityLevel.MILD
    "NORMAL"   -> TestSeverityLevel.NORMAL
    else       -> TestSeverityLevel.UNKNOWN
}

fun TestSeverityLevel.toTextColor(): Color = when (this) {
    TestSeverityLevel.SEVERE   -> ZuariColors.SevereText
    TestSeverityLevel.MODERATE -> ZuariColors.ModerateText
    TestSeverityLevel.MILD     -> ZuariColors.MildText
    TestSeverityLevel.NORMAL   -> ZuariColors.NormalTestText
    TestSeverityLevel.UNKNOWN  -> ZuariColors.SecondaryText
}

fun TestSeverityLevel.toBgColor(): Color = when (this) {
    TestSeverityLevel.SEVERE   -> ZuariColors.SevereBg
    TestSeverityLevel.MODERATE -> ZuariColors.ModerateBg
    TestSeverityLevel.MILD     -> ZuariColors.MildBg
    TestSeverityLevel.NORMAL   -> ZuariColors.NormalTestBg
    TestSeverityLevel.UNKNOWN  -> ZuariColors.UnknownBg
}

fun TestSeverityLevel.toRowBgColor(): Color = when (this) {
    TestSeverityLevel.SEVERE   -> Color(0xFFfef2f2)  // light red
    TestSeverityLevel.MODERATE -> Color(0xFFfffbeb)  // light yellow/orange
    TestSeverityLevel.MILD     -> Color(0xFFfffbeb)  // light yellow
    TestSeverityLevel.NORMAL   -> Color(0xFFf0fdf4)  // light green
    TestSeverityLevel.UNKNOWN  -> Color.Transparent
}

@Composable
fun SeverityBadge(severity: String, modifier: Modifier = Modifier) {
    val level = severity.toSeverityLevel()
    Box(
        modifier = modifier
            .clip(ZuariShapes.chipShape)
            .background(level.toBgColor())
            .padding(horizontal = 6.dp, vertical = 2.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = severity.uppercase(),
            color = level.toTextColor(),
            fontSize = 10.sp,
            fontWeight = FontWeight.Medium,
            letterSpacing = 0.5.sp
        )
    }
}

// ─── Health Index Badge ───────────────────────────────────────────────────────

@Composable
fun HealthIndexBadge(index: Double, modifier: Modifier = Modifier) {
    val pct = (index.coerceIn(0.0, 1.0) * 100).toInt()
    Box(
        modifier = modifier
            .clip(ZuariShapes.chipShape)
            .background(Color(0xFFf3f4f6))
            .padding(horizontal = 6.dp, vertical = 2.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "Health index: $pct%",
            color = ZuariColors.BodyText,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

// ─── Legacy HealthIndexBar (kept for backwards compatibility) ─────────────────

@Composable
fun HealthIndexBar(
    index: Double,
    modifier: Modifier = Modifier
) {
    HealthIndexBadge(index = index, modifier = modifier)
}
