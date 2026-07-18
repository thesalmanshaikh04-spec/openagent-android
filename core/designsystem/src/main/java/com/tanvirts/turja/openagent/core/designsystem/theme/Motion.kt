package com.tanvirts.turja.openagent.core.designsystem.theme

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.tween

/**
 * Standardised motion tokens — every animation in OpenAgent should pull
 * durations and easings from here so the app feels coherent.
 *
 * Inspired by Material 3 motion defaults but tuned slightly faster
 * (M3's "emphasised" easing at 300ms feels sluggish on mid-range Android
 * hardware). These values target 90-120fps on a Pixel 6a-class device.
 *
 * Added in Phase 8.
 */
object OpenAgentMotion {

    object Durations {
        const val Instant = 0
        const val Quick = 100      // hover states, ripple fades
        const val Short = 200      // chips, icon swaps
        const val Medium = 300     // cards, sheet slides
        const val Long = 500       // hero transitions, screen swaps
        const val XLong = 800      // rare — onboarding-style intros
    }

    object Easings {
        val EmphasisedDecelerate: Easing =
            CubicBezierEasing(0.05f, 0.7f, 0.1f, 1.0f)
        val EmphasisedAccelerate: Easing =
            CubicBezierEasing(0.3f, 0.0f, 0.8f, 0.15f)
        val Emphasised: Easing =
            CubicBezierEasing(0.2f, 0.0f, 0.0f, 1.0f)
        val Linear: Easing = Easing { it }
    }

    object Specs {
        fun <T> quick(): FiniteAnimationSpec<T> = tween(
            durationMillis = Durations.Quick,
            easing = Easings.EmphasisedAccelerate,
        )
        fun <T> short(): FiniteAnimationSpec<T> = tween(
            durationMillis = Durations.Short,
            easing = Easings.Emphasised,
        )
        fun <T> medium(): FiniteAnimationSpec<T> = tween(
            durationMillis = Durations.Medium,
            easing = Easings.Emphasised,
        )
        fun <T> long(): FiniteAnimationSpec<T> = tween(
            durationMillis = Durations.Long,
            easing = Easings.EmphasisedDecelerate,
        )
    }
}
