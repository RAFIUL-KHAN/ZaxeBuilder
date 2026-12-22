package com.zaxe.builder.feature.projects

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zaxe.builder.core.designsystem.*

data class DiffCardItem(
    val filePath: String,
    val diffContent: String,
    val additions: Int,
    val deletions: Int
)

@Composable
fun VisualDiffCard(
    diff: DiffCardItem,
    onApprove: () -> Unit,
    onRevert: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(ZaxeCardDark.copy(alpha = 0.9f))
            .border(BorderStroke(1.dp, ZaxeGlassBorder), RoundedCornerShape(16.dp))
            .padding(14.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = diff.filePath,
                    style = MaterialTheme.typography.labelSmall,
                    color = ZaxeAccentCyan
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("+${diff.additions}", color = ZaxeAccentEmerald, fontSize = 12.sp)
                    Text("-${diff.deletions}", color = Color(0xFFEF4444), fontSize = 12.sp)
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xFF06080A))
                    .padding(10.dp)
            ) {
                Text(
                    text = diff.diffContent,
                    fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                    fontSize = 11.sp,
                    color = ZaxeTextSecondary
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                GlassPill(text = "Revert (Swipe Left)", isSelected = false, onClick = onRevert)
                Spacer(modifier = Modifier.width(8.dp))
                GlassPill(text = "Approve (Swipe Right)", isSelected = true, onClick = onApprove)
            }
        }
    }
}
