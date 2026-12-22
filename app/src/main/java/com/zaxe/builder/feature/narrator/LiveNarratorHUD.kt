package com.zaxe.builder.feature.narrator

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zaxe.builder.core.designsystem.*

@Composable
fun LiveNarratorHUD(
    state: NarratorState,
    onPauseClick: () -> Unit,
    onResumeClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(ZaxeCardDark.copy(alpha = 0.9f))
            .padding(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(if (state.isPaused) ZaxeAccentAmber else ZaxeAccentEmerald)
                )
                Column {
                    Text(
                        text = "Live Narrator: ${state.agentState.name}",
                        style = MaterialTheme.typography.labelSmall,
                        color = ZaxeAccentCyan
                    )
                    Text(
                        text = state.currentStepDescription,
                        style = MaterialTheme.typography.bodyMedium,
                        fontSize = 12.sp,
                        color = ZaxeTextSecondary
                    )
                }
            }

            GlassPill(
                text = if (state.isPaused) "Resume" else "Pause",
                isSelected = state.isPaused,
                onClick = {
                    if (state.isPaused) onResumeClick() else onPauseClick()
                }
            )
        }
    }
}
