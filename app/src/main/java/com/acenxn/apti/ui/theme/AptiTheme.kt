package com.acenxn.apti.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.*
import com.acenxn.apti.R
import androidx.compose.ui.unit.sp

private val light = lightColorScheme(
    primary = Color(0xFF5635CD), onPrimary = Color.White,
    primaryContainer = Color(0xFFEAE4FF), onPrimaryContainer = Color(0xFF42249A),
    secondaryContainer = Color(0xFFEAE4FF), onSecondaryContainer = Color(0xFF42249A),
    surface = Color(0xFFF6F5FF), onSurface = Color(0xFF1F1A40),
    surfaceContainer = Color.White, surfaceContainerHigh = Color(0xFFECE9FA),
    onSurfaceVariant = Color(0xFF605B7C), outlineVariant = Color(0xFFE4E0F4)
)
private val dark = darkColorScheme(
    primary = Color(0xFFC8B9FF), onPrimary = Color(0xFF301370),
    primaryContainer = Color(0xFF44318D), onPrimaryContainer = Color(0xFFE9E1FF),
    secondaryContainer = Color(0xFF44318D), onSecondaryContainer = Color(0xFFE9E1FF),
    surface = Color(0xFF131126), onSurface = Color(0xFFF0F3FF),
    surfaceContainer = Color(0xFF211E39), surfaceContainerHigh = Color(0xFF332E50),
    onSurfaceVariant = Color(0xFFB7C2DC), outlineVariant = Color(0xFF403B60)
)
private val base = Typography()
private val rounded = FontFamily(
    Font(R.font.nunito500, FontWeight.Normal),
    Font(R.font.nunito800, FontWeight.Bold),
    Font(R.font.nunito950, FontWeight.Black)
)
private val type = Typography(
    displayLarge = base.displayLarge.copy(fontFamily = rounded, fontWeight = FontWeight.Black, letterSpacing = (-0.65).sp),
    displayMedium = base.displayMedium.copy(fontFamily = rounded, fontWeight = FontWeight.Black, letterSpacing = (-0.65).sp),
    displaySmall = base.displaySmall.copy(fontFamily = rounded, fontWeight = FontWeight.Black, letterSpacing = (-0.65).sp),
    headlineLarge = base.headlineLarge.copy(fontFamily = rounded, fontWeight = FontWeight.Black, letterSpacing = (-0.65).sp),
    headlineMedium = base.headlineMedium.copy(fontFamily = rounded, fontWeight = FontWeight.Black, letterSpacing = (-0.65).sp),
    headlineSmall = base.headlineSmall.copy(fontFamily = rounded, fontWeight = FontWeight.Black, letterSpacing = (-0.65).sp),
    titleLarge = base.titleLarge.copy(fontFamily = rounded, fontWeight = FontWeight.Bold, fontSize = 20.sp),
    titleMedium = base.titleMedium.copy(fontFamily = rounded, fontWeight = FontWeight.Bold),
    titleSmall = base.titleSmall.copy(fontFamily = rounded, fontWeight = FontWeight.Bold),
    bodyLarge = base.bodyLarge.copy(fontFamily = rounded, fontWeight = FontWeight.Normal),
    bodyMedium = base.bodyMedium.copy(fontFamily = rounded, fontWeight = FontWeight.Normal),
    bodySmall = base.bodySmall.copy(fontFamily = rounded, fontWeight = FontWeight.Normal),
    labelLarge = base.labelLarge.copy(fontFamily = rounded, fontWeight = FontWeight.Bold),
    labelMedium = base.labelMedium.copy(fontFamily = rounded, fontWeight = FontWeight.Bold),
    labelSmall = base.labelSmall.copy(fontFamily = rounded, fontWeight = FontWeight.Bold),
)
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun AptiTheme(darkMode: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    MaterialExpressiveTheme(colorScheme = if (darkMode) dark else light,
        motionScheme = MotionScheme.expressive(), typography = type, content = content)
}
