package com.zaxe.builder

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zaxe.builder.core.designsystem.*
import com.zaxe.builder.feature.chat.*
import com.zaxe.builder.feature.editor.*
import com.zaxe.builder.feature.engine.*
import com.zaxe.builder.feature.narrator.*
import com.zaxe.builder.feature.preview.*
import com.zaxe.builder.feature.radar.*
import com.zaxe.builder.feature.projects.*
import com.zaxe.builder.feature.router.*
import com.zaxe.builder.feature.build.*
import kotlinx.coroutines.launch
import java.io.File

class MainActivity : ComponentActivity() {
    private val viewModel by lazy { BuilderViewModel(application) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ZaxeBuilderTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val uiState by viewModel.uiState.collectAsState()
                    if (uiState.activeEditingFile != null) {
                        LiquidCodeEditorScreen(
                            file = uiState.activeEditingFile!!,
                            onSaveSuccess = { fileName ->
                                viewModel.attachTextFile(fileName, uiState.activeEditingFile!!.readText())
                            },
                            onAskAgent = { prompt ->
                                viewModel.updateInputText(prompt)
                                viewModel.setActiveEditingFile(null)
                            },
                            onClose = { viewModel.setActiveEditingFile(null) }
                        )
                    } else {
                        MainWorkspacePager()
                    }
                }
            }
        }
    }

    @OptIn(ExperimentalFoundationApi::class)
    @Composable
    fun MainWorkspacePager() {
        val pagerState = rememberPagerState(pageCount = { 3 })
        val coroutineScope = rememberCoroutineScope()

        HorizontalPager(state = pagerState, modifier = Modifier.fillMaxSize()) { page ->
            when (page) {
                0 -> AiTokenRadarScreen(
                    onImportGateway = { gatewayUrl ->
                        viewModel.updateInputText("import $gatewayUrl")
                    }
                )
                1 -> ChatAndEngineScreen(
                    onSwitchToPreview = {
                        coroutineScope.launch { pagerState.animateScrollToPage(2) }
                    }
                )
                2 -> VirtualPhonePreviewScreen(
                    browserInspector = viewModel.browserInspector,
                    onAutoFixErrors = { errors ->
                        viewModel.updateInputText("Fix console errors: ${errors.joinToString("; ")}")
                        coroutineScope.launch { pagerState.animateScrollToPage(0) }
                        viewModel.sendMessage()
                    }
                )
            }
        }
    }

    @Composable
    fun ChatAndEngineScreen(onSwitchToPreview: () -> Unit) {
        val uiState by viewModel.uiState.collectAsState()
        val narratorState by viewModel.narratorEngine.state.collectAsState()
        val subagentTasks by viewModel.swarmManager.tasks.collectAsState()

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(ZaxeObsidian, ZaxeSurfaceDark)
                    )
                )
                .padding(12.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .imePadding(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // LIQUID GLASS TOP BAR - DE-CLUTTERED: ONLY 4 ELEMENTS
                GlassTopBarDeCluttered(
                    currentProject = uiState.currentProject,
                    onProjectSelected = { viewModel.setProject(it) },
                    onToolsClick = { viewModel.toggleSettingsSheet() }
                )

                // Live Telemetry HUD with Compact Daily Pool Pill
                LiveTelemetryHUD(telemetry = uiState.telemetry)

                // Live Narrator HUD
                LiveNarratorHUD(
                    state = narratorState,
                    onPauseClick = { viewModel.pauseExecution() },
                    onResumeClick = { viewModel.resumeExecution() }
                )

                // Gemini-style Chat Stream
                Box(modifier = Modifier.weight(1f)) {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(bottom = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(uiState.messages) { message ->
                            MessageBubble(message = message)
                        }
                    }
                }

                // Live Agent Ticker
                LiveAgentTicker(
                    statusText = uiState.tickerStatus,
                    onClick = { viewModel.toggleTerminalDrawer() }
                )

                // Floating Composer with Smart Action Pill
                FloatingComposer(
                    inputText = uiState.inputText,
                    onInputChanged = { viewModel.updateInputText(it) },
                    onSend = { viewModel.sendMessage() },
                    currentEffort = uiState.effortLevel,
                    onEffortSelect = { viewModel.setEffortLevel(it) },
                    safetyMode = uiState.safetyMode,
                    onSafetyToggle = { viewModel.toggleSafetyMode() },
                    onAttachClick = {
                        viewModel.attachTextFile("New code snippet", "")
                    },
                    onVideoBlueprintClick = { viewModel.toggleVideoBlueprint() }
                )
            }

            // Floating Voice Mascot / Orb
            FloatingVoiceCompanion(
                agentState = narratorState.agentState,
                onLongPressVoiceStart = {
                    viewModel.narratorEngine.updateStep("Listening for voice command...", AgentState.EXECUTING_TOOLS)
                },
                onTapStatus = {
                    viewModel.speakProgressStatus()
                }
            )

            // Terminal Drawer Modal
            if (uiState.isTerminalDrawerOpen) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.5f))
                        .clickable { viewModel.toggleTerminalDrawer() },
                    contentAlignment = Alignment.BottomCenter
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .fillMaxHeight(0.5f)
                            .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                    ) {
                        TerminalDrawerContent(
                            logs = uiState.terminalLogs,
                            onClear = { viewModel.clearTerminalLogs() }
                        )
                    }
                }
            }

            // Settings Sheet Modal
            if (uiState.isSettingsSheetOpen) {
                RouterSettingsSheet(onDismiss = { viewModel.toggleSettingsSheet() })
            }

            // Build Sheet Modal
            if (uiState.isBuildSheetOpen) {
                BuildPipelineSheet(onDismiss = { viewModel.toggleBuildSheet() })
            }

            // MCP Sheet Modal
            if (uiState.isMcpSheetOpen) {
                McpStoreSheet(onDismiss = { viewModel.toggleMcpSheet() })
            }

            // Architect Plan Sheet Modal
            if (uiState.isArchitectSheetOpen) {
                ArchitectPlanSheet(
                    phases = uiState.architectPhases,
                    onExecuteAll = {
                        viewModel.narratorEngine.updateStep("Executing autonomous architecture phases...", AgentState.EXECUTING_TOOLS)
                    },
                    onDismiss = { viewModel.toggleArchitectSheet() }
                )
            }

            // Knowledge Base Sheet Modal
            if (uiState.isKnowledgeBaseOpen) {
                KnowledgeBaseSheet(
                    projectName = uiState.currentProject,
                    onDismiss = { viewModel.toggleKnowledgeBase() }
                )
            }

            // File Explorer Sheet Modal
            if (uiState.isFileExplorerOpen) {
                ProjectFileExplorerSheet(
                    rootDir = File(applicationContext.filesDir, "projects/${uiState.currentProject}"),
                    onFileSelected = { file ->
                        viewModel.setActiveEditingFile(file)
                    },
                    onDismiss = { viewModel.toggleFileExplorer() }
                )
            }

            // Git Control Sheet Modal
            if (uiState.isGitControlOpen) {
                GitControlSheet(
                    linuxManager = viewModel.linuxManager,
                    onDismiss = { viewModel.toggleGitControl() }
                )
            }

            // Video Blueprint Sheet Modal
            if (uiState.isVideoBlueprintOpen) {
                VideoBlueprintSheet(
                    onDismiss = { viewModel.toggleVideoBlueprint() },
                    onBuildBlueprint = { blueprint ->
                        viewModel.generateBlueprintForIdea(blueprint)
                    }
                )
            }
        }
    }
}

// DE-CLUTTERED TOP BAR: ONLY 4 ELEMENTS
@Composable
fun GlassTopBarDeCluttered(
    currentProject: String,
    onProjectSelected: (String) -> Unit,
    onToolsClick: () -> Unit
) {
    var showToolsMenu by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(ZaxeCardDark.copy(alpha = 0.9f))
            .border(BorderStroke(1.dp, ZaxeGlassBorder), RoundedCornerShape(12.dp))
            .padding(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Project Selector
            Box {
                GlassPill(text = "$currentProject ▾", isSelected = true) {
                    showToolsMenu = true
                }
                DropdownMenu(expanded = showToolsMenu, onDismissRequest = { showToolsMenu = false }) {
                    DropdownMenuItem(text = { Text("ZaxeBuilder") }, onClick = { onProjectSelected("ZaxeBuilder"); showToolsMenu = false })
                    DropdownMenuItem(text = { Text("NairaOS") }, onClick = { onProjectSelected("NairaOS"); showToolsMenu = false })
                    DropdownMenuItem(text = { Text("TermuxBridgeCore") }, onClick = { onProjectSelected("TermuxBridgeCore"); showToolsMenu = false })
                }
            }

            // Live Pool / Speed Mini-Pill
            GlassPill(
                text = "Pool: 420M • 145 tok/s",
                isSelected = true
            )

            // Contextual Smart Action Pill
            GlassPill(text = "Build APK ▶", isSelected = true, onClick = {})

            // Tools overflow
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(ZaxeSurfaceDark)
                    .clickable { showToolsMenu = true },
                contentAlignment = Alignment.Center
            ) {
                Text(text = "⚙️", fontSize = 14.sp)
            }
        }
    }
}

@Composable
fun MessageBubble(message: ChatMessage) {
    val isUser = message.sender is MessageSender.User
    val bgColor = if (isUser) ZaxeCardDark.copy(alpha = 0.8f) else ZaxeSurfaceDark.copy(alpha = 0.9f)
    val borderColor = if (isUser) ZaxeAccentCyan.copy(alpha = 0.5f) else ZaxeGlassBorder

    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        containerColor = bgColor,
        borderColor = borderColor
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = if (isUser) "You" else "ZaxeBot Conductor",
                style = MaterialTheme.typography.labelSmall,
                color = if (isUser) ZaxeAccentCyan else ZaxeAccentEmerald
            )
            Text(
                text = message.text,
                style = MaterialTheme.typography.bodyMedium,
                color = ZaxeTextPrimary
            )
            if (message.toolCalls.isNotEmpty()) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.padding(top = 4.dp)
                ) {
                    message.toolCalls.forEach { tool ->
                        GlassPill(text = "⚡ $tool", isSelected = false)
                    }
                }
            }
        }
    }
}

@Composable
fun FloatingComposer(
    inputText: String,
    onInputChanged: (String) -> Unit,
    onSend: () -> Unit,
    currentEffort: EffortLevel,
    onEffortSelect: (EffortLevel) -> Unit,
    safetyMode: ExecutionSafetyMode,
    onSafetyToggle: () -> Unit,
    onAttachClick: () -> Unit,
    onVideoBlueprintClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(ZaxeCardDark.copy(alpha = 0.95f))
            .border(BorderStroke(1.dp, ZaxeGlassBorder), RoundedCornerShape(20.dp))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                EffortLevel.entries.forEach { level ->
                    GlassPill(
                        text = level.label,
                        isSelected = currentEffort == level,
                        onClick = { onEffortSelect(level) }
                    )
                }
            }
            GlassPill(
                text = safetyMode.name,
                isSelected = safetyMode == ExecutionSafetyMode.TURBO,
                onClick = onSafetyToggle
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            GlassPill(text = "+", isSelected = false, onClick = onAttachClick)
            GlassPill(text = "🎥", isSelected = false, onClick = onVideoBlueprintClick)

            OutlinedTextField(
                value = inputText,
                onValueChange = onInputChanged,
                placeholder = { Text("Ask @file, /plan, /video, /kb (Swipe left -> Radar)", color = ZaxeTextSecondary) },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = ZaxeAccentCyan,
                    unfocusedBorderColor = ZaxeGlassBorder,
                    focusedContainerColor = ZaxeSurfaceDark,
                    unfocusedContainerColor = ZaxeSurfaceDark
                ),
                maxLines = 4
            )

            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(ZaxeAccentCyan)
                    .clickable(onClick = onSend),
                contentAlignment = Alignment.Center
            ) {
                Text(text = "↑", color = Color.White, fontSize = 20.sp)
            }
        }
    }
}
