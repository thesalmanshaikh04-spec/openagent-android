package com.tanvirts.turja.openagent.feature.onboarding

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material.icons.outlined.VpnKey
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.tanvirts.turja.openagent.core.common.model.ProviderType
import com.tanvirts.turja.openagent.core.designsystem.theme.OpenAgentColors

@Composable
fun ApiKeySetupScreen(
    providerType: ProviderType,
    providerName: String,
    apiKey: String,
    baseUrl: String,
    apiKeyVisible: Boolean,
    onApiKeyChanged: (String) -> Unit,
    onBaseUrlChanged: (String) -> Unit,
    onToggleApiKeyVisibility: () -> Unit,
    onNext: () -> Unit,
    onBack: () -> Unit,
    isOllama: Boolean,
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
            text = if (isOllama) "Configure Ollama" else "API Key Setup",
            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onBackground,
        )

        Spacer(Modifier.height(8.dp))

        Text(
            text = if (isOllama) {
                "Ollama runs locally — no API key needed. Verify the server URL."
            } else {
                "Enter your $providerName API key. It will be encrypted and stored securely on this device."
            },
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Spacer(Modifier.height(32.dp))

        if (!isOllama) {
            OutlinedTextField(
                value = apiKey,
                onValueChange = onApiKeyChanged,
                label = { Text("API Key") },
                placeholder = { Text("sk-...") },
                singleLine = true,
                visualTransformation = if (apiKeyVisible) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = {
                    IconButton(onClick = onToggleApiKeyVisibility) {
                        Icon(
                            imageVector = if (apiKeyVisible) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                            contentDescription = if (apiKeyVisible) "Hide key" else "Show key",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Outlined.VpnKey,
                        contentDescription = null,
                        tint = OpenAgentColors.EmberGold,
                    )
                },
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = OpenAgentColors.EmberGold,
                    focusedLabelColor = OpenAgentColors.EmberGold,
                    cursorColor = OpenAgentColors.EmberGold,
                ),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(Modifier.height(16.dp))
        }

        OutlinedTextField(
            value = baseUrl,
            onValueChange = onBaseUrlChanged,
            label = { Text("Base URL") },
            placeholder = {
                Text(
                    when (providerType) {
                        ProviderType.OPENAI -> "https://api.openai.com/v1"
                        ProviderType.ANTHROPIC -> "https://api.anthropic.com"
                        ProviderType.GEMINI -> "https://generativelanguage.googleapis.com"
                        ProviderType.OLLAMA -> "http://localhost:11434"
                        ProviderType.CUSTOM_REST -> "https://your-api.com/v1"
                    }
                )
            },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = OpenAgentColors.EmberGold,
                focusedLabelColor = OpenAgentColors.EmberGold,
                cursorColor = OpenAgentColors.EmberGold,
            ),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
            modifier = Modifier.fillMaxWidth(),
        )

        Spacer(Modifier.height(12.dp))

        Text(
            text = if (isOllama) {
                "Make sure Ollama is running on this URL before continuing."
            } else {
                "Your API key is encrypted using Android Keystore and never leaves this device."
            },
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Spacer(Modifier.weight(1f))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 24.dp),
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
                enabled = if (isOllama) baseUrl.isNotBlank() else apiKey.isNotBlank() && baseUrl.isNotBlank(),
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
                    text = "Continue",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                )
            }
        }
    }
}
