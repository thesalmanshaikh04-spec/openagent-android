package com.tanvirts.turja.openagent.core.designsystem.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

val OpenAgentShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(24.dp),
)

object ComponentShapes {
    val TopBarShape = RoundedCornerShape(bottomStart = 16.dp, bottomEnd = 16.dp)
    val CardShape = RoundedCornerShape(16.dp)
    val ChipShape = RoundedCornerShape(12.dp)
    val DialogShape = RoundedCornerShape(20.dp)
    val MessageUserShape = RoundedCornerShape(
        topStart = 20.dp,
        topEnd = 20.dp,
        bottomStart = 4.dp,
        bottomEnd = 20.dp,
    )
    val MessageAssistantShape = RoundedCornerShape(
        topStart = 20.dp,
        topEnd = 20.dp,
        bottomStart = 20.dp,
        bottomEnd = 4.dp,
    )
    val ToolCallShape = RoundedCornerShape(12.dp)
    val WaveformBarShape = RoundedCornerShape(2.dp)
    val FloatingActionButtonShape = RoundedCornerShape(16.dp)
    val BottomSheetShape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    val SearchBarShape = RoundedCornerShape(28.dp)
}
