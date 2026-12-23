package com.zaxe.builder.feature.projects

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zaxe.builder.core.designsystem.*
import com.zaxe.builder.feature.engine.EmbeddedLinuxManager
import kotlinx.coroutines.launch

@Composable
fun GitControlSheet(
    linuxManager: EmbeddedLinuxManager,
    onDismiss: () -> Unit
) {
    var gitStatusResult by remember { mutableStateOf("Ready to inspect git status...") }
    val scope = rememberCoroutineScope()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ZaxeObsidian.copy(alpha = 0.95f))
            .padding(20.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Git Workspace Control",
                    style = MaterialTheme.typography.headlineMedium,
                    fontSize = 18.sp
                )
                Text(
                    text = "Close",
                    style = MaterialTheme.typography.labelSmall,
                    color = ZaxeAccentCyan,
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .clickable(onClick = onDismiss)
                        .padding(8.dp)
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(ZaxeCardDark)
                    .padding(16.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(text = gitStatusResult, style = MaterialTheme.typography.bodyMedium, color = ZaxeTextPrimary, fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        GlassPill(
                            text = "git status",
                            isSelected = true,
                            onClick = {
                                kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.IO).launch {
                                    val (_, out) = linuxManager.runCommand("git status")
                                    gitStatusResult = out.ifBlank { "Clean working tree." }
                                }
                            }
                        )
                        GlassPill(
                            text = "git log",
                            isSelected = false,
                            onClick = {
                                kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.IO).launch {
                                    val (_, out) = linuxManager.runCommand("git log --oneline -n 10")
                                    gitStatusResult = out.ifBlank { "No commits yet." }
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}
