package com.tanvirts.turja.openagent.ui.theme

import androidx.compose.runtime.Composable
import com.tanvirts.turja.openagent.core.designsystem.theme.OpenAgentTheme

@Composable
fun OpenAgentTheme(
    content: @Composable () -> Unit
) {
    OpenAgentTheme {
        content()
    }
}
