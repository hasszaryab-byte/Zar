package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class NexoraExtras(
    val glassBg: Color,
    val glassBorder: Color,
    val cardGradient: Brush,
    val primaryGradient: Brush,
    val heroOverlay: Brush,
    val cyan: Color,
    val violet: Color,
    val emerald: Color,
    val amber: Color,
    val rose: Color,
    val subtleText: Color,
    val isDarkTheme: Boolean
)

private val DarkNexoraExtras = NexoraExtras(
    glassBg = Color(0xCC0D1736),
    glassBorder = Color(0x663B82F6),
    cardGradient = Brush.linearGradient(
        listOf(Color(0xFF101D42), Color(0xFF0A1330))
    ),
    primaryGradient = Brush.linearGradient(
        listOf(ElectricBlue, CyberViolet)
    ),
    heroOverlay = Brush.horizontalGradient(
        listOf(NavyVoid.copy(alpha = 0.94f), NavyDeep.copy(alpha = 0.65f), Color.Transparent)
    ),
    cyan = ElectricCyan,
    violet = CyberVioletBright,
    emerald = EmeraldSuccess,
    amber = AmberWarning,
    rose = RoseError,
    subtleText = TextSlateMuted,
    isDarkTheme = true
)

private val LightNexoraExtras = NexoraExtras(
    glassBg = Color(0xEBFFFFFF),
    glassBorder = Color(0x552563EB),
    cardGradient = Brush.linearGradient(
        listOf(Color(0xFFFFFFFF), Color(0xFFF4F7FD))
    ),
    primaryGradient = Brush.linearGradient(
        listOf(LightBluePrimary, LightVioletSecondary)
    ),
    heroOverlay = Brush.horizontalGradient(
        listOf(NavyVoid.copy(alpha = 0.90f), NavyDeep.copy(alpha = 0.55f), Color.Transparent)
    ),
    cyan = LightCyanAccent,
    violet = LightVioletSecondary,
    emerald = Color(0xFF059669),
    amber = Color(0xFFD97706),
    rose = Color(0xFFE11D48),
    subtleText = LightTextSecondary,
    isDarkTheme = false
)

val LocalNexoraExtras = staticCompositionLocalOf { DarkNexoraExtras }

object NexoraTheme {
    val extras: NexoraExtras
        @Composable get() = LocalNexoraExtras.current
}

private val DarkColorScheme = darkColorScheme(
    primary = ElectricBlue,
    onPrimary = Color.White,
    primaryContainer = Color(0xFF18316D),
    onPrimaryContainer = ElectricBlueBright,
    secondary = CyberViolet,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFF2D1E5F),
    onSecondaryContainer = CyberVioletBright,
    tertiary = ElectricCyan,
    onTertiary = NavyVoid,
    background = NavyDeep,
    onBackground = TextWhite,
    surface = NavySurface,
    onSurface = TextWhite,
    surfaceVariant = NavyElevated,
    onSurfaceVariant = TextSlateLight,
    outline = NavyStroke,
    error = RoseError,
    onError = Color.White
)

private val LightColorScheme = lightColorScheme(
    primary = LightBluePrimary,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDBEAFE),
    onPrimaryContainer = Color(0xFF1E3A8A),
    secondary = LightVioletSecondary,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFEDE9FE),
    onSecondaryContainer = Color(0xFF4C1D95),
    tertiary = LightCyanAccent,
    onTertiary = Color.White,
    background = LightCanvas,
    onBackground = LightTextPrimary,
    surface = LightSurface,
    onSurface = LightTextPrimary,
    surfaceVariant = LightElevated,
    onSurfaceVariant = LightTextSecondary,
    outline = LightStroke,
    error = Color(0xFFDC2626),
    onError = Color.White
)

private val NexoraShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun NexoraAppTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val extras = if (darkTheme) DarkNexoraExtras else LightNexoraExtras

    CompositionLocalProvider(LocalNexoraExtras provides extras) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            shapes = NexoraShapes,
            content = content
        )
    }
}
