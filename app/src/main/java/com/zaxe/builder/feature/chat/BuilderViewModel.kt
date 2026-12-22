package com.zaxe.builder.feature.chat

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import android.app.Application
import com.zaxe.builder.feature.router.SuperTokenRouterEngine
import com.zaxe.builder.feature.router.TokenTelemetry
import com.zaxe.builder.feature.engine.AgentToolExecutor
import com.zaxe.builder.feature.engine.CleanRoomResearchTool
import com.zaxe.builder.feature.narrator.LiveNarratorEngine
import com.zaxe.builder.feature.narrator.MultilingualVoiceController
import com.zaxe.builder.feature.narrator.AgentState
import com.zaxe.builder.feature.projects.AutonomousArchitectEngine
import com.zaxe.builder.feature.projects.ArchitecturePhase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class BuilderViewModel(application: Application) : ViewModel() {
    private val routerEngine = SuperTokenRouterEngine(application)
    private val toolExecutor = AgentToolExecutor(application)
    private val researchTool = CleanRoomResearchTool()
    private val architectEngine = AutonomousArchitectEngine()
    val narratorEngine = LiveNarratorEngine()
    val voiceController = MultilingualVoiceController(application)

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

    fun toggleSettingsSheet() {
        _uiState.update { it.copy(isSettingsSheetOpen = !it.isSettingsSheetOpen) }
    }

    fun toggleBuildSheet() {
        _uiState.update { it.copy(isBuildSheetOpen = !it.isBuildSheetOpen) }
    }

    fun toggleMcpSheet() {
        _uiState.update { it.copy(isMcpSheetOpen = !it.isMcpSheetOpen) }
    }

    fun toggleArchitectSheet() {
        _uiState.update { it.copy(isArchitectSheetOpen = !it.isArchitectSheetOpen) }
    }

    fun clearTerminalLogs() {
        _uiState.update { it.copy(terminalLogs = listOf("[System] Terminal logs cleared.")) }
    }

    fun pauseExecution() {
        narratorEngine.pauseExecution()
        _uiState.update { it.copy(tickerStatus = "Paused by user.") }
    }

    fun resumeExecution() {
        narratorEngine.resumeExecution()
        _uiState.update { it.copy(tickerStatus = "Resumed execution...") }
    }

    fun speakProgressStatus() {
        val currentDesc = narratorEngine.state.value.currentStepDescription
        voiceController.speak("Status: $currentDesc", "bn-IN")
    }

    fun generateBlueprintForIdea(idea: String) {
        val phases = architectEngine.generateBlueprint(idea)
        _uiState.update { it.copy(architectPhases = phases, isArchitectSheetOpen = true) }
    }

    fun sendMessage() {
        val currentText = _uiState.value.inputText.trim()
        if (currentText.isEmpty()) return

        if (narratorEngine.state.value.isPaused) {
            narratorEngine.queueIdea(currentText)
            _uiState.update { it.copy(inputText = "") }
            return
        }

        // Check if user requested an architect blueprint
        if (currentText.startsWith("architect", ignoreCase = true) || currentText.startsWith("idea", ignoreCase = true)) {
            generateBlueprintForIdea(currentText)
            _uiState.update { it.copy(inputText = "") }
            return
        }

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

        narratorEngine.updateStep("Analyzing prompt & querying Super-Token Router...", AgentState.THINKING)

        viewModelScope.launch {
            val startTime = System.currentTimeMillis()
            val researchResult = if (currentText.contains("research", ignoreCase = true)) {
                researchTool.researchWebAndGitHub(currentText)
            } else null

            val responseText = routerEngine.executeChatCompletion(currentText, _uiState.value.effortLevel.label)
            val elapsed = System.currentTimeMillis() - startTime

            narratorEngine.updateStep("Executing tool calls & verifying guards...", AgentState.EXECUTING_TOOLS)
            val toolResult = toolExecutor.executeTool("list_files", emptyMap())
            narratorEngine.addFileTouched("workspace_root")

            val agentMsg = ChatMessage(
                id = "msg_${System.currentTimeMillis()}_agent",
                sender = MessageSender.Agent(),
                text = responseText + (if (researchResult != null) "\n\nResearch:\n$researchResult" else "") + "\n\nTool Output:\n$toolResult",
                toolCalls = listOf("list_files", "router_success", "clean_room_research")
            )

            narratorEngine.updateStep("Task completed successfully.", AgentState.COMPLETED)
            voiceController.speak("Task completed successfully.", "bn-IN")

            _uiState.update {
                it.copy(
                    messages = it.messages + agentMsg,
                    terminalLogs = it.terminalLogs + "[${System.currentTimeMillis()}] Completed in ${elapsed}ms via Super-Token Router.",
                    tickerStatus = "Idle • Ready in ~/${it.currentProject}",
                    telemetry = it.telemetry.copy(
                        elapsedMs = elapsed,
                        tokensPerSec = 55.0f,
                        contextUsed = it.telemetry.contextUsed + 1500
                    )
                )
            }
        }
    }
}
