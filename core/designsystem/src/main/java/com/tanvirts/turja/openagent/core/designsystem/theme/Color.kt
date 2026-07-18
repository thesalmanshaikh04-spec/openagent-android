package com.tanvirts.turja.openagent.core.designsystem.theme

import androidx.compose.ui.graphics.Color

/**
 * OpenAgent color system — "Atelier Editorial" palette.
 *
 * Design rationale: a warm, sophisticated, magazine-quality scheme built
 * around five core hues provided as the brand palette. Mauve is the hero;
 * cream is the canvas; taupe bridges them. Every surface feels like fine
 * paper rather than cold glass.
 *
 * The palette is intentionally warm end-to-end — even the dark theme uses
 * aubergine-derived backgrounds instead of cold blue-blacks, so the app
 * never feels clinical.
 *
 * Legacy aliases (EmberGold, TealGlow, SoftViolet, …) are preserved as
 * deprecated redirects so existing call sites keep working. New code
 * should prefer the semantic names (MauveDeep, MauveMid, Taupe, …).
 */
object OpenAgentColors {

    // ── Brand palette (the five provided hues) ────────────────────────────
    /** Deep mauve — the hero color. Primary brand, CTAs, key accents. */
    val MauveDeep = Color(0xFF8D6B94)

    /** Medium mauve — gradient partner, secondary actions, hover states. */
    val MauveMid = Color(0xFFB185A7)

    /** Warm taupe — bridge neutral, tertiary surfaces, subtle accents. */
    val Taupe = Color(0xFFC3A29E)

    /** Warm cream — elevated cards, surfaces, "paper" feel. */
    val Cream = Color(0xFFE8DBC5)

    /** Off-white — the canvas. App background, base layer. */
    val Paper = Color(0xFFFFF4E9)

    // ── Derived ink (text colors) ─────────────────────────────────────────
    /**
     * Deep aubergine — primary text on light surfaces. Derived by darkening
     * MauveDeep; warm rather than cold black, like ink on cream paper.
     */
    val InkAubergine = Color(0xFF2D1F33)

    /** Secondary text — muted aubergine for body copy on cream. */
    val InkMuted = Color(0xFF5C4A61)

    /** Tertiary text — for metadata, timestamps, hints. */
    val InkFaint = Color(0xFF8A7A8E)

    // ── Dark theme surfaces (warm darks — no cold blues) ──────────────────
    /** Background for dark theme — very deep aubergine. */
    val InkBlack = Color(0xFF1F1521)

    /** Elevated surface for dark theme — slightly lifted aubergine. */
    val CarbonSurface = Color(0xFF2D2230)

    /** Higher elevated surface — for cards, sheets, dialogs. */
    val SlateElevated = Color(0xFF3D2E40)

    /** Subtle elevation — for dividers, rails, faint borders. */
    val StormGray = Color(0xFF4A3A4D)

    // ── Functional accents (harmonize with mauve, not fight it) ───────────
    /**
     * Success — muted sage. Complements mauve on the colour wheel; reads
     * as "positive" without the cold brightness of Material green.
     */
    val SageLeaf = Color(0xFF7A9B7E)

    /** Success dim — for containers, backgrounds, muted states. */
    val SageLeafDim = Color(0xFF5C7A60)

    /**
     * Error — warm terracotta. A red that sits next to mauve without
     * clashing; feels earthy rather than alarming.
     */
    val Terracotta = Color(0xFFC5654D)

    /** Error dim — for containers. */
    val TerracottaDim = Color(0xFF9A4D3A)

    /**
     * Warning — warm amber. Pulls the gold-family hue forward without
     * becoming aggressive neon.
     */
    val Amber = Color(0xFFD4A574)

    // ── Neutrals (warm-tinted, never pure gray) ───────────────────────────
    /** Off-white with a faint mauve tint — for dark-theme text. */
    val FrostWhite = Color(0xFFF5EDF1)

    /** Muted mauve-silver — secondary dark-theme text. */
    val MistSilver = Color(0xFFC8BCC4)

    /** Warm ash — disabled states, faint borders on dark theme. */
    val AshGray = Color(0xFF9C8E96)

    /** Iron gray — strong borders, dividers. */
    val IronGray = Color(0xFF6B5E6A)

    // ── Alias names (backwards compatibility) ─────────────────────────────
    // These redirect legacy call sites to the new palette. They are
    // intentionally re-mapped to maintain visual hierarchy while shifting
    // the overall aesthetic to "Atelier Editorial".
    @Deprecated("Use MauveDeep", ReplaceWith("MauveDeep"))
    val EmberGold: Color get() = MauveDeep

    @Deprecated("Use MauveMid", ReplaceWith("MauveMid"))
    val EmberGoldBright: Color get() = MauveMid

    @Deprecated("Use MauveDeep darkened; for primaryContainer in dark theme use MauveDeep",
        ReplaceWith("MauveDeep"))
    val EmberGoldDim: Color get() = Color(0xFF6B4F70)

    @Deprecated("Use Taupe or SageLeaf for success states", ReplaceWith("Taupe"))
    val TealGlow: Color get() = Taupe

    @Deprecated("Use darker taupe", ReplaceWith("Color(0xFF9A827B)"))
    val TealGlowDim: Color get() = Color(0xFF9A827B)

    @Deprecated("Use MauveMid", ReplaceWith("MauveMid"))
    val SoftViolet: Color get() = MauveMid

    @Deprecated("Use MauveDeep", ReplaceWith("MauveDeep"))
    val SoftVioletDim: Color get() = MauveDeep

    @Deprecated("Use Terracotta", ReplaceWith("Terracotta"))
    val RustRed: Color get() = Terracotta

    @Deprecated("Use TerracottaDim", ReplaceWith("TerracottaDim"))
    val RustRedDim: Color get() = TerracottaDim

    @Deprecated("Use Paper", ReplaceWith("Paper"))
    val WarmCream: Color get() = Paper

    @Deprecated("Use Cream", ReplaceWith("Cream"))
    val Parchment: Color get() = Cream

    @Deprecated("Use InkAubergine", ReplaceWith("InkAubergine"))
    val DeepNavy: Color get() = InkAubergine

    @Deprecated("Use InkBlack", ReplaceWith("InkBlack"))
    val ObsidianBlack: Color get() = InkBlack

    // ── Gradient stops ────────────────────────────────────────────────────
    /** Light surface gradient — subtle paper warmth, top to bottom. */
    val SurfaceGradientStart = Paper
    val SurfaceGradientEnd = Cream

    /** Dark surface gradient — deep aubergine, top to bottom. */
    val DarkSurfaceGradientStart = InkBlack
    val DarkSurfaceGradientEnd = Color(0xFF15101A)

    /** Mauve radial accent — soft glow for hero areas. */
    val MauveRadialCenter = Color(0x268D6B94)   // 15% opacity
    val MauveRadialEdge = Color(0x008D6B94)
}

// ────────────────────────────────────────────────────────────────────────────
// Material 3 color schemes
// ────────────────────────────────────────────────────────────────────────────

/**
 * Light theme — "Editorial Paper".
 *
 * Cream canvas with mauve ink. Feels like reading a beautifully printed
 * magazine in warm afternoon light.
 */
val LightColorScheme = androidx.compose.material3.lightColorScheme(
    primary = OpenAgentColors.MauveDeep,
    onPrimary = OpenAgentColors.Paper,
    primaryContainer = OpenAgentColors.MauveMid,
    onPrimaryContainer = OpenAgentColors.Paper,
    secondary = OpenAgentColors.MauveMid,
    onSecondary = OpenAgentColors.Paper,
    secondaryContainer = OpenAgentColors.MauveDeep,
    onSecondaryContainer = OpenAgentColors.Paper,
    tertiary = OpenAgentColors.Taupe,
    onTertiary = OpenAgentColors.InkAubergine,
    tertiaryContainer = OpenAgentColors.Cream,
    onTertiaryContainer = OpenAgentColors.InkAubergine,
    error = OpenAgentColors.Terracotta,
    onError = OpenAgentColors.Paper,
    errorContainer = OpenAgentColors.TerracottaDim,
    onErrorContainer = OpenAgentColors.Paper,
    background = OpenAgentColors.Paper,
    onBackground = OpenAgentColors.InkAubergine,
    surface = OpenAgentColors.Cream,
    onSurface = OpenAgentColors.InkAubergine,
    surfaceVariant = OpenAgentColors.Cream,
    onSurfaceVariant = OpenAgentColors.InkMuted,
    outline = OpenAgentColors.Taupe,
    outlineVariant = OpenAgentColors.MauveMid.copy(alpha = 0.3f),
    inverseSurface = OpenAgentColors.InkAubergine,
    inverseOnSurface = OpenAgentColors.Paper,
    inversePrimary = OpenAgentColors.MauveMid,
    surfaceTint = OpenAgentColors.MauveDeep,
    scrim = OpenAgentColors.InkBlack,
)

/**
 * Dark theme — "Midnight Atelier".
 *
 * Deep aubergine backgrounds with cream text and mauve accents. Warm dark
 * — never cold. Like candlelight in a wood-panelled library.
 */
val DarkColorScheme = androidx.compose.material3.darkColorScheme(
    primary = OpenAgentColors.MauveMid,
    onPrimary = OpenAgentColors.InkAubergine,
    primaryContainer = OpenAgentColors.MauveDeep,
    onPrimaryContainer = OpenAgentColors.Paper,
    secondary = OpenAgentColors.MauveMid,
    onSecondary = OpenAgentColors.InkAubergine,
    secondaryContainer = OpenAgentColors.MauveDeep,
    onSecondaryContainer = OpenAgentColors.Paper,
    tertiary = OpenAgentColors.Taupe,
    onTertiary = OpenAgentColors.InkAubergine,
    tertiaryContainer = OpenAgentColors.StormGray,
    onTertiaryContainer = OpenAgentColors.FrostWhite,
    error = OpenAgentColors.Terracotta,
    onError = OpenAgentColors.Paper,
    errorContainer = OpenAgentColors.TerracottaDim,
    onErrorContainer = OpenAgentColors.Paper,
    background = OpenAgentColors.InkBlack,
    onBackground = OpenAgentColors.FrostWhite,
    surface = OpenAgentColors.CarbonSurface,
    onSurface = OpenAgentColors.FrostWhite,
    surfaceVariant = OpenAgentColors.SlateElevated,
    onSurfaceVariant = OpenAgentColors.MistSilver,
    outline = OpenAgentColors.IronGray,
    outlineVariant = OpenAgentColors.StormGray,
    inverseSurface = OpenAgentColors.Paper,
    inverseOnSurface = OpenAgentColors.InkAubergine,
    inversePrimary = OpenAgentColors.MauveDeep,
    surfaceTint = OpenAgentColors.MauveMid,
    scrim = OpenAgentColors.InkBlack,
)
