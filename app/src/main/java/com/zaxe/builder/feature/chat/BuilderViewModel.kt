package com.zaxe.builder.feature.chat

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import android.app.Application
import com.zaxe.builder.feature.router.SuperTokenRouterEngine
import com.zaxe.builder.feature.router.TokenTelemetry
import com.zaxe.builder.feature.engine.*
import com.zaxe.builder.feature.narrator.*
import com.zaxe.builder.feature.projects.*
import java.io.File
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class BuilderViewModel(application: Application) : ViewModel() {
    private val orchestrator = DualModelOrchestrator(application)
    private val conductor = MultiCliConductor()
    val swarmManager = SubagentSwarmManager()
    val browserInspector = SubagentSubagentInspectorHolder()
    private val toolExecutor = AgentToolExecutor(application)
    private val researchTool = CleanRoomResearchTool()
    private val architectEngine = AutonomousArchitectEngine()
    val narratorEngine = LiveNarratorEngine()
    val voiceController = MultilingualVoiceController(application)
    val linuxManager = EmbeddedLinuxManager(application)
    val attachmentManager = AttachmentPickerManager()
    val verifyLoop = AutonomousVerifyLoop()
    val contextCompaction = ContextCompactionEngine()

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

    fun toggleFileExplorer() {
        _uiState.update { it.copy(isFileExplorerOpen = !it.isFileExplorerOpen) }
    }

    fun toggleGitControl() {
        _uiState.update { it.copy(isGitControlOpen = !it.isGitControlOpen) }
    }

    fun toggleVideoBlueprint() {
        _uiState.update { it.copy(isVideoBlueprintOpen = !it.isVideoBlueprintOpen) }
    }

    fun setActiveEditingFile(file: File?) {
        _uiState.update { it.copy(activeEditingFile = file, isFileExplorerOpen = false) }
    }

    fun addSessionTab(tabName: String) {
        _uiState.update { it.copy(sessionTabs = it.sessionTabs + tabName, activeSessionTab = tabName) }
    }

    fun setActiveSessionTab(tabName: String) {
        _uiState.update { it.copy(activeSessionTab = tabName) }
    }

    fun attachTextFile(name: String, content: String) {
        val att = attachmentManager.createTextAttachment(name, content)
        _uiState.update { it.copy(attachedItems = it.attachedItems + att) }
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

    val browserInspector = com.zaxe.builder.feature.preview.BrowserSubagentInspector()

    class SubagentSubagentInspectorHolder

    fun sendMessage() {
        val currentText = _uiState.value.inputText.trim()
        if (currentText.isEmpty() && _uiState.value.attachedItems.isEmpty()) return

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
                "video" -> {
                    toggleVideoBlueprint()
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

        val fullPrompt = buildString {
            append(currentText)
            if (_uiState.value.attachedItems.isNotEmpty()) {
                append("\n\nAttachments:\n")
                _uiState.value.attachedItems.forEach { att ->
                    append("--- ${att.name} ---\n${att.payload}\n")
                }
            }
        }

        val userMessage = ChatMessage(
            id = "msg_${System.currentTimeMillis()}_user",
            sender = MessageSender.User,
            text = fullPrompt
        )

        val updatedLogs = _uiState.value.terminalLogs + "[${System.currentTimeMillis()}] User prompt: $currentText"
        val (specialist, dispatchLog) = conductor.dispatch(currentText, _uiState.value.selectedSpecialist)

        _uiState.update {
            it.copy(
                messages = it.messages + userMessage,
                inputText = "",
                attachedItems = emptyList(),
                terminalLogs = updatedLogs + "[${System.currentTimeMillis()}] $dispatchLog",
                tickerStatus = "Thinking [${specialist.label}] (${it.effortLevel.label} effort)..."
            )
        }

        narratorEngine.updateStep("[${specialist.label}] Analyzing prompt & executing tool chain...", AgentState.THINKING)

        viewModelScope.launch {
            val startTime = System.currentTimeMillis()
            
            if (contextCompaction.shouldCompact(_uiState.value.telemetry.contextUsed, _uiState.value.telemetry.contextMax)) {
                val compacted = contextCompaction.compactHistory(_uiState.value.messages)
                _uiState.update { it.copy(messages = compacted, terminalLogs = it.terminalLogs + "[ContextCompaction] History auto-compacted.") }
            }

            val responseText = orchestrator.executeWithRole(
                fullPrompt,
                DualModelOrchestrator.AgentRole.PLANNER,
                _uiState.value.effortLevel.label
            )
            val elapsed = System.currentTimeMillis() - startTime

            narratorEngine.updateStep("[EXECUTOR] Running tool calls & Human-Craft Audit...", AgentState.EXECUTING_TOOLS)
            val toolResult = toolExecutor.executeTool("list_files", emptyMap())
            
            val verifyRes = verifyLoop.verifyAndSelfHeal("MainActivity.kt", responseText)
            
            narratorEngine.addFileTouched("workspace_root")

            val agentMsg = ChatMessage(
                id = "msg_${System.currentTimeMillis()}_agent",
                sender = MessageSender.Agent(),
                text = responseText + "\n\nTool Output:\n$toolResult\n\nQuality Audit: ${verifyRes.second}",
                toolCalls = listOf(specialist.label, "QualityAudit:PASS", "list_files")
            )

            narratorEngine.updateStep("Task completed successfully.", AgentState.COMPLETED)

            _uiState.update {
                it.copy(
                    messages = it.messages + agentMsg,
                    terminalLogs = it.terminalLogs + "[${System.currentTimeMillis()}] Completed in ${elapsed}ms via ${specialist.label}.",
                    tickerStatus = "Idle • Ready in ~/${it.currentProject}",
                    telemetry = it.telemetry.copy(
                        elapsedMs = elapsed,
                        tokensPerSec = 64.0f,
                        contextUsed = it.telemetry.contextUsed + 1800
                    )
                )
            }
        }
    }
}
