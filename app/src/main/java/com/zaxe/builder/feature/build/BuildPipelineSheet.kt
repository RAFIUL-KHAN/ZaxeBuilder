package com.zaxe.builder.feature.build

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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zaxe.builder.core.designsystem.*
import com.zaxe.builder.feature.engine.EmbeddedLinuxManager
import kotlinx.coroutines.launch

@Composable
fun BuildPipelineSheet(
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val buildEngine = remember { GitHubBuildEngine(context) }
    val linuxManager = remember { EmbeddedLinuxManager(context) }
    val webDeployManager = remember { WebDeployManager(linuxManager) }

    var pipelineStatus by remember { mutableStateOf("Ready to build signed APK or deploy web live.") }
    var progressVal by remember { mutableStateOf(0) }
    var isRunning by remember { mutableStateOf(false) }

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
                    text = "GitHub Actions Build & Live Web Deploy",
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
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(text = pipelineStatus, style = MaterialTheme.typography.bodyMedium, color = ZaxeTextPrimary)
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        GlassPill(
                            text = if (isRunning) "Building ($progressVal%)..." else "🚀 Build APK & Lock",
                            isSelected = true,
                            onClick = {
                                if (!isRunning) {
                                    isRunning = true
                                    scope.launch {
                                        buildEngine.executeBuildPipeline { step, pct ->
                                            pipelineStatus = step
                                            progressVal = pct
                                        }
                                        isRunning = false
                                    }
                                }
                            }
                        )
                        GlassPill(
                            text = "🌐 Deploy Web Live",
                            isSelected = false,
                            onClick = {
                                scope.launch {
                                    pipelineStatus = "Deploying web app..."
                                    val url = webDeployManager.deployWebLive("ZaxeBuilder")
                                    pipelineStatus = url
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}
