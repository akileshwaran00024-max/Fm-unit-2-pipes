package com.example.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val AcademicLightColorScheme = lightColorScheme(
    primary = HydroNavy,
    onPrimary = SurfaceWhite,
    primaryContainer = HydroCyanSoft,
    onPrimaryContainer = HydroNavyDeep,
    secondary = HydroBlue,
    onSecondary = SurfaceWhite,
    secondaryContainer = SurfaceSubtle,
    onSecondaryContainer = SlateInk,
    tertiary = AmberBadge,
    onTertiary = SurfaceWhite,
    tertiaryContainer = AmberBadgeBg,
    onTertiaryContainer = SlateInk,
    background = SurfaceWhite,
    onBackground = SlateInk,
    surface = SurfaceWhite,
    onSurface = SlateInk,
    surfaceVariant = SurfaceTinted,
    onSurfaceVariant = SlateMuted,
    outline = SlateBorder,
    outlineVariant = SurfaceSubtle,
    error = CrimsonAccent,
    onError = SurfaceWhite,
)

@Composable
fun MyApplicationTheme(
    content: @Composable () -> Unit,
) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            val insetsController = WindowCompat.getInsetsController(window, view)
            // Top bar is dark HydroNavy, so use light status bar icons
            insetsController.isAppearanceLightStatusBars = false
            insetsController.isAppearanceLightNavigationBars = true
        }
    }

    MaterialTheme(
        colorScheme = AcademicLightColorScheme,
        typography = FluidGuideTypography,
        content = content,
    )
}
