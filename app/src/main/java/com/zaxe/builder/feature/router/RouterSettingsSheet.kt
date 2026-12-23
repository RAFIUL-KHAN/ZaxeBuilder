package com.zaxe.builder.feature.router

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zaxe.builder.core.designsystem.*
import com.zaxe.builder.feature.engine.EmbeddedLinuxManager
import com.zaxe.builder.feature.engine.EngineSetupGuard
import com.zaxe.builder.feature.engine.WirelessAdbManager
import kotlinx.coroutines.launch

@Composable
fun RouterSettingsSheet(
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val storage = remember { KeyPoolStorage(context) }
    val router = remember { SuperTokenRouterEngine(context) }
    val linuxManager = remember { EmbeddedLinuxManager(context) }

    var selectedTab by remember { mutableStateOf(0) }
    var apiKeyInput by remember { mutableStateOf("") }
    var customBaseUrl by remember { mutableStateOf("") }
    var customApiKey by remember { mutableStateOf("") }
    var testResultText by remember { mutableStateOf("") }
    var doctorStatus by remember { mutableStateOf(mapOf<String, Boolean>()) }
    var bootstrapProgress by remember { mutableStateOf("") }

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
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Zaxe Router & Engine Settings",
                    style = MaterialTheme.typography.headlineMedium,
                    fontSize = 18.sp
                )
                Text(
                    text = "Done",
                    style = MaterialTheme.typography.labelSmall,
                    color = ZaxeAccentCyan,
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .clickable(onClick = onDismiss)
                        .padding(8.dp)
                )
            }

            // Tabs
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                GlassPill(text = "Key Pools", isSelected = selectedTab == 0) { selectedTab = 0 }
                GlassPill(text = "Custom Gateway", isSelected = selectedTab == 1) { selectedTab = 1 }
                GlassPill(text = "Linux Engine", isSelected = selectedTab == 2) { selectedTab = 2 }
            }

            Spacer(modifier = Modifier.height(8.dp))

            when (selectedTab) {
                0 -> {
                    // Key Pools Tab
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("Bulk Import / Add API Keys (Google, Groq, OpenRouter, etc.)", style = MaterialTheme.typography.bodyMedium)
                        TextField(
                            value = apiKeyInput,
                            onValueChange = { apiKeyInput = it },
                            label = { Text("Paste API Keys (one per line)") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(120.dp),
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = ZaxeSurfaceDark,
                                unfocusedContainerColor = ZaxeSurfaceDark
                            )
                        )
                        Button(
                            onClick = {
                                val keys = apiKeyInput.lines().filter { it.isNotBlank() }.mapIndexed { idx, line ->
                                    ApiKeyEntry(
                                        id = "key_$idx",
                                        providerId = "custom",
                                        maskedKey = line.take(6) + "...",
                                        rawKey = line.trim()
                                    )
                                }
                                storage.saveKeys(keys)
                                testResultText = "Saved ${keys.size} keys successfully."
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = ZaxeAccentCyan)
                        ) {
                            Text("Save Key Pool", color = Color.White)
                        }
                        if (testResultText.isNotBlank()) {
                            Text(testResultText, color = ZaxeAccentEmerald, fontSize = 12.sp)
                        }
                    }
                }
                1 -> {
                    // Custom Gateway Tab
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("Configure Viral / OpenAI Compatible Gateway", style = MaterialTheme.typography.bodyMedium)
                        TextField(
                            value = customBaseUrl,
                            onValueChange = { customBaseUrl = it },
                            label = { Text("Base URL (e.g. https://api.groq.com/openai/v1)") },
                            modifier = Modifier.fillMaxWidth(),
                            colors = TextFieldDefaults.colors(focusedContainerColor = ZaxeSurfaceDark, unfocusedContainerColor = ZaxeSurfaceDark)
                        )
                        TextField(
                            value = customApiKey,
                            onValueChange = { customApiKey = it },
                            label = { Text("API Key") },
                            modifier = Modifier.fillMaxWidth(),
                            colors = TextFieldDefaults.colors(focusedContainerColor = ZaxeSurfaceDark, unfocusedContainerColor = ZaxeSurfaceDark)
                        )
                        Button(
                            onClick = {
                                scope.launch {
                                    val gateway = CustomGatewayConfig(
                                        name = "Custom Gateway",
                                        baseUrl = customBaseUrl,
                                        apiKey = customApiKey
                                    )
                                    val (success, latency) = router.testConnection(gateway)
                                    val updated = gateway.copy(isHealthy = success, lastLatencyMs = latency)
                                    storage.saveCustomGateway(updated)
                                    testResultText = if (success) "Connected successfully! Latency: ${latency}ms" else "Connection failed."
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = ZaxeAccentCyan)
                        ) {
                            Text("Fetch Models & Test Connection", color = Color.White)
                        }
                        if (testResultText.isNotBlank()) {
                            Text(testResultText, color = ZaxeAccentEmerald, fontSize = 12.sp)
                        }
                    }
                }
                2 -> {
                    // Linux Engine Tab
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("Hidden Embedded Linux Runtime & Toolchain", style = MaterialTheme.typography.bodyMedium)
                        if (bootstrapProgress.isNotBlank()) {
                            Text(bootstrapProgress, color = ZaxeAccentAmber, fontSize = 12.sp)
                        }
                        Button(
                            onClick = {
                                scope.launch {
                                    bootstrapProgress = "Starting bootstrap..."
                                    linuxManager.bootstrapEngine { pct, msg ->
                                        bootstrapProgress = "$msg ($pct%)"
                                    }
                                    doctorStatus = linuxManager.doctorCheck()
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = ZaxeAccentEmerald)
                        ) {
                            Text("Setup / Update Engine Runtime", color = Color.White)
                        }
                        Button(
                            onClick = {
                                val guard = EngineSetupGuard(context)
                                val snap = guard.exportSnapshot()
                                bootstrapProgress = if (snap != null) "✅ Snapshot exported to ${snap.absolutePath}" else "❌ Failed to export snapshot."
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = ZaxeSurfaceDark)
                        ) {
                            Text("Export / Restore Engine Snapshot", color = ZaxeTextPrimary)
                        }
                        if (doctorStatus.isNotEmpty()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(ZaxeCardDark)
                                    .padding(12.dp)
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    doctorStatus.forEach { (k, v) ->
                                        Text("$k: ${if (v) "✅ PASS" else "❌ FAIL"}", fontFamily = FontFamily.Monospace, fontSize = 12.sp, color = ZaxeTextSecondary)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
