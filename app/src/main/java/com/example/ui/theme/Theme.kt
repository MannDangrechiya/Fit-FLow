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
data class FormFitExtendedColors(
    val borderSubtle: Color,
    val surfaceElevated: Color,
    val textSecondary: Color,
    val textTertiary: Color,
    val mintBright: Color,
    val mintDeep: Color,
    val streakAmber: Color,
    val isDark: Boolean
)

val LocalFormFitColors = staticCompositionLocalOf {
    FormFitExtendedColors(
        borderSubtle = BorderSubtleDark,
        surfaceElevated = SurfaceElevated,
        textSecondary = TextSecondaryDark,
        textTertiary = TextTertiaryDark,
        mintBright = MintPrimary,
        mintDeep = MintDeep,
        streakAmber = AmberStreak,
        isDark = true
    )
}

private val FormFitDarkColorScheme = darkColorScheme(
    primary = MintPrimary,
    onPrimary = OnMint,
    primaryContainer = MintContainerDark,
    onPrimaryContainer = MintPrimary,
    secondary = MintSecondary,
    onSecondary = OnMint,
    secondaryContainer = SurfaceVariantDark,
    onSecondaryContainer = TextPrimaryDark,
    tertiary = AmberStreak,
    onTertiary = BgObsidian,
    background = BgObsidian,
    onBackground = TextPrimaryDark,
    surface = SurfaceSlate,
    onSurface = TextPrimaryDark,
    surfaceVariant = SurfaceElevated,
    onSurfaceVariant = TextSecondaryDark,
    error = ErrorCoral,
    onError = Color.White,
    errorContainer = ErrorContainerDark,
    onErrorContainer = ErrorCoral,
    outline = BorderSubtleDark
)

private val FormFitLightColorScheme = lightColorScheme(
    primary = MintPrimaryLight,
    onPrimary = Color.White,
    primaryContainer = MintContainerLight,
    onPrimaryContainer = Color(0xFF00523A),
    secondary = MintSecondary,
    onSecondary = Color.White,
    secondaryContainer = SurfaceElevatedLight,
    onSecondaryContainer = TextPrimaryLight,
    tertiary = AmberStreak,
    onTertiary = BgObsidian,
    background = BgLight,
    onBackground = TextPrimaryLight,
    surface = SurfaceLight,
    onSurface = TextPrimaryLight,
    surfaceVariant = SurfaceElevatedLight,
    onSurfaceVariant = TextSecondaryLight,
    error = ErrorLight,
    onError = Color.White,
    errorContainer = Color(0xFFFFE5E5),
    onErrorContainer = ErrorLight,
    outline = BorderSubtleLight
)

val FormFitShapes = Shapes(
    small = RoundedCornerShape(16.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp)
)

@Composable
fun FormFitTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) FormFitDarkColorScheme else FormFitLightColorScheme
    val extendedColors = if (darkTheme) {
        FormFitExtendedColors(
            borderSubtle = BorderSubtleDark,
            surfaceElevated = SurfaceElevated,
            textSecondary = TextSecondaryDark,
            textTertiary = TextTertiaryDark,
            mintBright = MintPrimary,
            mintDeep = MintDeep,
            streakAmber = AmberStreak,
            isDark = true
        )
    } else {
        FormFitExtendedColors(
            borderSubtle = BorderSubtleLight,
            surfaceElevated = SurfaceElevatedLight,
            textSecondary = TextSecondaryLight,
            textTertiary = Color(0x660A0E13),
            mintBright = MintPrimaryLight,
            mintDeep = MintSecondary,
            streakAmber = Color(0xFFD98200),
            isDark = false
        )
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                val controller = WindowCompat.getInsetsController(window, view)
                controller.isAppearanceLightStatusBars = !darkTheme
                controller.isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }

    CompositionLocalProvider(LocalFormFitColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = FormFitTypography,
            shapes = FormFitShapes,
            content = content
        )
    }
}

object FormFitThemeDefaults {
    val colors: FormFitExtendedColors
        @Composable get() = LocalFormFitColors.current
}
