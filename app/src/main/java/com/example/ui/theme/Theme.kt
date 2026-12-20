package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

@Immutable
data class GigExtraColors(
    val glassSurface: Color,
    val glassBorder: Color,
    val profit: Color,
    val expense: Color,
    val pending: Color,
    val accentCyan: Color,
    val gradientStart: Color,
    val gradientMid: Color,
    val gradientEnd: Color,
    val isDark: Boolean
)

val LocalGigExtraColors = staticCompositionLocalOf {
    GigExtraColors(
        glassSurface = DarkGlassSurface,
        glassBorder = DarkGlassBorder,
        profit = ProfitGreen,
        expense = ExpenseRose,
        pending = PendingAmber,
        accentCyan = ElectricBlue,
        gradientStart = Color(0xFF07111C),
        gradientMid = Color(0xFF091B29),
        gradientEnd = Color(0xFF060C14),
        isDark = true
    )
}

private val DarkColorScheme = darkColorScheme(
    primary = DarkPrimary,
    onPrimary = DarkOnPrimary,
    primaryContainer = DarkPrimaryContainer,
    onPrimaryContainer = DarkOnPrimaryContainer,
    secondary = DarkSecondary,
    onSecondary = DarkOnSecondary,
    secondaryContainer = DarkSecondaryContainer,
    onSecondaryContainer = DarkOnSecondaryContainer,
    tertiary = DarkTertiary,
    onTertiary = DarkOnTertiary,
    tertiaryContainer = DarkTertiaryContainer,
    onTertiaryContainer = DarkOnTertiaryContainer,
    background = DarkBackground,
    onBackground = DarkTextPrimary,
    surface = DarkSurface,
    onSurface = DarkTextPrimary,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkTextSecondary,
    error = DarkError,
    onError = DarkOnError,
    outline = Color(0xFF28384D)
)

private val LightColorScheme = lightColorScheme(
    primary = LightPrimary,
    onPrimary = LightOnPrimary,
    primaryContainer = LightPrimaryContainer,
    onPrimaryContainer = LightOnPrimaryContainer,
    secondary = LightSecondary,
    onSecondary = LightOnSecondary,
    secondaryContainer = LightSecondaryContainer,
    onSecondaryContainer = LightOnSecondaryContainer,
    tertiary = LightTertiary,
    onTertiary = LightOnTertiary,
    tertiaryContainer = LightTertiaryContainer,
    onTertiaryContainer = LightOnTertiaryContainer,
    background = LightBackground,
    onBackground = LightTextPrimary,
    surface = LightSurface,
    onSurface = LightTextPrimary,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightTextSecondary,
    error = LightError,
    onError = LightOnError,
    outline = Color(0xFFCBD5E1)
)

private val GigShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun GigLedgerTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val extraColors = if (darkTheme) {
        GigExtraColors(
            glassSurface = DarkGlassSurface,
            glassBorder = DarkGlassBorder,
            profit = ProfitGreen,
            expense = ExpenseRose,
            pending = PendingAmber,
            accentCyan = ElectricBlue,
            gradientStart = Color(0xFF07131E),
            gradientMid = Color(0xFF0A1E2B),
            gradientEnd = Color(0xFF060B12),
            isDark = true
        )
    } else {
        GigExtraColors(
            glassSurface = LightGlassSurface,
            glassBorder = LightGlassBorder,
            profit = Color(0xFF059669),
            expense = Color(0xFFE11D48),
            pending = Color(0xFFD97706),
            accentCyan = Color(0xFF0284C7),
            gradientStart = Color(0xFFE9F7F2),
            gradientMid = Color(0xFFF3F7FC),
            gradientEnd = Color(0xFFEBF2FA),
            isDark = false
        )
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
                WindowCompat.getInsetsController(window, view).isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }

    CompositionLocalProvider(LocalGigExtraColors provides extraColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = GigTypography,
            shapes = GigShapes,
            content = content
        )
    }
}
