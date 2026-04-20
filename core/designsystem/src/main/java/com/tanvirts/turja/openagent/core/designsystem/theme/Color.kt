package com.tanvirts.turja.openagent.core.designsystem.theme

import androidx.compose.ui.graphics.Color

object OpenAgentColors {
    val ObsidianBlack = Color(0xFF0F0F13)
    val CarbonSurface = Color(0xFF1A1A22)
    val SlateElevated = Color(0xFF24243A)
    val StormGray = Color(0xFF2E2E48)
    val EmberGold = Color(0xFFE8A838)
    val EmberGoldDim = Color(0xFFC48A20)
    val EmberGoldBright = Color(0xFFF4C458)
    val TealGlow = Color(0xFF38B5A0)
    val TealGlowDim = Color(0xFF2A8E7C)
    val SoftViolet = Color(0xFFC47AFF)
    val SoftVioletDim = Color(0xFF9B5FD4)
    val FrostWhite = Color(0xFFE8E6F0)
    val MistSilver = Color(0xFFC8C6D4)
    val AshGray = Color(0xFF9896A8)
    val IronGray = Color(0xFF686678)
    val RustRed = Color(0xFFFF6B6B)
    val RustRedDim = Color(0xFFCC5555)
    val WarmCream = Color(0xFFFAF8F4)
    val Parchment = Color(0xFFF0EDE6)
    val DeepNavy = Color(0xFF141428)
    val InkBlack = Color(0xFF0A0A10)

    val SurfaceGradientStart = Color(0xFF1A1A2E)
    val SurfaceGradientEnd = Color(0xFF16213E)
    val AmberRadialCenter = Color(0x1AE8A838)
    val AmberRadialEdge = Color(0x00E8A838)
}

val LightColorScheme = androidx.compose.material3.lightColorScheme(
    primary = OpenAgentColors.EmberGold,
    onPrimary = OpenAgentColors.DeepNavy,
    primaryContainer = OpenAgentColors.EmberGoldBright,
    onPrimaryContainer = OpenAgentColors.InkBlack,
    secondary = OpenAgentColors.TealGlow,
    onSecondary = OpenAgentColors.DeepNavy,
    secondaryContainer = OpenAgentColors.TealGlowDim,
    onSecondaryContainer = OpenAgentColors.FrostWhite,
    tertiary = OpenAgentColors.SoftViolet,
    onTertiary = OpenAgentColors.DeepNavy,
    tertiaryContainer = OpenAgentColors.SoftVioletDim,
    onTertiaryContainer = OpenAgentColors.FrostWhite,
    error = OpenAgentColors.RustRed,
    onError = OpenAgentColors.FrostWhite,
    errorContainer = OpenAgentColors.RustRedDim,
    onErrorContainer = OpenAgentColors.FrostWhite,
    background = OpenAgentColors.WarmCream,
    onBackground = OpenAgentColors.DeepNavy,
    surface = OpenAgentColors.Parchment,
    onSurface = OpenAgentColors.DeepNavy,
    surfaceVariant = Color(0xFFE8E4DA),
    onSurfaceVariant = OpenAgentColors.IronGray,
    outline = OpenAgentColors.AshGray,
    outlineVariant = Color(0xFFD0CCC2),
    inverseSurface = OpenAgentColors.CarbonSurface,
    inverseOnSurface = OpenAgentColors.FrostWhite,
    inversePrimary = OpenAgentColors.EmberGold,
    surfaceTint = OpenAgentColors.EmberGold,
)

val DarkColorScheme = androidx.compose.material3.darkColorScheme(
    primary = OpenAgentColors.EmberGold,
    onPrimary = OpenAgentColors.DeepNavy,
    primaryContainer = OpenAgentColors.EmberGoldDim,
    onPrimaryContainer = OpenAgentColors.EmberGoldBright,
    secondary = OpenAgentColors.TealGlow,
    onSecondary = OpenAgentColors.DeepNavy,
    secondaryContainer = OpenAgentColors.TealGlowDim,
    onSecondaryContainer = OpenAgentColors.TealGlow,
    tertiary = OpenAgentColors.SoftViolet,
    onTertiary = OpenAgentColors.DeepNavy,
    tertiaryContainer = OpenAgentColors.SoftVioletDim,
    onTertiaryContainer = OpenAgentColors.SoftViolet,
    error = OpenAgentColors.RustRed,
    onError = OpenAgentColors.FrostWhite,
    errorContainer = OpenAgentColors.RustRedDim,
    onErrorContainer = OpenAgentColors.FrostWhite,
    background = OpenAgentColors.ObsidianBlack,
    onBackground = OpenAgentColors.FrostWhite,
    surface = OpenAgentColors.CarbonSurface,
    onSurface = OpenAgentColors.FrostWhite,
    surfaceVariant = OpenAgentColors.SlateElevated,
    onSurfaceVariant = OpenAgentColors.MistSilver,
    outline = OpenAgentColors.IronGray,
    outlineVariant = OpenAgentColors.StormGray,
    inverseSurface = OpenAgentColors.WarmCream,
    inverseOnSurface = OpenAgentColors.DeepNavy,
    inversePrimary = OpenAgentColors.EmberGoldDim,
    surfaceTint = OpenAgentColors.EmberGold,
)
