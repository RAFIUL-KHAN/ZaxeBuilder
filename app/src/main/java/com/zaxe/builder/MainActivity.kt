package com.zaxe.builder

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import com.zaxe.builder.feature.projects.*
import com.zaxe.builder.feature.router.*
import com.zaxe.builder.feature.build.*
import com.zaxe.builder.feature.preview.*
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
        val pagerState = rememberPagerState(pageCount = { 2 })
        val coroutineScope = rememberCoroutineScope()

        HorizontalPager(state = pagerState, modifier = Modifier.fillMaxSize()) { page ->
            when (page) {
                0 -> ChatAndEngineScreen(
                    onSwitchToPreview = {
                        coroutineScope.launch { pagerState.animateScrollToPage(1) }
                    }
                )
                1 -> VirtualPhonePreviewScreen(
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
                // Liquid Glass Top Bar
                GlassTopBar(
                    currentProject = uiState.currentProject,
                    onProjectSelected = { viewModel.setProject(it) },
                    onSettingsClick = { viewModel.toggleSettingsSheet() },
                    onBuildClick = { viewModel.toggleBuildSheet() },
                    onMcpClick = { viewModel.toggleMcpSheet() },
                    onKbClick = { viewModel.toggleKnowledgeBase() },
                    onFilesClick = { viewModel.toggleFileExplorer() },
                    onGitClick = { viewModel.toggleGitControl() },
                    onPreviewClick = onSwitchToPreview
                )

                // Session Tabs Strip
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    uiState.sessionTabs.forEach { tab ->
                        GlassPill(
                            text = tab,
                            isSelected = uiState.activeSessionTab == tab,
                            onClick = { viewModel.setActiveSessionTab(tab) }
                        )
                    }
                    GlassPill(text = "+ New", isSelected = false) {
                        viewModel.addSessionTab("Session ${uiState.sessionTabs.size + 1}")
                    }
                }

                // Live Telemetry HUD
                LiveTelemetryHUD(telemetry = uiState.telemetry)

                // Live Narrator HUD
                LiveNarratorHUD(
                    state = narratorState,
                    onPauseClick = { viewModel.pauseExecution() },
                    onResumeClick = { viewModel.resumeExecution() }
                )

                // Subagent Swarm Strip if active
                if (subagentTasks.isNotEmpty()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(ZaxeCardDark)
                            .padding(8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        subagentTasks.forEach { task ->
                            GlassPill(text = "${task.roleName}: ${task.status}", isSelected = task.status == "Running") {
                                viewModel.swarmManager.cancelSubagent(task.id)
                            }
                        }
                    }
                }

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

                // Attached items preview chips
                if (uiState.attachedItems.isNotEmpty()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        uiState.attachedItems.forEach { att ->
                            GlassPill(text = "📎 ${att.name}", isSelected = true) {}
                        }
                    }
                }

                // Floating Composer with Effort Lock, Safety Mode, CLI Specialist & + Attachment
                FloatingComposer(
                    inputText = uiState.inputText,
                    onInputChanged = { viewModel.updateInputText(it) },
                    onSend = { viewModel.sendMessage() },
                    currentEffort = uiState.effortLevel,
                    onEffortSelect = { viewModel.setEffortLevel(it) },
                    safetyMode = uiState.safetyMode,
                    onSafetyToggle = { viewModel.toggleSafetyMode() },
                    selectedSpecialist = uiState.selectedSpecialist,
                    onSpecialistSelect = { viewModel.setCliSpecialist(it) },
                    onAttachClick = {
                        // Quick attach sample file
                        viewModel.attachTextFile("MainActivity.kt", "class MainActivity : ComponentActivity() {}")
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

@Composable
fun GlassTopBar(
    currentProject: String,
    onProjectSelected: (String) -> Unit,
    onSettingsClick: () -> Unit,
    onBuildClick: () -> Unit,
    onMcpClick: () -> Unit,
    onKbClick: () -> Unit,
    onFilesClick: () -> Unit,
    onGitClick: () -> Unit,
    onPreviewClick: () -> Unit
) {
    var showMenu by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(ZaxeCardDark.copy(alpha = 0.9f))
            .border(BorderStroke(1.dp, ZaxeGlassBorder), RoundedCornerShape(16.dp))
            .padding(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Box {
                GlassPill(
                    text = "$currentProject ▾",
                    isSelected = true,
                    onClick = { showMenu = true }
                )
                DropdownMenu(
                    expanded = showMenu,
                    onDismissRequest = { showMenu = false }
                ) {
                    DropdownMenuItem(
                        text = { Text("ZaxeBuilder") },
                        onClick = { onProjectSelected("ZaxeBuilder"); showMenu = false }
                    )
                    DropdownMenuItem(
                        text = { Text("NairaOS") },
                        onClick = { onProjectSelected("NairaOS"); showMenu = false }
                    )
                    DropdownMenuItem(
                        text = { Text("TermuxBridgeCore") },
                        onClick = { onProjectSelected("TermuxBridgeCore"); showMenu = false }
                    )
                }
            }

            Row(horizontalArg = Arrangement.spacedBy(4.dp)) {
                GlassPill(text = "Files 📁", isSelected = false, onClick = onFilesClick)
                GlassPill(text = "Git 🔀", isSelected = false, onClick = onGitClick)
                GlassPill(text = "Preview 📱", isSelected = false, onClick = onPreviewClick)
                GlassPill(text = "Build 🚀", isSelected = true, onClick = onBuildClick)
            }

            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(ZaxeSurfaceDark)
                    .clickable(onClick = onSettingsClick),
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
    selectedSpecialist: CliSpecialist,
    onSpecialistSelect: (CliSpecialist) -> Unit,
    onAttachClick: () -> Unit,
    onVideoBlueprintClick: () -> Unit
) {
    var showSpecialistMenu by remember { mutableStateOf(false) }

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
                Box {
                    GlassPill(
                        text = "CLI: ${selectedSpecialist.label} ▾",
                        isSelected = true,
                        onClick = { showSpecialistMenu = true }
                    )
                    DropdownMenu(expanded = showSpecialistMenu, onDismissRequest = { showSpecialistMenu = false }) {
                        CliSpecialist.entries.forEach { spec ->
                            DropdownMenuItem(
                                text = { Text(spec.label) },
                                onClick = { onSpecialistSelect(spec); showSpecialistMenu = false }
                            )
                        }
                    }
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
                placeholder = { Text("Ask @file, /plan, /video, /kb...", color = ZaxeTextSecondary) },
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
