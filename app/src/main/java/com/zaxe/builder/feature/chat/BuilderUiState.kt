package com.zaxe.builder.feature.chat

import com.zaxe.builder.feature.engine.CliSpecialist

import com.zaxe.builder.feature.projects.ArchitecturePhase

enum class EffortLevel(val label: String) {
    LOW("Low"),
    MEDIUM("Med"),
    HIGH("High")
}

sealed interface MessageSender {
    data object User : MessageSender
    data class Agent(val name: String = "ZaxeBot") : MessageSender
}

data class ChatMessage(
    val id: String,
    val sender: MessageSender,
    val text: String,
    val toolCalls: List<String> = emptyList(),
    val timestamp: Long = System.currentTimeMillis()
)

data class BuilderUiState(
    val currentProject: String = "ZaxeBuilder",
    val projects: List<String> = listOf("ZaxeBuilder", "NairaOS", "TermuxBridgeCore"),
    val effortLevel: EffortLevel = EffortLevel.HIGH,
    val safetyMode: ExecutionSafetyMode = ExecutionSafetyMode.TURBO,
    val permissionMode: com.zaxe.builder.feature.chat.AgentPermissionMode = com.zaxe.builder.feature.chat.AgentPermissionMode.ALLOW_ALL,
    val selectedSpecialist: CliSpecialist = CliSpecialist.AUTO,
    val architectModeEnabled: Boolean = false,
    val devModeEnabled: Boolean = true,
    val messages: List<ChatMessage> = listOf(
        ChatMessage(
            id = "msg_welcome",
            sender = MessageSender.Agent(),
            text = "ZaxeBuilder Ultra Pro Max 2050 Agentic Powerhouse online. Narrator, pause/inject, visual diffs & GitHub build pipeline ready.",
            toolCalls = listOf("EngineReady", "Haze 2.2.0 Active", "Narrator Online")
        )
    ),
    val inputText: String = "",
    val terminalLogs: List<String> = listOf(
        "[00:00:01] [System] ZaxeBuilder daemon started successfully.",
        "[00:00:02] [NarratorEngine] Live observer initialized.",
        "[00:00:03] [BuildEngine] GitHub Actions workflow registered."
    ),
    val isTerminalDrawerOpen: Boolean = false,
    val isSettingsSheetOpen: Boolean = false,
    val isBuildSheetOpen: Boolean = false,
    val isMcpSheetOpen: Boolean = false,
    val isArchitectSheetOpen: Boolean = false,
    val isKnowledgeBaseOpen: Boolean = false,
    val isFileExplorerOpen: Boolean = false,
    val isGitControlOpen: Boolean = false,
    val isVideoBlueprintOpen: Boolean = false,
    val activeEditingFile: java.io.File? = null,
    val attachedItems: List<com.zaxe.builder.feature.chat.AttachedItem> = emptyList(),
    val sessionTabs: List<String> = listOf("Session 1"),
    val activeSessionTab: String = "Session 1",
    val architectPhases: List<ArchitecturePhase> = emptyList(),
    val tickerStatus: String = "Idle • Ready in ~/ZaxeBuilder",
    val telemetry: com.zaxe.builder.feature.router.TokenTelemetry = com.zaxe.builder.feature.router.TokenTelemetry()
)
