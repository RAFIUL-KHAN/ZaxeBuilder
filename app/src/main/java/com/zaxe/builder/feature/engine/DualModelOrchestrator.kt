package com.zaxe.builder.feature.engine

import android.content.Context
import com.zaxe.builder.feature.router.SuperTokenRouterEngine

class DualModelOrchestrator(context: Context) {
    private val router = SuperTokenRouterEngine(context)

    enum class AgentRole { PLANNER, EXECUTOR }

    suspend fun executeWithRole(prompt: String, role: AgentRole, effortLevel: String): String {
        val effectiveEffort = if (role == AgentRole.PLANNER) "High" else effortLevel
        return router.executeChatCompletion("[$role ROLE] $prompt", effectiveEffort)
    }
}
