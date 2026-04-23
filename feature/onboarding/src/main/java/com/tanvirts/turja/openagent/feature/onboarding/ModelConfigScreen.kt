package com.tanvirts.turja.openagent.feature.onboarding

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.tanvirts.turja.openagent.core.designsystem.theme.OpenAgentColors

@Composable
fun ModelConfigScreen(
    modelId: String,
    temperature: Float,
    topP: Float,
    maxTokens: Int,
    supportsStreaming: Boolean,
    onModelIdChanged: (String) -> Unit,
    onTemperatureChanged: (Float) -> Unit,
    onTopPChanged: (Float) -> Unit,
    onMaxTokensChanged: (Int) -> Unit,
    onSupportsStreamingChanged: (Boolean) -> Unit,
    onNext: () -> Unit,
    onBack: () -> Unit,
    isProcessing: Boolean,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 24.dp)
                .verticalScroll(rememberScrollState()),
        ) {
            Spacer(Modifier.height(16.dp))

            Text(
                text = "Model Configuration",
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onBackground,
            )

            Spacer(Modifier.height(8.dp))

            Text(
                text = "Customize the default model behavior. You can change these later in settings.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Spacer(Modifier.height(24.dp))

            OutlinedTextField(
                value = modelId,
                onValueChange = onModelIdChanged,
                label = { Text("Model ID") },
                placeholder = { Text("e.g., gpt-4o") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = OpenAgentColors.EmberGold,
                    focusedLabelColor = OpenAgentColors.EmberGold,
                    cursorColor = OpenAgentColors.EmberGold,
                ),
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(Modifier.height(24.dp))

            Text(
                text = "Temperature: ${String.format("%.1f", temperature)}",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Medium),
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = "Lower = focused, Higher = creative",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Slider(
                value = temperature,
                onValueChange = onTemperatureChanged,
                valueRange = 0f..2f,
                steps = 19,
                colors = SliderDefaults.colors(
                    thumbColor = OpenAgentColors.EmberGold,
                    activeTrackColor = OpenAgentColors.EmberGold,
                    inactiveTrackColor = OpenAgentColors.StormGray,
                ),
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(Modifier.height(16.dp))

            Text(
                text = "Top P: ${String.format("%.1f", topP)}",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Medium),
                color = MaterialTheme.colorScheme.onSurface,
            )
            Slider(
                value = topP,
                onValueChange = onTopPChanged,
                valueRange = 0f..1f,
                steps = 9,
                colors = SliderDefaults.colors(
                    thumbColor = OpenAgentColors.TealGlow,
                    activeTrackColor = OpenAgentColors.TealGlow,
                    inactiveTrackColor = OpenAgentColors.StormGray,
                ),
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(Modifier.height(16.dp))

            OutlinedTextField(
                value = maxTokens.toString(),
                onValueChange = { value ->
                    value.toIntOrNull()?.let { onMaxTokensChanged(it.coerceIn(1, 128000)) }
                },
                label = { Text("Max Tokens") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = OpenAgentColors.EmberGold,
                    focusedLabelColor = OpenAgentColors.EmberGold,
                    cursorColor = OpenAgentColors.EmberGold,
                ),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(Modifier.height(16.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Streaming",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Medium),
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "Show responses as they generate",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Switch(
                    checked = supportsStreaming,
                    onCheckedChange = onSupportsStreamingChanged,
                    colors = SwitchDefaults.colors(
                        checkedTrackColor = OpenAgentColors.EmberGold,
                        checkedThumbColor = OpenAgentColors.DeepNavy,
                    ),
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 24.dp),
        ) {
            OutlinedButton(
                onClick = onBack,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp),
            ) {
                Text(text = "Back", style = MaterialTheme.typography.labelLarge)
            }

            Spacer(Modifier.size(12.dp))

            Button(
                onClick = onNext,
                enabled = modelId.isNotBlank() && !isProcessing,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = OpenAgentColors.EmberGold,
                    contentColor = OpenAgentColors.DeepNavy,
                    disabledContainerColor = OpenAgentColors.EmberGold.copy(alpha = 0.3f),
                    disabledContentColor = OpenAgentColors.DeepNavy.copy(alpha = 0.5f),
                ),
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp),
            ) {
                Text(
                    text = "Complete Setup",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                )
            }
        }
    }
}
