package com.zaxe.builder.feature.chat

enum class ExecutionSafetyMode { TURBO, STRICT_SANDBOX }

object ComposerCommandParser {
    data class ParsedCommand(
        val isSlashCommand: Boolean,
        val commandName: String,
        val argument: String,
        val mentionedFiles: List<String>
    )

    fun parse(input: String): ParsedCommand {
        val mentions = Regex("@([\\w/.-]+)").findAll(input).map { it.groupValues[1] }.toList()
        if (input.startsWith("/")) {
            val parts = input.removePrefix("/").split(" ", limit = 2)
            val cmd = parts.getOrNull(0) ?: ""
            val arg = parts.getOrNull(1) ?: ""
            return ParsedCommand(true, cmd, arg, mentions)
        }
        return ParsedCommand(false, "", input, mentions)
    }
}
