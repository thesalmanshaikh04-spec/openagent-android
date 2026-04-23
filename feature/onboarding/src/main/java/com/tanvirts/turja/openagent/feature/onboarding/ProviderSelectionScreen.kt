package com.tanvirts.turja.openagent.feature.onboarding

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Api
import androidx.compose.material.icons.outlined.CloudQueue
import androidx.compose.material.icons.outlined.Dns
import androidx.compose.material.icons.outlined.ElectricBolt
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.tanvirts.turja.openagent.core.common.model.ProviderType
import com.tanvirts.turja.openagent.core.designsystem.theme.OpenAgentColors

private data class ProviderOption(
    val type: ProviderType,
    val displayName: String,
    val description: String,
    val icon: ImageVector,
)

private val providerOptions = listOf(
    ProviderOption(
        type = ProviderType.OPENAI,
        displayName = "OpenAI",
        description = "GPT-4o, GPT-4o Mini, o1",
        icon = Icons.Outlined.ElectricBolt,
    ),
    ProviderOption(
        type = ProviderType.ANTHROPIC,
        displayName = "Anthropic",
        description = "Claude Sonnet, Haiku, Opus",
        icon = Icons.Outlined.CloudQueue,
    ),
    ProviderOption(
        type = ProviderType.GEMINI,
        displayName = "Gemini",
        description = "Gemini 2.0 Flash, Pro",
        icon = Icons.Outlined.AutoAwesome,
    ),
    ProviderOption(
        type = ProviderType.OLLAMA,
        displayName = "Ollama",
        description = "Local models, no API key",
        icon = Icons.Outlined.Dns,
    ),
    ProviderOption(
        type = ProviderType.CUSTOM_REST,
        displayName = "Custom REST",
        description = "Any OpenAI-compatible API",
        icon = Icons.Outlined.Api,
    ),
)

@Composable
fun ProviderSelectionScreen(
    selectedProvider: ProviderType?,
    onProviderSelected: (ProviderType) -> Unit,
    onNext: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 24.dp),
    ) {
        Spacer(Modifier.height(16.dp))

        Text(
            text = "Choose Your Provider",
            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onBackground,
        )

        Spacer(Modifier.height(8.dp))

        Text(
            text = "Select an AI provider to get started. You can add more later.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Spacer(Modifier.height(24.dp))

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.weight(1f),
        ) {
            items(providerOptions, key = { it.type.name }) { option ->
                ProviderCard(
                    option = option,
                    isSelected = selectedProvider == option.type,
                    onClick = { onProviderSelected(option.type) },
                )
            }
        }

        Spacer(Modifier.height(16.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            OutlinedButton(
                onClick = onBack,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.weight(1f).height(50.dp),
            ) {
                Text(text = "Back", style = MaterialTheme.typography.labelLarge)
            }

            Button(
                onClick = onNext,
                enabled = selectedProvider != null,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = OpenAgentColors.EmberGold,
                    contentColor = OpenAgentColors.DeepNavy,
                    disabledContainerColor = OpenAgentColors.EmberGold.copy(alpha = 0.3f),
                    disabledContentColor = OpenAgentColors.DeepNavy.copy(alpha = 0.5f),
                ),
                modifier = Modifier.weight(1f).height(50.dp),
            ) {
                Text(
                    text = "Continue",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                )
            }
        }
    }
}

@Composable
private fun ProviderCard(
    option: ProviderOption,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val backgroundColor by animateColorAsState(
        targetValue = if (isSelected) {
            OpenAgentColors.EmberGold.copy(alpha = 0.1f)
        } else {
            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        },
        animationSpec = tween(200),
        label = "card_bg",
    )

    val borderColor by animateColorAsState(
        targetValue = if (isSelected) {
            OpenAgentColors.EmberGold
        } else {
            MaterialTheme.colorScheme.outlineVariant
        },
        animationSpec = tween(200),
        label = "card_border",
    )

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(backgroundColor)
            .border(
                width = if (isSelected) 2.dp else 1.dp,
                color = borderColor,
                shape = RoundedCornerShape(16.dp),
            )
            .clickable(onClick = onClick)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(
                    if (isSelected) {
                        OpenAgentColors.EmberGold.copy(alpha = 0.2f)
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant
                    }
                ),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = option.icon,
                contentDescription = null,
                modifier = Modifier.size(24.dp),
                tint = if (isSelected) OpenAgentColors.EmberGold else MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        Spacer(Modifier.height(12.dp))

        Text(
            text = option.displayName,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
            color = if (isSelected) OpenAgentColors.EmberGold else MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
        )

        Spacer(Modifier.height(4.dp))

        Text(
            text = option.description,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            lineHeight = MaterialTheme.typography.labelSmall.lineHeight * 1.3,
        )
    }
}
