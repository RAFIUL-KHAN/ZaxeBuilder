package com.zaxe.builder.feature.preview

import android.annotation.SuppressLint
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.viewinterop.AndroidView
import com.zaxe.builder.core.designsystem.*

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun VirtualPhonePreviewScreen(
    browserInspector: BrowserSubagentInspector,
    onAutoFixErrors: (List<String>) -> Unit
) {
    var viewportMode by remember { mutableStateOf("Phone") } // Phone or Desktop
    var previewUrl by remember { mutableStateOf("http://127.0.0.1:8080") }
    val errors by browserInspector.consoleErrors.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ZaxeObsidian)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Preview Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Virtual Phone Studio & Browser Subagent",
                style = MaterialTheme.typography.headlineMedium,
                fontSize = 16.sp
            )
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                GlassPill(text = "Phone", isSelected = viewportMode == "Phone") { viewportMode = "Phone" }
                GlassPill(text = "Desktop", isSelected = viewportMode == "Desktop") { viewportMode = "Desktop" }
            }
        }

        // URL & Auto-Fix Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = previewUrl, style = MaterialTheme.typography.labelSmall, color = ZaxeAccentCyan)
            if (errors.isNotEmpty()) {
                GlassPill(
                    text = "Auto-Fix ${errors.size} Console Errors ⚡",
                    isSelected = true,
                    onClick = { onAutoFixErrors(errors) }
                )
            }
        }

        // Titanium Device Bezel Frame
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(if (viewportMode == "Phone") 0.78f else 1f)
                    .clip(RoundedCornerShape(28.dp))
                    .background(ZaxeCardDark)
                    .border(BorderStroke(3.dp, ZaxeGlassBorder), RoundedCornerShape(28.dp))
                    .padding(12.dp)
            ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    // Simulated Compose / Web Preview container
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(Color(0xFF0A0C0E)),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Text(
                                text = "ZaxeBuilder Live Preview Sandbox",
                                style = MaterialTheme.typography.labelSmall,
                                color = ZaxeAccentEmerald
                            )
                            Text(
                                text = "Viewport: $viewportMode Mode • WebView & Compose Renderer Active",
                                style = MaterialTheme.typography.bodyMedium,
                                color = ZaxeTextSecondary,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }
        }
    }
}
