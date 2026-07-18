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

/**
 * OpenAgent theme — "Atelier Editorial".
 *
 * A warm, sophisticated palette built on mauve and cream. Light theme
 * evokes fine paper; dark theme evokes candlelit wood-panelled library.
 * Status bar and navigation bar are tinted to match the canvas so the
 * system chrome melts into the app.
 */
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
            // Tint system bars to match the canvas — the app feels edge-to-edge.
            window.statusBarColor = colorScheme.background.toArgb()
            window.navigationBarColor = colorScheme.background.toArgb()
            WindowCompat.getInsetsController(window, view).apply {
                // Light status bar icons on the dark theme, dark on light.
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

/**
 * Curated gradient brushes for the Atelier Editorial palette.
 *
 * Every gradient uses the warm mauve-cream family — no cold blues, no
 * generic Material purples. Subtle paper warmth in light mode, deep
 * aubergine depth in dark mode.
 */
object OpenAgentGradients {

    /** App background — subtle top-to-bottom warmth. */
    @Composable
    fun surfaceGradient(): Brush = Brush.linearGradient(
        colors = if (isSystemInDarkTheme()) {
            listOf(
                OpenAgentColors.DarkSurfaceGradientStart,
                OpenAgentColors.DarkSurfaceGradientEnd,
            )
        } else {
            listOf(OpenAgentColors.SurfaceGradientStart, OpenAgentColors.SurfaceGradientEnd)
        }
    )

    /** Mauve radial accent — for hero headers, splash overlays, focus areas. */
    @Composable
    fun mauveRadial(): Brush = Brush.radialGradient(
        colors = listOf(OpenAgentColors.MauveRadialCenter, OpenAgentColors.MauveRadialEdge)
    )

    /** Card surface — subtle elevation warmth. */
    @Composable
    fun cardGradient(): Brush = Brush.linearGradient(
        colors = if (isSystemInDarkTheme()) {
            listOf(OpenAgentColors.CarbonSurface, OpenAgentColors.SlateElevated)
        } else {
            listOf(OpenAgentColors.Cream, OpenAgentColors.MauveMid.copy(alpha = 0.08f))
        }
    )

    /** Primary button gradient — deep-to-medium mauve sweep. */
    @Composable
    fun primaryButtonGradient(): Brush = Brush.linearGradient(
        colors = listOf(OpenAgentColors.MauveDeep, OpenAgentColors.MauveMid)
    )

    /** Hero header gradient — for the research report hero. */
    @Composable
    fun heroGradient(accent: Color = OpenAgentColors.MauveDeep): Brush = Brush.linearGradient(
        colors = if (isSystemInDarkTheme()) {
            listOf(accent.copy(alpha = 0.22f), OpenAgentColors.CarbonSurface)
        } else {
            listOf(accent.copy(alpha = 0.18f), OpenAgentColors.Paper)
        }
    )
}
