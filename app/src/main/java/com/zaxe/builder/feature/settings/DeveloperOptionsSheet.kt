package com.zaxe.builder.feature.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zaxe.builder.core.designsystem.*

@Composable
fun DeveloperOptionsSheet(
    preferencesManager: WorkspacePreferencesManager,
    onDismiss: () -> Unit
) {
    val prefs by preferencesManager.state.collectAsState()
    var systemPrompt by remember { mutableStateOf(\"You are ZaxeBuilder, an expert zero-AI-slop native Android IDE assistant.\") }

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
                    text = \"Deep Developer Options & System Prompt\",
                    style = MaterialTheme.typography.headlineMedium,
                    fontSize = 18.sp
                )
                Text(
                    text = \"Close\",
                    style = MaterialTheme.typography.labelSmall,
                    color = ZaxeAccentCyan,
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .clickable(onClick = onDismiss)
                        .padding(8.dp)
                )
            }

            Text(text = \"Master System Prompt Editor\", style = MaterialTheme.typography.labelSmall, color = ZaxeAccentCyan)
            OutlinedTextField(
                value = systemPrompt,
                onValueChange = { systemPrompt = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp),
                shape = RoundedCornerShape(12.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = \"Shizuku Pro Automation (Tier 2 Watchdog)\", style = MaterialTheme.typography.bodyMedium, color = ZaxeTextPrimary)
                GlassPill(
                    text = if (prefs.shizukuAutomationEnabled) \"ENABLED\" else \"DISABLED\",
                    isSelected = prefs.shizukuAutomationEnabled,
                    onClick = { preferencesManager.toggleShizuku(!prefs.shizukuAutomationEnabled) }
                )
            }

            GlassPill(
                text = \"Save Developer Preferences\",
                isSelected = true,
                onClick = onDismiss
            )
        }
    }
}
