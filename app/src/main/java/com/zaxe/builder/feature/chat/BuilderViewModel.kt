package com.zaxe.builder.feature.chat

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import android.app.Application
import com.zaxe.builder.feature.router.SuperTokenRouterEngine
import com.zaxe.builder.feature.router.TokenTelemetry
import com.zaxe.builder.feature.engine.AgentToolExecutor
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class BuilderViewModel(application: Application) : ViewModel() {
    private val routerEngine = SuperTokenRouterEngine(application)
    private val toolExecutor = AgentToolExecutor(application)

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
                tickerStatus = "Thinking (${_uiState.value.effortLevel.label} effort)..."
            )
        }

        viewModelScope.launch {
            val startTime = System.currentTimeMillis()
            val responseText = routerEngine.executeChatCompletion(currentText, _uiState.value.effortLevel.label)
            val elapsed = System.currentTimeMillis() - startTime

            // Execute sample tool action if prompted
            val toolResult = if (currentText.contains("list", ignoreCase = true)) {
                toolExecutor.executeTool("list_files", emptyMap())
            } else null

            val toolCalls = if (toolResult != null) listOf("list_files", "router_success") else listOf("router_success")

            val agentMsg = ChatMessage(
                id = "msg_${System.currentTimeMillis()}_agent",
                sender = MessageSender.Agent(),
                text = responseText + if (toolResult != null) "\n\nTool Output:\n$toolResult" else "",
                toolCalls = toolCalls
            )

            _uiState.update {
                it.copy(
                    messages = it.messages + agentMsg,
                    terminalLogs = it.terminalLogs + "[${System.currentTimeMillis()}] Completed in ${elapsed}ms via Super-Token Router.",
                    tickerStatus = "Idle • Ready in ~/${it.currentProject}",
                    telemetry = it.telemetry.copy(
                        elapsedMs = elapsed,
                        tokensPerSec = 48.5f,
                        contextUsed = it.telemetry.contextUsed + 1200
                    )
                )
            }
        }
    }
}
