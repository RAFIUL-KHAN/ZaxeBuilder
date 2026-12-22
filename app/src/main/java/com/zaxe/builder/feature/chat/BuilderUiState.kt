package com.zaxe.builder.feature.chat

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
    val devModeEnabled: Boolean = true,
    val messages: List<ChatMessage> = listOf(
        ChatMessage(
            id = "msg_welcome",
            sender = MessageSender.Agent(),
            text = "ZaxeBuilder IDE engine initialized with Super-Token Router & Embedded Linux Bridge.",
            toolCalls = listOf("EngineReady", "Haze 2.2.0 Active", "Router Online")
        )
    ),
    val inputText: String = "",
    val terminalLogs: List<String> = listOf(
        "[00:00:01] [System] ZaxeBuilder daemon started successfully.",
        "[00:00:02] [SuperTokenRouter] FreeLLMAPI + AntiGem hybrid gateway registered.",
        "[00:00:03] [EmbeddedLinuxManager] Runtime directory verified at ~/ZaxeBuilder"
    ),
    val isTerminalDrawerOpen: Boolean = false,
    val isSettingsSheetOpen: Boolean = false,
    val tickerStatus: String = "Idle • Ready in ~/ZaxeBuilder",
    val telemetry: com.zaxe.builder.feature.router.TokenTelemetry = com.zaxe.builder.feature.router.TokenTelemetry()
)
