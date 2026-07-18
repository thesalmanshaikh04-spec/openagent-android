package com.tanvirts.turja.openagent.core.designsystem.component

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.tanvirts.turja.openagent.core.designsystem.theme.ComponentShapes

@Composable
fun VoiceWaveform(
    amplitudes: List<Float>,
    modifier: Modifier = Modifier,
    isPlaying: Boolean = false,
    activeIndex: Int = -1,
    barColor: Color = Color.Unspecified,
    activeBarColor: Color = Color.Unspecified,
    barWidth: Dp = 3.dp,
    barGap: Dp = 2.dp,
    barMinHeight: Dp = 4.dp,
    barMaxHeight: Dp = 32.dp,
) {
    val infiniteTransition = rememberInfiniteTransition(label = "waveform")
    val playPulse by infiniteTransition.animateFloat(
        initialValue = 0.85f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(500),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "play_pulse",
    )

    val resolvedBarColor = if (barColor != Color.Unspecified) barColor
    else com.tanvirts.turja.openagent.core.designsystem.theme.OpenAgentColors.MauveMid
    val resolvedActiveColor = if (activeBarColor != Color.Unspecified) activeBarColor
    else com.tanvirts.turja.openagent.core.designsystem.theme.OpenAgentColors.MauveDeep

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(barGap),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        amplitudes.forEachIndexed { index, amplitude ->
            val isActive = index <= activeIndex && activeIndex >= 0
            val barColorResolved = if (isActive) resolvedActiveColor else resolvedBarColor
            val heightScale = if (isPlaying && isActive) playPulse else 1f
            val barHeight = barMinHeight + (barMaxHeight - barMinHeight) * amplitude.coerceIn(0f, 1f) * heightScale

            Box(
                modifier = Modifier
                    .size(width = barWidth, height = barHeight)
                    .clip(ComponentShapes.WaveformBarShape)
                    .background(barColorResolved),
            )
        }
    }
}

@Composable
fun VoiceWaveformStatic(
    modifier: Modifier = Modifier,
    barCount: Int = 40,
    barColor: Color = Color.Unspecified,
    barWidth: Dp = 3.dp,
    barGap: Dp = 2.dp,
) {
    val resolvedColor = if (barColor != Color.Unspecified) barColor
    else com.tanvirts.turja.openagent.core.designsystem.theme.OpenAgentColors.MauveMid
    val sampleAmplitudes = List(barCount) { index ->
        val x = index.toFloat() / barCount
        (0.3f + 0.7f * Math.sin(x * Math.PI * 3.0).toFloat() * Math.random().toFloat() * 0.5f + 0.3f)
            .coerceIn(0.1f, 1f)
    }
    VoiceWaveform(
        amplitudes = sampleAmplitudes,
        modifier = modifier,
        barColor = resolvedColor,
        barWidth = barWidth,
        barGap = barGap,
    )
}
