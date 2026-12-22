package com.zaxe.builder.feature.engine

data class McpToolPackage(
    val id: String,
    val name: String,
    val description: String,
    val tokenCost: Int,
    var isEnabled: Boolean = false
)

object McpAndSkillsRegistry {
    val mcpTools = listOf(
        McpToolPackage("browser_inspector", "Browser Inspector MCP", "Live DOM inspection & web automation tools.", 180),
        McpToolPackage("github_actions", "GitHub Actions MCP", "Automated CI/CD workflow monitoring & log parsing.", 220),
        McpToolPackage("kotlin_error_fixer", "Gradle / Kotlin Error Fixer", "Advanced AST-level compilation error repair.", 250),
        McpToolPackage("apk_audit", "APK Audit & REA", "Deep bytecode & resource inspection.", 300)
    )

    val skillPacks = listOf(
        McpToolPackage("liquid_glass_expert", "Android Liquid Glass Expert", "Enforces Haze 2.2.0 glass design tokens and spring physics.", 90, true),
        McpToolPackage("shizuku_expert", "Shizuku & Root Automation", "Privileged IPC and root command safety patterns.", 110, false)
    )
}
