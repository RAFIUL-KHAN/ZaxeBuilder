package com.zaxe.builder.feature.chat

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class BuilderViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(BuilderUiState())
    val uiState: StateFlow<BuilderUiState> = _uiState.asStateFlow()

    fun updateInputText(text: String) {
        _uiState.update { it.copy(inputText = text) }
    }

    fun setProject(project: String) {
        _uiState.update {
            it.copy(
                currentProject = project,
                tickerStatus = "Switched to $project"
            )
        }
    }

    fun setEffortLevel(level: EffortLevel) {
        _uiState.update { it.copy(effortLevel = level) }
    }

    fun toggleDevMode() {
        _uiState.update { it.copy(devModeEnabled = !it.devModeEnabled) }
    }

    fun toggleTerminalDrawer() {
        _uiState.update { it.copy(isTerminalDrawerOpen = !it.isTerminalDrawerOpen) }
    }

    fun clearTerminalLogs() {
        _uiState.update { it.copy(terminalLogs = listOf("[System] Terminal logs cleared.")) }
    }

    fun sendMessage() {
        val currentText = _uiState.value.inputText.trim()
        if (currentText.isEmpty()) return

        val userMessage = ChatMessage(
            id = "msg_${System.currentTimeMillis()}_user",
            sender = MessageSender.User,
            text = currentText
        )

        val updatedLogs = _uiState.value.terminalLogs + "[${System.currentTimeMillis()}] User prompt: $currentText"

        _uiState.update {
            it.copy(
                messages = it.messages + userMessage,
                inputText = "",
                terminalLogs = updatedLogs,
                tickerStatus = "Thinking (${it.effortLevel.label} effort)..."
            )
        }

        // Simulate agent response after user message
        simulateAgentResponse(currentText)
    }

    private fun simulateAgentResponse(prompt: String) {
        val agentMsg = ChatMessage(
            id = "msg_${System.currentTimeMillis()}_agent",
            sender = MessageSender.Agent(),
            text = "Acknowledged prompt: \"$prompt\". Synthesizing solution using Haze glass tokens and local workspace bridge.",
            toolCalls = listOf("Read workspace", "Generate patch")
        )

        _uiState.update {
            it.copy(
                messages = it.messages + agentMsg,
                terminalLogs = it.terminalLogs + "[${System.currentTimeMillis()}] Agent completed task successfully.",
                tickerStatus = "Idle • Ready in ~/${it.currentProject}"
            )
        }
    }
}
