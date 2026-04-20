package com.tanvirts.turja.openagent.core.designsystem.preview

import androidx.compose.ui.tooling.preview.Preview

@Preview(name = "Phone - Light", showBackground = true, backgroundColor = 0xFFFAF8F4)
@Preview(name = "Phone - Dark", showBackground = true, backgroundColor = 0xFF0F0F13)
annotation class ComponentPreview

@Preview(name = "Phone - Light", showBackground = true, backgroundColor = 0xFFFAF8F4, widthDp = 360)
@Preview(name = "Phone - Dark", showBackground = true, backgroundColor = 0xFF0F0F13, widthDp = 360)
annotation class ComponentPreviewCompact

@Preview(name = "Phone - Light", showBackground = true, backgroundColor = 0xFFFAF8F4, widthDp = 360, heightDp = 800)
@Preview(name = "Phone - Dark", showBackground = true, backgroundColor = 0xFF0F0F13, widthDp = 360, heightDp = 800)
annotation class ScreenPreview

@Preview(name = "Light", showBackground = true, backgroundColor = 0xFFFAF8F4, group = "Light")
@Preview(name = "Dark", showBackground = true, backgroundColor = 0xFF0F0F13, group = "Dark")
@Preview(name = "Large Font", showBackground = true, backgroundColor = 0xFFFAF8F4, fontScale = 1.5f, group = "Accessibility")
annotation class AccessibilityPreview
