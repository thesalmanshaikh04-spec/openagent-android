package com.tanvirts.turja.openagent.core.designsystem.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

@Composable
fun OpenAgentTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.background.toArgb()
            window.navigationBarColor = colorScheme.surface.toArgb()
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = !darkTheme
                isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = OpenAgentTypography,
        shapes = OpenAgentShapes,
        content = content,
    )
}

object OpenAgentGradients {
    @Composable
    fun surfaceGradient(): Brush = Brush.linearGradient(
        colors = if (isSystemInDarkTheme()) {
            listOf(OpenAgentColors.SurfaceGradientStart, OpenAgentColors.SurfaceGradientEnd)
        } else {
            listOf(OpenAgentColors.WarmCream, OpenAgentColors.Parchment)
        }
    )

    @Composable
    fun amberRadial(): Brush = Brush.radialGradient(
        colors = listOf(OpenAgentColors.AmberRadialCenter, OpenAgentColors.AmberRadialEdge)
    )

    @Composable
    fun cardGradient(): Brush = Brush.linearGradient(
        colors = if (isSystemInDarkTheme()) {
            listOf(OpenAgentColors.CarbonSurface, OpenAgentColors.SlateElevated)
        } else {
            listOf(OpenAgentColors.Parchment, Color(0xFFE8E4DA))
        }
    )

    @Composable
    fun primaryButtonGradient(): Brush = Brush.linearGradient(
        colors = listOf(OpenAgentColors.EmberGold, OpenAgentColors.EmberGoldDim)
    )
}
