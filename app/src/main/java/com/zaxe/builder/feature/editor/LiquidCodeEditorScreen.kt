package com.zaxe.builder.feature.editor

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zaxe.builder.core.designsystem.*
import com.zaxe.builder.core.rules.AutoHooksEngine
import java.io.File

@Composable
fun LiquidCodeEditorScreen(
    file: File,
    onSaveSuccess: (String) -> Unit,
    onAskAgent: (String) -> Unit,
    onClose: () -> Unit
) {
    var content by remember { mutableStateOf(if (file.exists()) file.readText() else "") }
    var statusMessage by remember { mutableStateOf("") }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ZaxeObsidian)
            .padding(16.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = file.name,
                    style = MaterialTheme.typography.headlineMedium,
                    fontSize = 16.sp,
                    color = ZaxeAccentCyan
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    GlassPill(text = "Ask Agent", isSelected = false) {
                        onAskAgent("Analyze and improve @${file.name}")
                    }
                    GlassPill(text = "Save", isSelected = true) {
                        val hookRes = AutoHooksEngine.runHooks(file.absolutePath, content)
                        if (hookRes.first) {
                            file.writeText(content)
                            statusMessage = "✅ Saved & verified via Auto-Hooks"
                            onSaveSuccess(file.name)
                        } else {
                            statusMessage = "❌ ${hookRes.second}"
                        }
                    }
                    GlassPill(text = "Close", isSelected = false, onClick = onClose)
                }
            }

            if (statusMessage.isNotBlank()) {
                Text(text = statusMessage, style = MaterialTheme.typography.labelSmall, color = ZaxeAccentAmber)
            }

            OutlinedTextField(
                value = content,
                onValueChange = { content = it },
                textStyle = TextStyle(fontFamily = FontFamily.Monospace, fontSize = 13.sp, color = ZaxeTextPrimary),
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            )
        }
    }
}
