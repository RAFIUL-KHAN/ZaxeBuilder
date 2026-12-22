package com.zaxe.builder.feature.engine

enum class CliSpecialist(val label: String) {
    AUTO("Auto"),
    CLAUDE("Claude"),
    OPENCODE("OpenCode"),
    AIDER("Aider"),
    CODEX("Codex")
}

class MultiCliConductor {
    fun dispatch(prompt: String, override: CliSpecialist): Pair<CliSpecialist, String> {
        val selected = if (override != CliSpecialist.AUTO) {
            override
        } else {
            when {
                prompt.contains("refactor", ignoreCase = true) || prompt.contains("debug", ignoreCase = true) -> CliSpecialist.CLAUDE
                prompt.contains("patch", ignoreCase = true) || prompt.contains("diff", ignoreCase = true) -> CliSpecialist.AIDER
                prompt.contains("web", ignoreCase = true) || prompt.contains("html", ignoreCase = true) -> CliSpecialist.CODEX
                else -> CliSpecialist.OPENCODE
            }
        }
        return Pair(selected, "[CONDUCTOR -> ${selected.label.uppercase()}] Dispatching via 127.0.0.1:8787 proxy...")
    }
}
