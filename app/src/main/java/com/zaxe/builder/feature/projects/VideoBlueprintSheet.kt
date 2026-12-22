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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zaxe.builder.core.designsystem.*
import kotlinx.coroutines.launch

@Composable
fun VideoBlueprintSheet(
    onDismiss: () -> Unit,
    onBuildBlueprint: (String) -> Unit
) {
    var urlInput by remember { mutableStateOf("") }
    var extractionResult by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()
    val engine = remember { VideoToBlueprintEngine() }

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
                    text = "YouTube / App Link -> Blueprint Pipeline",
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

            OutlinedTextField(
                value = urlInput,
                onValueChange = { urlInput = it },
                placeholder = { Text("Paste YouTube URL or Web Link...") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )

            GlassPill(
                text = "Extract Master Blueprint",
                isSelected = true,
                onClick = {
                    if (urlInput.isNotBlank()) {
                        scope.launch {
                            extractionResult = engine.extractBlueprintFromUrl(urlInput)
                        }
                    }
                }
            )

            if (extractionResult.isNotBlank()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(ZaxeCardDark)
                        .padding(14.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(text = extractionResult, style = MaterialTheme.typography.bodyMedium, color = ZaxeTextPrimary)
                        Spacer(modifier = Modifier.height(8.dp))
                        GlassPill(
                            text = "🚀 Build This App",
                            isSelected = true,
                            onClick = {
                                onBuildBlueprint(extractionResult)
                                onDismiss()
                            }
                        )
                    }
                }
            }
        }
    }
}
