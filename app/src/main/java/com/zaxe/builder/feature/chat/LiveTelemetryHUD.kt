package com.zaxe.builder.feature.chat

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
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
import com.zaxe.builder.feature.router.TokenTelemetry

@Composable
fun LiveTelemetryHUD(telemetry: TokenTelemetry) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(ZaxeCardDark.copy(alpha = 0.85f))
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(text = "⏱️ ${telemetry.elapsedMs}ms", style = MaterialTheme.typography.labelSmall, color = ZaxeAccentCyan)
                Text(text = "⚡ ${telemetry.tokensPerSec} tok/s", style = MaterialTheme.typography.labelSmall, color = ZaxeAccentEmerald)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(text = "Ctx: ${telemetry.contextUsed / 1000}K/${telemetry.contextMax / 1000}K", style = MaterialTheme.typography.labelSmall, color = ZaxeTextSecondary)
                Text(text = "Pool: ${telemetry.monthlyFreePoolTotal / 1000000}M/d • ${telemetry.sessionTokensSpent / 1000}K used", style = MaterialTheme.typography.labelSmall, color = ZaxeAccentAmber)
            }
        }
    }
}
