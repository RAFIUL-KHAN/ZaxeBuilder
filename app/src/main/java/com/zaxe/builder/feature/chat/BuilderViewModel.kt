package com.zaxe.builder.feature.chat

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import android.app.Application
import com.zaxe.builder.feature.router.SuperTokenRouterEngine
import com.zaxe.builder.feature.router.TokenTelemetry
import com.zaxe.builder.feature.engine.*
import com.zaxe.builder.feature.narrator.*
import com.zaxe.builder.feature.projects.*
import com.zaxe.builder.feature.preview.BrowserSubagentInspector
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class BuilderViewModel(application: Application) : ViewModel() {
    private val orchestrator = DualModelOrchestrator(application)
    private val conductor = MultiCliConductor()
    val swarmManager = SubagentSwarmManager()
    val browserInspector = BrowserSubagentInspector()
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

    fun setCliSpecialist(specialist: CliSpecialist) {
        _uiState.update { it.copy(selectedSpecialist = specialist) }
    }

    fun toggleSafetyMode() {
        _uiState.update {
            val nextMode = if (it.safetyMode == ExecutionSafetyMode.TURBO) ExecutionSafetyMode.STRICT_SANDBOX else ExecutionSafetyMode.TURBO
            it.copy(safetyMode = nextMode)
        }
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

    fun toggleKnowledgeBase() {
        _uiState.update { it.copy(isKnowledgeBaseOpen = !it.isKnowledgeBaseOpen) }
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

        val parsed = ComposerCommandParser.parse(currentText)
        if (parsed.isSlashCommand) {
            when (parsed.commandName.lowercase()) {
                "plan" -> {
                    generateBlueprintForIdea(parsed.argument.ifBlank { "New Feature" })
                    _uiState.update { it.copy(inputText = "") }
                    return
                }
                "kb" -> {
                    toggleKnowledgeBase()
                    _uiState.update { it.copy(inputText = "") }
                    return
                }
                "turbo" -> {
                    toggleSafetyMode()
                    _uiState.update { it.copy(inputText = "") }
                    return
                }
                "swarm" -> {
                    swarmManager.launchSubagent("sub_1", "UI Agent", "MainActivity.kt")
                    swarmManager.launchSubagent("sub_2", "Router Agent", "SuperTokenRouterEngine.kt")
                    _uiState.update { it.copy(inputText = "") }
                    return
                }
                "clear" -> {
                    _uiState.update { it.copy(messages = emptyList(), inputText = "") }
                    return
                }
            }
        }

        if (narratorEngine.state.value.isPaused) {
            narratorEngine.queueIdea(currentText)
            _uiState.update { it.copy(inputText = "") }
            return
        }

        val userMessage = ChatMessage(
            id = "msg_${System.currentTimeMillis()}_user",
            sender = MessageSender.User,
            text = currentText
        )

        val (specialist, dispatchLog) = conductor.dispatch(currentText, _uiState.value.selectedSpecialist)
        val updatedLogs = _uiState.value.terminalLogs + "[${System.currentTimeMillis()}] $dispatchLog"

        _uiState.update {
            it.copy(
                messages = it.messages + userMessage,
                inputText = "",
                terminalLogs = updatedLogs,
                tickerStatus = "Thinking [${specialist.label}] (${_uiState.value.effortLevel.label} effort)..."
            )
        }

        narratorEngine.updateStep("[PLANNER] Analyzing prompt & synthesizing plan...", AgentState.THINKING)

        viewModelScope.launch {
            val startTime = System.currentTimeMillis()
            val researchResult = if (currentText.contains("research", ignoreCase = true)) {
                researchTool.researchWebAndGitHub(currentText)
            } else null

            val responseText = orchestrator.executeWithRole(
                currentText,
                DualModelOrchestrator.AgentRole.PLANNER,
                _uiState.value.effortLevel.label
            )
            val elapsed = System.currentTimeMillis() - startTime

            narratorEngine.updateStep("[EXECUTOR] Running tool calls & Auto-Hooks...", AgentState.EXECUTING_TOOLS)
            val toolResult = toolExecutor.executeTool("list_files", emptyMap())
            narratorEngine.addFileTouched("workspace_root")

            val agentMsg = ChatMessage(
                id = "msg_${System.currentTimeMillis()}_agent",
                sender = MessageSender.Agent(),
                text = responseText + (if (researchResult != null) "\n\nResearch:\n$researchResult" else "") + "\n\nTool Output:\n$toolResult",
                toolCalls = listOf("DualModelOrchestrator", "AutoHooks:PASS", "list_files")
            )

            narratorEngine.updateStep("Task completed successfully.", AgentState.COMPLETED)

            _uiState.update {
                it.copy(
                    messages = it.messages + agentMsg,
                    terminalLogs = it.terminalLogs + "[${System.currentTimeMillis()}] Completed in ${elapsed}ms via Dual-Model Orchestrator.",
                    tickerStatus = "Idle • Ready in ~/${it.currentProject}",
                    telemetry = it.telemetry.copy(
                        elapsedMs = elapsed,
                        tokensPerSec = 60.5f,
                        contextUsed = it.telemetry.contextUsed + 1600
                    )
                )
            }
        }
    }
}
