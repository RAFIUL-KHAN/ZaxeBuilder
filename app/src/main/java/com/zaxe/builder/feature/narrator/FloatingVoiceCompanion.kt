package com.zaxe.builder.feature.narrator

import androidx.compose.foundation.background
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zaxe.builder.core.designsystem.*
import kotlin.math.roundToInt

@Composable
fun FloatingVoiceCompanion(
    agentState: AgentState,
    onLongPressVoiceStart: () -> Unit,
    onTapStatus: () -> Unit
) {
    var offsetX by remember { mutableStateOf(20f) }
    var offsetY by remember { mutableStateOf(300f) }

    val glowColor = when (agentState) {
        AgentState.IDLE -> ZaxeAccentCyan
        AgentState.THINKING -> ZaxeAccentAmber
        AgentState.EXECUTING_TOOLS -> ZaxeAccentEmerald
        AgentState.PAUSED -> Color(0xFFEF4444)
        AgentState.COMPLETED -> ZaxeAccentEmerald
    }

    Box(
        modifier = Modifier
            .offset { IntOffset(offsetX.roundToInt(), offsetY.roundToInt()) }
            .size(64.dp)
            .clip(CircleShape)
            .background(ZaxeCardDark)
            .border(BorderStroke(2.dp, glowColor), CircleShape)
            .pointerInput(Unit) {
                detectDragGestures { change, dragAmount ->
                    change.consume()
                    offsetX += dragAmount.x
                    offsetY += dragAmount.y
                }
            }
            .pointerInput(Unit) {
                detectTapGestures(
                    onTap = { onTapStatus() },
                    onLongPress = { onLongPressVoiceStart() }
                )
            },
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(text = "🤖", fontSize = 24.sp)
        }
    }
}
