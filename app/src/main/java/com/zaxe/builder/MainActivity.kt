package com.zaxe.builder

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.sp
import com.zaxe.builder.core.designsystem.LiquidGlassSurface
import com.zaxe.builder.core.designsystem.ZaxeAccentCyan
import com.zaxe.builder.core.designsystem.ZaxeAccentEmerald
import com.zaxe.builder.core.designsystem.ZaxeCardDark
import com.zaxe.builder.core.designsystem.ZaxeGlassBorder
import com.zaxe.builder.core.designsystem.ZaxeObsidian
import com.zaxe.builder.core.designsystem.ZaxeSurfaceDark
import com.zaxe.builder.feature.chat.ChatMessage
import com.zaxe.builder.feature.chat.BuilderViewModel
import com.zaxe.builder.feature.chat.MessageSender
import com.zaxe.builder.feature.chat.EffortLevel
import com.zaxe.builder.feature.engine.LiveAgentTicker
import com.zaxe.builder.feature.engine.TerminalDrawerContent
import com.zaxe.builder.feature.engine.TerminalDrawerContent
import com.zaxe.builder.feature.chat.ChatState

class MainActivity : ComponentActivity() {
    private val viewModel: BuilderViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ZaxeBuilderTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    ChatAndEngineScreen()
                }
            }
        }
    }

    @Composable
    fun ChatAndEngineScreen() {
        val uiState by remember { mutableStateOf(viewModel.uiState) }
        val chatViewModel = remember { BuilderViewModel() }

        // Sync ViewModel state with UI state
        LaunchedEffect(uiState) {
            uiState = chatViewModel.uiState.value
        }

        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Liquid Glass Top Bar
                LiquidGlassSurface.GlassTopBar(
                    projectSelector = { selectedProject ->
                        chatViewModel.setProject(selectedProject)
                    },
                    agentMode = "Auto-Rotate",
                    onSettingsClick = {
                        // Placeholder for Phase 2 Router/Keys/Engine settings sheet
                        // This will be implemented in Phase 2
                    },
                    onAgentModeClick = {
                        // Toggle agent mode or open agent settings
                    }
                )

                // Gemini-style Chat Stream
                ChatMessageList(
                    messages = uiState.messages,
                    onSendMessage = { chatViewModel.sendMessage() }
                )

                // Floating Composer with Effort Lock & Dev Mode
                FloatingComposer(
                    inputText = uiState.inputText,
                    onSend = { chatViewModel.sendMessage() },
                    onClear = { chatViewModel.clearTerminalLogs() },
                    onEffortSelect = { level ->
                        chatViewModel.setEffortLevel(level)
                    },
                    onDevModeToggle = { chatViewModel.toggleDevMode() }
                )

                // Live Agent Ticker
                LiveAgentTicker(
                    statusText = uiState.tickerStatus,
                    onClick = {
                        // Tapping ticker might show more details or toggle drawer
                    }
                )

                // Terminal Drawer (hidden by default, shown when ticker or drawer button is clicked)
                if (uiState.isTerminalDrawerOpen) {
                    TerminalDrawerContent(
                        logs = uiState.terminalLogs,
                        onClear = { chatViewModel.clearTerminalLogs() }
                    )
                }
            }
        }
    }
}

// Liquid Glass Top Bar Component
@Composable
fun LiquidGlassSurface.GlassTopBar(
    projectSelector: (String) -> Unit,
    agentMode: String,
    onSettingsClick: () -> Unit,
    onAgentModeClick: () -> Unit
) {
    // Project Selector Pill
    val projectPill = LiquidGlassSurface.GlassPill(
        text = "Project: ZaxeBuilder",
        isSelected = true,
        onClick = {
            // Show dropdown sheet for project selection
            val projects = listOf("ZaxeBuilder", "NairaOS", "TermuxBridgeCore", "+ New Project")
            // In a real implementation, this would be a proper dropdown sheet
            // For now, we'll just simulate selecting "ZaxeBuilder"
            projectSelector("ZaxeBuilder")
        }
    )

    // Agent Mode Badge
    val agentModeBadge = LiquidGlassSurface.GlassPill(
        text = "Auto-Rotate",
        isSelected = true,
        onClick = onAgentModeClick
    )

    // Settings Icon
    val settingsIcon = Box(
        modifier = Modifier
            .size(24.dp)
            .clickable(onClick = onSettingsClick)
    ) {
        Text(
            text = "⚙️",
            fontSize = 16.sp,
            color = ZaxeAccentCyan
        )
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(ZaxeCardDark.copy(alpha = 0.9f))
            .padding(16.dp),
        contentAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            projectPill
            Spacer(modifier = Modifier.width(16.dp))
            agentModeBadge
            Spacer(modifier = Modifier.width(16.dp))
            settingsIcon
        }
    }
}

// Gemini-style Chat Stream
@Composable
fun ChatMessageList(
    messages: List<ChatMessage>,
    onSendMessage: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(messages) { message ->
            MessageBubble(
                message = message,
                onSendMessage = onSendMessage
            )
        }
    }
}

// Message Bubble Component with Liquid Glass styling
@Composable
fun MessageBubble(
    message: ChatMessage,
    onSendMessage: () -> Unit
) {
    val isUser = message.sender is MessageSender.User
    val isAgent = message.sender is MessageSender.Agent

    val bgColor = if (isUser) ZaxeCardDark.copy(alpha = 0.8f) else ZaxeSurfaceDark.copy(alpha = 0.9f)
    val textColor = if (isUser) ZaxeTextPrimary else ZaxeTextSecondary
    val borderColor = if (isUser) ZaxeAccentCyan else ZaxeGlassBorder

    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .border(BorderStroke(1.dp, borderColor))
            .padding(12.dp),
        containerColor = bgColor,
        borderColor = borderColor
    ) {
        if (isUser) {
            // User message - compact bubble
            Text(
                text = message.text,
                style = MaterialTheme.typography.bodyMedium,
                color = textColor,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onSendMessage() }
            )
        } else {
            // Agent message - clean bubble with tool call pills
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = message.text,
                    style = MaterialTheme.typography.bodyMedium,
                    color = textColor,
                    modifier = Modifier.padding(vertical = 4.dp)
                )

                if (message.toolCalls.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Tool call pills
                        message.toolCalls.forEach { toolCall ->
                            LiquidGlassSurface.GlassPill(
                                text = toolCall,
                                isSelected = false,
                                modifier = Modifier
                                    .size(60.dp)
                                    .wrapContentWidth()
                                    .padding(2.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

// Floating Composer with Effort Lock & Dev Mode
@Composable
fun FloatingComposer(
    inputText: String,
    onSend: () -> Unit,
    onClear: () -> Unit,
    onEffortSelect: (EffortLevel) -> Unit,
    onDevModeToggle: () -> Unit
) {
    val composerState = remember { mutableStateOf("") }
    val effortLevel = remember { EffortLevel.HIGH } // Default to High

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(ZaxeCardDark.copy(alpha = 0.95f))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Effort Lock Pill
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Effort:", fontSize = 12.sp, color = ZaxeTextSecondary)
            Spacer(modifier = Modifier.width(4.dp))
            Text(effortLevel.label, fontSize = 12.sp, color = ZaxeTextSecondary)
            Spacer(modifier = Modifier.width(8.dp))
            TextButton(
                onClick = { onEffortSelect(EffortLevel.LOW) },
                modifier = Modifier.size(30.dp)
            ) {
                Text("Low", fontSize = 12.sp, color = ZaxeAccentCyan)
            }
            Spacer(modifier = Modifier.width(4.dp))
            TextButton(
                onClick = { onEffortSelect(EffortLevel.MEDIUM) },
                modifier = Modifier.size(30.dp)
            ) {
                Text("Med", fontSize = 12.sp, color = ZaxeAccentCyan)
            }
            Spacer(modifier = Modifier.width(4.dp))
            TextButton(
                onClick = { onEffortSelect(EffortLevel.HIGH) },
                modifier = Modifier.size(30.dp)
            ) {
                Text("High", fontSize = 12.sp, color = ZaxeAccentCyan)
            }
        }

        // Input area
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(ZaxeSurfaceDark.copy(alpha = 0.9f)),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextField(
                value = composerState.value,
                onValueChange = { composerState.value = it },
                label = { Text("Enter code or query...") },
                modifier = Modifier
                    .weight(1f)
                    .padding(8.dp),
                colors = TextFieldDefaults.textFieldColors(
                    containerColor = ZaxeSurfaceDark.copy(alpha = 0.8f),
                    focusedIndicatorColor = ZaxeAccentCyan
                )
            )
            Spacer(modifier = Modifier.width(8.dp))
            TextButton(
                onClick = onSend,
                modifier = Modifier.size(36.dp),
                colors = TextButtonDefaults.buttonColors(
                    containerColor = ZaxeAccentCyan,
                    contentColor = Color.White
                ),
                enabled = composerState.value.isNotBlank(),
                onClick = {
                    // Voice-to-Code mic icon would be here in real implementation
                    onSend()
                }
            ) {
                Text("Send", fontSize = 14.sp, color = Color.White)
            }
        }
    }
}

// Live Agent Ticker Component
@Composable
fun LiveAgentTicker(
    statusText: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(ZaxeCardDark.copy(alpha = 0.9f))
            .padding(8.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.clickable(onClick = onClick)
    ) {
        Box(
            modifier = Modifier
                .width(8.dp)
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(ZaxeAccentEmerald)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = statusText,
            style = MaterialTheme.typography.bodyMedium,
            color = ZaxeTextSecondary,
            fontSize = 13.sp
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = "Terminal ↗",
            style = MaterialTheme.typography.labelSmall,
            color = ZaxeAccentCyan,
            modifier = Modifier.clickable(onClick = onClick)
        )
    }
}

// Terminal Drawer Component
@Composable
fun TerminalDrawerContent(
    logs: List<String>,
    onClear: () -> Unit
) {
    ModalBottomSheet(
        sheetState = rememberModalBottomSheetState(
            initialValue = ModalBottomSheetValue(1f),
            minValue = 0.2f,
            maxValue = 1f,
            defaultValue = 1f
        ),
        onDismissRequest = { /* Close drawer */ }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(ZaxeCardDark)
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalArrangement(Arrangement.SpaceBetween)
                    .verticalAlignment(Alignment.CenterVertically)
            ) {
                Text(
                    text = "Zaxe Terminal & Engine Logs",
                    style = MaterialTheme.typography.headlineMedium,
                    fontSize = 16.sp
                )
                Text(
                    text = "Clear",
                    style = MaterialTheme.typography.labelSmall,
                    color = ZaxeAccentCyan,
                    modifier = Modifier
                        .clickable(onClick = onClear)
                        .padding(8.dp)
                        .clip(RoundedCornerShape(6.dp))
                )
            }
            Spacer(modifier = Modifier.height(12.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF06080A))
                    .padding(12.dp)
            ) {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    items(logs) { log ->
                        Text(
                            text = log,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 12.sp,
                            color = ZaxeTextSecondary
                        )
                    }
                }
            }
        }
    }
}