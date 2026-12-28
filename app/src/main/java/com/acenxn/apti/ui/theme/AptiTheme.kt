package com.acenxn.apti.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

private val light = lightColorScheme(
    primary = Color(0xFF294DCC), onPrimary = Color.White,
    primaryContainer = Color(0xFFE3EAFF), onPrimaryContainer = Color(0xFF203DAB),
    secondaryContainer = Color(0xFFE3EAFF), onSecondaryContainer = Color(0xFF203DAB),
    surface = Color(0xFFF5F7FC), onSurface = Color(0xFF16233E),
    surfaceContainer = Color.White, surfaceContainerHigh = Color(0xFFEAEFF8),
    onSurfaceVariant = Color(0xFF54617B), outlineVariant = Color(0xFFE1E6F1)
)
private val dark = darkColorScheme(
    primary = Color(0xFFACBFFF), onPrimary = Color(0xFF122B75),
    primaryContainer = Color(0xFF253D80), onPrimaryContainer = Color(0xFFDCE4FF),
    secondaryContainer = Color(0xFF253D80), onSecondaryContainer = Color(0xFFDCE4FF),
    surface = Color(0xFF101525), onSurface = Color(0xFFF0F3FF),
    surfaceContainer = Color(0xFF1C243A), surfaceContainerHigh = Color(0xFF28324B),
    onSurfaceVariant = Color(0xFFB7C2DC), outlineVariant = Color(0xFF303C58)
)
private val base = Typography()
private val type = Typography(
    headlineLarge = base.headlineLarge.copy(fontWeight = FontWeight.Black, letterSpacing = (-1).sp),
    headlineSmall = base.headlineSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = (-0.5).sp),
    titleLarge = base.titleLarge.copy(fontSize = 20.sp, fontWeight = FontWeight.Bold),
    titleMedium = base.titleMedium.copy(fontWeight = FontWeight.Bold),
    labelLarge = base.labelLarge.copy(fontWeight = FontWeight.Bold)
)

@Composable
fun AptiTheme(darkMode: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = if (darkMode) dark else light, typography = type, content = content)
}
