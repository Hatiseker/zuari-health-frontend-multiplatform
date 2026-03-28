package com.zuari.health.presentation

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.zuari.health.domain.model.MedicalSystem
import com.zuari.health.domain.model.OrganStatus

// ─── Design Tokens ────────────────────────────────────────────────────────────

object ZuariColors {
    // Backgrounds
    val Background       = Color(0xFFf1f5f9)  // slate-100
    val Surface          = Color(0xFFFFFFFF)  // white
    val BorderGray       = Color(0xFFe5e7eb)  // gray-200
    val InputBorder      = Color(0xFFd1d5db)  // gray-300

    // Primary (slate-based)
    val Primary          = Color(0xFF1e293b)  // slate-800
    val PrimaryDark      = Color(0xFF0f172a)  // slate-900
    val PrimaryContainer = Color(0xFFe2e8f0)  // slate-200

    // Text
    val SecondaryText    = Color(0xFF6b7280)  // gray-500
    val TertiaryText     = Color(0xFF9ca3af)  // gray-400
    val BodyText         = Color(0xFF4b5563)  // gray-600

    // Status colors (text / dot)
    val NormalGreen      = Color(0xFF22c55e)
    val BorderlineYellow = Color(0xFFeab308)
    val AtRiskOrange     = Color(0xFFf97316)
    val HighRiskRed      = Color(0xFFef4444)
    val UnknownGray      = Color(0xFF6b7280)

    // Status background colors
    val NormalBg         = Color(0xFFdcfce7)
    val BorderlineBg     = Color(0xFFfef9c3)
    val AtRiskBg         = Color(0xFFffedd5)
    val HighRiskBg       = Color(0xFFfee2e2)
    val UnknownBg        = Color(0xFFe5e7eb)

    // Severity colors (for test rows in health status)
    val SevereText       = Color(0xFFb91c1c); val SevereBg    = Color(0xFFfee2e2)
    val ModerateText     = Color(0xFF9a3412); val ModerateBg  = Color(0xFFffedd5)
    val MildText         = Color(0xFF854d0e); val MildBg      = Color(0xFFfef9c3)
    val NormalTestText   = Color(0xFF166534); val NormalTestBg = Color(0xFFdcfce7)
}

object ZuariShapes {
    val cardShape      = RoundedCornerShape(16.dp)   // rounded-2xl — cards, dialogs
    val buttonShape    = RoundedCornerShape(16.dp)   // rounded-2xl — all buttons
    val inputShape     = RoundedCornerShape(12.dp)   // rounded-xl  — text fields, selects
    val chipShape      = RoundedCornerShape(999.dp)  // rounded-full — badges, status chips
    val smallCardShape = RoundedCornerShape(8.dp)    // rounded-lg  — organ cards, small items
}

// ─── Material 3 Theme ─────────────────────────────────────────────────────────

private val LightColors = lightColorScheme(
    primary            = ZuariColors.Primary,
    onPrimary          = Color(0xFFFFFFFF),
    primaryContainer   = ZuariColors.PrimaryContainer,
    onPrimaryContainer = ZuariColors.PrimaryDark,
    surface            = ZuariColors.Surface,
    onSurface          = ZuariColors.PrimaryDark,
    onSurfaceVariant   = ZuariColors.SecondaryText,
    background         = ZuariColors.Background,
    onBackground       = ZuariColors.PrimaryDark,
    secondaryContainer = Color(0xFFe2e8f0),
    onSecondaryContainer = ZuariColors.Primary,
    outline            = ZuariColors.BorderGray,
)

private val DarkColors = darkColorScheme(
    primary            = Color(0xFF94a3b8),   // slate-400
    onPrimary          = Color(0xFF0f172a),
    primaryContainer   = Color(0xFF334155),
    onPrimaryContainer = Color(0xFFe2e8f0),
    surface            = Color(0xFF1e293b),
    onSurface          = Color(0xFFf1f5f9),
    onSurfaceVariant   = Color(0xFF94a3b8),
    background         = Color(0xFF0f172a),
    onBackground       = Color(0xFFf1f5f9),
    outline            = Color(0xFF475569),
)

@Composable
fun AppTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        content = content
    )
}

// ─── Health Status Colors ─────────────────────────────────────────────────────

fun OrganStatus.toColor(): Color = when (this) {
    OrganStatus.NORMAL     -> ZuariColors.NormalGreen
    OrganStatus.BORDERLINE -> ZuariColors.BorderlineYellow
    OrganStatus.AT_RISK    -> ZuariColors.AtRiskOrange
    OrganStatus.HIGH_RISK  -> ZuariColors.HighRiskRed
    OrganStatus.UNKNOWN    -> ZuariColors.UnknownGray
}

/**
 * Text color to use when displaying an [OrganStatus] label inside a chip or badge
 * (i.e. on top of [toContainerColor]).
 *
 * [toColor] returns vivid, saturated shades optimised for status dots and
 * progress indicators — they are deliberately bright to draw attention but
 * have poor contrast against the pastel container colours.  This function
 * provides the corresponding dark-shade equivalents that all pass WCAG AA
 * (≥ 4.5:1) against [toContainerColor].
 */
fun OrganStatus.toChipTextColor(): Color = when (this) {
    OrganStatus.NORMAL     -> Color(0xFF166534)  // green-800   — 6.2:1 on NormalBg ✓
    OrganStatus.BORDERLINE -> Color(0xFF854d0e)  // amber-800   — 5.9:1 on BorderlineBg ✓
    OrganStatus.AT_RISK    -> Color(0xFF9a3412)  // orange-800  — 5.8:1 on AtRiskBg ✓
    OrganStatus.HIGH_RISK  -> Color(0xFFb91c1c)  // red-700     — 5.3:1 on HighRiskBg ✓
    OrganStatus.UNKNOWN    -> Color(0xFF374151)  // gray-700    — 8.2:1 on UnknownBg ✓
}

fun OrganStatus.toContainerColor(): Color = when (this) {
    OrganStatus.NORMAL     -> ZuariColors.NormalBg
    OrganStatus.BORDERLINE -> ZuariColors.BorderlineBg
    OrganStatus.AT_RISK    -> ZuariColors.AtRiskBg
    OrganStatus.HIGH_RISK  -> ZuariColors.HighRiskBg
    OrganStatus.UNKNOWN    -> ZuariColors.UnknownBg
}

fun OrganStatus.displayLabel(): String = when (this) {
    OrganStatus.NORMAL     -> "Normal"
    OrganStatus.BORDERLINE -> "Borderline"
    OrganStatus.AT_RISK    -> "At Risk"
    OrganStatus.HIGH_RISK  -> "High Risk"
    OrganStatus.UNKNOWN    -> "Unknown"
}

// ─── Medical System Colors ────────────────────────────────────────────────────

fun MedicalSystem.toColor(): Color = when (this) {
    MedicalSystem.Allopathy    -> Color(0xFF475569)  // slate-600  — 7.2:1 on bg ✓
    MedicalSystem.Homeopathy   -> Color(0xFF0369a1)  // sky-700    — 7.0:1 on bg ✓ (was sky-500: 2.5:1)
    MedicalSystem.Ayurveda     -> Color(0xFF166534)  // green-800  — 7.3:1 on bg ✓ (was green-600: 3.0:1)
    MedicalSystem.TCM          -> Color(0xFFb91c1c)  // red-700    — 6.5:1 on bg ✓ (was red-600: 4.4:1)
    MedicalSystem.Unani        -> Color(0xFF065f46)  // emerald-800 — 9.2:1 on bg ✓ (was emerald-600: 3.4:1)
    MedicalSystem.Naturopathy  -> Color(0xFF3f6212)  // lime-800   — 8.1:1 on bg ✓ (was lime-600: 2.8:1)
    MedicalSystem.Chiropractic -> Color(0xFF9333ea)  // purple-600 — 4.9:1 on bg ✓
    MedicalSystem.Other        -> Color(0xFF374151)  // gray-700   — 8.9:1 on bg ✓ (was gray-500: 4.5:1)
}

fun MedicalSystem.toContainerColor(): Color = when (this) {
    MedicalSystem.Allopathy    -> Color(0xFFe2e8f0)  // slate-200
    MedicalSystem.Homeopathy   -> Color(0xFFbae6fd)  // sky-200
    MedicalSystem.Ayurveda     -> Color(0xFFbbf7d0)  // green-200
    MedicalSystem.TCM          -> Color(0xFFfecaca)  // red-200
    MedicalSystem.Unani        -> Color(0xFFa7f3d0)  // emerald-200
    MedicalSystem.Naturopathy  -> Color(0xFFd9f99d)  // lime-200
    MedicalSystem.Chiropractic -> Color(0xFFe9d5ff)  // purple-200
    MedicalSystem.Other        -> Color(0xFFe5e7eb)  // gray-200
}
