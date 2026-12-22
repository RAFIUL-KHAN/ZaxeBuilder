package com.zaxe.builder.feature.engine

import android.content.Context
import com.zaxe.builder.core.rules.CoreRulesInjector
import java.io.File

class AgentToolExecutor(private val context: Context) {
    private val rootDir: File = context.filesDir

    fun executeTool(toolName: String, args: Map<String, String>): String {
        val path = args["path"] ?: ""
        if (path.isNotBlank() && CoreRulesInjector.isPathProtected(path)) {
            return "ACCESS DENIED: Path '$path' is protected by CoreRulesInjector."
        }

        return when (toolName) {
            "read_file" -> {
                val file = File(rootDir, path)
                if (file.exists() && file.isFile) {
                    file.readText()
                } else {
                    "Error: File not found or is a directory: $path"
                }
            }
            "write_file" -> {
                val content = args["content"] ?: ""
                val file = File(rootDir, path)
                file.parentFile?.mkdirs()
                file.writeText(content)
                "Successfully wrote ${content.length} chars to $path"
            }
            "list_files" -> {
                val dir = if (path.isBlank()) rootDir else File(rootDir, path)
                if (dir.exists() && dir.isDirectory) {
                    dir.listFiles()?.joinToString("\n") { it.name } ?: "(empty directory)"
                } else {
                    "Error: Directory not found: $path"
                }
            }
            else -> "Error: Unknown tool '$toolName'"
        }
    }
}
