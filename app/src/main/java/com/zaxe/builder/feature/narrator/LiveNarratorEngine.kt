package com.zaxe.builder.feature.narrator

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

enum class AgentState {
    IDLE,
    THINKING,
    EXECUTING_TOOLS,
    PAUSED,
    COMPLETED
}

data class NarratorState(
    val agentState: AgentState = AgentState.IDLE,
    val currentStepDescription: String = "Engine Ready. Awaiting user prompt.",
    val filesTouched: List<String> = emptyList(),
    val queuedPrompts: List<String> = emptyList(),
    val isPaused: Boolean = false
)

class LiveNarratorEngine {
    private val _state = MutableStateFlow(NarratorState())
    val state: StateFlow<NarratorState> = _state.asStateFlow()

    fun updateStep(description: String, agentState: AgentState = AgentState.EXECUTING_TOOLS) {
        _state.update { it.copy(currentStepDescription = description, agentState = agentState) }
    }

    fun addFileTouched(filePath: String) {
        _state.update {
            if (it.filesTouched.contains(filePath)) it
            else it.copy(filesTouched = it.filesTouched + filePath)
        }
    }

    fun pauseExecution() {
        _state.update { it.copy(isPaused = true, agentState = AgentState.PAUSED, currentStepDescription = "Execution paused by user at tool boundary.") }
    }

    fun resumeExecution() {
        _state.update { it.copy(isPaused = false, agentState = AgentState.EXECUTING_TOOLS, currentStepDescription = "Resuming execution...") }
    }

    fun queueIdea(idea: String) {
        _state.update { it.copy(queuedPrompts = it.queuedPrompts + idea) }
    }
}
