package com.zaxe.builder.feature.engine

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SubagentTaskState(
    val id: String,
    val roleName: String,
    val status: String,
    val currentFile: String,
    val elapsedMs: Long
)

class SubagentSwarmManager {
    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private val _tasks = MutableStateFlow<List<SubagentTaskState>>(emptyList())
    val tasks: StateFlow<List<SubagentTaskState>> = _tasks.asStateFlow()

    fun launchSubagent(id: String, roleName: String, initialFile: String) {
        _tasks.update { it + SubagentTaskState(id, roleName, "Running", initialFile, 0L) }
        scope.launch {
            kotlinx.coroutines.delay(2000)
            _tasks.update { list ->
                list.map { if (it.id == id) it.copy(status = "Completed", elapsedMs = 2000L) else it }
            }
        }
    }

    fun cancelSubagent(id: String) {
        _tasks.update { list ->
            list.map { if (it.id == id) it.copy(status = "Cancelled") else it }
        }
    }
}
